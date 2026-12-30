package com.talhanation.smallships.mixin.controlling;

import com.talhanation.smallships.world.entity.ship.GalleonDeck;
import com.talhanation.smallships.world.entity.ship.GalleonEntity;
import com.talhanation.smallships.world.entity.ship.Ship;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class GalleonDeckCollisionMixin {
    @Inject(method = "collide", at = @At("RETURN"), cancellable = true)
    private void smallships$deckCollision(Vec3 desired, CallbackInfoReturnable<Vec3> cir) {
        Entity entity = (Entity) (Object) this;
        if (entity instanceof Ship || entity.isPassenger() || entity.noPhysics
                || entity instanceof Player player && player.isSpectator()) return;
        Vec3 result = cir.getReturnValue();
        for (GalleonEntity ship : entity.level().getEntitiesOfClass(GalleonEntity.class,
                entity.getBoundingBox().expandTowards(desired).inflate(2.0D), Entity::isAlive)) {
            result = GalleonDeck.collide(ship, entity, result);
        }
        cir.setReturnValue(result);
    }
}
