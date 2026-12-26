package com.hp.malumbackport.content.effect;

import com.hp.malumbackport.registry.ModAttributes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import team.lodestar.lodestone.helpers.ColorHelper;

/**
 * 信仰试炼（Trial of Faith）状态效果：提升治疗接收倍率并持续消耗饥饿度。
 */
public class TrialOfFaithEffect extends MobEffect {

    public TrialOfFaithEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(88, 86, 60));
        addAttributeModifier(ModAttributes.HEALING_MULTIPLIER.get(),
                "7d904a12-915a-4d30-80f4-600100000001", 0.08D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) {
            player.causeFoodExhaustion(0.005f * (amplifier + 1));
        }
    }
}
