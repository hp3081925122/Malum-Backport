package com.hp.malumbackport.core.geas.pacts.aqueous;

import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.network.SpawnBackportParticlePacket.EffectId;
import com.hp.malumbackport.registry.ModDamageTypes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

import java.util.function.Consumer;

/**
 * 忍耐偿还契约（Pact of Patience Repaid）：将一半所受伤害延后以 120% 比例分期偿还，且延后伤害不会直接致死。
 */
public class PatienceRepaidGeas extends GeasEffect {

    private float bufferedDamage;
    private int damageTimer;

    public PatienceRepaidGeas() {
        super(ModGeasEffectTypes.PACT_OF_PATIENCE_REPAID);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("buffered_damage"));
        tooltipAcceptor.accept(positiveEffect("buffered_damage_non_lethal"));
        tooltipAcceptor.accept(negativeEffect("buffered_damage_more_overall"));
    }

    @Override
    public void incomingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (event.isCanceled() || event.getSource().is(ModDamageTypes.KARMIC)) {
            return;
        }
        float half = event.getAmount() * 0.5f;
        event.setAmount(half);
        bufferedDamage += half * 1.2f;
    }

    @Override
    public void incomingDeathEvent(LivingDeathEvent event, LivingEntity attacker, LivingEntity target) {
        if (event.getSource().is(ModDamageTypes.KARMIC)) {
            event.setCanceled(true);
            target.setHealth(1.0f);
        }
    }

    @Override
    public void update(LivingEntity entity) {
        if (entity.level() instanceof ServerLevel level) {
            if (bufferedDamage > 0.0f) {
                damageTimer++;
                float delta = Math.min(bufferedDamage / Math.max(0.01f, entity.getMaxHealth() * 0.5f), 1.0f);
                int time = 100 - Mth.ceil(delta * 80.0f);
                if (damageTimer > time) {
                    float percentage = 1.0f - delta * 0.8f;
                    float damage = bufferedDamage * percentage;
                    Vec3 velocity = entity.getDeltaMovement();

                    entity.hurt(ModDamageTypes.create(level, ModDamageTypes.KARMIC), damage);
                    entity.setDeltaMovement(velocity);
                    if (entity instanceof ServerPlayer serverPlayer) {
                        serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
                    }

                    ModNetwork.sendToNear(level, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), 48.0D,
                            new SpawnBackportParticlePacket(EffectId.PATIENCE_REPAID,
                                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ()));
                    SoundHelper.playSound(entity, ModSounds.PATIENT_DROWNING.get(), entity.getSoundSource(), 1.0f,
                            RandomHelper.randomBetween(level.random, 0.9f, 1.1f));

                    bufferedDamage -= damage;
                    if (bufferedDamage < 0.05f) {
                        bufferedDamage = 0.0f;
                    }
                    damageTimer = 0;
                }
            }
        }
    }
}
