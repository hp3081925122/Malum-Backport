package com.hp.malumbackport.client.waveform;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.waveform.SpiritDiodeBlockEntity;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpiritDiodeStateUpdatePacket;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;
import team.lodestar.lodestone.systems.easing.Easing;

/**
 * 波形二极管调谐屏幕：通过旋转表盘、滚轮与 Shift 对齐调节周期数值（1~360），左键切换时间单位（红石刻/秒/分钟）。
 */
public class DiodeValueConfigurationScreen extends AbstractValueConfigurationScreen {

    private static final int DIAL_SIZE = 64;

    protected static final ResourceLocation DIAL_TEXTURE =
            MalumBackport.id("textures/gui/waveform_artifice/waveform_configuration_dial.png");
    protected static final ResourceLocation DIAL_OVERLAY =
            MalumBackport.id("textures/gui/waveform_artifice/waveform_configuration_dial_overlay.png");

    private final SpiritDiodeBlockEntity diode;
    private SpiritDiodeBlockEntity.TimeIntervalType timeInterval;
    private float displayedAngle;
    private float displayedDelta;
    private int oldAngle;
    private int angle;

    public DiodeValueConfigurationScreen(SpiritDiodeBlockEntity diode) {
        super(getTitleComponent(diode), 180 + DIAL_SIZE, 60 + DIAL_SIZE, DIAL_SIZE, DIAL_SIZE);
        this.diode = diode;
        this.angle = Mth.clamp(diode.frequency, 1, 360);
        this.oldAngle = this.angle;
        this.displayedAngle = this.angle;
        this.displayedDelta = this.angle;
        this.timeInterval = diode.type;
    }

    @Override
    protected void notifyServer(boolean isOpen) {
        // 本地先同步以便立即预览，随后向服务端提交权威状态
        diode.frequency = angle;
        diode.type = timeInterval;
        ModNetwork.sendToServer(new SpiritDiodeStateUpdatePacket(
                diode.getBlockPos(), angle, timeInterval.ordinal(), isOpen));
    }

    @Override
    public void updateMousePosition(double mouseX, double mouseY) {
        double distance = DIAL_SIZE * 0.45D;
        double rad = Math.toRadians(-angle + 180.0D);
        double newMouseX = xDialCenter + Math.sin(rad) * distance;
        double newMouseY = yDialCenter + Math.cos(rad) * distance;
        setCursor(newMouseX, newMouseY);
    }

    @Override
    protected boolean hasChanged() {
        if (oldAngle != angle) {
            oldAngle = angle;
            return true;
        }
        return false;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (!disableMouse) {
            if (isHovering(mouseX, mouseY, dialLeft, dialTop, DIAL_SIZE, DIAL_SIZE)) {
                double offsetX = xDialCenter - mouseX;
                double offsetY = yDialCenter - mouseY;
                angle = clampAngle(Mth.ceil(Math.toDegrees(Math.atan2(offsetX, -offsetY))) + 180);
            }
        }
        disableMouse = false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            SpiritDiodeBlockEntity.TimeIntervalType[] values = SpiritDiodeBlockEntity.TimeIntervalType.values();
            timeInterval = values[(timeInterval.ordinal() + 1) % values.length];
            return super.mouseClicked(mouseX, mouseY, button);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        angle = clampAngle(angle + (delta > 0.0D ? 1 : -1));
        updateMousePosition(mouseX, mouseY);
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        for (int i = 0; i < 3; i++) {
            Component guideText = Component.translatable("malum.waveform_artifice.guide." + i);
            int y = guiTop + screenHeight - 10 * (3 - i);
            guiGraphics.drawString(font, guideText, xCenter - font.width(guideText) / 2, y, 0xDDDDDD, false);
        }

        renderBorderBackground(guiGraphics, dialLeft, dialTop, DIAL_SIZE, DIAL_SIZE);
        renderDial(guiGraphics, dialLeft, dialTop);
        for (int i = 0; i < 3; i++) {
            SpiritDiodeBlockEntity.TimeIntervalType unit = SpiritDiodeBlockEntity.TimeIntervalType.values()[i];
            renderTextWidget(guiGraphics, unit.getText(true), dialLeft - BORDER_SIZE, dialTop + 13 * i, unit.equals(timeInterval), partialTick);
        }
        renderBorder(guiGraphics, dialLeft, dialTop, DIAL_SIZE, DIAL_SIZE);

        Component valueText = Component.literal(Integer.toString(angle));
        renderText(guiGraphics, valueText,
                xDialCenter + 0.5f - font.width(valueText) / 2.0f,
                yDialCenter + 0.5f - font.lineHeight / 2.0f,
                true, partialTick);
    }

    @Override
    public void tick() {
        displayedAngle = Mth.rotLerp(0.2f, displayedAngle, angle);
        displayedDelta = Mth.lerp(0.1f, displayedDelta, angle);
        super.tick();
    }

    private void renderDial(GuiGraphics graphics, int x, int y) {
        renderDialBase(graphics, DIAL_TEXTURE, x, y, 0.9f);
        float delta = Mth.clamp(displayedDelta / 360.0f, 0.0f, 1.0f);
        float alpha = Easing.EXPO_IN_OUT.ease(delta, 0.25f, 0.75f, 1.0f);

        if (hasTexture(DIAL_OVERLAY)) {
            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(0.65f, 0.25f, 0.85f, alpha);
            graphics.blit(DIAL_OVERLAY, x, y, 0, 0, DIAL_SIZE, DIAL_SIZE, DIAL_SIZE, DIAL_SIZE);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.disableBlend();
        }

        // 绘制当前指针弧度指示点，确保旋转位置一目了然
        double rad = Math.toRadians(-displayedAngle + 180.0D);
        double radius = DIAL_SIZE * 0.42D;
        int px = Mth.floor(xDialCenter + Math.sin(rad) * radius);
        int py = Mth.floor(yDialCenter + Math.cos(rad) * radius);
        int glowA = Mth.clamp((int) (alpha * 220), 60, 255);
        graphics.fill(px - 2, py - 2, px + 3, py + 3, (glowA << 24) | 0xB84CE6);
        graphics.fill(px - 1, py - 1, px + 2, py + 2, 0xFFFFE6F0);
    }

    public int clampAngle(int rawAngle) {
        int newAngle = rawAngle;
        long window = Minecraft.getInstance().getWindow().getWindow();
        if (InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_SHIFT)
                || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_SHIFT)) {
            if (oldAngle > rawAngle) {
                newAngle = Mth.floor(rawAngle / 10.0f) * 10;
            } else {
                newAngle = Mth.ceil(rawAngle / 10.0f) * 10;
            }
        }
        if (newAngle > 360) {
            newAngle -= 360;
        } else if (newAngle < 1) {
            newAngle += 360;
        }
        return Mth.clamp(newAngle, 1, 360);
    }
}
