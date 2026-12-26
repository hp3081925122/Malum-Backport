package com.hp.malumbackport.mixin.malum;

import com.hp.malumbackport.core.system.StaffChargeBridge;
import com.sammy.malum.common.item.curiosities.weapons.staff.AbstractStaffItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 扩展 1.20.1 AbstractStaffItem：接入 CHARGE_DURATION 蓄力耗时修正与过急之拳誓言（满蓄力自动释放）。
 */
@Mixin(AbstractStaffItem.class)
public abstract class AbstractStaffItemMixin {

    @Shadow(remap = false)
    @Final
    public float chargeDuration;

    @Shadow
    public abstract int getUseDuration(ItemStack stack);

    @Redirect(
            method = "releaseUsing",
            at = @At(value = "FIELD", target = "Lcom/sammy/malum/common/item/curiosities/weapons/staff/AbstractStaffItem;chargeDuration:F", remap = false)
    )
    private float malumBackport$modifyReleaseChargeDuration(AbstractStaffItem instance, ItemStack stack, Level level, LivingEntity entity, int timeCharged) {
        return StaffChargeBridge.getEffectiveChargeDuration(entity, this.chargeDuration);
    }

    @Redirect(
            method = "onUseTick",
            at = @At(value = "FIELD", target = "Lcom/sammy/malum/common/item/curiosities/weapons/staff/AbstractStaffItem;chargeDuration:F", remap = false)
    )
    private float malumBackport$modifyTickChargeDuration(AbstractStaffItem instance, Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        return StaffChargeBridge.getEffectiveChargeDuration(entity, this.chargeDuration);
    }

    @Inject(method = "onUseTick", at = @At("TAIL"))
    private void malumBackport$autoReleaseOvereagerFist(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration, CallbackInfo ci) {
        if (!level.isClientSide && StaffChargeBridge.hasOvereagerFist(entity)) {
            float effective = StaffChargeBridge.getEffectiveChargeDuration(entity, this.chargeDuration);
            int elapsed = getUseDuration(stack) - remainingUseDuration;
            if (elapsed >= effective) {
                entity.releaseUsingItem();
            }
        }
    }
}
