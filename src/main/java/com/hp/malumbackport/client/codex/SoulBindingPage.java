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
 * 魔典魂缚配方页（对应 1.8.2 SoulBindingPage）：展示魂缚火盆配方的主料、副料、精魂与结果誓约。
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
        Runnable renderSpirits = ArcanaCodexHelper.renderBufferedComponents(screen, guiGraphics, recipe.spirits, left + 15, top + 59, mouseX, mouseY, true);
        if (!recipe.extraItems.isEmpty()) {
            ArcanaCodexHelper.renderComponents(screen, guiGraphics, recipe.extraItems, left + 107, top + 59, mouseX, mouseY, true);
        }
        renderSpirits.run();
        ArcanaCodexHelper.renderComponent(screen, guiGraphics, recipe.input, left + 63, top + 59, mouseX, mouseY);
        if (recipe.result != null) {
            ArcanaCodexHelper.renderItem(screen, guiGraphics, recipe.result.createDefaultStack(), left + 63, top + 126, mouseX, mouseY);
        }
    }
}
