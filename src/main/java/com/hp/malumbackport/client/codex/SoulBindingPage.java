package com.hp.malumbackport.client.codex;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.brazier.SoulBindingRecipe;
import com.hp.malumbackport.core.system.GeasEffectType;
import com.sammy.malum.client.screen.codex.ArcanaCodexHelper;
import com.sammy.malum.client.screen.codex.pages.BookPage;
import com.sammy.malum.client.screen.codex.screens.EntryScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.Level;

/**
 * 魔典魂缚配方页（完整复刻 1.8.2 SoulBindingPage 布局与精确槽位对齐）：
 * 顶部横框居中显示誓约标题，上方深黑框镶嵌结果誓约图标，中下浅框放置主料，左右对称排列精魂与副料。
 */
public class SoulBindingPage extends BookPage {

    private final SoulBindingRecipe recipe;

    public SoulBindingPage(GeasEffectType geasType, boolean voidTheme) {
        super(MalumBackport.id(voidTheme
                ? "textures/gui/book/pages/soulbinding_page_void.png"
                : "textures/gui/book/pages/soulbinding_page.png"));
        Level level = Minecraft.getInstance().level;
        this.recipe = level == null || geasType == null ? null : SoulBindingRecipe.getRecipe(level, r -> r.result == geasType);
    }

    public static SoulBindingPage fromGeas(GeasEffectType geasType) {
        boolean isVoid = geasType != null && (geasType.isOath() || geasType.isAuthority());
        return new SoulBindingPage(geasType, isVoid);
    }

    @Override
    public boolean isValid() {
        return recipe != null;
    }

    @Override
    public void render(EntryScreen screen, GuiGraphics guiGraphics, int left, int top, int mouseX, int mouseY, float partialTicks, boolean isRepeat) {
        if (recipe == null) {
            return;
        }
        // 顶部居中标题
        if (recipe.result != null) {
            CodexTextRenderer.renderHeadline(guiGraphics, recipe.result.getDisplayName(), left, top);
            // 上方深黑方框（142x172 中 x=61..80, y=36..55）精确居中嵌入誓约结果图标
            ArcanaCodexHelper.renderItem(screen, guiGraphics, recipe.result.createDefaultStack(), left + 63, top + 38, mouseX, mouseY);
        }

        // 中下浅米色方框（x=61..80, y=85..104）精确居中放置主输入材料
        ArcanaCodexHelper.renderComponent(screen, guiGraphics, recipe.input, left + 63, top + 87, mouseX, mouseY);

        // 左右两侧对称排列精魂列（x=13..32）与附加材料列（x=109..128），垂直中心与主输入框对齐（y=95）
        Runnable renderSpirits = ArcanaCodexHelper.renderBufferedComponents(screen, guiGraphics, recipe.spirits, left + 13, top + 85, mouseX, mouseY, true);
        if (!recipe.extraItems.isEmpty()) {
            ArcanaCodexHelper.renderComponents(screen, guiGraphics, recipe.extraItems, left + 109, top + 85, mouseX, mouseY, true);
        }
        renderSpirits.run();
    }
}
