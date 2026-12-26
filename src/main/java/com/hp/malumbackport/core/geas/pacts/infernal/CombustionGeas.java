package com.hp.malumbackport.core.geas.pacts.infernal;

import com.hp.malumbackport.core.system.DelayedDamageHandler;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.network.SpawnBackportParticlePacket.EffectId;
import com.hp.malumbackport.registry.ModDamageTypes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.function.Consumer;

/**
 * 燃烧契约（Pact of Combustion）：火焰伤害无视无敌帧并加速灼烧目标，但自身灭火时会遭受三段因果灼痛反噬。
 */
public class CombustionGeas extends GeasEffect {

    public CombustionGeas() {
        super(ModGeasEffectTypes.PACT_OF_COMBUSTION);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("hotter_fire"));
        tooltipAcceptor.accept(negativeEffect("extinguish_hurt"));
    }

    @Override
    public void outgoingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
            target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks() - 8, 0));
            target.invulnerableTime = 0;
            if (attacker.level() instanceof ServerLevel level) {
                ModNetwork.sendToNear(level, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 48.0D,
                        new SpawnBackportParticlePacket(EffectId.COMBUSTION_BURN,
                                target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ()));
            }
        }
    }

    /**
     * 供 Entity 灭火 Mixin 调用。
     */
    public static void onExtinguish(Entity entity) {
        if (entity instanceof LivingEntity living) {
            extinguish(living);
        }
    }

    public static void extinguish(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (GeasEffectHandler.hasGeasEffect(entity, ModGeasEffectTypes.PACT_OF_COMBUSTION) && entity.wasOnFire) {
            for (int i = 0; i < 3; i++) {
                DelayedDamageHandler.scheduleSimple(
                        serverLevel, entity, null,
                        ModDamageTypes.KARMIC, 4.0f, (i + 1) * 2,
                        ModSounds.COMBUSTION_WHIPLASH.get(),
                        () -> ModNetwork.sendToNear(serverLevel, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), 48.0D,
                                new SpawnBackportParticlePacket(EffectId.COMBUSTION_BURN,
                                        entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ()))
                );
            }
        }
    }
}
