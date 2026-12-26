package com.hp.malumbackport.client.waveform;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.registry.ModSounds;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.systems.blockentity.LodestoneBlockEntity;

import java.text.DecimalFormat;

/**
 * 波形装置调谐配置屏幕抽象基类：
 * 提供半透明渐显框架、边框与标签组件、实时预览同步心跳、滚轮/左键/拖拽操作以及松开右键或按 Esc 关闭机制。
 */
public abstract class AbstractValueConfigurationScreen extends Screen {

    protected static final DecimalFormat FORMAT = new DecimalFormat("0.##");

    protected static final ResourceLocation WIDGETS = MalumBackport.id("textures/gui/waveform_artifice/waveform_widgets.png");

    protected static final int FADE_SIZE = 6;
    protected static final int BORDER_SIZE = 5;

    protected final int screenWidth;
    protected final int screenHeight;
    protected final int interfaceWidth;
    protected final int interfaceHeight;

    protected int guiLeft;
    protected int guiTop;
    protected int xCenter;
    protected int yCenter;
    protected int dialLeft;
    protected int dialRight;
    protected int dialTop;
    protected int dialBottom;
    protected int xDialCenter;
    protected int yDialCenter;

    protected boolean disableMouse;
    protected int ticksOpen = 0;

    public AbstractValueConfigurationScreen(Component title, int screenWidth, int screenHeight, int interfaceWidth, int interfaceHeight) {
        super(title);
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.interfaceWidth = interfaceWidth;
        this.interfaceHeight = interfaceHeight;
    }

    public static Component getTitleComponent(LodestoneBlockEntity blockEntity) {
        return getTitleComponent(blockEntity.getBlockState().getBlock());
    }

    public static Component getTitleComponent(Block block) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        return Component.translatable("malum.waveform_artifice." + id.getPath());
    }

    protected abstract void notifyServer(boolean isOpen);

    public abstract void updateMousePosition(double mouseX, double mouseY);

    protected abstract boolean hasChanged();

    @Override
    protected void init() {
        guiLeft = (width - screenWidth) / 2;
        guiTop = (height - screenHeight) / 2;
        xCenter = guiLeft + screenWidth / 2;
        yCenter = guiTop + screenHeight / 2;
        dialLeft = xCenter - interfaceWidth / 2;
        dialRight = xCenter + interfaceWidth / 2;
        dialTop = guiTop + 20;
        dialBottom = dialTop + interfaceHeight;

        xDialCenter = dialLeft + interfaceWidth / 2;
        yDialCenter = dialTop + interfaceHeight / 2;

        notifyServer(true);
        if (minecraft != null) {
            Window window = minecraft.getWindow();
            double x = minecraft.mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth();
            double y = minecraft.mouseHandler.ypos() * window.getGuiScaledHeight() / window.getScreenHeight();
            updateMousePosition(x, y);
        }
    }

    public void playSound(SoundEvent soundEvent) {
        if (minecraft == null || minecraft.player == null || minecraft.level == null) {
            return;
        }
        minecraft.level.playSound(
                minecraft.player,
                minecraft.player.blockPosition(),
                soundEvent,
                SoundSource.BLOCKS,
                0.8f,
                RandomHelper.randomBetween(minecraft.level.getRandom(), 0.9f, 1.1f)
        );
    }

    @Override
    public void tick() {
        super.tick();
        ticksOpen++;
        if (hasChanged()) {
            playSound(ModSounds.SPIRIT_DIODE_TICKS.get());
            notifyServer(true);
        } else if (ticksOpen % 20 == 0) {
            notifyServer(true);
        }
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        disableMouse = false;
    }

    public static boolean isHovering(double mouseX, double mouseY, float posX, float posY, int width, int height) {
        return mouseX > posX && mouseX < posX + width && mouseY > posY && mouseY < posY + height;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            playSound(ModSounds.SPIRIT_DIODE_TICKS_FEROCIOUSLY.get());
            notifyServer(true);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        disableMouse = true;
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        float delta = Math.min(1.0f, (ticksOpen + partialTick) / 5.0f);
        int fadeXStart = (int) (guiLeft + (screenWidth * (0.5f - delta / 2.0f))) - FADE_SIZE;
        int fadeXEnd = (int) (guiLeft + (screenWidth * (0.5f + delta / 2.0f))) + FADE_SIZE;
        int fadeYStart = guiTop - FADE_SIZE;
        int fadeYEnd = guiTop + screenHeight + FADE_SIZE;

        int alpha = ((int) (0x80 * delta) << 24);
        guiGraphics.fillGradient(fadeXStart, fadeYStart, fadeXEnd, fadeYEnd, 0x101010 | alpha, 0x101010 | alpha);

        guiGraphics.drawString(font, title, xCenter - font.width(title) / 2, guiTop, 0xDDDDDD, false);
    }

    @Override
    public void renderBackground(@NotNull GuiGraphics graphics) {
        float fade = Math.min(1.0f, ticksOpen / 20.0f);
        int alpha = ((int) (0x50 * fade)) << 24;
        graphics.fillGradient(0, 0, this.width, this.height, 0x101010 | alpha, 0x101010 | alpha);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (minecraft != null && minecraft.options.keyUse.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (minecraft != null && minecraft.options.keyUse.matchesMouse(button)) {
            onClose();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        notifyServer(false);
        super.onClose();
    }

    protected void setCursor(double mouseX, double mouseY) {
        if (minecraft == null) {
            return;
        }
        double guiScale = minecraft.getWindow().getGuiScale();
        GLFW.glfwSetCursorPos(minecraft.getWindow().getWindow(), mouseX * guiScale, mouseY * guiScale);
    }

    protected static boolean hasTexture(ResourceLocation location) {
        Minecraft mc = Minecraft.getInstance();
        return mc.getResourceManager().getResource(location).isPresent();
    }

    protected void renderBorderBackground(GuiGraphics graphics, int x, int y, int width, int height) {
        int startX = x - BORDER_SIZE;
        int startY = y - BORDER_SIZE;
        int endX = x + width;
        int endY = y + height;
        graphics.fillGradient(startX + 1, startY + 1, endX + BORDER_SIZE - 1, endY + BORDER_SIZE - 1, 0xFF0F0306, 0xFF1A1314);
    }

    protected void renderTextWidget(GuiGraphics graphics, Component text, int x, int y, boolean powered, float partialTick) {
        int offset = powered ? 7 : 5;
        if (hasTexture(WIDGETS)) {
            RenderSystem.enableBlend();
            graphics.blit(WIDGETS, x - offset, y, powered ? 0 : 7, 16, 7, 12, 32, 32);
            RenderSystem.disableBlend();
        } else {
            int barColor = powered ? 0xFFE62828 : 0xFF5A2024;
            graphics.fill(x - offset + 1, y + 1, x - offset + 5, y + 11, barColor);
        }
        renderText(graphics, text, x - font.width(text) - offset - 2, y + 2, powered, partialTick);
    }

    public void renderBorder(GuiGraphics graphics, int x, int y, int width, int height) {
        int startX = x - BORDER_SIZE;
        int startY = y - BORDER_SIZE;
        int endX = x + width;
        int endY = y + height;

        if (hasTexture(WIDGETS)) {
            RenderSystem.enableBlend();
            // 四角边框
            graphics.blit(WIDGETS, startX, startY, 0, 0, BORDER_SIZE, BORDER_SIZE, 32, 32);
            graphics.blit(WIDGETS, endX, startY, 9, 0, BORDER_SIZE, BORDER_SIZE, 32, 32);
            graphics.blit(WIDGETS, endX, endY, 9, 9, BORDER_SIZE, BORDER_SIZE, 32, 32);
            graphics.blit(WIDGETS, startX, endY, 0, 9, BORDER_SIZE, BORDER_SIZE, 32, 32);
            // 上下左右边框拉伸
            graphics.blit(WIDGETS, startX + 5, startY, endX - startX - 5, 4, 6, 0, 2, 4, 32, 32);
            graphics.blit(WIDGETS, startX + 5, endY + 1, endX - startX - 5, 4, 6, 10, 2, 4, 32, 32);
            graphics.blit(WIDGETS, startX, startY + 5, 4, endY - startY - 5, 0, 6, 4, 2, 32, 32);
            graphics.blit(WIDGETS, endX + 1, startY + 5, 4, endY - startY - 5, 10, 6, 4, 2, 32, 32);
            RenderSystem.disableBlend();
        } else {
            int outer = 0xFF6B4E3D;
            int inner = 0xFF3A2420;
            graphics.fill(startX, startY, endX + BORDER_SIZE, startY + 2, outer);
            graphics.fill(startX, endY + BORDER_SIZE - 2, endX + BORDER_SIZE, endY + BORDER_SIZE, outer);
            graphics.fill(startX, startY, startX + 2, endY + BORDER_SIZE, outer);
            graphics.fill(endX + BORDER_SIZE - 2, startY, endX + BORDER_SIZE, endY + BORDER_SIZE, outer);
            graphics.fill(startX + 2, startY + 2, endX + BORDER_SIZE - 2, startY + 3, inner);
            graphics.fill(startX + 2, endY + BORDER_SIZE - 3, endX + BORDER_SIZE - 2, endY + BORDER_SIZE - 2, inner);
        }
    }

    /**
     * 渲染带深红描边与激活脉冲光晕的调谐文本。
     */
    protected void renderText(GuiGraphics guiGraphics, Component component, float x, float y, boolean isPowered, float partialTick) {
        String text = component.getString();
        int ix = Mth.floor(x);
        int iy = Mth.floor(y);

        guiGraphics.drawString(font, text, ix - 1, iy, 0x80320A0A, false);
        guiGraphics.drawString(font, text, ix + 1, iy, 0x50320A0A, false);
        guiGraphics.drawString(font, text, ix, iy - 1, 0x50A31818, false);
        guiGraphics.drawString(font, text, ix, iy + 1, 0x60320A0A, false);

        guiGraphics.drawString(font, text, ix, iy, isPowered ? 0xE62222 : 0xA31818, false);

        if (isPowered && minecraft != null && minecraft.level != null) {
            float gameTime = minecraft.level.getGameTime() + partialTick;
            int alpha = Mth.floor(255 * (0.45f + Mth.abs(0.35f * Mth.sin((gameTime / 20.0f) % 6.28318f))));
            int pulseColor = (alpha << 24) | 0xFF3A3A;
            int glowColor = ((alpha / 3) << 24) | 0xE61919;
            guiGraphics.drawString(font, text, ix, iy, pulseColor, false);
            guiGraphics.drawString(font, text, ix + 1, iy, glowColor, false);
            guiGraphics.drawString(font, text, ix - 1, iy, glowColor, false);
        }
    }

    /**
     * 渲染表盘主纹理，若贴图存在则带脉冲染色绘制，否则回退至程序化刻度底盘。
     */
    protected void renderDialBase(GuiGraphics graphics, ResourceLocation texture, int x, int y, float alpha) {
        if (hasTexture(texture)) {
            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(0.85f, 0.22f, 0.22f, alpha);
            graphics.blit(texture, x, y, 0, 0, interfaceWidth, interfaceHeight, interfaceWidth, interfaceHeight);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.disableBlend();
        } else {
            graphics.fillGradient(x, y, x + interfaceWidth, y + interfaceHeight, 0xAA24090D, 0xCC120408);
        }
    }
}
