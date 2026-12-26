package com.hp.malumbackport.mixin.malum;

import com.hp.malumbackport.core.system.CrucibleBackportHooks;
import com.sammy.malum.common.block.curiosities.spirit_crucible.SpiritCrucibleCoreBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.lodestone.systems.blockentity.LodestoneBlockEntityInventory;

import javax.annotation.Nullable;

/**
 * 挂接 1.20.1 精魂坩埚的合成结算与破坏掉落：
 * 1. 接入同情驱动器与可疑装置核心增幅逻辑；
 * 2. 修复 1.20.1 原版破坏坩埚时漏掉 coreAugmentInventory 掉落的问题。
 */
@Mixin(value = SpiritCrucibleCoreBlockEntity.class, remap = false)
public abstract class SpiritCrucibleCoreBlockEntityMixin {

    @Shadow
    public LodestoneBlockEntityInventory inventory;

    @Shadow
    public LodestoneBlockEntityInventory coreAugmentInventory;

    @Unique
    private int malumBackport$damageBeforeCraft;

    @Unique
    private boolean malumBackport$wasDamageable;

    @Inject(method = "onBreak", at = @At("TAIL"))
    private void malumBackport$dropCoreAugmentOnBreak(@Nullable Player player, CallbackInfo ci) {
        SpiritCrucibleCoreBlockEntity self = (SpiritCrucibleCoreBlockEntity) (Object) this;
        if (self.getLevel() != null && this.coreAugmentInventory != null) {
            this.coreAugmentInventory.dumpItems(self.getLevel(), self.getBlockPos());
        }
    }

    @Inject(method = "craft", at = @At("HEAD"))
    private void malumBackport$beforeCraft(CallbackInfo ci) {
        ItemStack stack = this.inventory.getStackInSlot(0);
        this.malumBackport$wasDamageable = stack.isDamageableItem();
        this.malumBackport$damageBeforeCraft = stack.isDamageableItem() ? stack.getDamageValue() : 0;
    }

    @Inject(method = "craft", at = @At("TAIL"))
    private void malumBackport$afterCraft(CallbackInfo ci) {
        SpiritCrucibleCoreBlockEntity self = (SpiritCrucibleCoreBlockEntity) (Object) this;
        ItemStack stack = this.inventory.getStackInSlot(0);
        int damageAfter = stack.isDamageableItem() ? stack.getDamageValue() : this.malumBackport$damageBeforeCraft;
        int lost = this.malumBackport$wasDamageable ? Math.max(0, damageAfter - this.malumBackport$damageBeforeCraft) : 0;
        boolean repaired = this.malumBackport$wasDamageable && damageAfter < this.malumBackport$damageBeforeCraft;
        CrucibleBackportHooks.onCrucibleCraft(self, stack, repaired, lost);
    }
}
