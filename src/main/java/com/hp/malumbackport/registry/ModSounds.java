package com.hp.malumbackport.registry;

import com.hp.malumbackport.MalumBackport;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 一期反向移植全部音效事件注册表。
 */
public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MalumBackport.MOD_ID);

    // 魂缚火盆
    public static final RegistryObject<SoundEvent> BRAZIER_START = register("soulbinding_sequence_initiated");
    public static final RegistryObject<SoundEvent> BRAZIER_SACRIFICE = register("soulbinding_brazier_accepts_offering");
    public static final RegistryObject<SoundEvent> BRAZIER_FINISH = register("soulbinding_sequence_completed");
    public static final RegistryObject<SoundEvent> BRAZIER_LOOP = register("soulbinding_brazier_fuses");

    // 誓约音效
    public static final RegistryObject<SoundEvent> WARLOCK_BLAST = register("warlock_blast");
    public static final RegistryObject<SoundEvent> REAPER_CUT = register("reaper_cut");
    public static final RegistryObject<SoundEvent> BERSERKER_WRATH = register("berserker_wrath");
    public static final RegistryObject<SoundEvent> PATIENT_DROWNING = register("patient_drowning");
    public static final RegistryObject<SoundEvent> DESPERATE_NEED_CUT = register("desperate_need_cut");
    public static final RegistryObject<SoundEvent> COMBUSTION_WHIPLASH = register("combustion_whiplash");
    public static final RegistryObject<SoundEvent> WYRD_RECONSTRUCTION = register("wyrd_reconstruction");
    public static final RegistryObject<SoundEvent> MALIGNANT_METAL_COMBO = register("malignant_metal_combo");
    public static final RegistryObject<SoundEvent> INVERTED_HEART_IMPACT = register("inverted_heart_impact");

    // 裂界锚
    public static final RegistryObject<SoundEvent> SUNDERING_ANCHOR_CUTS = register("sundering_anchor_cuts");
    public static final RegistryObject<SoundEvent> SUNDERING_ANCHOR_TWISTS = register("sundering_anchor_twists_gracefully");
    public static final RegistryObject<SoundEvent> SUNDERING_ANCHOR_LASHES = register("sundering_anchor_lashes_out_ecstatically");
    public static final RegistryObject<SoundEvent> SUNDERING_ANCHOR_LEAPS = register("sundering_anchor_leaps_out_eagerly");
    public static final RegistryObject<SoundEvent> SUNDERING_ANCHOR_RETURNS = register("sundering_anchor_returns_with_euphoria");

    // 解缚混沌
    public static final RegistryObject<SoundEvent> UNWINDING_CHAOS_CHARGE = register("the_worldsoul_shifts_slightly");
    public static final RegistryObject<SoundEvent> UNWINDING_CHAOS_FIRE = register("the_worldsoul_shifts_erratically");
    public static final RegistryObject<SoundEvent> UNWINDING_CHAOS_REVERBERATE = register("the_worldsoul_reverberates");

    // 贪婪之袋、风压、织咒工具、贪欲
    public static final RegistryObject<SoundEvent> RAVENOUS_POUCH_EATS = register("ravenous_pouch_eats");
    public static final RegistryObject<SoundEvent> SCYTHE_ASCENSION_LAUNCH = register("scythe_ascension_launch");
    public static final RegistryObject<SoundEvent> SPELLWEAVING_PRIMED = register("spellweaving_tool_primed");
    public static final RegistryObject<SoundEvent> SPELLWEAVING_DAMPENED = register("spellweaving_tool_dampened");
    public static final RegistryObject<SoundEvent> SPELLWOVEN_SPRITE_SPAWNS = register("spellwoven_sprite_spawns");
    public static final RegistryObject<SoundEvent> SPELLWOVEN_SPRITE_HARVESTS = register("spellwoven_sprite_harvests");
    public static final RegistryObject<SoundEvent> SPELLWOVEN_SPRITE_RETURNS = register("spellwoven_sprite_returns");
    public static final RegistryObject<SoundEvent> AVARICE_COLLECT = register("avarice_collected");
    public static final RegistryObject<SoundEvent> AVARICE_FORTUNE = register("avarice_grants_fortune");

    // 恶毒护盾与风核爆发
    public static final RegistryObject<SoundEvent> MALIGNANT_AEGIS_GROW = register("malignant_aegis_grow");
    public static final RegistryObject<SoundEvent> MALIGNANT_AEGIS_FULLY_CHARGED = register("malignant_aegis_fully_charged");
    public static final RegistryObject<SoundEvent> MALIGNANT_AEGIS_HIT = register("malignant_aegis_hit");
    public static final RegistryObject<SoundEvent> MALIGNANT_AEGIS_DEPLETE = register("malignant_aegis_deplete");
    public static final RegistryObject<SoundEvent> WIND_BURST = register("wind_burst");

    // 二期：波形二极管通用与方块音效（9 个）
    public static final RegistryObject<SoundEvent> SPIRIT_DIODE_BREAK = register("spirit_diode_break");
    public static final RegistryObject<SoundEvent> SPIRIT_DIODE_PLACE = register("spirit_diode_place");
    public static final RegistryObject<SoundEvent> SPIRIT_DIODE_STEP = register("spirit_diode_step");
    public static final RegistryObject<SoundEvent> SPIRIT_DIODE_HIT = register("spirit_diode_hit");
    public static final RegistryObject<SoundEvent> SPIRIT_DIODE_FALL = register("spirit_diode_fall");
    public static final RegistryObject<SoundEvent> SPIRIT_DIODE_OPEN = register("spirit_diode_open");
    public static final RegistryObject<SoundEvent> SPIRIT_DIODE_CLOSE = register("spirit_diode_close");
    public static final RegistryObject<SoundEvent> SPIRIT_DIODE_TICKS = register("spirit_diode_ticks");
    public static final RegistryObject<SoundEvent> SPIRIT_DIODE_TICKS_FEROCIOUSLY = register("spirit_diode_ticks_ferociously");

    // 二期：波形元件动作音效（7 个）
    public static final RegistryObject<SoundEvent> WAVECHARGER_CHARGES = register("wavecharger_charges");
    public static final RegistryObject<SoundEvent> WAVECHARGER_RELEASES = register("wavecharger_releases");
    public static final RegistryObject<SoundEvent> WAVEBANKER_STORES = register("wavebanker_stores");
    public static final RegistryObject<SoundEvent> WAVEBANKER_RELEASES = register("wavebanker_releases");
    public static final RegistryObject<SoundEvent> WAVEBREAKER_STORES = register("wavebreaker_stores");
    public static final RegistryObject<SoundEvent> WAVEBREAKER_RELEASES = register("wavebreaker_releases");
    public static final RegistryObject<SoundEvent> WAVEMAKER_PULSES = register("wavemaker_pulses");

    // 二期：可疑装置音效（3 个）
    public static final RegistryObject<SoundEvent> SUSPICIOUS_DEVICE_DETONATES = register("suspicious_device_detonates");
    public static final RegistryObject<SoundEvent> SUSPICIOUS_DEVICE_DETONATES_AGAIN = register("suspicious_device_detonates_again");
    public static final RegistryObject<SoundEvent> SWAG_MESSIAH = register("legalize_nuclear_bombs");

    // 二期：瘢石与奇异水晶音效（11 个）
    public static final RegistryObject<SoundEvent> SCARSTONE_PROPAGATION = register("scarstone_monument_forms");
    public static final RegistryObject<SoundEvent> SCARSTONE_BREAK = register("scarstone_break");
    public static final RegistryObject<SoundEvent> SCARSTONE_PLACE = register("scarstone_place");
    public static final RegistryObject<SoundEvent> SCARSTONE_STEP = register("scarstone_step");
    public static final RegistryObject<SoundEvent> SCARSTONE_HIT = register("scarstone_hit");
    public static final RegistryObject<SoundEvent> SCARSTONE_FALL = register("scarstone_fall");
    public static final RegistryObject<SoundEvent> STRANGE_CRYSTAL_BREAK = register("strange_crystal_break");
    public static final RegistryObject<SoundEvent> STRANGE_CRYSTAL_PLACE = register("strange_crystal_place");
    public static final RegistryObject<SoundEvent> STRANGE_CRYSTAL_STEP = register("strange_crystal_step");
    public static final RegistryObject<SoundEvent> STRANGE_CRYSTAL_HIT = register("strange_crystal_hit");
    public static final RegistryObject<SoundEvent> STRANGE_CRYSTAL_FALL = register("strange_crystal_fall");

    // 二期：彩釉陶瓦音效（5 个）
    public static final RegistryObject<SoundEvent> VARNISHED_TERRACOTTA_BREAK = register("varnished_terracotta_bricks_break");
    public static final RegistryObject<SoundEvent> VARNISHED_TERRACOTTA_PLACE = register("varnished_terracotta_bricks_place");
    public static final RegistryObject<SoundEvent> VARNISHED_TERRACOTTA_STEP = register("varnished_terracotta_bricks_step");
    public static final RegistryObject<SoundEvent> VARNISHED_TERRACOTTA_HIT = register("varnished_terracotta_bricks_hit");
    public static final RegistryObject<SoundEvent> VARNISHED_TERRACOTTA_FALL = register("varnished_terracotta_bricks_fall");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(MalumBackport.id(name)));
    }
}
