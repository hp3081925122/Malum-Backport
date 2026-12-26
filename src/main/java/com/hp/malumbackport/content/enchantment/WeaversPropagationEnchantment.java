package com.hp.malumbackport.content.enchantment;

import com.hp.malumbackport.content.item.ISpellweavingTool;
import com.hp.malumbackport.registry.ModEnchantments;
import com.hp.malumbackport.registry.ModTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 织者蔓延（Weaver's Propagation）附魔：适用于织咒工具，上限 4 级，与织者迅捷互斥，每级额外多生成 1 个采集精魂体。
 */
public class WeaversPropagationEnchantment extends Enchantment {

    public WeaversPropagationEnchantment() {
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
        if (other == ModEnchantments.WEAVERS_HASTE.get()) {
            return false;
        }
        return super.checkCompatibility(other);
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return stack.getItem() instanceof ISpellweavingTool
                || stack.is(ModTags.Items.ENCHANTABLE_WEAVERS_PROPAGATION)
                || super.canApplyAtEnchantingTable(stack);
    }
}
