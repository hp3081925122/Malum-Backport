package com.hp.malumbackport.registry;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.brazier.SoulBrazierBlock;
import com.hp.malumbackport.content.brazier.SoulBrazierBlockEntity;
import com.hp.malumbackport.content.waveform.GustIgniterBlock;
import com.hp.malumbackport.content.waveform.GustIgniterBlockEntity;
import com.hp.malumbackport.content.waveform.WaveBankerBlock;
import com.hp.malumbackport.content.waveform.WaveBankerBlockEntity;
import com.hp.malumbackport.content.waveform.WaveBreakerBlock;
import com.hp.malumbackport.content.waveform.WaveBreakerBlockEntity;
import com.hp.malumbackport.content.waveform.WaveChargerBlock;
import com.hp.malumbackport.content.waveform.WaveChargerBlockEntity;
import com.hp.malumbackport.content.waveform.WaveMakerBlock;
import com.hp.malumbackport.content.waveform.WaveMakerBlockEntity;
import com.hp.malumbackport.content.waveform.WaveformTotemBaseBlock;
import com.hp.malumbackport.content.waveform.WaveformTotemBaseBlockEntity;
import com.hp.malumbackport.content.waveform.WindTunnelBlock;
import com.hp.malumbackport.content.waveform.WindTunnelBlockEntity;
import com.hp.malumbackport.content.world.ArcanaPylonBlock;
import com.hp.malumbackport.content.world.BackportStorageBlockEntities;
import com.hp.malumbackport.content.world.BlightCoverageBlock;
import com.hp.malumbackport.content.world.BlightPlantBlock;
import com.hp.malumbackport.content.world.LargeStrangeCrystalBlock;
import com.hp.malumbackport.content.world.ScarstoneBlock;
import com.hp.malumbackport.content.world.SoulwovenBannerBlock;
import com.hp.malumbackport.content.world.StrangeCrystalBlock;
import com.hp.malumbackport.content.world.StrangeRootBlock;
import com.hp.malumbackport.content.world.VarnishedTerracottaBlock;
import com.sammy.malum.common.block.storage.pedestal.WoodItemPedestalBlock;
import com.sammy.malum.common.block.storage.stand.ItemStandBlock;
import com.sammy.malum.registry.common.SoundRegistry;
import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import team.lodestar.lodestone.systems.block.LodestoneBlockProperties;

import java.util.function.Supplier;

/**
 * 附属一二期全部方块注册表。
 */
public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MalumBackport.MOD_ID);

    // ======================== 一期：魂缚火盆 ========================
    public static final RegistryObject<Block> SOULBINDING_BRAZIER = BLOCKS.register("soulbinding_brazier",
            () -> new SoulBrazierBlock<SoulBrazierBlockEntity>(soulBrazierProperties())
                    .setBlockEntity(ModBlockEntities.SOULBINDING_BRAZIER));

    // ======================== 二期：波形红石与风道机械（8 个） ========================
    public static final RegistryObject<Block> WAVECHARGER = BLOCKS.register("wavecharger",
            () -> new WaveChargerBlock(waveformDiodeProperties()).setBlockEntity(ModBlockEntities.WAVECHARGER));
    public static final RegistryObject<Block> WAVEBANKER = BLOCKS.register("wavebanker",
            () -> new WaveBankerBlock(waveformDiodeProperties()).setBlockEntity(ModBlockEntities.WAVEBANKER));
    public static final RegistryObject<Block> WAVEMAKER = BLOCKS.register("wavemaker",
            () -> new WaveMakerBlock(waveformDiodeProperties()).setBlockEntity(ModBlockEntities.WAVEMAKER));
    public static final RegistryObject<Block> WAVEBREAKER = BLOCKS.register("wavebreaker",
            () -> new WaveBreakerBlock(waveformDiodeProperties()).setBlockEntity(ModBlockEntities.WAVEBREAKER));

    public static final RegistryObject<Block> GUST_IGNITER = BLOCKS.register("gust_igniter",
            () -> new GustIgniterBlock(waveformDiodeProperties()).setBlockEntity(ModBlockEntities.GUST_IGNITER));
    public static final RegistryObject<Block> WIND_TUNNEL = BLOCKS.register("wind_tunnel",
            () -> new WindTunnelBlock(windTunnelProperties()).setBlockEntity(ModBlockEntities.WIND_TUNNEL));

    public static final RegistryObject<Block> WAVEFORM_RUNEWOOD_TOTEM_BASE = BLOCKS.register("waveform_runewood_totem_base",
            () -> new WaveformTotemBaseBlock<WaveformTotemBaseBlockEntity>(totemBaseProperties(false), false)
                    .setBlockEntity(ModBlockEntities.WAVEFORM_TOTEM_BASE));
    public static final RegistryObject<Block> WAVEFORM_SOULWOOD_TOTEM_BASE = BLOCKS.register("waveform_soulwood_totem_base",
            () -> new WaveformTotemBaseBlock<WaveformTotemBaseBlockEntity>(totemBaseProperties(true), true)
                    .setBlockEntity(ModBlockEntities.WAVEFORM_TOTEM_BASE));

    // ======================== 二期：瘢石、奇异水晶与腐化植物（7 个） ========================
    public static final RegistryObject<Block> SCARSTONE = BLOCKS.register("scarstone",
            () -> new ScarstoneBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_GRAY)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 9.0F)
                    .sound(ModSoundTypes.SCARSTONE)));

    public static final RegistryObject<Block> STRANGE_CRYSTAL = BLOCKS.register("strange_crystal",
            () -> new StrangeCrystalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(1.5F, 6.0F)
                    .lightLevel(s -> 6)
                    .noOcclusion()
                    .sound(ModSoundTypes.STRANGE_CRYSTAL)));

    public static final RegistryObject<Block> LARGE_STRANGE_CRYSTAL = BLOCKS.register("large_strange_crystal",
            () -> new LargeStrangeCrystalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F)
                    .lightLevel(s -> 8)
                    .noOcclusion()
                    .sound(ModSoundTypes.STRANGE_CRYSTAL)));

    public static final RegistryObject<Block> STRANGEROOT = BLOCKS.register("strangeroot",
            () -> new StrangeRootBlock(blightPlantProperties()));

    public static final RegistryObject<Block> BLIGHT = BLOCKS.register("blight",
            () -> new BlightCoverageBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .noCollission()
                    .instabreak()
                    .replaceable()
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)
                    .sound(SoundType.ROOTS)));

    public static final RegistryObject<Block> BLIGHTPEARL = BLOCKS.register("blightpearl",
            () -> new BlightPlantBlock(blightPlantProperties().lightLevel(s -> 4)));

    public static final RegistryObject<Block> BLIGHTROOT = BLOCKS.register("blightroot",
            () -> new BlightPlantBlock(blightPlantProperties()));

    // ======================== 二期：8 色精魂彩釉陶瓦 ========================
    public static final RegistryObject<Block> SACRED_VARNISHED_TERRACOTTA = registerTerracotta("sacred_varnished_terracotta", MapColor.COLOR_RED);
    public static final RegistryObject<Block> WICKED_VARNISHED_TERRACOTTA = registerTerracotta("wicked_varnished_terracotta", MapColor.COLOR_PURPLE);
    public static final RegistryObject<Block> ARCANE_VARNISHED_TERRACOTTA = registerTerracotta("arcane_varnished_terracotta", MapColor.COLOR_PINK);
    public static final RegistryObject<Block> ELDRITCH_VARNISHED_TERRACOTTA = registerTerracotta("eldritch_varnished_terracotta", MapColor.COLOR_MAGENTA);
    public static final RegistryObject<Block> AERIAL_VARNISHED_TERRACOTTA = registerTerracotta("aerial_varnished_terracotta", MapColor.COLOR_LIGHT_BLUE);
    public static final RegistryObject<Block> AQUEOUS_VARNISHED_TERRACOTTA = registerTerracotta("aqueous_varnished_terracotta", MapColor.COLOR_BLUE);
    public static final RegistryObject<Block> EARTHEN_VARNISHED_TERRACOTTA = registerTerracotta("earthen_varnished_terracotta", MapColor.COLOR_GREEN);
    public static final RegistryObject<Block> INFERNAL_VARNISHED_TERRACOTTA = registerTerracotta("infernal_varnished_terracotta", MapColor.COLOR_YELLOW);

    // ======================== 二期：灵魂织锦旗帜 ========================
    public static final RegistryObject<Block> SOULWOVEN_BANNER = BLOCKS.register("soulwoven_banner",
            () -> new SoulwovenBannerBlock(new LodestoneBlockProperties()
                    .mapColor(MapColor.WOOD)
                    .strength(1.0F)
                    .noCollission()
                    .noOcclusion()
                    .sound(SoundType.WOOL)
                    .setCutoutRenderType())
                    .setBlockEntity(ModBlockEntities.SOULWOVEN_BANNER));

    // ======================== 二期：6 项盆栽方块 ========================
    public static final RegistryObject<Block> POTTED_RUNEWOOD_SAPLING = registerPotted("potted_runewood_sapling", BlockRegistry.RUNEWOOD_SAPLING);
    public static final RegistryObject<Block> POTTED_AZURE_RUNEWOOD_SAPLING = registerPotted("potted_azure_runewood_sapling", BlockRegistry.AZURE_RUNEWOOD_SAPLING);
    public static final RegistryObject<Block> POTTED_SOULWOOD_SAPLING = registerPotted("potted_soulwood_sapling", BlockRegistry.SOULWOOD_GROWTH);
    public static final RegistryObject<Block> POTTED_BLIGHTROOT = registerPotted("potted_blightroot", BLIGHTROOT);
    public static final RegistryObject<Block> POTTED_BLIGHTPEARL = registerPotted("potted_blightpearl", BLIGHTPEARL);
    public static final RegistryObject<Block> POTTED_STRANGEROOT = registerPotted("potted_strangeroot", STRANGEROOT);

    // ======================== 方案 B 补全：奥术塔尖、展示底座/架、12 种木门与活板门（18 个） ========================
    public static final RegistryObject<Block> ARCANA_PYLON = BLOCKS.register("arcana_pylon",
            () -> new ArcanaPylonBlock(new LodestoneBlockProperties()
                    .mapColor(MapColor.TERRACOTTA_GRAY)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(3.0F, 12.0F)
                    .noOcclusion()
                    .setCutoutRenderType()
                    .sound(SoundType.STONE)
                    .needsPickaxe()));

    public static final RegistryObject<Block> ARCANA_PYLON_COMPONENT = BLOCKS.register("arcana_pylon_component",
            () -> new ArcanaPylonBlock.ComponentBlock(new LodestoneBlockProperties()
                    .mapColor(MapColor.TERRACOTTA_GRAY)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(3.0F, 12.0F)
                    .noOcclusion()
                    .setCutoutRenderType()
                    .sound(SoundType.STONE)
                    .needsPickaxe()));

    public static final RegistryObject<Block> GILDED_RUNEWOOD_ITEM_PEDESTAL = BLOCKS.register("gilded_runewood_item_pedestal",
            () -> new WoodItemPedestalBlock<BackportStorageBlockEntities.Pedestal>(woodDisplayProperties(false))
                    .setBlockEntity(ModBlockEntities.BACKPORT_ITEM_PEDESTAL));
    public static final RegistryObject<Block> GILDED_RUNEWOOD_ITEM_STAND = BLOCKS.register("gilded_runewood_item_stand",
            () -> new ItemStandBlock<BackportStorageBlockEntities.Stand>(woodDisplayProperties(false))
                    .setBlockEntity(ModBlockEntities.BACKPORT_ITEM_STAND));
    public static final RegistryObject<Block> ORNATE_SOULWOOD_ITEM_PEDESTAL = BLOCKS.register("ornate_soulwood_item_pedestal",
            () -> new WoodItemPedestalBlock<BackportStorageBlockEntities.Pedestal>(woodDisplayProperties(true))
                    .setBlockEntity(ModBlockEntities.BACKPORT_ITEM_PEDESTAL));
    public static final RegistryObject<Block> ORNATE_SOULWOOD_ITEM_STAND = BLOCKS.register("ornate_soulwood_item_stand",
            () -> new ItemStandBlock<BackportStorageBlockEntities.Stand>(woodDisplayProperties(true))
                    .setBlockEntity(ModBlockEntities.BACKPORT_ITEM_STAND));

    public static final RegistryObject<Block> RUNEWOOD_BOARDS_DOOR = registerWoodDoor("runewood_boards_door", false);
    public static final RegistryObject<Block> RUNEWOOD_BOARDS_TRAPDOOR = registerWoodTrapdoor("runewood_boards_trapdoor", false);
    public static final RegistryObject<Block> BOLTED_RUNEWOOD_DOOR = registerWoodDoor("bolted_runewood_door", false);
    public static final RegistryObject<Block> BOLTED_RUNEWOOD_TRAPDOOR = registerWoodTrapdoor("bolted_runewood_trapdoor", false);
    public static final RegistryObject<Block> BOLTED_RUNEWOOD_BOARDS_DOOR = registerWoodDoor("bolted_runewood_boards_door", false);
    public static final RegistryObject<Block> BOLTED_RUNEWOOD_BOARDS_TRAPDOOR = registerWoodTrapdoor("bolted_runewood_boards_trapdoor", false);

    public static final RegistryObject<Block> SOULWOOD_BOARDS_DOOR = registerWoodDoor("soulwood_boards_door", true);
    public static final RegistryObject<Block> SOULWOOD_BOARDS_TRAPDOOR = registerWoodTrapdoor("soulwood_boards_trapdoor", true);
    public static final RegistryObject<Block> BOLTED_SOULWOOD_DOOR = registerWoodDoor("bolted_soulwood_door", true);
    public static final RegistryObject<Block> BOLTED_SOULWOOD_TRAPDOOR = registerWoodTrapdoor("bolted_soulwood_trapdoor", true);
    public static final RegistryObject<Block> BOLTED_SOULWOOD_BOARDS_DOOR = registerWoodDoor("bolted_soulwood_boards_door", true);
    public static final RegistryObject<Block> BOLTED_SOULWOOD_BOARDS_TRAPDOOR = registerWoodTrapdoor("bolted_soulwood_boards_trapdoor", true);

    private static RegistryObject<Block> registerWoodDoor(String name, boolean soulwood) {
        return BLOCKS.register(name, () -> new DoorBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(soulwood ? MapColor.TERRACOTTA_PURPLE : MapColor.TERRACOTTA_BROWN)
                        .instrument(NoteBlockInstrument.BASS)
                        .strength(3.0F)
                        .noOcclusion()
                        .pushReaction(PushReaction.DESTROY)
                        .sound(soulwood ? SoundRegistry.SOULWOOD : SoundRegistry.RUNEWOOD),
                BlockSetType.OAK));
    }

    private static RegistryObject<Block> registerWoodTrapdoor(String name, boolean soulwood) {
        return BLOCKS.register(name, () -> new TrapDoorBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(soulwood ? MapColor.TERRACOTTA_PURPLE : MapColor.TERRACOTTA_BROWN)
                        .instrument(NoteBlockInstrument.BASS)
                        .strength(3.0F)
                        .noOcclusion()
                        .sound(soulwood ? SoundRegistry.SOULWOOD : SoundRegistry.RUNEWOOD),
                BlockSetType.OAK));
    }

    private static LodestoneBlockProperties woodDisplayProperties(boolean soulwood) {
        return new LodestoneBlockProperties()
                .mapColor(soulwood ? MapColor.TERRACOTTA_PURPLE : MapColor.TERRACOTTA_BROWN)
                .instrument(NoteBlockInstrument.BASS)
                .strength(2.0F, 12.0F)
                .noOcclusion()
                .setCutoutRenderType()
                .sound(soulwood ? SoundRegistry.SOULWOOD : SoundRegistry.RUNEWOOD)
                .needsAxe();
    }

    private static RegistryObject<Block> registerTerracotta(String name, MapColor color) {
        return BLOCKS.register(name, () -> new VarnishedTerracottaBlock(BlockBehaviour.Properties.of()
                .mapColor(color)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(1.4F, 4.2F)
                .pushReaction(PushReaction.PUSH_ONLY)
                .sound(ModSoundTypes.VARNISHED_TERRACOTTA)));
    }

    private static RegistryObject<Block> registerPotted(String name, Supplier<? extends Block> plant) {
        return BLOCKS.register(name, () -> new FlowerPotBlock(
                () -> (FlowerPotBlock) Blocks.FLOWER_POT,
                plant,
                BlockBehaviour.Properties.of()
                        .instabreak()
                        .noOcclusion()
                        .pushReaction(PushReaction.DESTROY)));
    }

    private static LodestoneBlockProperties soulBrazierProperties() {
        return new LodestoneBlockProperties()
                .lightLevel(state -> state.getValue(SoulBrazierBlock.LIT) ? 8 : 0)
                .strength(2.0F, 30.0F)
                .instrument(NoteBlockInstrument.XYLOPHONE)
                .mapColor(MapColor.TERRACOTTA_BROWN)
                .sound(SoundRegistry.RUNEWOOD)
                .setCutoutRenderType()
                .noOcclusion()
                .needsAxe();
    }

    private static LodestoneBlockProperties waveformDiodeProperties() {
        return new LodestoneBlockProperties()
                .mapColor(MapColor.TERRACOTTA_BROWN)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .strength(2.5F, 12.0F)
                .sound(ModSoundTypes.SPIRIT_DIODE)
                .needsPickaxe();
    }

    private static LodestoneBlockProperties windTunnelProperties() {
        return new LodestoneBlockProperties()
                .mapColor(MapColor.TERRACOTTA_CYAN)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .strength(2.5F, 12.0F)
                .sound(ModSoundTypes.SPIRIT_DIODE)
                .setCutoutRenderType()
                .noOcclusion()
                .needsPickaxe();
    }

    private static LodestoneBlockProperties totemBaseProperties(boolean soulwood) {
        return new LodestoneBlockProperties()
                .mapColor(soulwood ? MapColor.TERRACOTTA_PURPLE : MapColor.TERRACOTTA_BROWN)
                .instrument(NoteBlockInstrument.BASS)
                .strength(2.0F, 15.0F)
                .sound(soulwood ? SoundRegistry.SOULWOOD : SoundRegistry.RUNEWOOD)
                .needsAxe();
    }

    private static BlockBehaviour.Properties blightPlantProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_PURPLE)
                .noCollission()
                .instabreak()
                .noOcclusion()
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.DESTROY)
                .sound(SoundType.ROOTS);
    }
}
