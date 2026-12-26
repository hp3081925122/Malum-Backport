package com.hp.malumbackport.client.codex;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.core.system.GeasEffectType;
import com.sammy.malum.client.screen.codex.pages.BookPage;
import com.sammy.malum.client.screen.codex.screens.EntryScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 魔典誓约详情页（完整复刻 1.8.2 GeasInfoPage）：
 * 上半深黑框以湛蓝柔光展示誓约详述与正面增益（.pros），
 * 下半深黑框以绯红柔光展示誓约代价与负面效果（.cons）。
 */
public class GeasInfoPage extends BookPage {

    private static final int PROS_MAIN_RGB = 0x8CD0FF;
    private static final int PROS_GLOW_RGB = 0x2B62B8;
    private static final int CONS_MAIN_RGB = 0xFF8899;
    private static final int CONS_GLOW_RGB = 0xA8243E;

    private final GeasEffectType geasType;

    public GeasInfoPage(GeasEffectType geasType) {
        super(MalumBackport.id("textures/gui/book/pages/geas_info_page.png"));
        this.geasType = geasType;
    }

    @Override
    public boolean isValid() {
        return geasType != null;
    }

    @Override
    public void render(EntryScreen screen, GuiGraphics guiGraphics, int left, int top, int mouseX, int mouseY, float partialTicks, boolean isRepeat) {
        if (geasType == null) {
            return;
        }
        String prosText = resolveText(geasType.getDetailedPros(), true);
        String consText = resolveText(geasType.getDetailedCons(), false);

        // geas_info_page.png（142x172）上半黑框内部 x=12..129, y=7..74；下半黑框内部 x=12..129, y=97..164
        CodexTextRenderer.renderScaledBoxText(guiGraphics, prosText,
                left + 15, top + 10, 112, 61, 0.82f, PROS_MAIN_RGB, PROS_GLOW_RGB);
        CodexTextRenderer.renderScaledBoxText(guiGraphics, consText,
                left + 15, top + 100, 112, 61, 0.82f, CONS_MAIN_RGB, CONS_GLOW_RGB);
    }

    /**
     * 优先读取 .pros / .cons 详述键；若缺失则自动从誓约效果 Tooltip 拆分正/负面回退展示。
     */
    private String resolveText(String langKey, boolean positive) {
        if (I18n.exists(langKey)) {
            return I18n.get(langKey);
        }
        List<Component> lines = new ArrayList<>();
        geasType.getDummyEffect().addTooltipComponents(Minecraft.getInstance().player, lines::add);
        StringBuilder sb = new StringBuilder();
        for (Component line : lines) {
            String raw = line.getString().trim();
            boolean isPos = raw.startsWith("+");
            boolean isNeg = raw.startsWith("-");
            if ((positive && isPos) || (!positive && isNeg)) {
                if (!sb.isEmpty()) {
                    sb.append('\n');
                }
                sb.append(raw);
            }
        }
        return sb.toString();
    }
}
