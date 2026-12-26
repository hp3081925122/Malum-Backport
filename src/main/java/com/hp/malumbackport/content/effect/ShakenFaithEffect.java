package com.hp.malumbackport.content.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import team.lodestar.lodestone.helpers.ColorHelper;

/**
 * 动摇信仰（Shaken Faith）状态效果：大幅降低移动速度。
 */
public class ShakenFaithEffect extends MobEffect {

    public ShakenFaithEffect() {
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(24, 124, 234));
        addAttributeModifier(Attributes.MOVEMENT_SPEED,
                "6c1e9f04-4b2d-4c89-9311-500100000001", -0.4D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }
}
