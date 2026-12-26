package com.hp.malumbackport.core.geas.pacts.infernal;

import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.network.SpawnBackportParticlePacket.EffectId;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModMobEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDamageEvent;

import java.util.function.Consumer;

/**
 * 勘探者契约（Pact of the Prospector）：采掘矿物附带贪欲标记且拾取时回复生命，代价是携带贪欲受非火/非爆伤害时会按层数引燃自身。
 */
public class ProspectorGeas extends GeasEffect {

    public ProspectorGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_PROSPECTOR);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("ore_prospecting"));
        tooltipAcceptor.accept(positiveEffect("avarice_healing"));
        tooltipAcceptor.accept(negativeEffect("avarice_combustion"));
    }

    @Override
    public void finalizedIncomingDamageEvent(LivingDamageEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        DamageSource source = event.getSource();
        if (!source.is(DamageTypeTags.IS_FIRE) && !source.is(DamageTypeTags.IS_EXPLOSION)) {
            MobEffectInstance effect = target.getEffect(ModMobEffects.AVARICE.get());
            if (effect != null && target.level() instanceof ServerLevel level) {
                int fireTicks = (effect.getAmplifier() + 1) * 10;
                target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), fireTicks));
                ModNetwork.sendToNear(level, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 48.0D,
                        new SpawnBackportParticlePacket(EffectId.PROSPECTORS_STREAK_BURN,
                                target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ()));
            }
        }
    }

    public static boolean hasProspectorPact(LivingEntity entity) {
        return GeasEffectHandler.hasGeasEffect(entity, ModGeasEffectTypes.PACT_OF_THE_PROSPECTOR);
    }
}
