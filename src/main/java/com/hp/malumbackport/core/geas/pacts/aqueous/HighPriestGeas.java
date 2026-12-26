package com.hp.malumbackport.core.geas.pacts.aqueous;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.network.SpawnBackportParticlePacket.EffectId;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModMobEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.function.Consumer;

/**
 * 大祭司契约（Pact of the High Priest）：常态增加实体与方块交互距离，受伤后陷入动摇信仰状态并暂时失去触及加成。
 */
public class HighPriestGeas extends GeasEffect {

    private static final int COOLDOWN_DURATION = 600;

    public boolean isActive = false;

    public HighPriestGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_HIGH_PRIEST);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        if (isActive) {
            addAttributeModifier(modifiers, ForgeMod.ENTITY_REACH.get(), 0.5D, AttributeModifier.Operation.ADDITION);
            addAttributeModifier(modifiers, ForgeMod.BLOCK_REACH.get(), 2.0D, AttributeModifier.Operation.ADDITION);
        }
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("bonus_reach"));
        tooltipAcceptor.accept(negativeEffect("fragile_reach"));
        tooltipAcceptor.accept(negativeEffect("fragile_reach_slowdown"));
    }

    @Override
    public void update(LivingEntity entity) {
        boolean hasEffect = entity.hasEffect(ModMobEffects.SHAKEN_FAITH.get());
        if (isActive == hasEffect) {
            isActive = !isActive;
            setDirty();
        }
    }

    @Override
    public void incomingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (target.level() instanceof ServerLevel level) {
            DamageSource source = event.getSource();
            if (source.getDirectEntity() != null && source.getEntity() != null) {
                if (!isActive) {
                    return;
                }
            }
            ModNetwork.sendToNear(level, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 48.0D,
                    new SpawnBackportParticlePacket(EffectId.HIGH_PRIEST_PENANCE,
                            target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ()));
            target.addEffect(new MobEffectInstance(ModMobEffects.SHAKEN_FAITH.get(), COOLDOWN_DURATION, 0, true, true, true));
        }
    }
}
