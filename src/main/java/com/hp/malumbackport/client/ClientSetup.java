package com.hp.malumbackport.client;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.client.codex.BackportCodexEntries;
import com.hp.malumbackport.client.renderer.EntropicFlameBoltRenderer;
import com.hp.malumbackport.client.renderer.LocalizedMaelstromRenderer;
import com.hp.malumbackport.client.renderer.MalignantAegisRenderHandler;
import com.hp.malumbackport.client.renderer.SoulBrazierRenderer;
import com.hp.malumbackport.client.renderer.SpellweaverToolEffectActivatorEntityRenderer;
import com.hp.malumbackport.client.renderer.SunderingAnchorEntityRenderer;
import com.hp.malumbackport.client.tooltip.ClientRavenousPouchTooltip;
import com.hp.malumbackport.content.item.ISpellweavingTool;
import com.hp.malumbackport.content.item.RavenousPouchItem;
import com.hp.malumbackport.registry.ModBlockEntities;
import com.hp.malumbackport.registry.ModEntities;
import com.hp.malumbackport.registry.ModItems;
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
 * 客户端初始化总控：注册实体与方块实体渲染器、物品模型属性、Tooltip、恶毒护盾 HUD 与魔典注入监听。
 */
@Mod.EventBusSubscriber(modid = MalumBackport.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientSetup {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(ModItems.RAVENOUS_POUCH.get(), MalumBackport.id("filled"),
                    (stack, level, entity, seed) -> RavenousPouchItem.getFullnessDisplay(stack));
            ItemProperties.register(ModItems.SPELLWEAVING_PICKAXE.get(), MalumBackport.id("primed"),
                    (stack, level, entity, seed) -> ISpellweavingTool.isPrimed(stack) ? 1.0f : 0.0f);
            ItemProperties.register(ModItems.SPELLWEAVING_AXE.get(), MalumBackport.id("primed"),
                    (stack, level, entity, seed) -> ISpellweavingTool.isPrimed(stack) ? 1.0f : 0.0f);
        });

        MinecraftForge.EVENT_BUS.addListener(MalignantAegisRenderHandler::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(BackportCodexEntries::onSetupCodexEntries);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.SOULBINDING_BRAZIER.get(), SoulBrazierRenderer::new);
        event.registerEntityRenderer(ModEntities.SUNDERING_ANCHOR.get(), SunderingAnchorEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.ENTROPIC_FLAME_BOLT.get(), EntropicFlameBoltRenderer::new);
        event.registerEntityRenderer(ModEntities.LOCALIZED_MAELSTROM.get(), LocalizedMaelstromRenderer::new);
        event.registerEntityRenderer(ModEntities.SPELLWEAVER_TOOL_EFFECT_ACTIVATOR.get(), SpellweaverToolEffectActivatorEntityRenderer::new);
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
