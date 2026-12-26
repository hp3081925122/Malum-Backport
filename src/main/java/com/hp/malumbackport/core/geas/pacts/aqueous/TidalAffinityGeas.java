package com.hp.malumbackport.core.geas.pacts.aqueous;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.function.Consumer;

/**
 * 潮汐亲和契约（Pact of Tidal Affinity）：在水中或雨中大幅增强机动、攻速、水下挖掘与减伤（潮涌能量下翻倍并回血），离开水体则完全禁止治疗。
 */
public class TidalAffinityGeas extends GeasEffect {

    private boolean isInWater;
    private boolean hasConduitEffect;

    public TidalAffinityGeas() {
        super(ModGeasEffectTypes.PACT_OF_TIDAL_AFFINITY);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        if (isInWater) {
            double swimSpeed = hasConduitEffect ? 0.8D : 0.4D;
            double attackSpeed = hasConduitEffect ? 0.2D : 0.1D;
            addAttributeModifier(modifiers, ForgeMod.SWIM_SPEED.get(), swimSpeed, AttributeModifier.Operation.MULTIPLY_TOTAL);
            addAttributeModifier(modifiers, Attributes.ATTACK_SPEED, attackSpeed, AttributeModifier.Operation.MULTIPLY_TOTAL);
            if (hasConduitEffect) {
                addAttributeModifier(modifiers, ModAttributes.HEALING_MULTIPLIER.get(), 0.5D, AttributeModifier.Operation.MULTIPLY_TOTAL);
            }
        } else {
            addAttributeModifier(modifiers, ModAttributes.HEALING_MULTIPLIER.get(), -1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        }
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("water_agility"));
        tooltipAcceptor.accept(positiveEffect("water_damage_resistance"));
        tooltipAcceptor.accept(positiveEffect("conduit_bonus"));
        tooltipAcceptor.accept(negativeEffect("fish_healing"));
    }

    @Override
    public void incomingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        float damageScalar = 1.0f - (isInWater ? 0.25f : 0.0f) - (hasConduitEffect ? 0.25f : 0.0f);
        event.setAmount(event.getAmount() * damageScalar);
    }

    @Override
    public void update(LivingEntity entity) {
        if (entity.level().getGameTime() % 10L == 0) {
            boolean wasInWater = isInWater;
            boolean hadConduitEffect = hasConduitEffect;
            isInWater = entity.isInWaterOrRain();
            hasConduitEffect = entity.hasEffect(MobEffects.CONDUIT_POWER);
            if (isServer(entity) && isInWater && hasConduitEffect) {
                entity.heal(1.0f);
            }
            if (wasInWater != isInWater || hadConduitEffect != hasConduitEffect) {
                setDirty();
            }
        }
    }

    /**
     * 1.20.1 等价实现 1.21 的 SUBMERGED_MINING_SPEED (+4) 与 BLOCK_BREAK_SPEED (+10%/+20%)。
     */
    public static void modifyBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (!GeasEffectHandler.hasGeasEffect(player, ModGeasEffectTypes.PACT_OF_TIDAL_AFFINITY)) {
            return;
        }
        if (!player.isInWaterOrRain()) {
            return;
        }
        float speed = event.getNewSpeed();
        if (player.isEyeInFluid(FluidTags.WATER) && !EnchantmentHelper.hasAquaAffinity(player)) {
            speed *= 5.0f;
        }
        float bonus = player.hasEffect(MobEffects.CONDUIT_POWER) ? 0.2f : 0.1f;
        event.setNewSpeed(speed * (1.0f + bonus));
    }
}
