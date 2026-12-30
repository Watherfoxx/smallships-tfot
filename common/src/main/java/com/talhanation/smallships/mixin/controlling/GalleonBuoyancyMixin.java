package com.talhanation.smallships.mixin.controlling;

import com.talhanation.smallships.world.entity.ship.GalleonEntity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Boat.class)
public abstract class GalleonBuoyancyMixin {
    // Only vanilla water sampling uses this box. getBoundingBox remains large
    // for wave mods, picking, projectiles and spatial entity queries.
    @Redirect(method = {"checkInWater", "isUnderwater", "getWaterLevelAbove", "getGroundFriction", "getStatus"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/vehicle/Boat;getBoundingBox()Lnet/minecraft/world/phys/AABB;"))
    private AABB smallships$sampleWater(Boat boat) {
        if (boat instanceof GalleonEntity) {
            return new AABB(boat.getX() - 1.75D, boat.getY(), boat.getZ() - 1.75D,
                    boat.getX() + 1.75D, boat.getY() + 1.25D, boat.getZ() + 1.75D);
        }
        return boat.getBoundingBox();
    }
}
