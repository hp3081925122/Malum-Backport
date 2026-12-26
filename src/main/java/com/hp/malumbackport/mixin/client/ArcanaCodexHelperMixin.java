package com.hp.malumbackport.mixin.client;

import com.hp.malumbackport.client.codex.CodexTextRenderer;
import com.sammy.malum.client.screen.codex.ArcanaCodexHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * 客户端魔典文本折行补丁：
 * 1.20.1 原版 ArcanaCodexHelper.renderWrappingText 仅按英文空格断行，导致无空格中文段落直接溢出左页。
 * 此 Mixin 在保留原版渲染颜色与光晕的前提下，替换为支持 CJK 逐字断行与英文整词断行的实现。
 */
@Mixin(value = ArcanaCodexHelper.class, remap = false)
public abstract class ArcanaCodexHelperMixin {

    @Shadow
    private static void renderRawText(GuiGraphics guiGraphics, String text, int x, int y, float glow) {
        throw new AssertionError();
    }

    @Shadow
    public static float getTextGlow(float offset) {
        throw new AssertionError();
    }

    @Inject(method = "renderWrappingText", at = @At("HEAD"), cancellable = true)
    private static void malumBackport$wrapCjkText(GuiGraphics guiGraphics, String text, int x, int y, int w, CallbackInfo ci) {
        String translated = Component.translatable(text).getString();
        CodexTextRenderer.ScaledText parsed = CodexTextRenderer.parseScaledText(translated, 1.0f);
        Font font = Minecraft.getInstance().font;
        List<String> lines = CodexTextRenderer.wrapText(parsed.text(), Math.max(24, (int) (w / parsed.scale())));
        if (parsed.scale() != 1.0f) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(x, y, 0.0f);
            guiGraphics.pose().scale(parsed.scale(), parsed.scale(), 1.0f);
            for (int i = 0; i < lines.size(); i++) {
                renderRawText(guiGraphics, lines.get(i), 0, i * (font.lineHeight + 1), getTextGlow(i / 4f));
            }
            guiGraphics.pose().popPose();
        } else {
            for (int i = 0; i < lines.size(); i++) {
                renderRawText(guiGraphics, lines.get(i), x, y + i * (font.lineHeight + 1), getTextGlow(i / 4f));
            }
        }
        ci.cancel();
    }
}
