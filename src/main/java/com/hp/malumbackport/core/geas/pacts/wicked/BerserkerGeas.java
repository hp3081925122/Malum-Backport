package com.hp.malumbackport.core.geas.pacts.wicked;

import com.hp.malumbackport.core.system.DelayedDamageHandler;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.network.SpawnBackportParticlePacket.EffectId;
import com.hp.malumbackport.registry.ModDamageTypes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.function.Consumer;

/**
 * 狂战士契约（Pact of the Berserker）：受到的伤害翻倍，并将所受伤害积蓄为精魂怒火，在下次攻击时以多段延迟冲击释放。
 */
public class BerserkerGeas extends GeasEffect {

    private float storedDamage;
    private boolean resetDamageNextTick;

    public BerserkerGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_BERSERKER);
    }

    @Override
    public void incomingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        storedDamage = (storedDamage + 4.0f + event.getAmount()) * 0.8f;
        event.setAmount(event.getAmount() * 2.0f);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("damage_buildup"));
        tooltipAcceptor.accept(positiveEffect("damage_release"));
        tooltipAcceptor.accept(negativeEffect("more_damage"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }

    @Override
    public void update(LivingEntity entity) {
        if (!isServer(entity)) {
            return;
        }
        if (resetDamageNextTick) {
            // 延迟一 tick 重置蓄力值，使横扫等范围伤害可同时受益
            storedDamage = 0.0f;
            resetDamageNextTick = false;
        } else if (entity.level().getGameTime() % 40L == 0) {
            storedDamage *= 0.95f;
        }
    }

    @Override
    public void outgoingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (!(target.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (event.getSource().is(ModDamageTypes.BERSERKER_SPIRIT_IMPACT)) {
            return;
        }
        if (storedDamage >= 4.0f) {
            int hits = Mth.ceil(storedDamage / 4.0f);
            for (int i = 0; i < hits; i++) {
                DelayedDamageHandler.scheduleSimple(
                        serverLevel, target, attacker,
                        ModDamageTypes.BERSERKER_SPIRIT_IMPACT, 2.0f, 10 + i * 2,
                        ModSounds.BERSERKER_WRATH.get(),
                        () -> ModNetwork.sendToNear(serverLevel, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 48.0D,
                                new SpawnBackportParticlePacket(EffectId.BERSERKER_IMPACT,
                                        target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ()))
                );
            }
            resetDamageNextTick = true;
        }
    }
}
