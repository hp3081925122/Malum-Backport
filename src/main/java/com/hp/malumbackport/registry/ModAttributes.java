package com.hp.malumbackport.registry;

import com.hp.malumbackport.MalumBackport;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.UUID;

/**
 * 一期反向移植所需的实体属性注册表。
 */
public class ModAttributes {

    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, MalumBackport.MOD_ID);

    /** 实体可同时承载的誓约数量上限，默认为 2，范围 0~8。 */
    public static final RegistryObject<Attribute> GEAS_LIMIT = register("geas_limit", 2.0D, 0.0D, 8.0D);

    /** 治疗接收倍率，默认为 1.0。 */
    public static final RegistryObject<Attribute> HEALING_MULTIPLIER = register("healing_received", 1.0D, 0.0D, 2048.0D);

    /** 灵魂护盾单次恢复量倍率，默认为 1.0。 */
    public static final RegistryObject<Attribute> SOUL_WARD_RECOVERY_GAIN = register("soul_ward_recovery_gain", 1.0D, 0.0D, 2048.0D);

    /** 法杖额外充能上限（与 1.20.1 原有 RESERVE_STAFF_CHARGES 叠加结算）。 */
    public static final RegistryObject<Attribute> CHARGE_CAPACITY = register("charge_capacity", 0.0D, 0.0D, 2048.0D);

    /** 法杖蓄力耗时修正（加法修正，与原版 1.8.2 一致）。 */
    public static final RegistryObject<Attribute> CHARGE_DURATION = register("charge_duration", 0.0D, -2048.0D, 2048.0D);

    /** 法杖充能恢复速度倍率，默认为 1.0。 */
    public static final RegistryObject<Attribute> CHARGE_RECOVERY_RATE = register("charge_recovery_rate", 1.0D, 0.0D, 2048.0D);

    /** 恶毒护盾上限，默认为 0.0。 */
    public static final RegistryObject<Attribute> MALIGNANT_AEGIS_CAPACITY = register("malignant_aegis_capacity", 0.0D, 0.0D, 2048.0D);

    /** 恶毒护盾恢复速率倍率，默认为 1.0。 */
    public static final RegistryObject<Attribute> MALIGNANT_AEGIS_RECOVERY_RATE = register("malignant_aegis_recovery_rate", 1.0D, 0.0D, 2048.0D);

    /** 恶毒护盾单次恢复量倍率，默认为 1.0。 */
    public static final RegistryObject<Attribute> MALIGNANT_AEGIS_RECOVERY_GAIN = register("malignant_aegis_recovery_gain", 1.0D, 0.0D, 2048.0D);

    /** 电容附魔使用的固定属性修饰符 UUID。 */
    public static final UUID CAPACITOR_CHARGE_UUID = UUID.fromString("e634671a-c9c4-4cb0-9a91-618b55d0a1f1");

    private static RegistryObject<Attribute> register(String name, double defaultValue, double min, double max) {
        return ATTRIBUTES.register(name, () -> new RangedAttribute(
                "attribute.name." + MalumBackport.MOD_ID + "." + name, defaultValue, min, max
        ).setSyncable(true));
    }

    /**
     * 将全部新增属性附加到所有生物实体类型，保证玩家与普通生物均能正常绑定誓约与触发效果。
     */
    public static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            addIfMissing(event, type, GEAS_LIMIT.get());
            addIfMissing(event, type, HEALING_MULTIPLIER.get());
            addIfMissing(event, type, SOUL_WARD_RECOVERY_GAIN.get());
            addIfMissing(event, type, CHARGE_CAPACITY.get());
            addIfMissing(event, type, CHARGE_DURATION.get());
            addIfMissing(event, type, CHARGE_RECOVERY_RATE.get());
            addIfMissing(event, type, MALIGNANT_AEGIS_CAPACITY.get());
            addIfMissing(event, type, MALIGNANT_AEGIS_RECOVERY_RATE.get());
            addIfMissing(event, type, MALIGNANT_AEGIS_RECOVERY_GAIN.get());
        }
    }

    private static void addIfMissing(EntityAttributeModificationEvent event, EntityType<? extends LivingEntity> type, Attribute attribute) {
        if (!event.has(type, attribute)) {
            event.add(type, attribute);
        }
    }
}
