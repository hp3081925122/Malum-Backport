package com.hp.malumbackport.content.augment;

import com.sammy.malum.common.item.augment.AbstractAugmentItem;
import com.sammy.malum.common.item.augment.core.AbstractCoreAugmentItem;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * 同情驱动器（核心增幅）：融合神圣与邪恶精魂，记录动源耐久受损层数，
 * 在触发修复时额外回复耐久并在接下来的 3 个合成周期提供全局属性加成。
 */
public class SympathyDriveItem extends AbstractCoreAugmentItem {

    public static final String ATTRIBUTE_TRANSLATION_KEY = "malum.gui.crucible.attribute.misfortune_reversal";

    public final MalumSpiritType secondarySpiritType;

    public SympathyDriveItem(Properties properties) {
        super(properties, SpiritTypeRegistry.SACRED_SPIRIT);
        this.secondarySpiritType = SpiritTypeRegistry.WICKED_SPIRIT;
    }

    /**
     * 获取该核心增幅对应的双精魂列表（神圣 + 邪恶）。
     */
    public List<MalumSpiritType> getSpiritTypes() {
        return List.of(this.spiritType, this.secondarySpiritType);
    }

    /**
     * 获取厄运逆转倍率（与 1.8.2 MISFORTUNE_REVERSAL = 1.0f 一致）。
     */
    public float getMisfortuneReversal() {
        return 1.0f;
    }

    /**
     * 在增幅安装属性提示段追加厄运逆转词条。
     */
    public void appendCoreAugmentTooltip(List<Component> tooltip) {
        AbstractAugmentItem.addAugmentStatComponent(tooltip, ATTRIBUTE_TRANSLATION_KEY, getMisfortuneReversal());
    }
}
