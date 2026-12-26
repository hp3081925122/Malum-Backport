package com.hp.malumbackport.registry;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.brazier.SoulBrazierBlockEntity;
import com.hp.malumbackport.content.waveform.GustIgniterBlockEntity;
import com.hp.malumbackport.content.waveform.WaveBankerBlockEntity;
import com.hp.malumbackport.content.waveform.WaveBreakerBlockEntity;
import com.hp.malumbackport.content.waveform.WaveChargerBlockEntity;
import com.hp.malumbackport.content.waveform.WaveMakerBlockEntity;
import com.hp.malumbackport.content.waveform.WaveformTotemBaseBlockEntity;
import com.hp.malumbackport.content.waveform.WindTunnelBlockEntity;
import com.hp.malumbackport.content.world.ArcanaPylonBlockEntity;
import com.hp.malumbackport.content.world.BackportStorageBlockEntities;
import com.hp.malumbackport.content.world.SoulwovenBannerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 附属一二期全部方块实体类型注册表。
 */
public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MalumBackport.MOD_ID);

    // 一期：魂缚火盆
    public static final RegistryObject<BlockEntityType<SoulBrazierBlockEntity>> SOULBINDING_BRAZIER =
            BLOCK_ENTITIES.register("soulbinding_brazier",
                    () -> BlockEntityType.Builder.of(SoulBrazierBlockEntity::new, ModBlocks.SOULBINDING_BRAZIER.get()).build(null));

    // 二期：波形红石与风道机械（7 个）
    public static final RegistryObject<BlockEntityType<WaveChargerBlockEntity>> WAVECHARGER =
            BLOCK_ENTITIES.register("wavecharger",
                    () -> BlockEntityType.Builder.of(WaveChargerBlockEntity::new, ModBlocks.WAVECHARGER.get()).build(null));

    public static final RegistryObject<BlockEntityType<WaveBankerBlockEntity>> WAVEBANKER =
            BLOCK_ENTITIES.register("wavebanker",
                    () -> BlockEntityType.Builder.of(WaveBankerBlockEntity::new, ModBlocks.WAVEBANKER.get()).build(null));

    public static final RegistryObject<BlockEntityType<WaveMakerBlockEntity>> WAVEMAKER =
            BLOCK_ENTITIES.register("wavemaker",
                    () -> BlockEntityType.Builder.of(WaveMakerBlockEntity::new, ModBlocks.WAVEMAKER.get()).build(null));

    public static final RegistryObject<BlockEntityType<WaveBreakerBlockEntity>> WAVEBREAKER =
            BLOCK_ENTITIES.register("wavebreaker",
                    () -> BlockEntityType.Builder.of(WaveBreakerBlockEntity::new, ModBlocks.WAVEBREAKER.get()).build(null));

    public static final RegistryObject<BlockEntityType<GustIgniterBlockEntity>> GUST_IGNITER =
            BLOCK_ENTITIES.register("gust_igniter",
                    () -> BlockEntityType.Builder.of(GustIgniterBlockEntity::new, ModBlocks.GUST_IGNITER.get()).build(null));

    public static final RegistryObject<BlockEntityType<WindTunnelBlockEntity>> WIND_TUNNEL =
            BLOCK_ENTITIES.register("wind_tunnel",
                    () -> BlockEntityType.Builder.of(WindTunnelBlockEntity::new, ModBlocks.WIND_TUNNEL.get()).build(null));

    public static final RegistryObject<BlockEntityType<WaveformTotemBaseBlockEntity>> WAVEFORM_TOTEM_BASE =
            BLOCK_ENTITIES.register("waveform_totem_base",
                    () -> BlockEntityType.Builder.of(WaveformTotemBaseBlockEntity::new,
                            ModBlocks.WAVEFORM_RUNEWOOD_TOTEM_BASE.get(),
                            ModBlocks.WAVEFORM_SOULWOOD_TOTEM_BASE.get()).build(null));

    // 二期：灵魂织锦旗帜
    public static final RegistryObject<BlockEntityType<SoulwovenBannerBlockEntity>> SOULWOVEN_BANNER =
            BLOCK_ENTITIES.register("soulwoven_banner",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new SoulwovenBannerBlockEntity(ModBlockEntities.SOULWOVEN_BANNER.get(), pos, state),
                            ModBlocks.SOULWOVEN_BANNER.get()).build(null));

    // 方案 B：奥术塔尖、镀金/华丽物品底座与展示架
    public static final RegistryObject<BlockEntityType<ArcanaPylonBlockEntity>> ARCANA_PYLON =
            BLOCK_ENTITIES.register("arcana_pylon",
                    () -> BlockEntityType.Builder.of(ArcanaPylonBlockEntity::new, ModBlocks.ARCANA_PYLON.get()).build(null));

    public static final RegistryObject<BlockEntityType<BackportStorageBlockEntities.Pedestal>> BACKPORT_ITEM_PEDESTAL =
            BLOCK_ENTITIES.register("backport_item_pedestal",
                    () -> BlockEntityType.Builder.of(BackportStorageBlockEntities.Pedestal::new,
                            ModBlocks.GILDED_RUNEWOOD_ITEM_PEDESTAL.get(),
                            ModBlocks.ORNATE_SOULWOOD_ITEM_PEDESTAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<BackportStorageBlockEntities.Stand>> BACKPORT_ITEM_STAND =
            BLOCK_ENTITIES.register("backport_item_stand",
                    () -> BlockEntityType.Builder.of(BackportStorageBlockEntities.Stand::new,
                            ModBlocks.GILDED_RUNEWOOD_ITEM_STAND.get(),
                            ModBlocks.ORNATE_SOULWOOD_ITEM_STAND.get()).build(null));
}
