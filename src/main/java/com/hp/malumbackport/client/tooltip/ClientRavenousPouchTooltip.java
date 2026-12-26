package com.hp.malumbackport.client.tooltip;

import com.hp.malumbackport.content.item.RavenousPouchItem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 贪婪之袋（Ravenous Pouch）物品网格悬停提示渲染组件。
 */
public class ClientRavenousPouchTooltip implements ClientTooltipComponent {

    private static final ResourceLocation BUNDLE_TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/gui/container/bundle.png");
    private static final int SLOT_SIZE_X = 18;
    private static final int SLOT_SIZE_Y = 20;

    private final RavenousPouchItem.PouchContents contents;

    public ClientRavenousPouchTooltip(RavenousPouchItem.PouchContents contents) {
        this.contents = contents;
    }

    private int gridSizeX() {
        return Math.max(2, (int) Math.ceil(Math.sqrt(contents.getItems().size() + 1.0D)));
    }

    private int gridSizeY() {
        int cols = gridSizeX();
        return (int) Math.ceil((contents.getItems().size() + 1.0D) / cols);
    }

    @Override
    public int getHeight() {
        return gridSizeY() * SLOT_SIZE_Y + 6;
    }

    @Override
    public int getWidth(Font font) {
        return gridSizeX() * SLOT_SIZE_X + 2;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics guiGraphics) {
        int cols = gridSizeX();
        int rows = gridSizeY();
        List<ItemStack> items = contents.getItems();
        int index = 0;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int slotX = x + col * SLOT_SIZE_X + 1;
                int slotY = y + row * SLOT_SIZE_Y + 1;
                guiGraphics.blit(BUNDLE_TEXTURE, slotX, slotY, 0, 0, SLOT_SIZE_X, SLOT_SIZE_Y, 128, 128);
                if (index < items.size()) {
                    ItemStack stack = items.get(index);
                    guiGraphics.renderItem(stack, slotX + 1, slotY + 1, index);
                    guiGraphics.renderItemDecorations(font, stack, slotX + 1, slotY + 1);
                    index++;
                }
            }
        }
    }
}
