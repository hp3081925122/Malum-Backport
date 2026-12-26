package com.hp.malumbackport.registry;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.enchantment.CapacitorEnchantment;
import com.hp.malumbackport.content.enchantment.WeaversHasteEnchantment;
import com.hp.malumbackport.content.enchantment.WeaversPropagationEnchantment;
import com.hp.malumbackport.content.item.ISpellweavingTool;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 一期反向移植全部 3 种附魔注册表。
 */
public class ModEnchantments {

    public static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, MalumBackport.MOD_ID);

    /** 织咒工具专属附魔分类。 */
    public static final EnchantmentCategory SPELLWEAVING_TOOL = EnchantmentCategory.create(
            MalumBackport.MOD_ID + ":spellweaving_tool",
            item -> item instanceof ISpellweavingTool
    );

    public static final RegistryObject<Enchantment> CAPACITOR =
            ENCHANTMENTS.register("capacitor", CapacitorEnchantment::new);

    public static final RegistryObject<Enchantment> WEAVERS_HASTE =
            ENCHANTMENTS.register("weavers_haste", WeaversHasteEnchantment::new);

    public static final RegistryObject<Enchantment> WEAVERS_PROPAGATION =
            ENCHANTMENTS.register("weavers_propagation", WeaversPropagationEnchantment::new);
}
