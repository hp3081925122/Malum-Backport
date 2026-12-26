package com.hp.malumbackport.mixin.malum;

import com.hp.malumbackport.core.system.StaffChargeBridge;
import com.sammy.malum.common.capability.MalumPlayerDataCapability;
import com.sammy.malum.core.handlers.ReserveStaffChargeHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 扩展 1.20.1 法杖充能恢复逻辑：接入 CHARGE_CAPACITY 与 CHARGE_RECOVERY_RATE 属性。
 */
@Mixin(value = ReserveStaffChargeHandler.class, remap = false)
public class ReserveStaffChargeHandlerMixin {

    @Inject(method = "recoverStaffCharges", at = @At("HEAD"), cancellable = true)
    private static void malumBackport$recoverWithBackportAttributes(TickEvent.PlayerTickEvent event, CallbackInfo ci) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Player player = event.player;
        if (player.level().isClientSide) {
            return;
        }
        int totalCap = StaffChargeBridge.getTotalChargeCapacity(player);
        ReserveStaffChargeHandler chargeHandler = MalumPlayerDataCapability.getCapability(player).reserveStaffChargeHandler;
        if (chargeHandler.chargeCount > totalCap) {
            chargeHandler.chargeCount = totalCap;
            chargeHandler.chargeProgress = 0.0f;
            MalumPlayerDataCapability.syncTrackingAndSelf(player);
        } else if (chargeHandler.chargeCount < totalCap) {
            chargeHandler.chargeProgress += StaffChargeBridge.getChargeRecoveryStep(player);
            if (chargeHandler.chargeProgress >= 600.0f) {
                chargeHandler.chargeProgress -= 600.0f;
                chargeHandler.chargeCount++;
                MalumPlayerDataCapability.syncTrackingAndSelf(player);
            }
        }
        ci.cancel();
    }
}
