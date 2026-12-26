package com.hp.malumbackport.core.geas.pacts.wicked;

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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.function.Consumer;

/**
 * 术士契约（Pact of the Warlock）：对满血（>95%）目标的首击追加延迟精魂冲击，代价是自身更易被怪物发现。
 */
public class WarlockGeas extends GeasEffect {

    public WarlockGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_WARLOCK);
    }

    public static void increaseDetection(LivingEvent.LivingVisibilityEvent event) {
        if (GeasEffectHandler.hasGeasEffect(event.getEntity(), ModGeasEffectTypes.PACT_OF_THE_WARLOCK)) {
            event.modifyVisibility(2.0D);
        }
    }

    @Override
    public void outgoingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (!(target.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (event.getSource().is(ModDamageTypes.WARLOCK_SPIRIT_IMPACT)) {
            return;
        }
        if (target.getHealth() > target.getMaxHealth() * 0.95f) {
            DelayedDamageHandler.scheduleSimple(
                    serverLevel, target, attacker,
                    ModDamageTypes.WARLOCK_SPIRIT_IMPACT, 4.0f, 3,
                    ModSounds.WARLOCK_BLAST.get(),
                    () -> ModNetwork.sendToNear(serverLevel, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 48.0D,
                            new SpawnBackportParticlePacket(EffectId.WARLOCK_IMPACT,
                                    target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ()))
            );
        }
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("first_hit_bonus"));
        tooltipAcceptor.accept(negativeEffect("aggressive_enemies"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }
}
