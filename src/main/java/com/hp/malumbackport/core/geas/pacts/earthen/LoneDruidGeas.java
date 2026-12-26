package com.hp.malumbackport.core.geas.pacts.earthen;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.DelayedDamageHandler;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModDamageTypes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.function.Consumer;

/**
 * 孤狼德鲁伊契约（Pact of the Lone Druid）：空缺盔甲槽位提供高额护甲、韧性与治疗加成；穿戴护甲则会遭受周期性因果伤害与满甲重度减速。
 */
public class LoneDruidGeas extends GeasEffect {

    public float coverPercentage;

    public LoneDruidGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_LONE_DRUID);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        float bonus = (1.0f - coverPercentage) * 4.0f;
        if (bonus > 0.0f) {
            addAttributeModifier(modifiers, Attributes.ARMOR, 5.0D * bonus, AttributeModifier.Operation.ADDITION);
            addAttributeModifier(modifiers, Attributes.ARMOR_TOUGHNESS, 2.0D * bonus, AttributeModifier.Operation.ADDITION);
            addAttributeModifier(modifiers, ModAttributes.HEALING_MULTIPLIER.get(), 0.25D * bonus, AttributeModifier.Operation.ADDITION);
        } else {
            addAttributeModifier(modifiers, Attributes.MOVEMENT_SPEED, -0.5D, AttributeModifier.Operation.ADDITION);
        }
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("no_armor_druid_armor"));
        tooltipAcceptor.accept(negativeEffect("no_armor"));
    }

    @Override
    public void update(LivingEntity entity) {
        if (entity.level().getGameTime() % 40L == 0) {
            float oldCoverPercentage = coverPercentage;
            coverPercentage = entity.getArmorCoverPercentage();
            if (coverPercentage > 0.0f && entity.level() instanceof ServerLevel serverLevel) {
                DelayedDamageHandler.scheduleSimple(serverLevel, entity, null, ModDamageTypes.KARMIC, 2.0f, 4, null, null);
            }
            if (oldCoverPercentage != coverPercentage) {
                setDirty();
            }
        }
    }
}
