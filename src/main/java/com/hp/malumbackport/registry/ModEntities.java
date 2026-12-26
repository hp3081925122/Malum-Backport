package com.hp.malumbackport.registry;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.entity.BackportChestBoatEntity;
import com.hp.malumbackport.content.entity.EntropicFlameBoltEntity;
import com.hp.malumbackport.content.entity.LocalizedMaelstromEntity;
import com.hp.malumbackport.content.entity.SpellweaverToolEffectActivatorEntity;
import com.hp.malumbackport.content.entity.SunderingAnchorProjectileEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 一期反向移植全部 4 种投射物与精魂实体类型注册表。
 */
public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MalumBackport.MOD_ID);

    public static final RegistryObject<EntityType<SunderingAnchorProjectileEntity>> SUNDERING_ANCHOR =
            ENTITY_TYPES.register("sundering_anchor",
                    () -> EntityType.Builder.<SunderingAnchorProjectileEntity>of(
                                    (type, level) -> new SunderingAnchorProjectileEntity(level), MobCategory.MISC)
                            .sized(2.0f, 2.0f)
                            .clientTrackingRange(10)
                            .build(MalumBackport.id("sundering_anchor").toString()));

    public static final RegistryObject<EntityType<EntropicFlameBoltEntity>> ENTROPIC_FLAME_BOLT =
            ENTITY_TYPES.register("entropic_flame_bolt",
                    () -> EntityType.Builder.<EntropicFlameBoltEntity>of(
                                    (type, level) -> new EntropicFlameBoltEntity(level), MobCategory.MISC)
                            .sized(3.0f, 3.0f)
                            .clientTrackingRange(10)
                            .build(MalumBackport.id("entropic_flame_bolt").toString()));

    public static final RegistryObject<EntityType<LocalizedMaelstromEntity>> LOCALIZED_MAELSTROM =
            ENTITY_TYPES.register("localized_maelstrom",
                    () -> EntityType.Builder.<LocalizedMaelstromEntity>of(
                                    (type, level) -> new LocalizedMaelstromEntity(level), MobCategory.MISC)
                            .sized(2.0f, 2.0f)
                            .clientTrackingRange(20)
                            .build(MalumBackport.id("localized_maelstrom").toString()));

    public static final RegistryObject<EntityType<SpellweaverToolEffectActivatorEntity>> SPELLWEAVER_TOOL_EFFECT_ACTIVATOR =
            ENTITY_TYPES.register("spellweaver_tool_effect_activator",
                    () -> EntityType.Builder.<SpellweaverToolEffectActivatorEntity>of(
                                    (type, level) -> new SpellweaverToolEffectActivatorEntity(level), MobCategory.MISC)
                            .sized(0.25f, 0.25f)
                            .clientTrackingRange(4)
                            .updateInterval(1)
                            .build(MalumBackport.id("spellweaver_tool_effect_activator").toString()));

    public static final RegistryObject<EntityType<BackportChestBoatEntity>> BACKPORT_CHEST_BOAT =
            ENTITY_TYPES.register("chest_boat",
                    () -> EntityType.Builder.<BackportChestBoatEntity>of(BackportChestBoatEntity::new, MobCategory.MISC)
                            .sized(1.375f, 0.5625f)
                            .clientTrackingRange(10)
                            .build(MalumBackport.id("chest_boat").toString()));
}
