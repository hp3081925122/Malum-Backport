package com.hp.malumbackport.content.effect;

import com.hp.malumbackport.registry.ModAttributes;
import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.lodestone.registry.common.LodestoneAttributeRegistry;

/**
 * 噬魔（Arcanaphage）状态效果：全面增强魔法抗性、魔法专精、灵魂护盾与法杖充能效率。
 */
public class ArcanaphageEffect extends MobEffect {

    public ArcanaphageEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(140, 90, 140));
        addAttributeModifier(LodestoneAttributeRegistry.MAGIC_RESISTANCE.get(),
                "3a2f79d4-8c50-4f7a-9b14-102030405001", 0.02D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(LodestoneAttributeRegistry.MAGIC_PROFICIENCY.get(),
                "3a2f79d4-8c50-4f7a-9b14-102030405002", 0.02D, AttributeModifier.Operation.MULTIPLY_TOTAL);

        addAttributeModifier(AttributeRegistry.SOUL_WARD_INTEGRITY.get(),
                "3a2f79d4-8c50-4f7a-9b14-102030405003", 0.02D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(AttributeRegistry.SOUL_WARD_RECOVERY_RATE.get(),
                "3a2f79d4-8c50-4f7a-9b14-102030405004", 0.02D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(ModAttributes.SOUL_WARD_RECOVERY_GAIN.get(),
                "3a2f79d4-8c50-4f7a-9b14-102030405005", 0.02D, AttributeModifier.Operation.MULTIPLY_TOTAL);

        addAttributeModifier(ModAttributes.CHARGE_DURATION.get(),
                "3a2f79d4-8c50-4f7a-9b14-102030405006", -0.02D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(ModAttributes.CHARGE_RECOVERY_RATE.get(),
                "3a2f79d4-8c50-4f7a-9b14-102030405007", 0.02D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }
}
