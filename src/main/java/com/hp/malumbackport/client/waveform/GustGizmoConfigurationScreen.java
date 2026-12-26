package com.hp.malumbackport.client.waveform;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.waveform.GustIgniterBlock;
import com.hp.malumbackport.content.waveform.GustIgniterBlockEntity;
import com.hp.malumbackport.content.waveform.WindTunnelBlockEntity;
import com.hp.malumbackport.content.waveform.WindTunnelHandler;
import com.hp.malumbackport.network.GustGizmoStateUpdatePacket;
import com.hp.malumbackport.network.ModNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;
import team.lodestar.lodestone.systems.blockentity.LodestoneBlockEntity;
import team.lodestar.lodestone.systems.easing.Easing;

/**
 * 阵风点火器与风洞调谐屏幕：调节风力强度/风道长度（1~32，Shift 对齐 4）及切换正反向/浮空模式。
 */
public class GustGizmoConfigurationScreen extends AbstractValueConfigurationScreen {

    private static final int DIAL_WIDTH = 32;
    private static final int DIAL_HEIGHT = 64;

    protected static final ResourceLocation DIAL_TEXTURE =
            MalumBackport.id("textures/gui/waveform_artifice/gust_gizmo_configuration_dial.png");
    protected static final ResourceLocation DIAL_OVERLAY =
            MalumBackport.id("textures/gui/waveform_artifice/gust_gizmo_configuration_dial_overlay.png");

    private final GustIgniterBlockEntity gustIgniter;
    private final boolean isTunnel;

    private float displayedStrength;
    private int oldStrength;
    private int strength;
    private boolean modified;

    public GustGizmoConfigurationScreen(GustIgniterBlockEntity gustIgniter, boolean isTunnel) {
        super(getGizmoTitleComponent(gustIgniter), 180 + DIAL_WIDTH, 60 + DIAL_HEIGHT, DIAL_WIDTH, DIAL_HEIGHT);
        this.gustIgniter = gustIgniter;
        this.isTunnel = isTunnel;
        this.strength = Mth.clamp(gustIgniter.strength, 1, Mth.floor(WindTunnelHandler.MAX_STRENGTH));
        this.oldStrength = this.strength;
        this.displayedStrength = this.strength;
        this.modified = gustIgniter.modified;
    }

    public static Component getGizmoTitleComponent(LodestoneBlockEntity blockEntity) {
        if (blockEntity instanceof GustIgniterBlockEntity igniter && igniter.getLevel() != null) {
            BlockPos igniterPos = igniter.getBlockPos();
            Direction facing = igniter.getBlockState().getValue(GustIgniterBlock.FACING);
            BlockPos tunnelPos = igniterPos.relative(facing);
            if (igniter.getLevel().getBlockEntity(tunnelPos) instanceof WindTunnelBlockEntity tunnel) {
                return AbstractValueConfigurationScreen.getTitleComponent(tunnel);
            }
        }
        return AbstractValueConfigurationScreen.getTitleComponent(blockEntity);
    }

    @Override
    protected void notifyServer(boolean isOpen) {
        // 本地先同步以便立即预览，随后向服务端提交权威状态
        gustIgniter.strength = strength;
        gustIgniter.modified = modified;
        ModNetwork.sendToServer(new GustGizmoStateUpdatePacket(
                gustIgniter.getBlockPos(), strength, modified, isOpen));
    }

    @Override
    public void updateMousePosition(double mouseX, double mouseY) {
        double newMouseX = Mth.clamp(mouseX, dialLeft, dialRight);
        double newMouseY = dialBottom - strength * 2.0D;
        setCursor(newMouseX, newMouseY);
    }

    @Override
    protected boolean hasChanged() {
        if (oldStrength != strength) {
            oldStrength = strength;
            return true;
        }
        return false;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (!disableMouse) {
            if (isHovering(mouseX, mouseY, dialLeft, dialTop, DIAL_WIDTH, DIAL_HEIGHT)) {
                double offsetY = (dialBottom - mouseY) / 2.0D;
                strength = clampStrength(Mth.ceil(offsetY));
            }
        }
        disableMouse = false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            modified = !modified;
            return super.mouseClicked(mouseX, mouseY, button);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        strength = clampStrength(strength + (delta > 0.0D ? 1 : -1));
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
        for (int i = 0; i < 2; i++) {
            boolean isModified = (i == 1);
            Component text = getModeText(isModified);
            renderTextWidget(guiGraphics, text, dialLeft - BORDER_SIZE, dialTop + 13 * i, isModified == modified, partialTick);
        }

        renderBorderBackground(guiGraphics, dialLeft, dialTop, DIAL_WIDTH, DIAL_HEIGHT);
        renderDial(guiGraphics, dialLeft, dialTop);
        renderBorder(guiGraphics, dialLeft, dialTop, DIAL_WIDTH, DIAL_HEIGHT);

        Component text = Component.literal(FORMAT.format(strength));
        renderText(guiGraphics, text,
                xDialCenter + 0.5f - font.width(text) / 2.0f,
                yDialCenter + 0.5f - font.lineHeight / 2.0f,
                true, partialTick);
    }

    @Override
    public void tick() {
        displayedStrength = Mth.lerp(0.15f, displayedStrength, strength);
        super.tick();
    }

    private void renderDial(GuiGraphics graphics, int x, int y) {
        renderDialBase(graphics, DIAL_TEXTURE, x, y, 0.9f);
        float delta = Mth.clamp(displayedStrength / WindTunnelHandler.MAX_STRENGTH, 0.0f, 1.0f);
        float alpha = Easing.EXPO_IN_OUT.ease(delta, 0.25f, 0.75f, 1.0f);

        int filledHeight = Mth.clamp(Mth.ceil(delta * DIAL_HEIGHT), 1, DIAL_HEIGHT);
        int fillTop = y + DIAL_HEIGHT - filledHeight;

        if (hasTexture(DIAL_OVERLAY)) {
            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(0.55f, 0.85f, 0.95f, alpha);
            graphics.blit(DIAL_OVERLAY, x, fillTop, 0, DIAL_HEIGHT - filledHeight, DIAL_WIDTH, filledHeight, DIAL_WIDTH, DIAL_HEIGHT);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.disableBlend();
        } else {
            int topColor = ((int) (alpha * 220) << 24) | (modified ? 0x9F64E6 : 0x5CE0DC);
            int botColor = ((int) (alpha * 160) << 24) | (modified ? 0x56208F : 0x266B9C);
            graphics.fillGradient(x + 2, fillTop, x + DIAL_WIDTH - 2, y + DIAL_HEIGHT, topColor, botColor);
        }
        // 顶部刻度高亮线
        graphics.fill(x + 1, fillTop, x + DIAL_WIDTH - 1, fillTop + 1, 0xFFE8FAFF);
    }

    public int clampStrength(int rawStrength) {
        int newStrength = rawStrength;
        long window = Minecraft.getInstance().getWindow().getWindow();
        if (InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_SHIFT)
                || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_SHIFT)) {
            if (oldStrength > rawStrength) {
                newStrength = Mth.floor(rawStrength / 4.0f) * 4;
            } else {
                newStrength = Mth.ceil(rawStrength / 4.0f) * 4;
            }
        }
        int max = Mth.floor(WindTunnelHandler.MAX_STRENGTH);
        return Mth.clamp(newStrength, 1, max);
    }

    public Component getModeText(boolean isModified) {
        if (title.getContents() instanceof TranslatableContents contents) {
            return Component.translatable(contents.getKey() + "." + (isModified ? "alt" : "default"));
        }
        String fallbackKey = isTunnel ? "malum.waveform_artifice.wind_tunnel" : "malum.waveform_artifice.gust_igniter";
        return Component.translatable(fallbackKey + "." + (isModified ? "alt" : "default"));
    }
}
