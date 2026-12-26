package com.hp.malumbackport.core.system;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.helpers.SoundHelper;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * 延迟伤害事件调度器（对应 1.8.2 DelayedDamageWorldEvent），供裂界锚、收割者、破灭轻蔑等连击效果使用。
 */
public class DelayedDamageHandler {

    private static final List<PendingHit> PENDING = new ArrayList<>();

    public static void registerEvents() {
        MinecraftForge.EVENT_BUS.addListener(DelayedDamageHandler::onServerTick);
    }

    public static void schedule(ServerLevel level, LivingEntity target, @Nullable LivingEntity attacker,
                                ResourceKey<DamageType> damageType, float physicalOrMainDamage, float magicDamage,
                                int delayTicks, @Nullable SoundEvent sound, @Nullable Runnable onHitCallback) {
        if (target == null || !target.isAlive()) {
            return;
        }
        PENDING.add(new PendingHit(
                level,
                target.getUUID(),
                attacker != null ? attacker.getUUID() : null,
                damageType,
                physicalOrMainDamage,
                magicDamage,
                Math.max(1, delayTicks),
                sound,
                onHitCallback
        ));
    }

    public static void scheduleSimple(ServerLevel level, LivingEntity target, @Nullable LivingEntity attacker,
                                      ResourceKey<DamageType> damageType, float damage, int delayTicks,
                                      @Nullable SoundEvent sound, @Nullable Runnable onHitCallback) {
        schedule(level, target, attacker, damageType, damage, 0.0f, delayTicks, sound, onHitCallback);
    }

    private static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || PENDING.isEmpty()) {
            return;
        }
        List<PendingHit> due = null;
        Iterator<PendingHit> it = PENDING.iterator();
        while (it.hasNext()) {
            PendingHit hit = it.next();
            hit.ticksRemaining--;
            if (hit.ticksRemaining <= 0) {
                it.remove();
                if (due == null) {
                    due = new ArrayList<>();
                }
                due.add(hit);
            }
        }
        if (due == null) {
            return;
        }
        for (PendingHit hit : due) {
            execute(hit);
        }
    }

    private static void execute(PendingHit hit) {
        ServerLevel level = hit.level;
        Entity targetEntity = level.getEntity(hit.targetUuid);
        if (!(targetEntity instanceof LivingEntity target) || !target.isAlive()) {
            return;
        }
        Entity attackerEntity = hit.attackerUuid != null ? level.getEntity(hit.attackerUuid) : null;
        LivingEntity attacker = attackerEntity instanceof LivingEntity living ? living : null;

        if (hit.mainDamage > 0.0f) {
            target.invulnerableTime = 0;
            DamageSource source = com.hp.malumbackport.registry.ModDamageTypes.create(level, hit.damageType, attacker, attacker);
            target.hurt(source, hit.mainDamage);
        }
        if (hit.magicDamage > 0.0f && target.isAlive()) {
            target.invulnerableTime = 0;
            DamageSource magicSource = com.hp.malumbackport.registry.ModDamageTypes.create(
                    level, com.hp.malumbackport.registry.ModDamageTypes.SUNDERING_ANCHOR_MAGIC_COMBO, attacker, attacker);
            target.hurt(magicSource, hit.magicDamage);
        }
        if (hit.sound != null) {
            SoundHelper.playSound(target, hit.sound, 1.0f, 0.9f + level.random.nextFloat() * 0.25f);
        }
        if (hit.onHitCallback != null) {
            hit.onHitCallback.run();
        }
    }

    private static class PendingHit {
        final ServerLevel level;
        final UUID targetUuid;
        @Nullable
        final UUID attackerUuid;
        final ResourceKey<DamageType> damageType;
        final float mainDamage;
        final float magicDamage;
        int ticksRemaining;
        @Nullable
        final SoundEvent sound;
        @Nullable
        final Runnable onHitCallback;

        PendingHit(ServerLevel level, UUID targetUuid, @Nullable UUID attackerUuid,
                   ResourceKey<DamageType> damageType, float mainDamage, float magicDamage,
                   int ticksRemaining, @Nullable SoundEvent sound, @Nullable Runnable onHitCallback) {
            this.level = level;
            this.targetUuid = targetUuid;
            this.attackerUuid = attackerUuid;
            this.damageType = damageType;
            this.mainDamage = mainDamage;
            this.magicDamage = magicDamage;
            this.ticksRemaining = ticksRemaining;
            this.sound = sound;
            this.onHitCallback = onHitCallback;
        }
    }
}
