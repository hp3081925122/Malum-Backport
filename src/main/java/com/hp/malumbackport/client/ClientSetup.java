package com.hp.malumbackport.client;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.client.codex.BackportCodexEntries;
import com.hp.malumbackport.client.renderer.ArcanaPylonRenderer;
import com.hp.malumbackport.client.renderer.BackportChestBoatRenderer;
import com.hp.malumbackport.client.renderer.EntropicFlameBoltRenderer;
import com.hp.malumbackport.client.renderer.LocalizedMaelstromRenderer;
import com.hp.malumbackport.client.renderer.MalignantAegisRenderHandler;
import com.hp.malumbackport.client.renderer.SoulBrazierRenderer;
import com.hp.malumbackport.client.renderer.SoulwovenBannerRenderer;
import com.hp.malumbackport.client.renderer.SpellweaverToolEffectActivatorEntityRenderer;
import com.hp.malumbackport.client.renderer.SunderingAnchorEntityRenderer;
import com.hp.malumbackport.client.tooltip.ClientRavenousPouchTooltip;
import com.hp.malumbackport.client.waveform.SpiritDiodeRenderer;
import com.hp.malumbackport.client.waveform.WaveformConfigurationHandler;
import com.hp.malumbackport.client.waveform.WindTunnelRenderer;
import com.hp.malumbackport.content.item.ISpellweavingTool;
import com.hp.malumbackport.content.item.RavenousPouchItem;
import com.hp.malumbackport.content.item.SoulwovenPouchItem;
import com.hp.malumbackport.content.world.SoulwovenBannerBlockItem;
import com.hp.malumbackport.registry.ModBlockEntities;
import com.hp.malumbackport.registry.ModBlocks;
import com.hp.malumbackport.registry.ModEntities;
import com.hp.malumbackport.registry.ModItems;
import com.sammy.malum.client.renderer.block.MalumItemHolderRenderer;
import com.sammy.malum.client.renderer.block.TotemBaseRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * 客户端初始化总控：注册一二期全部实体与方块实体渲染器、物品模型属性、镂空渲染层、Tooltip、HUD 与魔典注入监听。
 */
@Mod.EventBusSubscriber(modid = MalumBackport.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientSetup {

    @SubscribeEvent
    @SuppressWarnings("deprecation")
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // 一期物品模型谓词
            ItemProperties.register(ModItems.RAVENOUS_POUCH.get(), MalumBackport.id("filled"),
                    (stack, level, entity, seed) -> RavenousPouchItem.getFullnessDisplay(stack));
            ItemProperties.register(ModItems.SPELLWEAVING_PICKAXE.get(), MalumBackport.id("primed"),
                    (stack, level, entity, seed) -> ISpellweavingTool.isPrimed(stack) ? 1.0f : 0.0f);
            ItemProperties.register(ModItems.SPELLWEAVING_AXE.get(), MalumBackport.id("primed"),
                    (stack, level, entity, seed) -> ISpellweavingTool.isPrimed(stack) ? 1.0f : 0.0f);

            // 二期灵魂织锦旗帜 14 种纹样与灵魂织锦袋模型谓词
            ItemProperties.register(ModItems.SOULWOVEN_BANNER.get(), MalumBackport.id("pattern"),
                    (stack, level, entity, seed) -> SoulwovenBannerBlockItem.getBannerPattern(stack));
            ItemProperties.register(ModItems.SOULWOVEN_POUCH.get(), MalumBackport.id("filled"),
                    (stack, level, entity, seed) -> SoulwovenPouchItem.getFullnessDisplay(stack));

            // 二期与方案 B 镂空方块渲染层（水晶、腐化植物、盆栽、风洞、木门与活板门）
            RenderType cutout = RenderType.cutout();
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.STRANGE_CRYSTAL.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.LARGE_STRANGE_CRYSTAL.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.STRANGEROOT.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.BLIGHT.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.BLIGHTPEARL.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.BLIGHTROOT.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.POTTED_RUNEWOOD_SAPLING.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.POTTED_AZURE_RUNEWOOD_SAPLING.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.POTTED_SOULWOOD_SAPLING.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.POTTED_BLIGHTROOT.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.POTTED_BLIGHTPEARL.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.POTTED_STRANGEROOT.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.WIND_TUNNEL.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.ARCANA_PYLON.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.ARCANA_PYLON_COMPONENT.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.RUNEWOOD_BOARDS_DOOR.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.RUNEWOOD_BOARDS_TRAPDOOR.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.BOLTED_RUNEWOOD_DOOR.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.BOLTED_RUNEWOOD_TRAPDOOR.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.BOLTED_RUNEWOOD_BOARDS_DOOR.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.BOLTED_RUNEWOOD_BOARDS_TRAPDOOR.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SOULWOOD_BOARDS_DOOR.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SOULWOOD_BOARDS_TRAPDOOR.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.BOLTED_SOULWOOD_DOOR.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.BOLTED_SOULWOOD_TRAPDOOR.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.BOLTED_SOULWOOD_BOARDS_DOOR.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.BOLTED_SOULWOOD_BOARDS_TRAPDOOR.get(), cutout);
        });

        MinecraftForge.EVENT_BUS.addListener(MalignantAegisRenderHandler::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(BackportCodexEntries::onSetupCodexEntries);
        WaveformConfigurationHandler.registerEvents();
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // 一期渲染器
        event.registerBlockEntityRenderer(ModBlockEntities.SOULBINDING_BRAZIER.get(), SoulBrazierRenderer::new);
        event.registerEntityRenderer(ModEntities.SUNDERING_ANCHOR.get(), SunderingAnchorEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.ENTROPIC_FLAME_BOLT.get(), EntropicFlameBoltRenderer::new);
        event.registerEntityRenderer(ModEntities.LOCALIZED_MAELSTROM.get(), LocalizedMaelstromRenderer::new);
        event.registerEntityRenderer(ModEntities.SPELLWEAVER_TOOL_EFFECT_ACTIVATOR.get(), SpellweaverToolEffectActivatorEntityRenderer::new);

        // 二期渲染器：波形红石、风洞、波形图腾底座、灵魂织锦旗帜
        event.registerBlockEntityRenderer(ModBlockEntities.WAVECHARGER.get(), SpiritDiodeRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WAVEBANKER.get(), SpiritDiodeRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WAVEMAKER.get(), SpiritDiodeRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WAVEBREAKER.get(), SpiritDiodeRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WIND_TUNNEL.get(), WindTunnelRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WAVEFORM_TOTEM_BASE.get(), TotemBaseRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SOULWOVEN_BANNER.get(), SoulwovenBannerRenderer::new);

        // 方案 B 渲染器：奥术塔尖、展示底座/架、带箱船
        event.registerBlockEntityRenderer(ModBlockEntities.ARCANA_PYLON.get(), ArcanaPylonRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BACKPORT_ITEM_PEDESTAL.get(), MalumItemHolderRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BACKPORT_ITEM_STAND.get(), MalumItemHolderRenderer::new);
        event.registerEntityRenderer(ModEntities.BACKPORT_CHEST_BOAT.get(), BackportChestBoatRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterTooltipFactories(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(RavenousPouchItem.PouchContents.class, ClientRavenousPouchTooltip::new);
    }

    @SubscribeEvent
    public static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.ARMOR_LEVEL.id(), "malignant_aegis", MalignantAegisRenderHandler::renderHud);
    }
}
