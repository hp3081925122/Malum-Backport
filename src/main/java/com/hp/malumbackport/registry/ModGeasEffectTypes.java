package com.hp.malumbackport.registry;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.core.geas.authorities.GleefulTargetAuthority;
import com.hp.malumbackport.core.geas.authorities.InvertedHeartAuthority;
import com.hp.malumbackport.core.geas.creeds.BlightEaterCreed;
import com.hp.malumbackport.core.geas.oaths.deliverance.UndiscernedMawGeas;
import com.hp.malumbackport.core.geas.oaths.deliverance.UnmakersDisdainGeas;
import com.hp.malumbackport.core.geas.oaths.deliverance.UnsightedResistanceGeas;
import com.hp.malumbackport.core.geas.oaths.staff.OverburdenedMindGeas;
import com.hp.malumbackport.core.geas.oaths.staff.OvereagerFistGeas;
import com.hp.malumbackport.core.geas.oaths.staff.OverkeenEyeGeas;
import com.hp.malumbackport.core.geas.pacts.aerial.CloudSkipperGeas;
import com.hp.malumbackport.core.geas.pacts.aerial.ContinuingShotGeas;
import com.hp.malumbackport.core.geas.pacts.aerial.SkyBreakerGeas;
import com.hp.malumbackport.core.geas.pacts.aerial.WindsweptGeas;
import com.hp.malumbackport.core.geas.pacts.aqueous.HighPriestGeas;
import com.hp.malumbackport.core.geas.pacts.aqueous.PatienceRepaidGeas;
import com.hp.malumbackport.core.geas.pacts.aqueous.SelfCareGeas;
import com.hp.malumbackport.core.geas.pacts.aqueous.TidalAffinityGeas;
import com.hp.malumbackport.core.geas.pacts.arcane.FortressGeas;
import com.hp.malumbackport.core.geas.pacts.arcane.ReciprocationGeas;
import com.hp.malumbackport.core.geas.pacts.arcane.ShieldGeas;
import com.hp.malumbackport.core.geas.pacts.earthen.ContentednessGeas;
import com.hp.malumbackport.core.geas.pacts.earthen.LoneDruidGeas;
import com.hp.malumbackport.core.geas.pacts.earthen.ProfaneAsceticGeas;
import com.hp.malumbackport.core.geas.pacts.earthen.ProfaneGluttonGeas;
import com.hp.malumbackport.core.geas.pacts.eldritch.ArcanaphageGeas;
import com.hp.malumbackport.core.geas.pacts.eldritch.RuneExploitationGeas;
import com.hp.malumbackport.core.geas.pacts.eldritch.ShatteringAddictGeas;
import com.hp.malumbackport.core.geas.pacts.infernal.BlastweaverGeas;
import com.hp.malumbackport.core.geas.pacts.infernal.CombustionGeas;
import com.hp.malumbackport.core.geas.pacts.infernal.ProspectorGeas;
import com.hp.malumbackport.core.geas.pacts.infernal.WyrdReconstructionGeas;
import com.hp.malumbackport.core.geas.pacts.sacred.DefianceGeas;
import com.hp.malumbackport.core.geas.pacts.sacred.LifeweaverGeas;
import com.hp.malumbackport.core.geas.pacts.sacred.ParasiteGeas;
import com.hp.malumbackport.core.geas.pacts.wicked.BerserkerGeas;
import com.hp.malumbackport.core.geas.pacts.wicked.ReaperGeas;
import com.hp.malumbackport.core.geas.pacts.wicked.WarlockGeas;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectType;
import com.hp.malumbackport.core.system.GeasEffectType.Category;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import static com.sammy.malum.registry.common.SpiritTypeRegistry.*;

/**
 * 全部 37 种誓约（Geas）类型的集中注册表，保持与 Malum 1.8.2 MalumGeasEffectTypes 一致的路径名与精魂配比。
 */
public class ModGeasEffectTypes {

    private static final Map<ResourceLocation, GeasEffectType> BY_ID = new LinkedHashMap<>();
    private static final Map<String, GeasEffectType> BY_PATH = new LinkedHashMap<>();

    // 神圣系契约
    public static final GeasEffectType PACT_OF_DEFIANCE = register("pact_of_defiance", Category.PACT, DefianceGeas::new, SACRED_SPIRIT, EARTHEN_SPIRIT);
    public static final GeasEffectType PACT_OF_THE_PARASITE = register("pact_of_the_parasite", Category.PACT, ParasiteGeas::new, SACRED_SPIRIT, INFERNAL_SPIRIT);
    public static final GeasEffectType PACT_OF_THE_LIFEWEAVER = register("pact_of_the_lifeweaver", Category.PACT, LifeweaverGeas::new, SACRED_SPIRIT, ELDRITCH_SPIRIT);

    // 邪恶系契约
    public static final GeasEffectType PACT_OF_THE_WARLOCK = register("pact_of_the_warlock", Category.PACT, WarlockGeas::new, WICKED_SPIRIT, AQUEOUS_SPIRIT);
    public static final GeasEffectType PACT_OF_THE_REAPER = register("pact_of_the_reaper", Category.PACT, ReaperGeas::new, WICKED_SPIRIT, AERIAL_SPIRIT);
    public static final GeasEffectType PACT_OF_THE_BERSERKER = register("pact_of_the_berserker", Category.PACT, BerserkerGeas::new, WICKED_SPIRIT, ELDRITCH_SPIRIT);

    // 奥术系契约
    public static final GeasEffectType PACT_OF_THE_FORTRESS = register("pact_of_the_fortress", Category.PACT, FortressGeas::new, ARCANE_SPIRIT, AQUEOUS_SPIRIT);
    public static final GeasEffectType PACT_OF_THE_SHIELD = register("pact_of_the_shield", Category.PACT, ShieldGeas::new, ARCANE_SPIRIT, AERIAL_SPIRIT);
    public static final GeasEffectType PACT_OF_RECIPROCATION = register("pact_of_reciprocation", Category.PACT, ReciprocationGeas::new, ARCANE_SPIRIT, ELDRITCH_SPIRIT);

    // 诡秘系契约
    public static final GeasEffectType PACT_OF_THE_SHATTERING_ADDICT = register("pact_of_the_shattering_addict", Category.PACT, ShatteringAddictGeas::new, ELDRITCH_SPIRIT);
    public static final GeasEffectType PACT_OF_THE_ARCANAPHAGE = register("pact_of_the_arcanaphage", Category.PACT, ArcanaphageGeas::new, ELDRITCH_SPIRIT);
    public static final GeasEffectType PACT_OF_RUNE_EXPLOITATION = register("pact_of_rune_exploitation", Category.PACT, RuneExploitationGeas::new, ELDRITCH_SPIRIT);

    // 海洋系契约
    public static final GeasEffectType PACT_OF_SELF_CARE = register("pact_of_self_care", Category.PACT, SelfCareGeas::new, AQUEOUS_SPIRIT, SACRED_SPIRIT);
    public static final GeasEffectType PACT_OF_THE_HIGH_PRIEST = register("pact_of_the_high_priest", Category.PACT, HighPriestGeas::new, AQUEOUS_SPIRIT, AERIAL_SPIRIT);
    public static final GeasEffectType PACT_OF_TIDAL_AFFINITY = register("pact_of_tidal_affinity", Category.PACT, TidalAffinityGeas::new, AQUEOUS_SPIRIT, SACRED_SPIRIT);
    public static final GeasEffectType PACT_OF_PATIENCE_REPAID = register("pact_of_patience_repaid", Category.PACT, PatienceRepaidGeas::new, AQUEOUS_SPIRIT, EARTHEN_SPIRIT);

    // 疾风系契约
    public static final GeasEffectType PACT_OF_THE_WINDSWEPT = register("pact_of_the_windswept", Category.PACT, WindsweptGeas::new, AERIAL_SPIRIT, ARCANE_SPIRIT);
    public static final GeasEffectType PACT_OF_THE_CONTINUING_SHOT = register("pact_of_the_continuing_shot", Category.PACT, ContinuingShotGeas::new, AERIAL_SPIRIT, INFERNAL_SPIRIT);
    public static final GeasEffectType PACT_OF_THE_CLOUDSKIPPER = register("pact_of_the_cloudskipper", Category.PACT, CloudSkipperGeas::new, AERIAL_SPIRIT, SACRED_SPIRIT);
    public static final GeasEffectType PACT_OF_THE_SKYBREAKER = register("pact_of_the_skybreaker", Category.PACT, SkyBreakerGeas::new, AERIAL_SPIRIT, EARTHEN_SPIRIT);

    // 大地系契约
    public static final GeasEffectType PACT_OF_CONTENTEDNESS = register("pact_of_contentedness", Category.PACT, ContentednessGeas::new, EARTHEN_SPIRIT, AQUEOUS_SPIRIT);
    public static final GeasEffectType PACT_OF_THE_LONE_DRUID = register("pact_of_the_lone_druid", Category.PACT, LoneDruidGeas::new, EARTHEN_SPIRIT, ARCANE_SPIRIT);
    public static final GeasEffectType PACT_OF_THE_PROFANE_ASCETIC = register("pact_of_the_profane_ascetic", Category.PACT, ProfaneAsceticGeas::new, EARTHEN_SPIRIT, SACRED_SPIRIT);
    public static final GeasEffectType PACT_OF_THE_PROFANE_GLUTTON = register("pact_of_the_profane_glutton", Category.PACT, ProfaneGluttonGeas::new, EARTHEN_SPIRIT, WICKED_SPIRIT);

    // 炼狱系契约
    public static final GeasEffectType PACT_OF_COMBUSTION = register("pact_of_combustion", Category.PACT, CombustionGeas::new, INFERNAL_SPIRIT, WICKED_SPIRIT);
    public static final GeasEffectType PACT_OF_THE_PROSPECTOR = register("pact_of_the_prospector", Category.PACT, ProspectorGeas::new, INFERNAL_SPIRIT, SACRED_SPIRIT);
    public static final GeasEffectType PACT_OF_THE_BLASTWEAVER = register("pact_of_the_blastweaver", Category.PACT, BlastweaverGeas::new, INFERNAL_SPIRIT, WICKED_SPIRIT);
    public static final GeasEffectType PACT_OF_WYRD_RECONSTRUCTION = register("pact_of_wyrd_reconstruction", Category.PACT, WyrdReconstructionGeas::new, INFERNAL_SPIRIT, SACRED_SPIRIT);

    // 法杖系誓言
    public static final GeasEffectType OATH_OF_THE_OVERKEEN_EYE = register("oath_of_the_overkeen_eye", Category.OATH, OverkeenEyeGeas::new, ARCANE_SPIRIT, AERIAL_SPIRIT, ELDRITCH_SPIRIT);
    public static final GeasEffectType OATH_OF_THE_OVERBURDENED_MIND = register("oath_of_the_overburdened_mind", Category.OATH, OverburdenedMindGeas::new, ARCANE_SPIRIT, AQUEOUS_SPIRIT, ELDRITCH_SPIRIT);
    public static final GeasEffectType OATH_OF_THE_OVEREAGER_FIST = register("oath_of_the_overeager_fist", Category.OATH, OvereagerFistGeas::new, ARCANE_SPIRIT, INFERNAL_SPIRIT, ELDRITCH_SPIRIT);

    // 裁决系誓言
    public static final GeasEffectType OATH_OF_UNMAKERS_DISDAIN = register("oath_of_unmakers_disdain", Category.OATH, UnmakersDisdainGeas::new, ARCANE_SPIRIT, WICKED_SPIRIT, ELDRITCH_SPIRIT);
    public static final GeasEffectType OATH_OF_UNSIGHTED_RESISTANCE = register("oath_of_unsighted_resistance", Category.OATH, UnsightedResistanceGeas::new, ARCANE_SPIRIT, EARTHEN_SPIRIT, ELDRITCH_SPIRIT);
    public static final GeasEffectType OATH_OF_THE_UNDISCERNED_MAW = register("oath_of_the_undiscerned_maw", Category.OATH, UndiscernedMawGeas::new, ARCANE_SPIRIT, SACRED_SPIRIT, ELDRITCH_SPIRIT);

    // 权柄
    public static final GeasEffectType AUTHORITY_OF_THE_INVERTED_HEART = register("authority_of_the_inverted_heart", Category.AUTHORITY, InvertedHeartAuthority::new, ARCANE_SPIRIT, SACRED_SPIRIT, ELDRITCH_SPIRIT);
    public static final GeasEffectType AUTHORITY_OF_THE_GLEEFUL_TARGET = register("authority_of_the_gleeful_target", Category.AUTHORITY, GleefulTargetAuthority::new, ARCANE_SPIRIT, AQUEOUS_SPIRIT, ELDRITCH_SPIRIT);

    // 信条（隐藏誓约）
    public static final GeasEffectType CREED_OF_THE_BLIGHT_EATER = register("creed_of_the_blight_eater", Category.CREED, true, BlightEaterCreed::new, ELDRITCH_SPIRIT);

    private static GeasEffectType register(String path, Category category, Supplier<GeasEffect> factory, MalumSpiritType... spirits) {
        return register(path, category, false, factory, spirits);
    }

    private static GeasEffectType register(String path, Category category, boolean hidden, Supplier<GeasEffect> factory, MalumSpiritType... spirits) {
        ResourceLocation id = MalumBackport.id(path);
        GeasEffectType type = new GeasEffectType(id, category, hidden, factory, spirits);
        BY_ID.put(id, type);
        BY_PATH.put(path, type);
        return type;
    }

    /**
     * 按资源路径查找誓约类型，同时兼容 malum_backport: 与 malum: 命名空间回退。
     */
    @Nullable
    public static GeasEffectType get(@Nullable ResourceLocation id) {
        if (id == null) {
            return null;
        }
        GeasEffectType exact = BY_ID.get(id);
        if (exact != null) {
            return exact;
        }
        String namespace = id.getNamespace();
        if (MalumBackport.MOD_ID.equals(namespace) || "malum".equals(namespace)) {
            return BY_PATH.get(id.getPath());
        }
        return null;
    }

    /**
     * 获取已注册的全部 37 种誓约类型（按注册顺序不可变集合）。
     */
    public static Collection<GeasEffectType> values() {
        return Collections.unmodifiableCollection(BY_ID.values());
    }

    /**
     * 触发静态类加载与初始化校验。
     */
    public static void init() {
        MalumBackport.LOGGER.info("Registered {} Geas effect types.", BY_ID.size());
    }
}
