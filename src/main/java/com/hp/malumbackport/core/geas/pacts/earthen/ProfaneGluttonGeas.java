package com.hp.malumbackport.core.geas.pacts.earthen;

import com.hp.malumbackport.core.geas.pacts.wicked.ReaperGeas;
import com.hp.malumbackport.core.system.DelayedDamageHandler;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.network.SpawnBackportParticlePacket.EffectId;
import com.hp.malumbackport.registry.ModDamageTypes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModMobEffects;
import com.hp.malumbackport.registry.ModSounds;
import com.hp.malumbackport.registry.ModTags;
import com.sammy.malum.common.entity.scythe.ScytheBoomerangEntity;
import com.sammy.malum.common.item.curiosities.weapons.scythe.MalumScytheItem;
import com.sammy.malum.registry.common.DamageTypeRegistry;
import com.sammy.malum.registry.common.DamageTypeTagRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.function.Consumer;

/**
 * 亵渎饕餮契约（Pact of the Profane Glutton）：将暴食转化为迫切渴望，镰刀攻击消耗迫切渴望层数触发剧毒追加斩击，且饥饿或被中毒者攻击时会令自身中毒。
 */
public class ProfaneGluttonGeas extends GeasEffect {

    public ProfaneGluttonGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_PROFANE_GLUTTON);
    }

    public static boolean isProfaneGlutton(LivingEntity entity) {
        return GeasEffectHandler.hasGeasEffect(entity, ModGeasEffectTypes.PACT_OF_THE_PROFANE_GLUTTON);
    }

    @Override
    public void modifyGluttonyProperties(LivingEntity eater, GluttonyContext context) {
        context.amplifier = Math.max(1, context.amplifier) * 4;
        context.amplifierLimit *= 2;
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("desperate_need"));
        tooltipAcceptor.accept(positiveEffect("desperate_need_scythe_proficiency"));
        tooltipAcceptor.accept(positiveEffect("poison_slash"));
        tooltipAcceptor.accept(negativeEffect("poison_slash_consumes_desperate_need"));
        tooltipAcceptor.accept(negativeEffect("desperate_need_betrayal"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }

    @Override
    public void finalizedIncomingDamageEvent(LivingDamageEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (attacker == null) {
            if (event.getSource().is(DamageTypes.STARVE)) {
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 1));
            }
            return;
        }
        MobEffectInstance effect = attacker.getEffect(MobEffects.POISON);
        if (effect == null) {
            return;
        }
        int duration = Math.min(effect.getDuration(), 30);
        target.addEffect(new MobEffectInstance(
                MobEffects.POISON,
                duration,
                effect.getAmplifier(),
                effect.isAmbient(),
                effect.isVisible(),
                effect.showIcon()
        ));
    }

    @Override
    public void outgoingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (!(attacker.level() instanceof ServerLevel level)) {
            return;
        }
        MobEffectInstance effect = attacker.getEffect(ModMobEffects.DESPERATE_NEED.get());
        if (effect == null) {
            return;
        }
        DamageSource source = event.getSource();
        if (source.is(ModDamageTypes.DESPERATE_NEED_CUT)) {
            int amplifier = effect.getAmplifier();
            int consumedStacks = 1 + amplifier / 6;
            if (consumedStacks >= amplifier) {
                attacker.removeEffect(ModMobEffects.DESPERATE_NEED.get());
            } else {
                int remainingAmplifier = amplifier - consumedStacks;
                int remainingDuration = effect.getDuration();
                attacker.removeEffect(ModMobEffects.DESPERATE_NEED.get());
                attacker.addEffect(new MobEffectInstance(
                        ModMobEffects.DESPERATE_NEED.get(),
                        remainingDuration,
                        remainingAmplifier,
                        effect.isAmbient(),
                        effect.isVisible(),
                        effect.showIcon()
                ));
            }
            int poisonDuration = 40;
            int poisonStrength = 1 + amplifier;
            target.addEffect(new MobEffectInstance(MobEffects.POISON, poisonDuration, poisonStrength, false, true, true));

            boolean canSweep = MalumScytheItem.canSweep(attacker);
            CompoundTag extra = new CompoundTag();
            extra.putInt("attackerId", attacker.getId());
            extra.putInt("targetId", target.getId());
            extra.putString("spirit", "earthen");
            extra.putBoolean("vertical", !canSweep);
            ModNetwork.sendToNear(level, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 48.0D,
                    new SpawnBackportParticlePacket(EffectId.SCYTHE_SLASH,
                            target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), extra));

            if (canSweep) {
                ReaperGeas.trySweep(attacker, target, event.getAmount());
            }
            return;
        }
        boolean isScythe = source.is(DamageTypeTagRegistry.IS_SCYTHE)
                || source.is(DamageTypeRegistry.SCYTHE_MELEE)
                || source.is(DamageTypeRegistry.SCYTHE_SWEEP)
                || source.is(ModTags.DamageTypes.TRIGGERS_SCYTHE_COMBO);
        if (isScythe) {
            boolean isBoomerang = source.getDirectEntity() instanceof ScytheBoomerangEntity;
            float physicalDamage = ReaperGeas.getScythePhysicalDamage(attacker, event.getAmount(), isBoomerang);
            float magicDamage = ReaperGeas.getScytheMagicDamage(attacker);
            float damageScalar = 0.5f;
            int delay = 2;

            float average = Math.max(0.01f, (physicalDamage + magicDamage) / 2.0f);
            physicalDamage *= (physicalDamage / average) * damageScalar;
            magicDamage *= (magicDamage / average) * damageScalar;
            if (physicalDamage > 0.0f) {
                DelayedDamageHandler.scheduleSimple(
                        level, target, attacker,
                        ModDamageTypes.DESPERATE_NEED_CUT, physicalDamage, delay,
                        ModSounds.DESPERATE_NEED_CUT.get(), null
                );
            }
            if (magicDamage > 0.0f) {
                DelayedDamageHandler.scheduleSimple(
                        level, target, attacker,
                        DamageTypeRegistry.VOODOO, magicDamage, delay,
                        null, null
                );
            }
        }
    }
}
