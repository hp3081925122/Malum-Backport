package com.hp.malumbackport.content.augment;

import com.sammy.malum.common.item.augment.AbstractAugmentItem;
import com.sammy.malum.common.item.augment.core.AbstractCoreAugmentItem;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * 共振调谐器（核心增幅）：融合地灵与风灵精魂，
 * 在调谐阶段按比例牺牲聚焦速度（最高 -80%）来大幅削减或消除不稳定性。
 */
public class ResonanceTunerItem extends AbstractCoreAugmentItem {

    public static final String ATTRIBUTE_TRANSLATION_KEY = "malum.gui.crucible.attribute.resonance_tuning";

    public final MalumSpiritType secondarySpiritType;

    public ResonanceTunerItem(Properties properties) {
        super(properties, SpiritTypeRegistry.EARTHEN_SPIRIT);
        this.secondarySpiritType = SpiritTypeRegistry.AERIAL_SPIRIT;
    }

    /**
     * 获取该核心增幅对应的双精魂列表（地灵 + 风灵）。
     */
    public List<MalumSpiritType> getSpiritTypes() {
        return List.of(this.spiritType, this.secondarySpiritType);
    }

    /**
     * 获取共振调谐倍率（与 1.8.2 RESONANCE_TUNING = 1.0f 一致）。
     */
    public float getResonanceTuning() {
        return 1.0f;
    }

    /**
     * 在增幅安装属性提示段追加共振调谐词条。
     */
    public void appendCoreAugmentTooltip(List<Component> tooltip) {
        AbstractAugmentItem.addAugmentStatComponent(tooltip, ATTRIBUTE_TRANSLATION_KEY, getResonanceTuning());
    }
}
