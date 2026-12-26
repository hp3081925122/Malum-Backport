package com.hp.malumbackport.core.geas.pacts.aerial;

import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 破空者契约（Pact of the Skybreaker）：落地受摔落伤或令目标受摔落伤时自动对周围或目标发动满蓄力普攻并减免摔伤，代价是承受 3 倍击退。
 */
public class SkyBreakerGeas extends GeasEffect {

    private static Field attackStrengthTickerField;
    private static boolean reflectionFailed;

    private final List<LivingEntity> cachedTargets = new ArrayList<>();

    public SkyBreakerGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_SKYBREAKER);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("incoming_fall_damage_auto_attack"));
        tooltipAcceptor.accept(positiveEffect("outgoing_fall_damage_auto_attack"));
        tooltipAcceptor.accept(negativeEffect("more_knockback"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }

    public static void scaleKnockback(LivingKnockBackEvent event, LivingEntity entity) {
        if (GeasEffectHandler.hasGeasEffect(entity, ModGeasEffectTypes.PACT_OF_THE_SKYBREAKER)) {
            event.setStrength(event.getStrength() * 3.0f);
        }
    }

    @Override
    public void finalizedOutgoingDamageEvent(LivingDamageEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (attacker instanceof Player player && event.getSource().is(DamageTypes.FALL)) {
            attack(player, target);
        }
    }

    @Override
    public void incomingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (target instanceof ServerPlayer player && event.getSource().is(DamageTypes.FALL)) {
            AABB aabb = player.getBoundingBox().inflate(4.0D, 1.0D, 4.0D);
            cachedTargets.clear();
            for (Entity nearbyTarget : player.serverLevel().getEntities(player, aabb, t -> skyBreakerCanHitEntity(player, t))) {
                if (nearbyTarget instanceof LivingEntity living) {
                    cachedTargets.add(living);
                    event.setAmount(event.getAmount() * 0.8f);
                }
            }
        }
    }

    @Override
    public void finalizedIncomingDamageEvent(LivingDamageEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (target instanceof ServerPlayer player && event.getSource().is(DamageTypes.FALL)) {
            for (LivingEntity cachedTarget : cachedTargets) {
                if (cachedTarget.isAlive()) {
                    attack(player, cachedTarget);
                }
            }
            cachedTargets.clear();
        }
    }

    public void attack(Player player, Entity target) {
        if (target.isAlive()) {
            setFullAttackStrength(player);
            player.swing(InteractionHand.MAIN_HAND, true);
            target.invulnerableTime = 0;
            player.attack(target);
            target.invulnerableTime = 0;
        }
    }

    private static void setFullAttackStrength(Player player) {
        if (reflectionFailed) {
            return;
        }
        try {
            if (attackStrengthTickerField == null) {
                attackStrengthTickerField = ObfuscationReflectionHelper.findField(LivingEntity.class, "f_20922_");
            }
            attackStrengthTickerField.setInt(player, 1000);
        } catch (Throwable ignored) {
            reflectionFailed = true;
        }
    }

    protected static boolean skyBreakerCanHitEntity(Player attacker, Entity target) {
        if (target instanceof TamableAnimal tamableAnimal && tamableAnimal.isTame()) {
            return false;
        }
        if (!target.isPickable()) {
            return false;
        }
        return target != attacker && !attacker.isPassengerOfSameVehicle(target);
    }
}
