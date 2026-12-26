package com.hp.malumbackport.core.system;

import com.hp.malumbackport.capability.MalignantInfluenceCapability;
import com.hp.malumbackport.capability.ModCapabilities;
import com.hp.malumbackport.registry.ModSounds;
import com.hp.malumbackport.registry.ModTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import team.lodestar.lodestone.helpers.SoundHelper;

/**
 * 恶毒护盾（Malignant Aegis）运行时处理器，对应 1.8.2 MalignantConversionHandler 中的护盾逻辑。
 */
public class MalignantAegisHandler {

    public static void registerEvents() {
        var bus = MinecraftForge.EVENT_BUS;
        bus.addListener(EventPriority.NORMAL, MalignantAegisHandler::onLivingTick);
        bus.addListener(EventPriority.HIGH, MalignantAegisHandler::onLivingAttack);
    }

    private static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) {
            return;
        }
        ModCapabilities.getMalignantInfluence(entity).ifPresent(cap -> cap.tick(entity));
    }

    private static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) {
            return;
        }
        DamageSource source = event.getSource();
        if (source.is(ModTags.DamageTypes.BYPASSES_MALIGNANT_AEGIS)) {
            return;
        }
        if (event.getAmount() < 2.0f) {
            return;
        }
        if (MalignantInfluenceCapability.getMalignantAegisCapacity(entity) <= 0) {
            return;
        }
        ModCapabilities.getMalignantInfluence(entity).ifPresent(data -> {
            if (data.getMalignantAegis() <= 0) {
                return;
            }
            data.reduceAegis(1);
            entity.invulnerableTime = Math.min(Math.max(entity.invulnerableTime, 20) * 2, 40);
            data.syncToClients(entity);
            SoundHelper.playSound(entity, ModSounds.MALIGNANT_AEGIS_HIT.get(), 0.25f, 1.0f);
            if (data.getMalignantAegis() == 0) {
                SoundHelper.playSound(entity, ModSounds.MALIGNANT_AEGIS_DEPLETE.get(), 1.0f, 1.0f);
            }
            event.setCanceled(true);
        });
    }
}
