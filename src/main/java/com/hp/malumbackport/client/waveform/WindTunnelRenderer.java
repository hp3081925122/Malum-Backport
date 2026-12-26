package com.hp.malumbackport.client.waveform;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.waveform.WindTunnelBlock;
import com.hp.malumbackport.content.waveform.WindTunnelBlockEntity;
import com.hp.malumbackport.content.waveform.WindTunnelHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector2f;

/**
 * 风洞方块实体渲染器：
 * 使用光影兼容的半透明渲染管线绘制运行中风道的拼接出口边框与双层滚动气流壁，
 * 自动裁切相邻合并风洞之间的内壁，并支持双向（正吹/吸入）UV 流动。
 */
public class WindTunnelRenderer implements BlockEntityRenderer<WindTunnelBlockEntity> {

    private static final ResourceLocation TEX_BORDER = MalumBackport.id("textures/vfx/wind_border.png");
    private static final ResourceLocation TEX_TUNNEL = MalumBackport.id("textures/vfx/wind_tunnel.png");
    private static final ResourceLocation TEX_FLOW = MalumBackport.id("textures/vfx/wind_flow.png");

    public WindTunnelRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull WindTunnelBlockEntity blockEntity) {
        return true;
    }

    @Override
    public void render(@NotNull WindTunnelBlockEntity tunnel, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn) {
        if (!tunnel.isActive()) {
            return;
        }
        Level level = tunnel.getLevel();
        if (level == null) {
            return;
        }
        int tunnelLength = tunnel.getTunnelLength();
        if (tunnelLength <= 0) {
            return;
        }

        BlockState state = tunnel.getBlockState();
        Direction facing = state.getValue(WindTunnelBlock.FACING);
        boolean isInward = tunnel.isModified();

        poseStack.pushPose();
        poseStack.translate(0.5f, 0.5f, 0.5f);
        int rot2D = facing.get2DDataValue();

        if (facing.getAxis().isHorizontal()) {
            poseStack.mulPose(Axis.YN.rotationDegrees(rot2D * 90.0f));
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
            poseStack.mulPose(Axis.YN.rotationDegrees(180.0f));
        } else if (facing.equals(Direction.DOWN)) {
            poseStack.mulPose(Axis.XN.rotationDegrees(180.0f));
        } else if (facing.equals(Direction.UP)) {
            poseStack.mulPose(Axis.YN.rotationDegrees(180.0f));
        }

        boolean up = state.getValue(WindTunnelBlock.UP);
        boolean down = state.getValue(WindTunnelBlock.DOWN);
        boolean left = state.getValue(WindTunnelBlock.LEFT);
        boolean right = state.getValue(WindTunnelBlock.RIGHT);

        // 1. 渲染风洞出口处拼接光框
        renderBorder(poseStack, bufferIn, up, down, left, right);

        // 2. 渲染沿风道延伸的双层半透明气流壁（外侧合并自动延展至边缘并跳过被遮挡面）
        poseStack.translate(0.0f, 0.5f, 0.0f);

        float xStart = -0.4f;
        float xEnd = 0.4f;
        float yStart = 0.0f;
        float yEnd = (float) tunnelLength;
        float zStart = -0.4f;
        float zEnd = 0.4f;
        float offset = 0.1f;

        if (up) {
            zEnd += offset;
        }
        if (down) {
            zStart -= offset;
        }
        if (left) {
            xEnd += offset;
        }
        if (right) {
            xStart -= offset;
        }

        boolean hasTunnelTex = hasTexture(TEX_TUNNEL);
        boolean hasFlowTex = hasTexture(TEX_FLOW);

        for (int i = 0; i < 4; i++) {
            boolean isOccluded = state.getValue(WindTunnelBlock.getDirectionProperty(i));
            if (isOccluded) {
                continue;
            }
            Direction side = Direction.from2DDataValue(i);
            float offsetDirection = isInward ? -1.0f : 1.0f;

            for (int layer = 0; layer < 2; layer++) {
                boolean isTunnelLayer = (layer == 0);
                ResourceLocation texture = isTunnelLayer ? TEX_TUNNEL : TEX_FLOW;
                if (isTunnelLayer ? !hasTunnelTex : !hasFlowTex) {
                    continue;
                }
                float interval = isTunnelLayer ? 60.0f : 15.0f;
                float horizontalInterval = interval * 4.0f;
                float uOffset = getOffset(level, tunnelLength, horizontalInterval, partialTicks) * offsetDirection;
                float vOffset = getOffset(level, tunnelLength, interval, partialTicks) * offsetDirection;
                float alpha = isTunnelLayer ? 0.35f : 0.85f;
                float u0 = (isInward ? 1.0f : 0.0f) + uOffset;
                float u1 = u0 + 1.0f;
                float v0 = isInward ? -vOffset : vOffset;
                float v1 = v0 + tunnelLength * (isInward ? -1.0f : 1.0f);

                VertexConsumer consumer = bufferIn.getBuffer(RenderType.entityTranslucent(texture));
                int a = Mth.clamp((int) (alpha * 255.0f), 1, 255);
                renderBoxSideDoubleSided(poseStack, consumer, side, xStart, xEnd, yStart, yEnd, zStart, zEnd, u0, v0, u1, v1, a);
            }
        }

        poseStack.popPose();
    }

    private float getOffset(Level level, int tunnelLength, float interval, float partialTicks) {
        float intensity = tunnelLength / WindTunnelHandler.MAX_STRENGTH;
        float rate = 1.0f + intensity;
        double time = level.getGameTime() + partialTicks;
        return (float) ((time * rate / interval) % interval);
    }

    private void renderBorder(PoseStack poseStack, MultiBufferSource bufferIn,
                              boolean up, boolean down, boolean left, boolean right) {
        if (!hasTexture(TEX_BORDER)) {
            return;
        }
        Vector2f uv = getBorderUV(!up, !down, !left, !right);
        float u0 = uv.x;
        float u1 = uv.x + 0.25f;
        float v0 = uv.y;
        float v1 = uv.y + 0.25f;

        poseStack.pushPose();
        poseStack.translate(0.0f, 0.55f, 0.0f);
        poseStack.mulPose(Axis.XN.rotationDegrees(90.0f));
        poseStack.mulPose(Axis.ZN.rotationDegrees(180.0f));

        VertexConsumer consumer = bufferIn.getBuffer(RenderType.entityTranslucent(TEX_BORDER));
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        float half = 0.55f;
        int alpha = 230;

        // 双面渲染，确保从风道内外均可看见入口边框光效
        emitQuad(consumer, pose, normal,
                -half, -half, 0.0f, half, -half, 0.0f, half, half, 0.0f, -half, half, 0.0f,
                u0, v1, u1, v0, 0.0f, 0.0f, 1.0f, alpha);
        emitQuad(consumer, pose, normal,
                -half, half, 0.0f, half, half, 0.0f, half, -half, 0.0f, -half, -half, 0.0f,
                u0, v0, u1, v1, 0.0f, 0.0f, -1.0f, alpha);

        poseStack.popPose();
    }

    private void renderBoxSideDoubleSided(PoseStack poseStack, VertexConsumer consumer, Direction side,
                                          float x0, float x1, float y0, float y1, float z0, float z1,
                                          float u0, float v0, float u1, float v1, int alpha) {
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        float nx = side.getStepX();
        float ny = side.getStepY();
        float nz = side.getStepZ();

        switch (side) {
            case SOUTH -> {
                emitQuad(consumer, pose, normal, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, u0, v0, u1, v1, nx, ny, nz, alpha);
                emitQuad(consumer, pose, normal, x0, y1, z1, x1, y1, z1, x1, y0, z1, x0, y0, z1, u0, v1, u1, v0, -nx, -ny, -nz, alpha);
            }
            case NORTH -> {
                emitQuad(consumer, pose, normal, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, u0, v0, u1, v1, nx, ny, nz, alpha);
                emitQuad(consumer, pose, normal, x1, y1, z0, x0, y1, z0, x0, y0, z0, x1, y0, z0, u0, v1, u1, v0, -nx, -ny, -nz, alpha);
            }
            case WEST -> {
                emitQuad(consumer, pose, normal, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, u0, v0, u1, v1, nx, ny, nz, alpha);
                emitQuad(consumer, pose, normal, x0, y1, z0, x0, y1, z1, x0, y0, z1, x0, y0, z0, u0, v1, u1, v0, -nx, -ny, -nz, alpha);
            }
            case EAST -> {
                emitQuad(consumer, pose, normal, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, u0, v0, u1, v1, nx, ny, nz, alpha);
                emitQuad(consumer, pose, normal, x1, y1, z1, x1, y1, z0, x1, y0, z0, x1, y0, z1, u0, v1, u1, v0, -nx, -ny, -nz, alpha);
            }
            default -> {
            }
        }
    }

    private void emitQuad(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                          float x0, float y0, float z0,
                          float x1, float y1, float z1,
                          float x2, float y2, float z2,
                          float x3, float y3, float z3,
                          float u0, float v0, float u1, float v1,
                          float nx, float ny, float nz, int alpha) {
        consumer.vertex(pose, x0, y0, z0).color(255, 255, 255, alpha).uv(u0, v0)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, nx, ny, nz).endVertex();
        consumer.vertex(pose, x1, y1, z1).color(255, 255, 255, alpha).uv(u1, v0)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, nx, ny, nz).endVertex();
        consumer.vertex(pose, x2, y2, z2).color(255, 255, 255, alpha).uv(u1, v1)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, nx, ny, nz).endVertex();
        consumer.vertex(pose, x3, y3, z3).color(255, 255, 255, alpha).uv(u0, v1)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, nx, ny, nz).endVertex();
    }

    private static boolean hasTexture(ResourceLocation location) {
        return Minecraft.getInstance().getResourceManager().getResource(location).isPresent();
    }

    /**
     * 按 4×4 连通边框图集计算当前出口面的纹理切片 UV 起点。
     */
    public Vector2f getBorderUV(boolean up, boolean down, boolean left, boolean right) {
        int u;
        int v;

        if (up && down && left && right) {
            u = 0;
            v = 3;
        } else if (up && down && left) {
            u = 1;
            v = 3;
        } else if (up && down && right) {
            u = 3;
            v = 3;
        } else if (up && left && right) {
            u = 0;
            v = 0;
        } else if (down && left && right) {
            u = 0;
            v = 2;
        } else if (up && down) {
            u = 2;
            v = 3;
        } else if (left && right) {
            u = 0;
            v = 1;
        } else if (up && left) {
            u = 1;
            v = 0;
        } else if (up && right) {
            u = 3;
            v = 0;
        } else if (down && left) {
            u = 1;
            v = 2;
        } else if (down && right) {
            u = 3;
            v = 2;
        } else if (up) {
            u = 2;
            v = 0;
        } else if (down) {
            u = 2;
            v = 2;
        } else if (left) {
            u = 1;
            v = 1;
        } else if (right) {
            u = 3;
            v = 1;
        } else {
            u = 2;
            v = 1;
        }
        return new Vector2f(u / 4.0f, v / 4.0f);
    }
}
