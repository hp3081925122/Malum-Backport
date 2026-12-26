package com.hp.malumbackport.core.geas.pacts.eldritch;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

import java.util.function.Consumer;

/**
 * 碎魂成瘾契约（Pact of the Shattering Addict）：提供额外精魂战利品与连锁碎魂加成，长时间未碎魂将触发渐进饥饿戒断惩罚。
 */
public class ShatteringAddictGeas extends GeasEffect {

    private long mostRecentShatterTick = -1L;

    public ShatteringAddictGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_SHATTERING_ADDICT);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        super.addTooltipComponents(entity, tooltipAcceptor);
        tooltipAcceptor.accept(positiveEffect("chained_spirit_bonus"));
        tooltipAcceptor.accept(negativeEffect("hunger_as_withdrawal"));
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        addAttributeModifier(modifiers, AttributeRegistry.SPIRIT_SPOILS.get(), 1.0D, AttributeModifier.Operation.ADDITION);
    }

    @Override
    public int modifySpiritSpoils(LivingEntity attacker, LivingEntity target, int currentBonus) {
        if (attacker.level() instanceof ServerLevel serverLevel) {
            long now = serverLevel.getGameTime();
            int result = currentBonus;
            if (mostRecentShatterTick >= 0L && (now - mostRecentShatterTick) < 2L) {
                result += 1;
            }
            mostRecentShatterTick = now;
            return result;
        }
        return currentBonus;
    }

    @Override
    public void spiritCollectionEvent(LivingEntity collector, double arcaneResonance, int spiritCount) {
        if (collector.level() instanceof ServerLevel serverLevel) {
            mostRecentShatterTick = serverLevel.getGameTime();
        }
    }

    @Override
    public void update(LivingEntity entity) {
        if (entity instanceof Player player && player.level() instanceof ServerLevel serverLevel) {
            long now = serverLevel.getGameTime();
            if (mostRecentShatterTick < 0L) {
                mostRecentShatterTick = now;
                return;
            }
            long timeSince = now - mostRecentShatterTick;
            if (timeSince > 32000L) {
                float drain = 0.005f;
                long remainder = timeSince - 32000L;
                while (remainder > 6000L) {
                    remainder -= 6000L;
                    drain += 0.01f;
                }
                player.causeFoodExhaustion(drain);
            }
        }
    }
}
