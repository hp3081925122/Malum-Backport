package com.hp.malumbackport.core.geas.oaths.deliverance;

import com.hp.malumbackport.capability.MalignantInfluenceCapability;
import com.hp.malumbackport.capability.ModCapabilities;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.MalignantCritEvent;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Consumer;

/**
 * 盲目抗拒誓言（Oath of Unsighted Resistance）：恶毒护盾未满时，恶毒暴击伤害减半并立刻回复 1 层恶毒护盾。
 */
public class UnsightedResistanceGeas extends GeasEffect {

    public UnsightedResistanceGeas() {
        super(ModGeasEffectTypes.OATH_OF_UNSIGHTED_RESISTANCE);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("malignant_crit_aegis_rerouting"));
        tooltipAcceptor.accept(negativeEffect("malignant_crit_reduced_damage"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }

    @Override
    public void finalizedMalignantCritEvent(MalignantCritEvent.Post event, LivingEntity attacker) {
        ModCapabilities.getMalignantInfluence(attacker).ifPresent(data -> {
            if (data.getMalignantAegis() < MalignantInfluenceCapability.getMalignantAegisCapacity(attacker)) {
                event.setNewDamage(event.getNewDamage() * 0.5f);
                data.recoverAegis(attacker, 1.0D);
            }
        });
    }
}
