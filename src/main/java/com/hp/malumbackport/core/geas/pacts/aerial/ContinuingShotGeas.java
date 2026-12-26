package com.hp.malumbackport.core.geas.pacts.aerial;

import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModMobEffects;
import com.sammy.malum.common.entity.bolt.AbstractBoltProjectileEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import team.lodestar.lodestone.helpers.EntityHelper;

import java.util.function.Consumer;

/**
 * 连射契约（Pact of the Continuing Shot）：满蓄力箭矢或魔弹命中叠加精准射击加快蓄力，射空击中方块则叠加失准拖慢蓄力。
 */
public class ContinuingShotGeas extends GeasEffect {

    public static final int MAX_DRAW_SPEED_STACKS = 5;

    public ContinuingShotGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_CONTINUING_SHOT);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("faster_draw_time"));
        tooltipAcceptor.accept(negativeEffect("missing_halts_draw_time"));
    }

    @Override
    public void finalizedOutgoingDamageEvent(LivingDamageEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        Entity projectile = event.getSource().getDirectEntity();
        if ((projectile instanceof AbstractArrow arrow && arrow.isCritArrow()) || projectile instanceof AbstractBoltProjectileEntity) {
            applyEffect(attacker, true);
        }
    }

    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (event.getRayTraceResult().getType() == HitResult.Type.BLOCK) {
            projectileHitBlock(event.getProjectile());
        }
    }

    public static void projectileHitBlock(Projectile projectile) {
        if (projectile.level().isClientSide) {
            return;
        }
        if (projectile instanceof AbstractArrow || projectile instanceof AbstractBoltProjectileEntity) {
            if (projectile.getOwner() instanceof LivingEntity owner) {
                if (GeasEffectHandler.hasGeasEffect(owner, ModGeasEffectTypes.PACT_OF_THE_CONTINUING_SHOT)) {
                    applyEffect(owner, false);
                }
            }
        }
    }

    public static void onItemUseStart(LivingEntityUseItemEvent.Start event) {
        LivingEntity entity = event.getEntity();
        if (GeasEffectHandler.hasGeasEffect(entity, ModGeasEffectTypes.PACT_OF_THE_CONTINUING_SHOT)) {
            int duration = event.getDuration();
            int drawSpeedStacks = 0;
            MobEffectInstance positive = entity.getEffect(ModMobEffects.TRUE_SHOT.get());
            MobEffectInstance negative = entity.getEffect(ModMobEffects.FLAWED_AIM.get());
            if (positive != null) {
                drawSpeedStacks += positive.getAmplifier() + 1;
            }
            if (negative != null) {
                drawSpeedStacks -= negative.getAmplifier() + 1;
            }
            if (drawSpeedStacks < 0) {
                duration -= drawSpeedStacks * 5;
            } else {
                duration -= (int) (drawSpeedStacks * 1.5f);
            }
            event.setDuration(Math.max(1, duration));
        }
    }

    public static void applyEffect(LivingEntity entity, boolean isPositive) {
        entity.removeEffect(isPositive ? ModMobEffects.FLAWED_AIM.get() : ModMobEffects.TRUE_SHOT.get());
        MobEffect effect = isPositive ? ModMobEffects.TRUE_SHOT.get() : ModMobEffects.FLAWED_AIM.get();
        MobEffectInstance instance = entity.getEffect(effect);
        if (instance == null) {
            entity.addEffect(new MobEffectInstance(effect, 200, 0, true, true, true));
        } else {
            EntityHelper.amplifyEffect(instance, entity, 1, MAX_DRAW_SPEED_STACKS - 1);
            EntityHelper.extendEffect(instance, entity, 40, 400);
        }
    }
}
