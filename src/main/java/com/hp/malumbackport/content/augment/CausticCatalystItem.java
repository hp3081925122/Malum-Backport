package com.hp.malumbackport.content.augment;

import com.sammy.malum.common.item.augment.AbstractAugmentItem;
import com.sammy.malum.common.item.augment.core.AbstractCoreAugmentItem;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * 腐蚀催化剂（核心增幅）：融合水灵与炎灵精魂，
 * 在调谐阶段将坩埚当前不稳定性按双倍转化为额外调谐效能。
 */
public class CausticCatalystItem extends AbstractCoreAugmentItem {

    public static final String ATTRIBUTE_TRANSLATION_KEY = "malum.gui.crucible.attribute.caustic_synergy";

    public final MalumSpiritType secondarySpiritType;

    public CausticCatalystItem(Properties properties) {
        super(properties, SpiritTypeRegistry.AQUEOUS_SPIRIT);
        this.secondarySpiritType = SpiritTypeRegistry.INFERNAL_SPIRIT;
    }

    /**
     * 获取该核心增幅对应的双精魂列表（水灵 + 炎灵）。
     */
    public List<MalumSpiritType> getSpiritTypes() {
        return List.of(this.spiritType, this.secondarySpiritType);
    }

    /**
     * 获取腐蚀协同倍率（与 1.8.2 CAUSTIC_SYNERGY = 1.0f 一致）。
     */
    public float getCausticSynergy() {
        return 1.0f;
    }

    /**
     * 在增幅安装属性提示段追加腐蚀协同词条。
     */
    public void appendCoreAugmentTooltip(List<Component> tooltip) {
        AbstractAugmentItem.addAugmentStatComponent(tooltip, ATTRIBUTE_TRANSLATION_KEY, getCausticSynergy());
    }
}
