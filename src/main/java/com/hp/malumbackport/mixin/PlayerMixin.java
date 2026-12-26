package com.hp.malumbackport.mixin;

import com.hp.malumbackport.core.system.GeasEffectHandler;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 亵渎苦行者契约允许玩家在满饱食度下继续进食恶俗食物。
 */
@Mixin(Player.class)
public abstract class PlayerMixin {

    @Inject(method = "canEat", at = @At("HEAD"), cancellable = true)
    private void malumBackport$allowProfaneAsceticEat(boolean canAlwaysEat, CallbackInfoReturnable<Boolean> cir) {
        if (GeasEffectHandler.isProfaneAscetic((Player) (Object) this)) {
            cir.setReturnValue(true);
        }
    }
}
