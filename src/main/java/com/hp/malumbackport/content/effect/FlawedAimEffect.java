package com.hp.malumbackport.content.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import team.lodestar.lodestone.helpers.ColorHelper;

/**
 * 失准（Flawed Aim）状态效果：由连射契约在射偏时施加。
 */
public class FlawedAimEffect extends MobEffect {

    public FlawedAimEffect() {
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(123, 240, 234));
    }
}
