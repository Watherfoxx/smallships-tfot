package com.talhanation.smallships.mixin.player;

import com.talhanation.smallships.world.entity.ship.GalleonEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class GalleonFloatingCheckMixin {
    @Shadow public ServerPlayer player;
    @Shadow private boolean clientIsFloating;

    @Inject(method = "tick", at = @At("HEAD"))
    private void smallships$recognizeDeckSupport(CallbackInfo ci) {
        if (clientIsFloating && player.level().getEntitiesOfClass(GalleonEntity.class,
                player.getBoundingBox().inflate(2), ship -> ship.isAlive() && ship.supportsPlayer(player)).size() > 0) {
            clientIsFloating = false;
        }
    }
}
