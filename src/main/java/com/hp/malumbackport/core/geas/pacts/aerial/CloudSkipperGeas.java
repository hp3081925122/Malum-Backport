package com.hp.malumbackport.core.geas.pacts.aerial;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModMobEffects;
import com.sammy.malum.registry.common.MobEffectRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.function.Consumer;

/**
 * 踏云者契约（Pact of the Cloudskipper）：增强风压/无伤爆炸推力并在升腾/托举状态下实现空中滑翔与移速加成，代价是摔落伤害翻倍。
 */
public class CloudSkipperGeas extends GeasEffect {

    protected static final float WARMUP_DURATION = 40.0f;
    protected int ascensionTime;

    public CloudSkipperGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_CLOUDSKIPPER);
    }

    /**
     * 供爆炸击退 Mixin 与 WindBurstHelper 调用：为持有踏云者契约的实体放大爆炸/风压击退倍率。
     */
    public static double getExplosionKnockbackMultiplier(LivingEntity entity) {
        if (GeasEffectHandler.hasGeasEffect(entity, ModGeasEffectTypes.PACT_OF_THE_CLOUDSKIPPER)) {
            if (entity instanceof Player player && !player.level().isClientSide) {
                player.addEffect(new MobEffectInstance(MobEffectRegistry.ASCENSION.get(), 200, 3));
            }
            return 2.0D;
        }
        return 1.0D;
    }

    /**
     * 供爆炸 Mixin 精调水平/垂直起飞速度矢量（对应 1.8.2 onExplosionKnockback）。
     */
    public static Vec3 scaleExplosionVelocity(Entity affected, Vec3 knockbackVelocity) {
        float minimumUpwardsVelocity = 0.5f;
        double horizontalScalar = 2.0D;
        double verticalScalar = affected instanceof Player ? 1.25D : 1.75D;
        Vec3 adjusted = knockbackVelocity;
        if (adjusted.y < minimumUpwardsVelocity && adjusted.lengthSqr() > 1.0E-6D) {
            double length = adjusted.length();
            adjusted = adjusted.normalize().multiply(length, minimumUpwardsVelocity, length);
        }
        if (affected instanceof Player player && !player.level().isClientSide) {
            player.addEffect(new MobEffectInstance(MobEffectRegistry.ASCENSION.get(), 200, 3));
        }
        return adjusted.multiply(horizontalScalar, verticalScalar, horizontalScalar);
    }

    @Override
    public void update(LivingEntity entity) {
        int previous = ascensionTime;
        if (entity.onGround() || entity.isInWater() || entity.isInLava()) {
            if (ascensionTime > 0) {
                ascensionTime--;
            }
            if (previous != ascensionTime) {
                setDirty();
            }
            return;
        }
        if (entity.hasEffect(MobEffectRegistry.ASCENSION.get()) || entity.hasEffect(ModMobEffects.LIFTED.get())) {
            if (entity instanceof Player player && player.level().isClientSide) {
                Vec3 velocity = player.getDeltaMovement();
                Vec3 angle = player.getLookAngle();
                if (angle.y > -0.6f && angle.y < 0.6f) {
                    float delta = (float) Mth.clamp(velocity.y * 2.0D, 0.0D, 1.0D);
                    if (delta > 0.0f) {
                        float target = (float) (0.2D + player.getAttributeValue(Attributes.MOVEMENT_SPEED)) * 0.45f;
                        Vec3 added = angle.scale(target).multiply(delta, 0.5D, delta);
                        player.setDeltaMovement(velocity.add(added).multiply(0.95D, 1.0D, 0.95D));
                    }
                }
            }
            if (ascensionTime < WARMUP_DURATION) {
                ascensionTime++;
            }
            if (previous != ascensionTime) {
                setDirty();
            }
        }
    }

    @Override
    public void incomingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (event.getSource().is(DamageTypeTags.IS_FALL)) {
            event.setAmount(event.getAmount() * 2.0f);
        }
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("rocket_jumping"));
        tooltipAcceptor.accept(positiveEffect("wind_gliding"));
        tooltipAcceptor.accept(negativeEffect("weak_legs"));
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        float delta = Math.min(ascensionTime, WARMUP_DURATION) / WARMUP_DURATION;
        if (delta > 0.0f) {
            double modifier = 0.75D * delta;
            addAttributeModifier(modifiers, Attributes.MOVEMENT_SPEED, modifier, AttributeModifier.Operation.MULTIPLY_TOTAL);
        }
    }
}
