package com.hp.malumbackport.content.effect;

import com.sammy.malum.registry.common.AttributeRegistry;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import team.lodestar.lodestone.helpers.ColorHelper;

/**
 * 憎恨（Hatred）状态效果：裂界锚施加，每层叠加 +2% 恶毒转化。
 */
public class HatredEffect extends MobEffect {

    public HatredEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(SpiritTypeRegistry.INFERNAL_SPIRIT.getPrimaryColor()));
        addAttributeModifier(AttributeRegistry.MALIGNANT_CONVERSION.get(),
                "4c29a8d1-51f3-4e20-b6c8-800100000001", 0.02D, AttributeModifier.Operation.ADDITION);
    }
}
