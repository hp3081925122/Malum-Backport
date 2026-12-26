package com.hp.malumbackport.content.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;
import team.lodestar.lodestone.helpers.ColorHelper;

import java.util.Collections;
import java.util.List;

/**
 * 欢欣靶标（Gleeful Target）状态效果：无法通过牛奶等常规物品净化，用于配合权柄暂停其他药水计时。
 */
public class GleefulTargetEffect extends MobEffect {

    public GleefulTargetEffect() {
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(250, 240, 100));
    }

    @Override
    public List<ItemStack> getCurativeItems() {
        return Collections.emptyList();
    }
}
