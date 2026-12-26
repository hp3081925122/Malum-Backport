package com.hp.malumbackport.content.enchantment;

import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModEnchantments;
import com.hp.malumbackport.registry.ModTags;
import com.sammy.malum.registry.common.item.EnchantmentRegistry;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ItemAttributeModifierEvent;

/**
 * 电容（Capacitor）附魔：适用于法杖，上限 2 级，与回充（Replenishing）互斥，
 * 为主手提供与附魔等级相等的法杖充能上限加成。
 */
public class CapacitorEnchantment extends Enchantment {

    public CapacitorEnchantment() {
        super(Rarity.RARE, EnchantmentRegistry.STAFF_ONLY, new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND});
    }

    @Override
    public int getMinCost(int level) {
        return 15 + (level - 1) * 12;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 30;
    }

    @Override
    public int getMaxLevel() {
        return 2;
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        if (other == EnchantmentRegistry.REPLENISHING.get()) {
            return false;
        }
        return super.checkCompatibility(other);
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return super.canApplyAtEnchantingTable(stack) || stack.is(ModTags.Items.ENCHANTABLE_CAPACITOR);
    }

    /**
     * 在主事件总线注册主手属性修饰监听。
     */
    public static void registerEvents() {
        MinecraftForge.EVENT_BUS.addListener(CapacitorEnchantment::onItemAttributeModifiers);
    }

    /**
     * 通过 ItemAttributeModifierEvent 为主手法杖附加 CHARGE_CAPACITY +level。
     */
    public static void onItemAttributeModifiers(ItemAttributeModifierEvent event) {
        if (event.getSlotType() != EquipmentSlot.MAINHAND) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        int level = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.CAPACITOR.get(), stack);
        if (level > 0) {
            event.addModifier(ModAttributes.CHARGE_CAPACITY.get(),
                    new AttributeModifier(ModAttributes.CAPACITOR_CHARGE_UUID,
                            "Capacitor charge capacity", level, AttributeModifier.Operation.ADDITION));
        }
    }
}
