package com.hp.malumbackport.content.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import team.lodestar.lodestone.helpers.ColorHelper;

/**
 * 必中射击（True Shot）状态效果：由连射契约在连续命中时叠加。
 */
public class TrueShotEffect extends MobEffect {

    public TrueShotEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(123, 240, 234));
    }
}
