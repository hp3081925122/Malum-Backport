package com.hp.malumbackport.core.geas.pacts.sacred;

import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.network.SpawnBackportParticlePacket.EffectId;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.sammy.malum.registry.common.DamageTypeRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import team.lodestar.lodestone.helpers.DamageTypeHelper;

import java.util.function.Consumer;

/**
 * 织命契约（Pact of the Lifeweaver）：周期性被动回血，并将自身治疗同步扩散给周围所有生物（含敌对目标，亡灵改为受魔法伤害）。
 */
public class LifeweaverGeas extends GeasEffect {

    private static final ThreadLocal<Boolean> SPREADING = ThreadLocal.withInitial(() -> false);

    public LifeweaverGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_LIFEWEAVER);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        super.addTooltipComponents(entity, tooltipAcceptor);
        tooltipAcceptor.accept(positiveEffect("passive_healing"));
        tooltipAcceptor.accept(positiveEffect("healing_aura"));
        tooltipAcceptor.accept(negativeEffect("healing_aura_no_filter"));
    }

    @Override
    public void update(LivingEntity entity) {
        if (isServer(entity) && entity.level().getGameTime() % 40L == 0) {
            entity.heal(1.0f);
        }
    }

    public static void onHeal(LivingHealEvent event) {
        if (SPREADING.get()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (entity.level() instanceof ServerLevel level) {
            if (GeasEffectHandler.hasGeasEffect(entity, ModGeasEffectTypes.PACT_OF_THE_LIFEWEAVER)) {
                float horizontalRadius = 6.0f;
                float verticalRadius = 4.0f;
                AABB aabb = entity.getBoundingBox().inflate(horizontalRadius, verticalRadius, horizontalRadius);
                boolean success = false;
                SPREADING.set(true);
                try {
                    for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, aabb)) {
                        if (target == entity) {
                            continue;
                        }
                        if (!GeasEffectHandler.hasGeasEffect(target, ModGeasEffectTypes.PACT_OF_THE_LIFEWEAVER)) {
                            float healthBefore = target.getHealth();
                            if (target.isInvertedHealAndHarm()) {
                                target.hurt(DamageTypeHelper.create(level, DamageTypeRegistry.VOODOO, entity), event.getAmount() * 2.0f);
                            } else {
                                target.heal(event.getAmount() * 1.5f);
                            }
                            if (healthBefore != target.getHealth()) {
                                CompoundTag extra = new CompoundTag();
                                extra.putInt("targetId", target.getId());
                                extra.putInt("sourceId", entity.getId());
                                ModNetwork.sendToNear(level, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), 48.0D,
                                        new SpawnBackportParticlePacket(EffectId.HEALING_BEAM,
                                                entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), extra));
                                success = true;
                            }
                        }
                    }
                } finally {
                    SPREADING.set(false);
                }
                if (success) {
                    event.setAmount(event.getAmount() * 1.25f);
                }
            }
        }
    }
}
