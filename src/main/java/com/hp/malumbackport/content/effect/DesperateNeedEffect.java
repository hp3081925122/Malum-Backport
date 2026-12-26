package com.hp.malumbackport.content.effect;

import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.lodestone.registry.common.LodestoneAttributeRegistry;

/**
 * 绝望渴求（Desperate Need）状态效果：提升镰刀专精，削弱护甲与魔法抗性，并持续加剧饥饿消耗。
 */
public class DesperateNeedEffect extends MobEffect {

    public DesperateNeedEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(88, 86, 60));
        addAttributeModifier(AttributeRegistry.SCYTHE_PROFICIENCY.get(),
                "8a5d2e71-147c-4f2b-a219-400100000001", 0.1D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(LodestoneAttributeRegistry.MAGIC_RESISTANCE.get(),
                "8a5d2e71-147c-4f2b-a219-400100000002", -0.02D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(Attributes.ARMOR,
                "8a5d2e71-147c-4f2b-a219-400100000003", -0.02D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) {
            player.causeFoodExhaustion(0.0075f * (amplifier + 1));
        }
    }
}
