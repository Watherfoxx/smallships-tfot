package com.talhanation.smallships.world.entity.ship;

import com.talhanation.smallships.config.SmallShipsConfig;
import com.talhanation.smallships.mixin.controlling.BoatAccessor;
import com.talhanation.smallships.network.ModPackets;
import com.talhanation.smallships.world.entity.ModEntityTypes;
import com.talhanation.smallships.world.entity.projectile.Cannon;
import com.talhanation.smallships.world.entity.ship.abilities.Cannonable;
import com.talhanation.smallships.world.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Walkable ship with a full-sized public hitbox and local deck collision.
 * Vanilla buoyancy sampling is isolated by GalleonBuoyancyMixin.
 */
public class GalleonEntity extends BriggEntity {
    public static final String ID = "galleon";

    /**
     * The Blockbench mesh is lifted two world blocks above its exported position.
     * GalleonModel and GalleonSailModel use the same value, so visual geometry,
     * interaction targets and authored technical collision boxes stay aligned.
     */
    public static final double MODEL_VERTICAL_OFFSET = 2.0D;

    // Overall walkable footprint. The authored lower collision boxes span roughly
    // -13.0 .. +15.44 longitudinally and 7.56 blocks at their widest point.
    private static final double HULL_MIN_LONGITUDINAL = -13.0D;
    private static final double HULL_MAX_LONGITUDINAL = 15.4375D;
    public static final double LENGTH = HULL_MAX_LONGITUDINAL - HULL_MIN_LONGITUDINAL;
    public static final double WIDTH = 7.55625D;
    private static final double MAIN_DECK_HEIGHT = GalleonDeck.MAIN;
    private static final double QUARTERDECK_HEIGHT = GalleonDeck.STERN;

    // Exact positions recovered from the supplied Blockbench export. The wheel
    // centre is at global model coordinates (0, -30.203, 92.2812). With the
    // renderer's 1.3 scale and +2 block visual lift this becomes the values below.
    private static final double HELM_LONGITUDINAL = -7.49785D;
    private static final double HELM_VERTICAL = 4.45399D;
    private static final double DRIVER_LONGITUDINAL = -7.90410D;
    private static final double HELM_USE_REACH = 6.0D;
    private static final AABB HELM_INTERACTION_BOX = new AABB(
            HELM_LONGITUDINAL - 0.42D, HELM_VERTICAL - 0.88D, -0.88D,
            HELM_LONGITUDINAL + 0.42D, HELM_VERTICAL + 0.88D, 0.88D);
    private static final double DECK_EDGE_MARGIN = 0.28D;
    private static final double HULL_BOTTOM = -0.275D;
    private static final double DECK_CONTACT_HEIGHT = 0.24D;
    private static final double DECK_JUMP_VELOCITY = 0.075D;
    private static final float MAX_RUDDER_ANGLE = 0.70F;

    /**
     * Technical collision volumes authored directly in galley.java.
     *
     * Model coordinates are converted with 1 model unit = 1.3 / 16 world blocks,
     * longitudinal = -modelZ, lateral = modelX and vertical = -modelY + the
     * two-block render offset. The first four boxes are the hull; the last two
     * are the large upper block-collision volumes around the mast/sail areas.
     */
    private static final List<CollisionSegment> HULL_COLLISION_SEGMENTS = List.of(
            new CollisionSegment(12.390625D, 0.040625D, 6.09375D, 6.09375D, -0.275D, 2.1625D),
            new CollisionSegment(4.753125D, 0.040625D, 7.55625D, 7.55625D, -0.275D, 2.1625D),
            new CollisionSegment(-3.046875D, 0.040625D, 7.55625D, 7.55625D, -0.275D, 2.1625D),
            new CollisionSegment(-10.15625D, -0.24375D, 5.6875D, 5.6875D, -0.275D, 2.1625D)
    );

    private static final List<CollisionSegment> UPPER_COLLISION_SEGMENTS = List.of(
            new CollisionSegment(-4.3875D, 0.0D, 6.5D, 6.5D, 6.63125D, 16.21875D),
            new CollisionSegment(3.16875D, 0.0D, 6.5D, 6.5D, 6.63125D, 16.21875D)
    );

    private static final List<CollisionSegment> BLOCK_COLLISION_SEGMENTS = List.of(
            HULL_COLLISION_SEGMENTS.get(0),
            HULL_COLLISION_SEGMENTS.get(1),
            HULL_COLLISION_SEGMENTS.get(2),
            HULL_COLLISION_SEGMENTS.get(3),
            UPPER_COLLISION_SEGMENTS.get(0),
            UPPER_COLLISION_SEGMENTS.get(1)
    );

    private float previousRudderAngle;
    private float rudderAngle;
    private boolean acceptingHelmPassenger;
    private final Set<Integer> deckContacts = new HashSet<>();

    public GalleonEntity(EntityType<? extends Boat> entityType, Level level) {
        super(entityType, level);
    }

    private GalleonEntity(Level level, double x, double y, double z) {
        this(ModEntityTypes.GALLEON, level);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    public static GalleonEntity summon(Level level, double x, double y, double z) {
        return new GalleonEntity(level, x, y, z);
    }

    @Override
    protected @NotNull AABB makeBoundingBox() {
        // A yaw-aware enclosing box, visible to Physics Mod and projectile hits.
        return this.getHullBounds();
    }

    @Override
    public void setYRot(float yaw) {
        super.setYRot(yaw);
        this.setBoundingBox(this.makeBoundingBox());
    }

    @Override
    public boolean canBeCollidedWith() {
        // The enclosing box must not become a solid rectangular room.
        // Deck/stair/rail collisions are resolved in local ship coordinates.
        return false;
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        return entity instanceof Boat;
    }

    @Override
    public void push(Entity entity) {
        if (entity instanceof Boat) super.push(entity);
    }

    private AABB cannonInteractionBox(int index) {
        Cannonable.CannonPosition position = this.getCannonPosition(index);
        double lateral = position.isRightSided ? -position.x : position.x;
        return new AABB(-position.z - 0.65D, position.y, lateral - 0.60D,
                -position.z + 0.65D, position.y + 1.0D, lateral + 0.60D);
    }

    public Optional<Vec3> clipDeckInteraction(Vec3 start, Vec3 end) {
        Optional<Vec3> closest = this.clipHelmInteraction(start, end);
        Vec3 localStart = this.worldToLocal(start);
        Vec3 localEnd = this.worldToLocal(end);
        for (int i = 0; i < this.getCannonCount(); i++) {
            AABB box = this.cannonInteractionBox(i);
            Optional<Vec3> hit = box.contains(localStart) ? Optional.of(localStart) : box.clip(localStart, localEnd);
            if (hit.isPresent()) {
                Vec3 world = this.localToWorld(hit.get().x, hit.get().y, hit.get().z);
                if (closest.isEmpty() || start.distanceToSqr(world) < start.distanceToSqr(closest.get())) closest = Optional.of(world);
            }
        }
        return closest;
    }

    /** Recompute the aimed station on the server; never trust a client cannon index. */
    public boolean tryUseDeckStation(Player player) {
        if (this.level().isClientSide || !this.isAlive() || this.isLocked() || !player.isAlive()
                || player.isSpectator() || player.isPassenger()) return false;
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getViewVector(1).scale(4.5D));
        Optional<Vec3> hit = this.clipDeckInteraction(start, end);
        if (hit.isEmpty()) return false;
        HitResult obstruction = this.level().clip(new ClipContext(start, hit.get(), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
        if (obstruction.getType() != HitResult.Type.MISS
                && start.distanceToSqr(obstruction.getLocation()) + 0.01D < start.distanceToSqr(hit.get())) return false;
        Vec3 local = this.worldToLocal(hit.get());
        if (HELM_INTERACTION_BOX.inflate(0.01D).contains(local)) return this.tryTakeHelm(player);
        for (int i = 0; i < this.getCannonCount(); i++) {
            if (!this.cannonInteractionBox(i).inflate(0.01D).contains(local)) continue;
            if (player.getMainHandItem().is(ModItems.CANNON_BALL)) {
                if (this.getCannonBallCount() == Integer.MAX_VALUE) return false;
                this.setCannonBallCount(this.getCannonBallCount() + 1);
                if (!player.isCreative()) player.getMainHandItem().shrink(1);
                player.displayClientMessage(Component.translatable("message.smallships.galleon.loaded", this.getCannonBallCount()), true);
                return true;
            }
            if (player.isSecondaryUseActive()) return false;
            if (!this.canShoot()) {
                player.displayClientMessage(Component.translatable("message.smallships.galleon.no_ammo"), true);
                return false;
            }
            if (i >= this.getCannons().size()) return false;
            Cannon cannon = this.getCannons().get(i);
            Cannonable.CannonPosition position = this.getCannonPosition(i);
            Vec3 outward = rotateLocal(new Vec3(0, 0, position.isRightSided ? -1 : 1), this.getYRot());
            // Fixed broadside azimuth, pitch follows the gunner's view within safe limits.
            boolean fired = cannon.fireIndividual(player, outward,
                    Mth.clamp(player.getLookAngle().y, -0.15D, 0.55D));
            if (!fired) player.displayClientMessage(Component.translatable("message.smallships.galleon.reloading"), true);
            return fired;
        }
        return false;
    }

    /**
     * The wheel exposes a precise ray target inside the large hull hitbox.
     */
    public Optional<Vec3> clipHelmInteraction(Vec3 worldStart, Vec3 worldEnd) {
        Vec3 localStart = this.worldToLocal(worldStart);
        if (HELM_INTERACTION_BOX.contains(localStart)) {
            return Optional.of(worldStart);
        }

        Vec3 localEnd = this.worldToLocal(worldEnd);
        return HELM_INTERACTION_BOX.clip(localStart, localEnd)
                .map(localHit -> this.localToWorld(localHit.x, localHit.y, localHit.z));
    }

    public boolean tryTakeHelm(Player player) {
        if (this.level().isClientSide
                || !this.isAlive()
                || this.isLocked()
                || player.isSpectator()
                || player.isSecondaryUseActive()
                || player.isPassenger()
                || !this.getPassengers().isEmpty()) {
            return false;
        }

        Vec3 eyePosition = player.getEyePosition();
        Vec3 viewEnd = eyePosition.add(player.getViewVector(1.0F).scale(HELM_USE_REACH));
        if (eyePosition.distanceToSqr(this.localToWorld(HELM_LONGITUDINAL, HELM_VERTICAL, 0.0D))
                > HELM_USE_REACH * HELM_USE_REACH
                || this.clipHelmInteraction(eyePosition, viewEnd).isEmpty()) {
            return false;
        }

        this.acceptingHelmPassenger = true;
        try {
            return player.startRiding(this);
        } finally {
            this.acceptingHelmPassenger = false;
        }
    }

    @Override
    public boolean canAddPassenger(Entity entity) {
        return this.acceptingHelmPassenger && super.canAddPassenger(entity);
    }

    @Override
    public @NotNull InteractionResult interactAt(@NotNull Player player, @NotNull Vec3 hitPosition,
                                                  @NotNull InteractionHand hand) {
        Vec3 start = player.getEyePosition();
        if (this.clipDeckInteraction(start, start.add(player.getViewVector(1).scale(4.5D))).isEmpty()
                || this.isLocked()) {
            return InteractionResult.PASS;
        }

        if (this.level().isClientSide) {
            ModPackets.clientSendPacket(player, ModPackets.serverUseGalleonHelm.apply(this.getId()));
            return InteractionResult.SUCCESS;
        }
        // The dedicated packet is the only server action: vanilla also sends
        // INTERACT_AT, which must not load two cannonballs for one click.
        return InteractionResult.CONSUME;
    }

    @Override
    public void tick() {
        double oldX = this.getX();
        double oldY = this.getY();
        double oldZ = this.getZ();
        float oldYaw = this.getYRot();

        super.tick();
        if (this.isRemoved()) {
            return;
        }

        this.updateRudderAnimation();

        boolean horizontalTransformChanged = this.distanceToSqr(oldX, this.getY(), oldZ) > 1.0E-8D
                || Math.abs(Mth.wrapDegrees(this.getYRot() - oldYaw)) > 1.0E-3F;

        if (!this.level().isClientSide && horizontalTransformChanged && !this.isHullClear()) {
            this.stopAtHullCollision(oldX, oldZ, oldYaw);
        }

        this.updateMovingDeck(oldX, oldY, oldZ, oldYaw);
        this.updateBoardingLadders();
        if (!this.level().isClientSide) {
            this.pushEntitiesOutOfHull();
        }
    }

    private void stopAtHullCollision(double oldX, double oldZ, float oldYaw) {
        // Horizontal hull impacts must not cancel vanilla vertical buoyancy.
        this.setPos(oldX, this.getY(), oldZ);
        this.setYRot(oldYaw);
        this.setYHeadRot(oldYaw);
        this.setSpeed(0.0F);
        this.setRotSpeed(0.0F);
        ((BoatAccessor) this).setDeltaRotation(0.0F);
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        for (Entity passenger : this.getPassengers()) {
            this.positionRider(passenger);
        }
    }

    /** Used both by movement and by the placement item. */
    public boolean isHullClear() {
        for (CollisionSegment segment : BLOCK_COLLISION_SEGMENTS) {
            if (this.segmentIntersectsBlocks(segment)) {
                return false;
            }
        }
        return true;
    }

    private boolean segmentIntersectsBlocks(CollisionSegment segment) {
        AABB broadPhase = this.getSegmentBounds(segment);
        BlockPos min = BlockPos.containing(broadPhase.minX, broadPhase.minY, broadPhase.minZ);
        BlockPos max = BlockPos.containing(broadPhase.maxX, broadPhase.maxY, broadPhase.maxZ);

        for (BlockPos blockPos : BlockPos.betweenClosed(min, max)) {
            VoxelShape collisionShape = this.level().getBlockState(blockPos)
                    .getCollisionShape(this.level(), blockPos, CollisionContext.of(this));
            if (collisionShape.isEmpty()) {
                continue;
            }
            for (AABB localBox : collisionShape.toAabbs()) {
                AABB worldBox = localBox.move(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                if (this.segmentIntersectsBox(segment, worldBox)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Separating-axis test between one oriented hull segment and a block box. */
    private boolean segmentIntersectsBox(CollisionSegment segment, AABB box) {
        double hullMinY = this.getY() + segment.bottom;
        double hullMaxY = this.getY() + segment.top;
        if (box.maxY <= hullMinY || box.minY >= hullMaxY) {
            return false;
        }

        Vec3 segmentCentre = this.localToWorld(segment.longitudinal, 0.0D, segment.lateral);
        Vec3 longitudinalAxis = rotateLocal(new Vec3(1.0D, 0.0D, 0.0D), this.getYRot());
        Vec3 lateralAxis = rotateLocal(new Vec3(0.0D, 0.0D, 1.0D), this.getYRot());
        double blockCentreX = (box.minX + box.maxX) * 0.5D;
        double blockCentreZ = (box.minZ + box.maxZ) * 0.5D;
        double deltaX = blockCentreX - segmentCentre.x;
        double deltaZ = blockCentreZ - segmentCentre.z;
        double blockHalfX = (box.maxX - box.minX) * 0.5D;
        double blockHalfZ = (box.maxZ - box.minZ) * 0.5D;
        double segmentHalfLength = segment.length * 0.5D;
        double segmentHalfWidth = segment.width * 0.5D;

        double longitudinalDistance = Math.abs(deltaX * longitudinalAxis.x + deltaZ * longitudinalAxis.z);
        double blockOnLongitudinal = blockHalfX * Math.abs(longitudinalAxis.x)
                + blockHalfZ * Math.abs(longitudinalAxis.z);
        if (longitudinalDistance >= segmentHalfLength + blockOnLongitudinal) {
            return false;
        }

        double lateralDistance = Math.abs(deltaX * lateralAxis.x + deltaZ * lateralAxis.z);
        double blockOnLateral = blockHalfX * Math.abs(lateralAxis.x)
                + blockHalfZ * Math.abs(lateralAxis.z);
        if (lateralDistance >= segmentHalfWidth + blockOnLateral) {
            return false;
        }

        double segmentOnWorldX = segmentHalfLength * Math.abs(longitudinalAxis.x)
                + segmentHalfWidth * Math.abs(lateralAxis.x);
        if (Math.abs(deltaX) >= blockHalfX + segmentOnWorldX) {
            return false;
        }

        double segmentOnWorldZ = segmentHalfLength * Math.abs(longitudinalAxis.z)
                + segmentHalfWidth * Math.abs(lateralAxis.z);
        return Math.abs(deltaZ) < blockHalfZ + segmentOnWorldZ;
    }

    private void updateMovingDeck(double oldX, double oldY, double oldZ, float oldYaw) {
        AABB searchBounds = this.getHullBounds().inflate(1.25D, 2.5D, 1.25D);
        List<Entity> nearbyEntities = this.level().getEntities(this, searchBounds, entity ->
                entity.isAlive()
                        && !entity.isPassenger()
                        && !(entity instanceof Ship)
                        && (!(entity instanceof Player player) || !player.isSpectator()));

        Set<Integer> nextDeckContacts = new HashSet<>();

        for (Entity entity : nearbyEntities) {
            // The server owns every entity. On the client, only locally
            // controlled entities are moved to avoid fighting network updates.
            if (this.level().isClientSide
                    && (!(entity instanceof Player player) || !player.isLocalPlayer())) {
                continue;
            }
            if (entity.getVehicle() != null) {
                continue;
            }

            Vec3 movement = entity.getDeltaMovement();
            Vec3 oldLocal = worldToLocal(entity.position(), oldX, oldY, oldZ, oldYaw);
            double oldDeckHeight = GalleonDeck.height(oldLocal.x, oldLocal.z);
            boolean jumping = movement.y > DECK_JUMP_VELOCITY;
            if (jumping) {
                continue;
            }

            boolean insideOldDeck = isInsideDeck(oldLocal.x, oldLocal.z, DECK_EDGE_MARGIN);
            boolean retainedContact = this.deckContacts.contains(entity.getId())
                    && Math.abs(oldLocal.y - oldDeckHeight) < 0.35D;
            boolean nearOldDeck = oldLocal.y >= oldDeckHeight - 0.26D
                    && oldLocal.y <= oldDeckHeight + DECK_CONTACT_HEIGHT;

            if (insideOldDeck && (retainedContact || nearOldDeck)) {
                Vec3 carriedPosition = localToWorld(
                        oldLocal.x,
                        oldDeckHeight,
                        oldLocal.z);
                this.supportOnDeck(entity, carriedPosition);
                nextDeckContacts.add(entity.getId());
                continue;
            }

            // Recover only tiny overlaps caused by the ship moving this tick.
            // Fast falls are handled by swept movement in GalleonDeck.collide.
            Vec3 currentLocal = this.worldToLocal(entity.position());
            double currentDeckHeight = GalleonDeck.height(currentLocal.x, currentLocal.z);
            double penetration = currentDeckHeight - currentLocal.y;
            if (movement.y <= 0.0D
                    && penetration >= 0.0D
                    && penetration <= 0.20D
                    && isInsideDeck(currentLocal.x, currentLocal.z, DECK_EDGE_MARGIN)) {
                Vec3 deckPosition = this.localToWorld(currentLocal.x, currentDeckHeight, currentLocal.z);
                this.supportOnDeck(entity, deckPosition);
                nextDeckContacts.add(entity.getId());
            }
        }

        this.deckContacts.clear();
        this.deckContacts.addAll(nextDeckContacts);
    }

    private void supportOnDeck(Entity entity, Vec3 deckPosition) {
        Vec3 carried = Entity.collideBoundingBox(entity, deckPosition.subtract(entity.position()),
                entity.getBoundingBox(), this.level(), List.of());
        entity.setPos(entity.position().add(carried));
        Vec3 movement = entity.getDeltaMovement();
        if (movement.y < 0.0D) {
            entity.setDeltaMovement(movement.x, 0.0D, movement.z);
        }
        entity.setOnGround(true);
        entity.fallDistance = 0.0F;
    }

    public boolean supportsPlayer(Player player) {
        Vec3 local = this.worldToLocal(player.position());
        double deck = GalleonDeck.height(local.x, local.z);
        return Double.isFinite(deck) && Math.abs(local.y - deck) < 0.30D
                || this.isAtBoardingLadder(local);
    }

    private boolean isAtBoardingLadder(Vec3 local) {
        return GalleonDeck.LADDER_POSITIONS.stream().anyMatch(x -> Math.abs(local.x - x) < 0.65D)
                && Math.abs(Math.abs(local.z) - GalleonDeck.LADDER_SIDE) < 0.70D
                && local.y >= -1.0D && local.y <= MAIN_DECK_HEIGHT + 0.15D;
    }

    private void updateBoardingLadders() {
        for (Player player : this.level().getEntitiesOfClass(Player.class, this.getHullBounds().inflate(2.0D))) {
            if (player.isPassenger() || player.isSpectator()
                    || this.level().isClientSide && !player.isLocalPlayer()) continue;
            Vec3 local = this.worldToLocal(player.position());
            if (!this.isAtBoardingLadder(local)) continue;
            Vec3 velocity = player.getDeltaMovement();
            Vec3 inward = rotateLocal(new Vec3(0, 0, local.z > 0 ? -1 : 1), this.getYRot());
            boolean climbing = velocity.dot(inward) > 0.003D || velocity.y > 0.08D;
            player.fallDistance = 0;
            player.setDeltaMovement(velocity.x, player.isShiftKeyDown() ? 0 : climbing ? 0.18D : Math.max(velocity.y, -0.12D), velocity.z);
            if (climbing && local.y >= MAIN_DECK_HEIGHT - 0.18D) {
                Vec3 landing = this.localToWorld(local.x, MAIN_DECK_HEIGHT, Math.copySign(1.50D, local.z));
                if (this.level().noCollision(player, player.getBoundingBox().move(landing.subtract(player.position())))) {
                    this.supportOnDeck(player, landing);
                }
            }
        }
    }

    private void pushEntitiesOutOfHull() {
        AABB searchBounds = this.getHullBounds().inflate(0.25D);
        List<Entity> nearbyEntities = this.level().getEntities(this, searchBounds, entity ->
                entity.isAlive()
                        && !entity.isPassenger()
                        && !(entity instanceof Ship)
                        && (!(entity instanceof Player player) || !player.isSpectator()));

        for (Entity entity : nearbyEntities) {
            Vec3 local = this.worldToLocal(entity.position());
            if (this.isAtBoardingLadder(local)) continue;
            // Leave the landing band below the deck to updateMovingDeck. Hull
            // expulsion is only for entities genuinely trapped in the hold.
            if (local.y < HULL_BOTTOM || local.y >= getDeckHeight(local.x) - 0.70D) {
                continue;
            }

            double halfWidth = getDeckHalfWidth(local.x);
            if (local.x <= HULL_MIN_LONGITUDINAL || local.x >= HULL_MAX_LONGITUDINAL
                    || Math.abs(local.z) >= halfWidth) {
                continue;
            }

            double lateralPenetration = halfWidth - Math.abs(local.z);
            double sternPenetration = local.x - HULL_MIN_LONGITUDINAL;
            double bowPenetration = HULL_MAX_LONGITUDINAL - local.x;
            double longitudinalPenetration = Math.min(sternPenetration, bowPenetration);
            Vec3 localPush;
            if (lateralPenetration <= longitudinalPenetration) {
                localPush = new Vec3(0.0D, 0.0D, local.z < 0.0D ? -0.35D : 0.35D);
            } else {
                localPush = new Vec3(sternPenetration <= bowPenetration ? -0.35D : 0.35D, 0.0D, 0.0D);
            }

            Vec3 worldPush = rotateLocal(localPush, this.getYRot());
            entity.push(worldPush.x, 0.0D, worldPush.z);
        }
    }

    public boolean isInsideDeck(double longitudinal, double lateral, double margin) {
        return Double.isFinite(GalleonDeck.height(longitudinal, lateral));
    }

    private static double getDeckHalfWidth(double longitudinal) {
        // Follow the authored lower technical hitboxes instead of the old
        // symmetric 34x8 approximation. The centre sections are the widest.
        final double centreHalfWidth = 7.55625D / 2.0D;
        final double sternHalfWidth = 5.6875D / 2.0D;
        final double bowHalfWidth = 6.09375D / 2.0D;

        if (longitudinal < -7.3125D) {
            double progress = Mth.clamp((longitudinal - HULL_MIN_LONGITUDINAL)
                    / (-7.3125D - HULL_MIN_LONGITUDINAL), 0.0D, 1.0D);
            return Mth.lerp(progress, sternHalfWidth, centreHalfWidth);
        }
        if (longitudinal > 8.53125D) {
            double progress = Mth.clamp((longitudinal - 8.53125D)
                    / (HULL_MAX_LONGITUDINAL - 8.53125D), 0.0D, 1.0D);
            return Mth.lerp(progress, centreHalfWidth, bowHalfWidth);
        }
        return centreHalfWidth;
    }

    /** Raised stern and bow decks create the high galleon silhouette above a closed hold. */
    private static double getDeckHeight(double longitudinal) {
        double height = GalleonDeck.height(longitudinal, 0);
        return Double.isFinite(height) ? height : MAIN_DECK_HEIGHT;
    }

    public Vec3 localToWorld(double longitudinal, double vertical, double lateral) {
        return localToWorld(longitudinal, vertical, lateral, this.getX(), this.getY(), this.getZ(), this.getYRot());
    }

    public Vec3 worldToLocal(Vec3 worldPosition) {
        return worldToLocal(worldPosition, this.getX(), this.getY(), this.getZ(), this.getYRot());
    }

    private static Vec3 localToWorld(double longitudinal, double vertical, double lateral,
                                     double shipX, double shipY, double shipZ, float shipYaw) {
        Vec3 rotated = rotateLocal(new Vec3(longitudinal, vertical, lateral), shipYaw);
        return new Vec3(shipX + rotated.x, shipY + rotated.y, shipZ + rotated.z);
    }

    private static Vec3 worldToLocal(Vec3 worldPosition, double shipX, double shipY, double shipZ, float shipYaw) {
        Vec3 offset = worldPosition.subtract(shipX, shipY, shipZ);
        return offset.yRot(shipYaw * Mth.DEG_TO_RAD + ((float) Math.PI / 2.0F));
    }

    private static Vec3 rotateLocal(Vec3 localPosition, float shipYaw) {
        return localPosition.yRot(-shipYaw * Mth.DEG_TO_RAD - ((float) Math.PI / 2.0F));
    }

    private AABB getSegmentBounds(CollisionSegment segment) {
        double halfLongitudinal = segment.length / 2.0D;
        double halfLateral = segment.width / 2.0D;
        Vec3[] corners = new Vec3[]{
                this.localToWorld(segment.longitudinal - halfLongitudinal, 0.0D, segment.lateral - halfLateral),
                this.localToWorld(segment.longitudinal - halfLongitudinal, 0.0D, segment.lateral + halfLateral),
                this.localToWorld(segment.longitudinal + halfLongitudinal, 0.0D, segment.lateral - halfLateral),
                this.localToWorld(segment.longitudinal + halfLongitudinal, 0.0D, segment.lateral + halfLateral)
        };
        double minX = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double minZ = Double.POSITIVE_INFINITY;
        double maxZ = Double.NEGATIVE_INFINITY;
        for (Vec3 corner : corners) {
            minX = Math.min(minX, corner.x);
            maxX = Math.max(maxX, corner.x);
            minZ = Math.min(minZ, corner.z);
            maxZ = Math.max(maxZ, corner.z);
        }
        return new AABB(minX, this.getY() + segment.bottom, minZ, maxX, this.getY() + segment.top, maxZ);
    }

    public AABB getHullBounds() {
        double minX = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double minZ = Double.POSITIVE_INFINITY;
        double maxZ = Double.NEGATIVE_INFINITY;

        for (CollisionSegment segment : HULL_COLLISION_SEGMENTS) {
            AABB bounds = this.getSegmentBounds(segment);
            minX = Math.min(minX, bounds.minX);
            maxX = Math.max(maxX, bounds.maxX);
            minZ = Math.min(minZ, bounds.minZ);
            maxZ = Math.max(maxZ, bounds.maxZ);
        }

        return new AABB(minX, this.getY() + HULL_BOTTOM, minZ,
                maxX, this.getY() + QUARTERDECK_HEIGHT, maxZ);
    }

    @Override
    protected AABB getNavigationBounds() {
        return this.getHullBounds();
    }

    @Override
    public @NotNull AABB getBoundingBoxForCulling() {
        return this.getHullBounds().inflate(4.0D, 18.0D, 4.0D);
    }

    @Override
    public CompoundTag createDefaultAttributes() {
        Attributes attributes = new Attributes();
        attributes.maxHealth = SmallShipsConfig.Common.shipAttributeBriggMaxHealth.get().floatValue() * 3.0F;
        attributes.maxSpeed = SmallShipsConfig.Common.shipAttributeBriggMaxSpeed.get().floatValue() * 0.62F;
        attributes.maxReverseSpeed = SmallShipsConfig.Common.shipAttributeBriggMaxReverseSpeed.get().floatValue();
        attributes.maxRotationSpeed = SmallShipsConfig.Common.shipAttributeBriggMaxRotationSpeed.get().floatValue() * 0.32F;
        attributes.acceleration = SmallShipsConfig.Common.shipAttributeBriggAcceleration.get().floatValue() * 0.45F;
        attributes.rotationAcceleration = SmallShipsConfig.Common.shipAttributeBriggRotationAcceleration.get().floatValue() * 0.30F;
        CompoundTag tag = new CompoundTag();
        attributes.addSaveData(tag);
        return tag;
    }

    @Override
    public int getMaxPassengers() {
        return 1;
    }

    @Override
    public void positionRider(@NotNull Entity entity) {
        if (!this.hasPassenger(entity)) {
            return;
        }
        Vec3 helmPosition = this.localToWorld(DRIVER_LONGITUDINAL,
                getDeckHeight(DRIVER_LONGITUDINAL) + entity.getMyRidingOffset(), 0.0D);
        entity.setPos(helmPosition.x, helmPosition.y, helmPosition.z);
        entity.setYRot(entity.getYRot() + ((BoatAccessor) this).getDeltaRotation());
        entity.setYHeadRot(entity.getYHeadRot() + ((BoatAccessor) this).getDeltaRotation());
        this.clampRotation(entity);
    }

    @Override
    public double getPassengersRidingOffset() {
        return getDeckHeight(DRIVER_LONGITUDINAL);
    }

    @Override
    public @NotNull Vec3 getDismountLocationForPassenger(@NotNull LivingEntity passenger) {
        for (double lateral : new double[]{1.0D, -1.0D, 0.0D}) {
            Vec3 spot = this.localToWorld(DRIVER_LONGITUDINAL - 0.8D, GalleonDeck.STERN, lateral);
            if (this.level().noCollision(passenger, passenger.getBoundingBox().move(spot.subtract(passenger.position())))) return spot;
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    @Override
    public Cannonable.CannonPosition getCannonPosition(int index) {
        if (index < 0 || index >= this.getMaxCannonPerSide() * 2) {
            throw new IndexOutOfBoundsException("Invalid galleon cannon index: " + index);
        }
        int pairIndex = index / 2;
        boolean rightSided = index % 2 == 0;
        double longitudinal = -4.0D + pairIndex * (13.0D / 7.0D);
        return new Cannonable.CannonPosition(1.80D, MAIN_DECK_HEIGHT + 0.10D, -longitudinal, rightSided);
    }

    @Override
    public byte getMaxCannonPerSide() {
        return 8;
    }

    @Override
    public float getDefaultCannonPower() {
        return 5.0F;
    }

    @Override
    public @NotNull Item getDropItem() {
        if (!SmallShipsConfig.Common.shipGeneralDoItemDrop.get()) {
            return ItemStack.EMPTY.getItem();
        }
        return ModItems.GALLEON;
    }

    @Override
    public BiomeModifierType getBiomeModifierType() {
        return BiomeModifierType.NEUTRAL;
    }

    private void updateRudderAnimation() {
        this.previousRudderAngle = this.rudderAngle;
        float targetAngle = this.getDriver() == null
                ? 0.0F
                : Mth.clamp(-this.getRotSpeed() * 0.70F, -MAX_RUDDER_ANGLE, MAX_RUDDER_ANGLE);
        this.rudderAngle += (targetAngle - this.rudderAngle) * 0.22F;
        if (Math.abs(targetAngle - this.rudderAngle) < 1.0E-3F) {
            this.rudderAngle = targetAngle;
        }
    }

    public float getRudderAngle(float partialTicks) {
        return Mth.lerp(partialTicks, this.previousRudderAngle, this.rudderAngle);
    }

    private record CollisionSegment(double longitudinal, double lateral, double length, double width,
                                    double bottom, double top) {
    }
}
