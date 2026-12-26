package com.hp.malumbackport.registry;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.effect.ArcanaphageEffect;
import com.hp.malumbackport.content.effect.AvariceEffect;
import com.hp.malumbackport.content.effect.DesperateNeedEffect;
import com.hp.malumbackport.content.effect.FlawedAimEffect;
import com.hp.malumbackport.content.effect.GleefulTargetEffect;
import com.hp.malumbackport.content.effect.HatredEffect;
import com.hp.malumbackport.content.effect.LiftedEffect;
import com.hp.malumbackport.content.effect.ShakenFaithEffect;
import com.hp.malumbackport.content.effect.TrialOfFaithEffect;
import com.hp.malumbackport.content.effect.TrueShotEffect;
import com.hp.malumbackport.content.effect.WyrdExhaustionEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 一期反向移植全部 11 种状态效果注册表。
 */
public class ModMobEffects {

    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, MalumBackport.MOD_ID);

    public static final RegistryObject<MobEffect> ARCANAPHAGE = EFFECTS.register("arcanaphage", ArcanaphageEffect::new);
    public static final RegistryObject<MobEffect> AVARICE = EFFECTS.register("avarice", AvariceEffect::new);
    public static final RegistryObject<MobEffect> DESPERATE_NEED = EFFECTS.register("desperate_need", DesperateNeedEffect::new);
    public static final RegistryObject<MobEffect> FLAWED_AIM = EFFECTS.register("flawed_aim", FlawedAimEffect::new);
    public static final RegistryObject<MobEffect> GLEEFUL_TARGET = EFFECTS.register("gleeful_target", GleefulTargetEffect::new);
    public static final RegistryObject<MobEffect> LIFTED = EFFECTS.register("lifted", LiftedEffect::new);
    public static final RegistryObject<MobEffect> SHAKEN_FAITH = EFFECTS.register("shaken_faith", ShakenFaithEffect::new);
    public static final RegistryObject<MobEffect> TRIAL_OF_FAITH = EFFECTS.register("trial_of_faith", TrialOfFaithEffect::new);
    public static final RegistryObject<MobEffect> TRUE_SHOT = EFFECTS.register("true_shot", TrueShotEffect::new);
    public static final RegistryObject<MobEffect> WYRD_EXHAUSTION = EFFECTS.register("wyrd_exhaustion", WyrdExhaustionEffect::new);
    public static final RegistryObject<MobEffect> HATRED = EFFECTS.register("hatred", HatredEffect::new);
}
