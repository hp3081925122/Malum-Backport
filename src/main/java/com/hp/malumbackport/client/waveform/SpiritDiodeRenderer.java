package com.hp.malumbackport.client.waveform;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.waveform.SpiritDiodeBlock;
import com.hp.malumbackport.content.waveform.SpiritDiodeBlockEntity;
import com.hp.malumbackport.content.waveform.WaveBankerBlockEntity;
import com.hp.malumbackport.content.waveform.WaveBreakerBlockEntity;
import com.hp.malumbackport.content.waveform.WaveChargerBlockEntity;
import com.hp.malumbackport.content.waveform.WaveMakerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import team.lodestar.lodestone.systems.easing.Easing;

/**
 * 波形二极管通用方块实体渲染器（直接支持全部 4 种二极管 BE）：
 * 1. 按各元件专属曲线渲染激活态四面发光遮罩（光影兼容半透明自发光管线）；
 * 2. 手持调谐工具时在方块上方悬浮展示元件名称、设定周期与实时输出信号。
 */
public class SpiritDiodeRenderer<T extends SpiritDiodeBlockEntity> implements BlockEntityRenderer<T> {

    private static final ResourceLocation TEX_INPUT =
            MalumBackport.id("textures/block/waveform_artifice/runewood_frame_input_overlay.png");
    private static final ResourceLocation TEX_LOCKED =
            MalumBackport.id("textures/block/waveform_artifice/runewood_frame_locked_overlay.png");
    private static final ResourceLocation TEX_WAVECHARGER =
            MalumBackport.id("textures/block/waveform_artifice/wavecharger_overlay.png");
    private static final ResourceLocation TEX_WAVEBANKER =
            MalumBackport.id("textures/block/waveform_artifice/wavebanker_overlay.png");
    private static final ResourceLocation TEX_WAVEBREAKER =
            MalumBackport.id("textures/block/waveform_artifice/wavebreaker_overlay.png");
    private static final ResourceLocation TEX_WAVEMAKER =
            MalumBackport.id("textures/block/waveform_artifice/wavemaker_overlay.png");

    private static final int GLOW_R = 170;
    private static final int GLOW_G = 15;
    private static final int GLOW_B = 1;

    public SpiritDiodeRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(@NotNull T blockEntityIn, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn) {
        Level level = blockEntityIn.getLevel();
        if (level == null) {
            return;
        }
        BlockState state = blockEntityIn.getBlockState();

        // 1. 计算激活发光面遮罩强度
        float pct = computeGlowPercent(blockEntityIn, level, state, partialTicks);
        if (pct > 0.01f) {
            float alpha = Easing.CUBIC_OUT.clamped(pct, 0.0f, 1.0f) * 0.85f;
            int a = Mth.clamp((int) (alpha * 255.0f), 1, 255);
            poseStack.pushPose();
            poseStack.translate(0.5f, 0.5f, 0.5f);
            for (int i = 0; i < 4; i++) {
                Direction direction = Direction.from2DDataValue(i);
                ResourceLocation texture = getTextureForSide(blockEntityIn, state, direction);
                renderSideOverlay(poseStack, bufferIn, direction, texture, a);
            }
            poseStack.popPose();
        }

        // 2. 手持红石调谐工具时在上方悬浮显示频率与当前信号
        if (WaveformConfigurationHandler.isToolOverlayVisible()) {
            Minecraft minecraft = Minecraft.getInstance();
            Font font = minecraft.font;
            float toolDelta = WaveformConfigurationHandler.getHeldToolDelta(partialTicks);
            float eased = Easing.SINE_IN_OUT.clamped(toolDelta, 0.0f, 1.0f);
            if (eased > 0.02f) {
                float scale = 0.016f - (1.0f - eased) * 0.004f;
                poseStack.pushPose();
                poseStack.translate(0.5f, 1.75f, 0.5f);
                poseStack.mulPose(minecraft.getEntityRenderDispatcher().cameraOrientation());
                poseStack.scale(-scale, -scale, scale);

                String langKey = getLangKey(blockEntityIn);
                MutableComponent base = Component.translatable(langKey)
                        .append(Component.translatable("malum.waveform_artifice.value_display",
                                blockEntityIn.frequency, blockEntityIn.type.getText(blockEntityIn)));
                if (blockEntityIn.getOutputSignal() > 0) {
                    base.append(Component.literal(" [" + blockEntityIn.getOutputSignal() + "]"));
                }

                MutableComponent textComponent = base.copy().withStyle(ChatFormatting.RED);
                MutableComponent outlineComponent = base.copy().withStyle(ChatFormatting.DARK_RED);

                float xPos = -font.width(textComponent) / 2.0f;
                Matrix4f pose = poseStack.last().pose();

                int mainAlpha = Mth.clamp((int) (eased * 245.0f), 4, 255);
                int outlineAlpha = Mth.clamp((int) (eased * 140.0f), 4, 255);
                int mainColor = (mainAlpha << 24) | 0xFFFFFF;
                int outlineColor = (outlineAlpha << 24) | 0xFFFFFF;

                // 四向描边层
                font.drawInBatch(outlineComponent, xPos - 1.0f, 0.0f, outlineColor, false, pose, bufferIn, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
                font.drawInBatch(outlineComponent, xPos + 1.0f, 0.0f, outlineColor, false, pose, bufferIn, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
                font.drawInBatch(outlineComponent, xPos, 1.0f, outlineColor, false, pose, bufferIn, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
                font.drawInBatch(outlineComponent, xPos, -1.0f, outlineColor, false, pose, bufferIn, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
                // 中心主体文字
                font.drawInBatch(textComponent, xPos, 0.0f, mainColor, false, pose, bufferIn, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);

                poseStack.popPose();
            }
        }
    }

    private float computeGlowPercent(T blockEntity, Level level, BlockState state, float partialTicks) {
        if (blockEntity.visualTransitionDuration > 0) {
            float timing = ((level.getGameTime() - blockEntity.visualStartTime) + partialTicks)
                    / (float) blockEntity.visualTransitionDuration;
            float delta = Mth.clampedLerp(blockEntity.visualTransitionStart, blockEntity.visualTransitionEnd, timing);
            return Mth.clamp(getGlowDelta(blockEntity, delta), 0.0f, 1.0f);
        }
        // 区块重载尚未收到新的过渡包时，按实际输出信号提供静态常亮兜底
        if (state.hasProperty(SpiritDiodeBlock.POWERED) && state.getValue(SpiritDiodeBlock.POWERED)) {
            int signal = blockEntity.getOutputSignal();
            return signal > 0 ? Mth.clamp(signal / 15.0f, 0.35f, 1.0f) : 0.65f;
        }
        return 0.0f;
    }

    /**
     * 按 4 种二极管各自原始发光曲线计算遮罩权重。
     */
    protected float getGlowDelta(T blockEntityIn, float delta) {
        if (blockEntityIn instanceof WaveChargerBlockEntity) {
            return blockEntityIn.getOutputSignal() / 15.0f;
        }
        if (blockEntityIn instanceof WaveBankerBlockEntity) {
            if (delta > 0.5f) {
                return 1.0f;
            }
            return Easing.QUARTIC_OUT.ease(delta * 2.0f, 0.0f, 1.0f, 1.0f);
        }
        if (blockEntityIn instanceof WaveBreakerBlockEntity) {
            if (blockEntityIn.visualTransitionEnd == 0) {
                if (delta > 0.1f) {
                    return 1.0f;
                }
                return delta * 10.0f;
            }
            if (delta > 0.9f) {
                return (delta - 0.9f) * 10.0f;
            }
            return 0.0f;
        }
        if (blockEntityIn instanceof WaveMakerBlockEntity) {
            if (blockEntityIn.cachedInputSignal != 0) {
                return Easing.EXPO_OUT.ease(delta, 0.0f, 1.0f, 1.0f);
            }
            return Easing.EXPO_IN.ease(delta, 0.0f, 1.0f, 1.0f);
        }
        return delta;
    }

    private ResourceLocation getTextureForSide(T blockEntityIn, BlockState state, Direction direction) {
        Direction facing = state.getValue(SpiritDiodeBlock.FACING);
        if (direction.equals(facing.getOpposite())) {
            return TEX_INPUT;
        }
        if (direction.equals(facing)) {
            if (blockEntityIn instanceof WaveChargerBlockEntity) {
                return TEX_WAVECHARGER;
            }
            if (blockEntityIn instanceof WaveBankerBlockEntity) {
                return TEX_WAVEBANKER;
            }
            if (blockEntityIn instanceof WaveBreakerBlockEntity) {
                return TEX_WAVEBREAKER;
            }
            if (blockEntityIn instanceof WaveMakerBlockEntity) {
                return TEX_WAVEMAKER;
            }
            return TEX_WAVECHARGER;
        }
        return TEX_LOCKED;
    }

    private String getLangKey(T blockEntityIn) {
        if (blockEntityIn instanceof WaveChargerBlockEntity) {
            return "malum.waveform_artifice.wavecharger";
        }
        if (blockEntityIn instanceof WaveBankerBlockEntity) {
            return "malum.waveform_artifice.wavebanker";
        }
        if (blockEntityIn instanceof WaveBreakerBlockEntity) {
            return "malum.waveform_artifice.wavebreaker";
        }
        if (blockEntityIn instanceof WaveMakerBlockEntity) {
            return "malum.waveform_artifice.wavemaker";
        }
        return "malum.waveform_artifice.wavecharger";
    }

    private void renderSideOverlay(PoseStack poseStack, MultiBufferSource bufferIn,
                                   Direction side, ResourceLocation texture, int alpha) {
        if (Minecraft.getInstance().getResourceManager().getResource(texture).isEmpty()) {
            return;
        }
        VertexConsumer consumer = bufferIn.getBuffer(RenderType.entityTranslucentEmissive(texture));
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        float h = 0.5015f;
        float nx = side.getStepX();
        float ny = side.getStepY();
        float nz = side.getStepZ();

        switch (side) {
            case NORTH -> emitQuad(consumer, pose, normal,
                    h, -h, -h, -h, -h, -h, -h, h, -h, h, h, -h, nx, ny, nz, alpha);
            case SOUTH -> emitQuad(consumer, pose, normal,
                    -h, -h, h, h, -h, h, h, h, h, -h, h, h, nx, ny, nz, alpha);
            case WEST -> emitQuad(consumer, pose, normal,
                    -h, -h, -h, -h, -h, h, -h, h, h, -h, h, -h, nx, ny, nz, alpha);
            case EAST -> emitQuad(consumer, pose, normal,
                    h, -h, h, h, -h, -h, h, h, -h, h, h, h, nx, ny, nz, alpha);
            default -> {
            }
        }
    }

    private void emitQuad(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                          float x0, float y0, float z0,
                          float x1, float y1, float z1,
                          float x2, float y2, float z2,
                          float x3, float y3, float z3,
                          float nx, float ny, float nz, int alpha) {
        consumer.vertex(pose, x0, y0, z0).color(GLOW_R, GLOW_G, GLOW_B, alpha).uv(0.0f, 1.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, nx, ny, nz).endVertex();
        consumer.vertex(pose, x1, y1, z1).color(GLOW_R, GLOW_G, GLOW_B, alpha).uv(1.0f, 1.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, nx, ny, nz).endVertex();
        consumer.vertex(pose, x2, y2, z2).color(GLOW_R, GLOW_G, GLOW_B, alpha).uv(1.0f, 0.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, nx, ny, nz).endVertex();
        consumer.vertex(pose, x3, y3, z3).color(GLOW_R, GLOW_G, GLOW_B, alpha).uv(0.0f, 0.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, nx, ny, nz).endVertex();
    }
}
