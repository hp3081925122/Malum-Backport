package com.hp.malumbackport.mixin.malum;

import com.hp.malumbackport.registry.ModAttributes;
import com.sammy.malum.common.capability.MalumPlayerDataCapability;
import com.sammy.malum.core.handlers.SoulWardHandler;
import com.sammy.malum.registry.common.AttributeRegistry;
import com.sammy.malum.registry.common.SoundRegistry;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.lodestone.helpers.SoundHelper;

/**
 * 扩展 1.20.1 SoulWardHandler.recoverSoulWard，使其受 SOUL_WARD_RECOVERY_GAIN 属性控制。
 */
@Mixin(value = SoulWardHandler.class, remap = false)
public abstract class SoulWardHandlerMixin {

    @Shadow
    public double soulWard;

    @Shadow
    public double soulWardProgress;

    @Inject(method = "recoverSoulWard", at = @At("HEAD"), cancellable = true)
    private void malumBackport$applyRecoveryGain(Player player, CallbackInfo ci) {
        AttributeInstance gainAttr = player.getAttribute(ModAttributes.SOUL_WARD_RECOVERY_GAIN.get());
        if (gainAttr == null || Math.abs(gainAttr.getValue() - 1.0D) < 1.0E-4D) {
            return;
        }
        double gain = Math.max(0.0D, gainAttr.getValue());
        AttributeInstance capacity = player.getAttribute(AttributeRegistry.SOUL_WARD_CAP.get());
        double cap = capacity != null ? capacity.getValue() : 0.0D;
        this.soulWard = Math.min(cap, this.soulWard + gain);
        if (!player.isCreative() && capacity != null && cap > 0.0D) {
            var sound = this.soulWard >= cap ? SoundRegistry.SOUL_WARD_CHARGE.get() : SoundRegistry.SOUL_WARD_GROW.get();
            double pitchOffset = (this.soulWard / cap) * 0.5f + (Mth.ceil(this.soulWard) % 3) * 0.25f;
            SoundHelper.playSound(player, sound, 0.25f, (float) (1.0f + pitchOffset));
        }
        this.soulWardProgress += SoulWardHandler.getSoulWardCooldown(player);
        MalumPlayerDataCapability.syncTrackingAndSelf(player);
        ci.cancel();
    }
}
