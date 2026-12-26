package com.hp.malumbackport.core.geas.pacts.eldritch;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModMobEffects;
import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.helpers.EntityHelper;
import team.lodestar.lodestone.registry.common.tag.LodestoneDamageTypeTags;

import java.util.function.Consumer;

/**
 * 噬魔契约（Pact of the Arcanaphage）：收集精魂叠加噬魔增益强化魔法伤害，但自身承受的一切非魔法伤害都会被转化为魔法伤害。
 */
public class ArcanaphageGeas extends GeasEffect {

    public ArcanaphageGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_ARCANAPHAGE);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        addAttributeModifier(modifiers, AttributeRegistry.SPIRIT_SPOILS.get(), 1.0D, AttributeModifier.Operation.ADDITION);
        addAttributeModifier(modifiers, AttributeRegistry.SOUL_WARD_INTEGRITY.get(), -0.5D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("spirits_magic_boost"));
        super.addTooltipComponents(entity, tooltipAcceptor);
        tooltipAcceptor.accept(negativeEffect("oops_all_magic"));
    }

    @Override
    public void spiritCollectionEvent(LivingEntity collector, double arcaneResonance, int spiritCount) {
        MobEffect effect = ModMobEffects.ARCANAPHAGE.get();
        MobEffectInstance instance = collector.getEffect(effect);
        if (instance == null) {
            collector.addEffect(new MobEffectInstance(effect, 100, 0, true, true, true));
        } else {
            if (collector.getRandom().nextBoolean()) {
                EntityHelper.amplifyEffect(instance, collector, 1, 24);
            }
            EntityHelper.extendEffect(instance, collector, 40, 600);
        }
    }

    @Override
    public void incomingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        DamageSource source = event.getSource();
        if (!(source instanceof ArcanaphageDamageSource) && !source.is(LodestoneDamageTypeTags.IS_MAGIC)) {
            float amount = event.getAmount();
            event.setCanceled(true);
            int previousInvuln = target.invulnerableTime;
            target.invulnerableTime = 0;
            target.hurt(new ArcanaphageDamageSource(source), amount);
            if (target.invulnerableTime == 0) {
                target.invulnerableTime = previousInvuln;
            }
        }
    }

    /**
     * 包装原伤害来源并强制归入魔法伤害标签。
     */
    public static final class ArcanaphageDamageSource extends DamageSource {

        public ArcanaphageDamageSource(DamageSource source) {
            this(source.typeHolder(), source.getDirectEntity(), source.getEntity(), source.sourcePositionRaw());
        }

        public ArcanaphageDamageSource(Holder<DamageType> type, @Nullable Entity directEntity,
                                       @Nullable Entity causingEntity, @Nullable Vec3 damageSourcePosition) {
            super(type, directEntity, causingEntity, damageSourcePosition);
        }

        @Override
        public boolean is(TagKey<DamageType> damageTypeKey) {
            if (damageTypeKey.equals(LodestoneDamageTypeTags.IS_MAGIC)) {
                return true;
            }
            return super.is(damageTypeKey);
        }
    }
}
