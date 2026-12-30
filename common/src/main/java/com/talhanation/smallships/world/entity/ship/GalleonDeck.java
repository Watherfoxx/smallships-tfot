package com.talhanation.smallships.world.entity.ship;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

/** Local coordinates shared by collision and the added model geometry. */
public final class GalleonDeck {
    public static final double MAIN = 2.587D;
    public static final double STERN = 3.481D;
    public static final double BOW = 3.187D;
    public static final double LADDER_SIDE = 2.60D;
    public static final List<Double> LADDER_POSITIONS = List.of(0.0D, 4.0D);
    public static final List<AABB> ADDITIONS;
    public static final List<AABB> FLOORS;
    public static final List<AABB> RAILS;
    private static final List<VoxelShape> SHAPES;

    static {
        List<AABB> additions = new ArrayList<>();
        // Three 0.298-block steps up to the existing quarterdeck.
        for (int i = 0; i < 3; i++) {
            additions.add(new AABB(-5.4D - (i + 1) * 0.55D, MAIN - 0.15D, -0.85D,
                    -5.4D - i * 0.55D, MAIN + (STERN - MAIN) * (i + 1) / 3, 0.85D));
        }
        for (int i = 0; i < 2; i++) {
            additions.add(new AABB(9.9D + i * 0.55D, MAIN - 0.15D, -0.85D,
                    9.9D + (i + 1) * 0.55D, MAIN + (BOW - MAIN) * (i + 1) / 2, 0.85D));
        }
        additions.add(new AABB(11.0D, BOW - 0.18D, -1.85D, 12.25D, BOW, 1.85D));
        ADDITIONS = List.copyOf(additions);
        List<AABB> floors = new ArrayList<>(additions);
        floors.add(new AABB(-6.98D, MAIN - 0.25D, -1.85D, 12.25D, MAIN, 1.85D));
        floors.add(new AABB(-12.80D, STERN - 0.30D, -1.85D, -6.98D, STERN, 1.85D));
        FLOORS = List.copyOf(floors);
        List<VoxelShape> shapes = new ArrayList<>();
        List<AABB> rails = new ArrayList<>();
        floors.forEach(box -> shapes.add(Shapes.create(box)));
        // Solid rails; boarding openings are aligned with the four ladders.
        for (int side : new int[]{-1, 1}) {
            for (double x = -12.8D; x < 12.25D; x += 0.5D) {
                final double position = x + 0.25D;
                if (LADDER_POSITIONS.stream().anyMatch(ladder -> Math.abs(position - ladder) < 0.85D)) continue;
                double height = x < -6.98D ? STERN : x >= 11 ? BOW : MAIN;
                double lateral = side * 2.20D;
                AABB rail = new AABB(x, height - 0.10D, lateral - 0.10D,
                        Math.min(x + 0.5D, 12.25D), height + 0.85D, lateral + 0.10D);
                rails.add(rail);
                shapes.add(Shapes.create(rail));
            }
        }
        SHAPES = List.copyOf(shapes);
        RAILS = List.copyOf(rails);
    }

    private GalleonDeck() {}

    public static double height(double longitudinal, double lateral) {
        double result = Double.NEGATIVE_INFINITY;
        for (AABB box : FLOORS) {
            if (longitudinal >= box.minX && longitudinal <= box.maxX
                    && lateral >= box.minZ && lateral <= box.maxZ) result = Math.max(result, box.maxY);
        }
        return result;
    }

    private static Vec3 clip(AABB bounds, Vec3 delta) {
        double y = Shapes.collide(Direction.Axis.Y, bounds, SHAPES, delta.y);
        bounds = bounds.move(0, y, 0);
        double x = Shapes.collide(Direction.Axis.X, bounds, SHAPES, delta.x);
        bounds = bounds.move(x, 0, 0);
        double z = Shapes.collide(Direction.Axis.Z, bounds, SHAPES, delta.z);
        return new Vec3(x, y, z);
    }

    /** Resolve movement before Entity.move sets its grounded/collision flags. */
    public static Vec3 collide(GalleonEntity ship, Entity entity, Vec3 worldDelta) {
        Vec3 feet = ship.worldToLocal(entity.position());
        float rotation = ship.getYRot() * Mth.DEG_TO_RAD + ((float) Math.PI / 2.0F);
        // Rotate a vector, not two world positions: subtraction at world height
        // introduces rounding that Entity.move mistakes for a vertical collision.
        Vec3 delta = worldDelta.yRot(rotation);
        double yaw = Math.toRadians(ship.getYRot());
        double radius = entity.getBbWidth() * 0.5D * (Math.abs(Math.cos(yaw)) + Math.abs(Math.sin(yaw)));
        AABB bounds = new AABB(feet.x - radius, feet.y, feet.z - radius,
                feet.x + radius, feet.y + entity.getBbHeight(), feet.z + radius);
        Vec3 result = clip(bounds, delta);
        if (entity.maxUpStep() > 0 && (entity.onGround() || delta.y < 0 && result.y != delta.y)
                && (result.x != delta.x || result.z != delta.z)) {
            double up = Shapes.collide(Direction.Axis.Y, bounds, SHAPES, Math.min(0.6D, entity.maxUpStep()));
            Vec3 step = clip(bounds.move(0, up, 0), new Vec3(delta.x, 0, delta.z));
            double down = Shapes.collide(Direction.Axis.Y, bounds.move(step.x, up, step.z), SHAPES, -up + delta.y);
            Vec3 stepped = new Vec3(step.x, up + down, step.z);
            Vec3 worldStep = toWorldMovement(worldDelta, delta, stepped, rotation);
            if (step.horizontalDistanceSqr() > result.horizontalDistanceSqr()
                    && entity.level().noCollision(entity, entity.getBoundingBox().move(worldStep))) result = stepped;
        }
        // The large wave-mod hitbox is only a broad-phase query. If no real
        // surface clipped movement, return the original vector bit-for-bit.
        if (result.x == delta.x && result.y == delta.y && result.z == delta.z) return worldDelta;
        Vec3 worldResult = toWorldMovement(worldDelta, delta, result, rotation);
        // Local-axis clipping can change both world horizontal components at
        // oblique headings, so check blocks/entities again after transforming.
        return Entity.collideBoundingBox(entity, worldResult, entity.getBoundingBox(), entity.level(),
                entity.level().getEntityCollisions(entity, entity.getBoundingBox().expandTowards(worldResult)));
    }

    private static Vec3 toWorldMovement(Vec3 original, Vec3 local, Vec3 clipped, float rotation) {
        // Apply only the horizontal correction instead of round-tripping the
        // original motion. Y is unchanged by yaw and must stay exactly equal
        // to the requested Y unless an actual floor/ceiling clipped it.
        Vec3 correction = new Vec3(clipped.x - local.x, 0, clipped.z - local.z).yRot(-rotation);
        return new Vec3(original.x + correction.x, clipped.y, original.z + correction.z);
    }
}
