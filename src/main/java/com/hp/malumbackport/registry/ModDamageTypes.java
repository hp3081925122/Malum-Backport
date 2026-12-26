package com.hp.malumbackport.registry;

import com.hp.malumbackport.MalumBackport;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * 一期反向移植新增的 14 种伤害类型键及构造工具。
 */
public class ModDamageTypes {

    public static final ResourceKey<DamageType> KARMIC = key("karmic");
    public static final ResourceKey<DamageType> VOID = key("void");
    public static final ResourceKey<DamageType> TYRVING = key("tyrving");
    public static final ResourceKey<DamageType> SCYTHE_COMBO = key("scythe_combo");
    public static final ResourceKey<DamageType> SCYTHE_MAELSTROM = key("scythe_maelstrom");
    public static final ResourceKey<DamageType> SUNDERING_ANCHOR_PHYSICAL_COMBO = key("sundering_anchor_physical_combo");
    public static final ResourceKey<DamageType> SUNDERING_ANCHOR_MAGIC_COMBO = key("sundering_anchor_magic_combo");
    public static final ResourceKey<DamageType> BERSERKER_SPIRIT_IMPACT = key("berserker_spirit_impact");
    public static final ResourceKey<DamageType> WARLOCK_SPIRIT_IMPACT = key("warlock_spirit_impact");
    public static final ResourceKey<DamageType> DESPERATE_NEED_CUT = key("desperate_need_cut");
    public static final ResourceKey<DamageType> DESPERATE_NEED_WITHDRAWAL = key("desperate_need_withdrawal");
    public static final ResourceKey<DamageType> UNMAKERS_DISDAIN_COMBO = key("unmakers_disdain_combo");
    public static final ResourceKey<DamageType> INVERTED_HEART_PROPAGATION = key("inverted_heart_propagation");
    public static final ResourceKey<DamageType> INVERTED_HEART_RETALIATION = key("inverted_heart_retaliation");

    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, MalumBackport.id(name));
    }

    public static DamageSource create(Level level, ResourceKey<DamageType> key) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key));
    }

    public static DamageSource create(Level level, ResourceKey<DamageType> key, @Nullable Entity source) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key), source);
    }

    public static DamageSource create(Level level, ResourceKey<DamageType> key, @Nullable Entity direct, @Nullable Entity causing) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key), direct, causing);
    }
}
