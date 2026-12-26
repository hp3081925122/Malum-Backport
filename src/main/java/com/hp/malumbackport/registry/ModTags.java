package com.hp.malumbackport.registry;

import com.hp.malumbackport.MalumBackport;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * 附属自定义标签定义（伤害类型、物品、方块）。
 */
public class ModTags {

    public static class DamageTypes {
        public static final TagKey<DamageType> TRIGGERS_SCYTHE_COMBO = tag("triggers_scythe_combo");
        public static final TagKey<DamageType> IS_SUNDERING_ANCHOR_COMBO = tag("is_sundering_anchor_combo");
        public static final TagKey<DamageType> IS_SOULWASHING = tag("is_soulwashing");
        public static final TagKey<DamageType> INVERTED_HEART_PROPAGATION_BLACKLIST = tag("inverted_heart_propagation_blacklist");
        public static final TagKey<DamageType> INVERTED_HEART_RETALIATION_BLACKLIST = tag("inverted_heart_retaliation_blacklist");
        public static final TagKey<DamageType> GLEEFUL_TARGET_BLACKLIST = tag("gleeful_target_blacklist");
        public static final TagKey<DamageType> BYPASSES_MALIGNANT_AEGIS = tag("bypasses_malignant_aegis");
        public static final TagKey<DamageType> IS_HIDDEN_BLADE = tag("is_hidden_blade");

        private static TagKey<DamageType> tag(String name) {
            return TagKey.create(Registries.DAMAGE_TYPE, MalumBackport.id(name));
        }
    }

    public static class Items {
        public static final TagKey<Item> ENCHANTABLE_CAPACITOR = tag("enchantable/capacitor");
        public static final TagKey<Item> ENCHANTABLE_WEAVERS_HASTE = tag("enchantable/weavers_haste");
        public static final TagKey<Item> ENCHANTABLE_WEAVERS_PROPAGATION = tag("enchantable/weavers_propagation");
        public static final TagKey<Item> SOULWOVEN_POUCH_EFFICIENT = tag("soulwoven_pouch_efficient");
        public static final TagKey<Item> SOULWOVEN_POUCH_AUTOCOLLECT = tag("soulwoven_pouch_autocollect");
        public static final TagKey<Item> COUNTS_AS_EMPTY_HAND = tag("counts_as_empty_hand");
        public static final TagKey<Item> REDSTONE_TOOL = tag("redstone_tool");
        public static final TagKey<Item> ARTIFICE_TOOL = tag("artifice_tool");

        private static TagKey<Item> tag(String name) {
            return TagKey.create(Registries.ITEM, MalumBackport.id(name));
        }
    }

    public static class Blocks {
        public static final TagKey<Block> SUNDERING_ANCHOR_KNIFE_MINEABLE = tag("sundering_anchor_please_be_a_knife");
        public static final TagKey<Block> BLIGHT_PLACEABLE_ON = tag("blight_placeable_on");
        public static final TagKey<Block> BLIGHT_REPLACEABLE = tag("blight_replaceable");
        public static final TagKey<Block> BLIGHT_REMOVABLE = tag("blight_removable");
        public static final TagKey<Block> BLIGHT = tag("blight");
        public static final TagKey<Block> BLIGHTED_PLANTS = tag("blighted_plants");

        private static TagKey<Block> tag(String name) {
            return TagKey.create(Registries.BLOCK, MalumBackport.id(name));
        }
    }
}
