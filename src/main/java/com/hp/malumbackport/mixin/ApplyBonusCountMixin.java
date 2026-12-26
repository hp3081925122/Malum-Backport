package com.hp.malumbackport.mixin;

import com.hp.malumbackport.core.system.AvariceHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 在原版战利品时运计算中注入贪欲（Avarice）额外时运等级。
 */
@Mixin(ApplyBonusCount.class)
public class ApplyBonusCountMixin {

    @Shadow
    @Final
    Enchantment enchantment;

    @ModifyVariable(
            method = "run",
            at = @At(
                    value = "INVOKE_ASSIGN",
                    target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getItemEnchantmentLevel(Lnet/minecraft/world/item/enchantment/Enchantment;Lnet/minecraft/world/item/ItemStack;)I",
                    ordinal = 0
            ),
            index = 4
    )
    private int malumBackport$applyAvariceFortune(int enchantmentLevel, ItemStack stack, LootContext context) {
        if (this.enchantment == Enchantments.BLOCK_FORTUNE) {
            return AvariceHandler.addAvariceFortune(context, enchantmentLevel);
        }
        return enchantmentLevel;
    }
}
