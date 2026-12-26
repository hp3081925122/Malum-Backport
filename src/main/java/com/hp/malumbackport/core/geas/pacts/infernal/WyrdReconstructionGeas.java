package com.hp.malumbackport.core.geas.pacts.infernal;

import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.network.SpawnBackportParticlePacket.EffectId;
import com.hp.malumbackport.registry.ModDamageTypes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModMobEffects;
import com.hp.malumbackport.registry.ModSounds;
import com.sammy.malum.common.item.IMalumEventResponderItem;
import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import team.lodestar.lodestone.helpers.ItemHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

import java.util.function.Consumer;

/**
 * 命运重构契约（Pact of Wyrd Reconstruction）：抵挡一次致命伤害并击退周围实体、连续触发 12 次精魂收集，随后进入长达 30 分钟的命运枯竭冷却；每次收集精魂还会消耗饥饿值。
 */
public class WyrdReconstructionGeas extends GeasEffect {

    private static final int COOLDOWN_DURATION = 36000;
    private static final int TRIGGERS = 12;

    public int spiritCollectionActivations;
    public int delay;

    public WyrdReconstructionGeas() {
        super(ModGeasEffectTypes.PACT_OF_WYRD_RECONSTRUCTION);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("wyrd_reconstruction"));
        tooltipAcceptor.accept(positiveEffect("wyrd_reconstruction_spirits"));
        tooltipAcceptor.accept(negativeEffect("wyrd_reconstruction_cooldown"));
        tooltipAcceptor.accept(negativeEffect("spirits_hunger"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }

    @Override
    public void spiritCollectionEvent(LivingEntity collector, double arcaneResonance, int spiritCount) {
        if (collector instanceof Player player) {
            player.causeFoodExhaustion(0.6f);
        }
    }

    @Override
    public void update(LivingEntity entity) {
        if (!isServer(entity)) {
            return;
        }
        if (delay > 0) {
            delay--;
            return;
        }
        if (spiritCollectionActivations > 0) {
            triggerSimulatedSpiritCollection(entity);
            delay = 2;
            spiritCollectionActivations--;
            if (spiritCollectionActivations == 0) {
                entity.addEffect(new MobEffectInstance(ModMobEffects.WYRD_EXHAUSTION.get(), COOLDOWN_DURATION, 0, true, true));
            }
        }
    }

    @Override
    public void incomingDeathEvent(LivingDeathEvent event, LivingEntity attacker, LivingEntity target) {
        DamageSource source = event.getSource();
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        if (source.is(ModDamageTypes.VOID)) {
            return;
        }
        if (target.hasEffect(ModMobEffects.WYRD_EXHAUSTION.get())) {
            return;
        }
        if (event.isCanceled()) {
            return;
        }
        if (delay > 0) {
            event.setCanceled(true);
            target.setHealth(1.0f);
            return;
        }
        float maxReviveHealth = Math.max(1.0f, target.getMaxHealth() * 0.66f);
        float health = RandomHelper.randomBetween(target.getRandom(), 1.0f, maxReviveHealth);
        if (target.level() instanceof ServerLevel serverLevel) {
            for (Entity knockbackTarget : serverLevel.getEntities(target, target.getBoundingBox().inflate(2.0D), t -> canApplyKnockback(target, t))) {
                var diff = knockbackTarget.position().subtract(target.position());
                var dir = diff.lengthSqr() > 1.0E-5D ? diff.normalize() : knockbackTarget.getLookAngle().reverse();
                knockbackTarget.setDeltaMovement(dir.scale(2.0D).add(0.0D, 0.5D, 0.0D));
                knockbackTarget.hurtMarked = true;
            }
            SoundHelper.playSound(target, ModSounds.WYRD_RECONSTRUCTION.get(), 1.0f, 1.0f);
            CompoundTag extra = new CompoundTag();
            extra.putInt("targetId", target.getId());
            ModNetwork.sendToNear(serverLevel, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 48.0D,
                    new SpawnBackportParticlePacket(EffectId.WYRD_RECONSTRUCTION_REVIVE,
                            target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), extra));
        }
        delay = 15;
        spiritCollectionActivations = TRIGGERS;
        event.setCanceled(true);
        target.setHealth(health);
    }

    /**
     * 触发一次模拟精魂收集，使全套饰品与全部誓约均能响应（等价 1.8.2 SoulHarvestHandler.triggerSpiritCollection）。
     */
    private static void triggerSimulatedSpiritCollection(LivingEntity entity) {
        AttributeInstance instance = entity.getAttribute(AttributeRegistry.ARCANE_RESONANCE.get());
        double arcaneResonance = instance != null ? instance.getValue() : 1.0D;
        for (ItemStack responder : ItemHelper.getEventResponders(entity)) {
            if (responder.getItem() instanceof IMalumEventResponderItem eventItem) {
                eventItem.pickupSpirit(entity, arcaneResonance);
            }
        }
        GeasEffectHandler.dispatchSpiritCollection(entity, arcaneResonance, 1);
    }

    protected static boolean canApplyKnockback(LivingEntity attacker, Entity target) {
        if (target instanceof TamableAnimal tamableAnimal && tamableAnimal.isTame()) {
            return false;
        }
        if (!target.isPickable()) {
            return false;
        }
        return target != attacker && !attacker.isPassengerOfSameVehicle(target);
    }
}
