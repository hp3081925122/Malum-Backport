package com.hp.malumbackport.content.enchantment;

import com.hp.malumbackport.content.item.ISpellweavingTool;
import com.hp.malumbackport.registry.ModEnchantments;
import com.hp.malumbackport.registry.ModTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 织者迅捷（Weaver's Haste）附魔：适用于织咒工具，上限 4 级，与织者蔓延互斥，每级提升精魂体飞行速度 +0.5。
 */
public class WeaversHasteEnchantment extends Enchantment {

    public WeaversHasteEnchantment() {
        super(Rarity.RARE, ModEnchantments.SPELLWEAVING_TOOL, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMinCost(int level) {
        return 10 + (level - 1) * 10;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 30;
    }

    @Override
    public int getMaxLevel() {
        return 4;
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        if (other == ModEnchantments.WEAVERS_PROPAGATION.get()) {
            return false;
        }
        return super.checkCompatibility(other);
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return stack.getItem() instanceof ISpellweavingTool
                || stack.is(ModTags.Items.ENCHANTABLE_WEAVERS_HASTE)
                || super.canApplyAtEnchantingTable(stack);
    }
}
