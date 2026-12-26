package com.hp.malumbackport.client.renderer;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.capability.MalignantInfluenceCapability;
import com.hp.malumbackport.capability.ModCapabilities;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.event.TickEvent;

/**
 * 恶毒护盾（Malignant Aegis）HUD 叠加层渲染器（光影与资源包完全兼容）。
 */
public class MalignantAegisRenderHandler {

    private static final ResourceLocation TEX_FULL = MalumBackport.id("textures/gui/hud/malignant_aegis.png");
    private static final ResourceLocation TEX_GLOW = MalumBackport.id("textures/gui/hud/malignant_aegis_glow.png");
    private static final ResourceLocation TEX_EMPTY = MalumBackport.id("textures/gui/hud/malignant_aegis_empty.png");

    private static int glowTicks;
    private static int fadeoutTicks;
    private static float displayedAegis;

    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        int capacity = MalignantInfluenceCapability.getMalignantAegisCapacity(player);
        if (capacity <= 0) {
            displayedAegis = 0.0f;
            fadeoutTicks = 80;
            glowTicks = 0;
            return;
        }
        ModCapabilities.getMalignantInfluence(player).ifPresent(data -> {
            int current = data.getMalignantAegis();
            if (current >= capacity) {
                if (glowTicks < 80) {
                    glowTicks++;
                }
            } else if (glowTicks > 0) {
                glowTicks--;
            }
            if (displayedAegis - current > 0.01f) {
                glowTicks = 40;
            }
            displayedAegis = Mth.lerp(0.2f, displayedAegis, (float) current);
            if (current > 0 && current < capacity) {
                fadeoutTicks = Math.max(0, fadeoutTicks - 10);
            } else if (fadeoutTicks < 80) {
                fadeoutTicks++;
            }
        });
    }

    public static void renderHud(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || !gui.shouldDrawSurvivalElements()) {
            return;
        }
        var player = mc.player;
        if (player == null || player.isCreative() || player.isSpectator()) {
            return;
        }
        int capacity = MalignantInfluenceCapability.getMalignantAegisCapacity(player);
        if (capacity <= 0 || displayedAegis <= 0.01f) {
            return;
        }
        float alpha = (1.0f - fadeoutTicks / 80.0f) * 0.85f;
        if (alpha <= 0.02f) {
            return;
        }
        float fillRatio = Mth.clamp(displayedAegis / (float) capacity, 0.0f, 1.0f);
        int size = 32;
        int x = screenWidth / 2 - 120;
        int y = screenHeight - 36;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, alpha);

        // 底座空槽
        guiGraphics.blit(TEX_EMPTY, x, y, 0, 0, size, size, size, size);

        // 按填充比例从下往上裁切渲染满盾纹理
        int filledPixels = Mth.ceil(size * fillRatio);
        if (filledPixels > 0) {
            int yOffset = size - filledPixels;
            guiGraphics.blit(TEX_FULL, x, y + yOffset, 0, yOffset, size, filledPixels, size, size);
        }

        // 满充或受击闪光叠加
        if (glowTicks > 0 && glowTicks < 80) {
            float glowAlpha = ((40.0f - Math.abs(40.0f - glowTicks)) / 40.0f) * alpha;
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, glowAlpha);
            guiGraphics.blit(TEX_GLOW, x, y, 0, 0, size, size, size, size);
        }

        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.disableBlend();
    }
}
