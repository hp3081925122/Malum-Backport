package com.hp.malumbackport.content.effect;

import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import team.lodestar.lodestone.helpers.ColorHelper;

import java.util.Collections;
import java.util.List;

/**
 * 命途枯竭（Wyrd Exhaustion）状态效果：无法常规净化，使奥术共鸣降低 50%。
 */
public class WyrdExhaustionEffect extends MobEffect {

    public WyrdExhaustionEffect() {
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(64, 48, 100));
        addAttributeModifier(AttributeRegistry.ARCANE_RESONANCE.get(),
                "9f1a6b33-2e8c-4b90-81c2-700100000001", -0.5D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public List<ItemStack> getCurativeItems() {
        return Collections.emptyList();
    }
}
