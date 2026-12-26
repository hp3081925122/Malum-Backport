package com.hp.malumbackport.client.codex;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.core.system.GeasEffectType;
import com.sammy.malum.client.screen.codex.ArcanaCodexHelper;
import com.sammy.malum.client.screen.codex.pages.BookPage;
import com.sammy.malum.client.screen.codex.screens.EntryScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 魔典誓约详情页（对应 1.8.2 GeasInfoPage）：展示誓约图标、标题及全部正负面效果条目。
 */
public class GeasInfoPage extends BookPage {

    private final GeasEffectType geasType;
    private final ItemStack displayStack;

    public GeasInfoPage(GeasEffectType geasType) {
        super(MalumBackport.id("textures/gui/book/pages/geas_info_page.png"));
        this.geasType = geasType;
        this.displayStack = geasType != null ? geasType.createDefaultStack() : ItemStack.EMPTY;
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
        Component title = geasType.getDisplayName();
        int titleWidth = Minecraft.getInstance().font.width(title);
        ArcanaCodexHelper.renderText(guiGraphics, title, left + 71 - titleWidth / 2, top + 10);

        ArcanaCodexHelper.renderItem(screen, guiGraphics, displayStack, left + 63, top + 34, mouseX, mouseY);

        List<Component> lines = new ArrayList<>();
        geasType.getDummyEffect().addTooltipComponents(Minecraft.getInstance().player, lines::add);
        int y = top + 66;
        for (Component line : lines) {
            ArcanaCodexHelper.renderWrappingText(guiGraphics, line.getString(), left + 8, y, 128);
            y += 22;
        }
    }
}
