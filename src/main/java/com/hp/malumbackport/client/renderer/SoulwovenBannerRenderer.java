package com.hp.malumbackport.client.renderer;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.world.SoulwovenBannerBlock;
import com.hp.malumbackport.content.world.SoulwovenBannerBlockEntity;
import com.hp.malumbackport.content.world.SoulwovenBannerPattern;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.awt.Color;

/**
 * 灵魂织锦旗帜方块实体渲染器：
 * 1. 按悬挂（HANGING_X/Z）或贴墙（MOUNTED_*）形态渲染木质挂杆（soulwoven_banner_holder.png）；
 * 2. 渲染轻微随风摆动的双面旗帜布面（14 种纹样贴图）；
 * 3. 当附着精魂发光时，以光影兼容的全亮半透明层叠加精魂辉光，intense 状态增强双重辉光层。
 */
public class SoulwovenBannerRenderer implements BlockEntityRenderer<SoulwovenBannerBlockEntity> {

    public static final ResourceLocation HOLDER_TEXTURE =
            MalumBackport.id("textures/block/banners/soulwoven_banner_holder.png");

    private static final float PX = 1.0f / 16.0f;

    public SoulwovenBannerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(SoulwovenBannerBlockEntity banner, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = banner.getLevel();
        if (level == null) {
            return;
        }

        BlockState state = banner.getBlockState();
        if (!state.hasProperty(SoulwovenBannerBlock.BANNER_TYPE)) {
            return;
        }

        BlockPos pos = banner.getBlockPos();
        SoulwovenBannerBlock.BannerType type = state.getValue(SoulwovenBannerBlock.BANNER_TYPE);
        boolean mounted = type.direction.getAxis().isHorizontal();
        Direction direction = mounted
                ? type.direction
                : (type == SoulwovenBannerBlock.BannerType.HANGING_Z ? Direction.NORTH : Direction.WEST);

        float gameTime = level.getGameTime() + partialTicks;
        float swayPhase = ((float) Math.floorMod(
                pos.getX() * 7L + pos.getY() * 9L + pos.getZ() * 13L + level.getGameTime(), 100L) + partialTicks) / 100.0f;
        float swayRotation = (0.01f * Mth.cos((float) (Math.PI * 2.0D) * swayPhase)) * (float) Math.PI;

        poseStack.pushPose();
        // 以方块中心为枢轴旋转至旗帜朝向
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(Axis.YN.rotationDegrees(direction.toYRot()));
        poseStack.translate(-0.5f, -0.5f, -0.5f);

        // 1. 渲染木质挂杆（与 1.8.2 Blockbench 模型尺寸及 UV 完全一致）
        renderHolder(poseStack, buffer, packedLight, packedOverlay, mounted);

        // 2. 移动至布面悬挂枢轴并施加微风摆动
        if (mounted) {
            poseStack.translate(0.0f, -0.25f, 0.0625f);
            swayRotation -= 0.0125f;
        } else {
            poseStack.translate(0.0f, 0.0f, 0.5f);
            swayRotation -= 0.0157f;
        }
        poseStack.translate(0.0f, 1.0f, 0.0f);
        poseStack.mulPose(Axis.XP.rotation(swayRotation));

        // 3. 渲染旗帜布面主体（宽 0..1，垂高 -2..0，双面裁剪渲染，完全兼容光影）
        SoulwovenBannerPattern pattern = banner.pattern != null ? banner.pattern : SoulwovenBannerPattern.DEFAULT;
        ResourceLocation patternTexture = pattern.texturePath();
        VertexConsumer clothConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(patternTexture));
        renderBannerClothQuad(clothConsumer, poseStack, 0.0f, 1.0f, -2.0f, 0.0f, 0.0f,
                255, 255, 255, 255, packedLight, packedOverlay);

        // 4. 若附带精魂发光，叠加光影兼容的全亮半透明精魂辉光层
        MalumSpiritType spirit = banner.spirit;
        if (spirit != null) {
            renderSpiritGlowLayers(poseStack, buffer, patternTexture, spirit, banner.intense, gameTime);
        }

        poseStack.popPose();
    }

    /**
     * 渲染悬挂或贴墙形态的木质挂杆与侧翼挂扣。
     */
    private static void renderHolder(PoseStack poseStack, MultiBufferSource buffer,
                                     int packedLight, int packedOverlay, boolean mounted) {
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(HOLDER_TEXTURE));
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        // 横梁起止像素坐标：悬挂 [0,14,7]->[16,16,9]，贴墙 [0,11,0]->[16,13,2]
        float yBarMin = (mounted ? 11.0f : 14.0f) * PX;
        float yBarMax = (mounted ? 13.0f : 16.0f) * PX;
        float zBarMin = (mounted ? 0.0f : 7.0f) * PX;
        float zBarMax = (mounted ? 2.0f : 9.0f) * PX;

        // 顶部横梁 6 个面
        // 北面 (z = zBarMin, -Z)
        emitQuad(consumer, pose, normal,
                1.0f, yBarMin, zBarMin, 0.0f, yBarMin, zBarMin,
                0.0f, yBarMax, zBarMin, 1.0f, yBarMax, zBarMin,
                0.0f, 6.0f * PX, 1.0f, 4.0f * PX,
                0.0f, 0.0f, -1.0f, packedLight, packedOverlay);
        // 南面 (z = zBarMax, +Z)
        emitQuad(consumer, pose, normal,
                0.0f, yBarMin, zBarMax, 1.0f, yBarMin, zBarMax,
                1.0f, yBarMax, zBarMax, 0.0f, yBarMax, zBarMax,
                0.0f, 6.0f * PX, 1.0f, 4.0f * PX,
                0.0f, 0.0f, 1.0f, packedLight, packedOverlay);
        // 顶面 (y = yBarMax, +Y)
        emitQuad(consumer, pose, normal,
                0.0f, yBarMax, zBarMax, 1.0f, yBarMax, zBarMax,
                1.0f, yBarMax, zBarMin, 0.0f, yBarMax, zBarMin,
                0.0f, 4.0f * PX, 1.0f, 2.0f * PX,
                0.0f, 1.0f, 0.0f, packedLight, packedOverlay);
        // 底面 (y = yBarMin, -Y)
        emitQuad(consumer, pose, normal,
                0.0f, yBarMin, zBarMin, 1.0f, yBarMin, zBarMin,
                1.0f, yBarMin, zBarMax, 0.0f, yBarMin, zBarMax,
                0.0f, 2.0f * PX, 1.0f, 0.0f,
                0.0f, -1.0f, 0.0f, packedLight, packedOverlay);
        // 东面 (x = 1, +X)
        emitQuad(consumer, pose, normal,
                1.0f, yBarMin, zBarMax, 1.0f, yBarMin, zBarMin,
                1.0f, yBarMax, zBarMin, 1.0f, yBarMax, zBarMax,
                0.0f, 2.0f * PX, 2.0f * PX, 0.0f,
                1.0f, 0.0f, 0.0f, packedLight, packedOverlay);
        // 西面 (x = 0, -X)
        emitQuad(consumer, pose, normal,
                0.0f, yBarMin, zBarMin, 0.0f, yBarMin, zBarMax,
                0.0f, yBarMax, zBarMax, 0.0f, yBarMax, zBarMin,
                14.0f * PX, 2.0f * PX, 1.0f, 0.0f,
                -1.0f, 0.0f, 0.0f, packedLight, packedOverlay);

        // 下垂挂片：悬挂 [0,4,7]/[0,4,9] 至 y=14；贴墙 [0,1,0]/[0,1,2] 至 y=11
        float yFlapMin = (mounted ? 1.0f : 4.0f) * PX;
        float yFlapMax = yBarMin;
        // 靠墙侧微偏移避免与墙面重合闪烁
        float zFrontFlap = mounted ? (zBarMin + 0.002f) : zBarMin;
        float zBackFlap = zBarMax;

        emitQuad(consumer, pose, normal,
                0.0f, yFlapMin, zFrontFlap, 1.0f, yFlapMin, zFrontFlap,
                1.0f, yFlapMax, zFrontFlap, 0.0f, yFlapMax, zFrontFlap,
                0.0f, 1.0f, 1.0f, 6.0f * PX,
                0.0f, 0.0f, -1.0f, packedLight, packedOverlay);

        emitQuad(consumer, pose, normal,
                0.0f, yFlapMin, zBackFlap, 1.0f, yFlapMin, zBackFlap,
                1.0f, yFlapMax, zBackFlap, 0.0f, yFlapMax, zBackFlap,
                0.0f, 1.0f, 1.0f, 6.0f * PX,
                0.0f, 0.0f, 1.0f, packedLight, packedOverlay);
    }

    /**
     * 使用标准 entityTranslucent + 全亮光照渲染精魂辉光层（兼容主流光影，不破坏深度缓冲）。
     * 普通状态渲染单层双面主色辉光；intense 状态叠加内层高亮辉光与外层柔和呼吸晕染。
     */
    private static void renderSpiritGlowLayers(PoseStack poseStack, MultiBufferSource buffer,
                                               ResourceLocation texture, MalumSpiritType spirit,
                                               boolean intense, float gameTime) {
        VertexConsumer glowConsumer = buffer.getBuffer(RenderType.entityTranslucent(texture));
        Color primary = spirit.getPrimaryColor();
        Color secondary = spirit.getSecondaryColor();

        float pulse = 0.5f + 0.5f * Mth.sin(gameTime * 0.08f);

        // 第一层：紧贴布面正反两面的精魂主色全亮辉光
        int innerAlpha = intense ? 215 : 165;
        renderDoubleSidedGlowQuad(glowConsumer, poseStack, 0.0f, 1.0f, -2.0f, 0.0f, 0.0025f,
                primary.getRed(), primary.getGreen(), primary.getBlue(), innerAlpha);

        // 第二层（强化状态专属）：略微外扩的双重辉光外晕，混合主副精魂色并随时间轻微呼吸
        if (intense) {
            int r = (int) Mth.lerp(0.35f + pulse * 0.25f, primary.getRed(), secondary.getRed());
            int g = (int) Mth.lerp(0.35f + pulse * 0.25f, primary.getGreen(), secondary.getGreen());
            int b = (int) Mth.lerp(0.35f + pulse * 0.25f, primary.getBlue(), secondary.getBlue());
            int outerAlpha = (int) Mth.lerp(pulse, 105.0f, 145.0f);
            float expand = 0.014f;

            renderDoubleSidedGlowQuad(glowConsumer, poseStack,
                    -expand, 1.0f + expand, -2.0f - expand, expand, 0.0065f,
                    r, g, b, outerAlpha);
        }
    }

    private static void renderDoubleSidedGlowQuad(VertexConsumer consumer, PoseStack poseStack,
                                                  float xMin, float xMax, float yMin, float yMax, float zOffset,
                                                  int r, int g, int b, int a) {
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        // 正面（+Z 方向偏移）
        consumer.vertex(pose, xMax, yMin, zOffset).color(r, g, b, a).uv(1.0f, 1.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, 0.0f, 0.0f, 1.0f).endVertex();
        consumer.vertex(pose, xMin, yMin, zOffset).color(r, g, b, a).uv(0.0f, 1.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, 0.0f, 0.0f, 1.0f).endVertex();
        consumer.vertex(pose, xMin, yMax, zOffset).color(r, g, b, a).uv(0.0f, 0.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, 0.0f, 0.0f, 1.0f).endVertex();
        consumer.vertex(pose, xMax, yMax, zOffset).color(r, g, b, a).uv(1.0f, 0.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, 0.0f, 0.0f, 1.0f).endVertex();

        // 背面（-Z 方向偏移，反向绕序）
        consumer.vertex(pose, xMin, yMin, -zOffset).color(r, g, b, a).uv(0.0f, 1.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, 0.0f, 0.0f, -1.0f).endVertex();
        consumer.vertex(pose, xMax, yMin, -zOffset).color(r, g, b, a).uv(1.0f, 1.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, 0.0f, 0.0f, -1.0f).endVertex();
        consumer.vertex(pose, xMax, yMax, -zOffset).color(r, g, b, a).uv(1.0f, 0.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, 0.0f, 0.0f, -1.0f).endVertex();
        consumer.vertex(pose, xMin, yMax, -zOffset).color(r, g, b, a).uv(0.0f, 0.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, 0.0f, 0.0f, -1.0f).endVertex();
    }

    private static void renderBannerClothQuad(VertexConsumer consumer, PoseStack poseStack,
                                              float xMin, float xMax, float yMin, float yMax, float z,
                                              int r, int g, int b, int a, int packedLight, int packedOverlay) {
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        consumer.vertex(pose, xMax, yMin, z).color(r, g, b, a).uv(1.0f, 1.0f)
                .overlayCoords(packedOverlay).uv2(packedLight).normal(normal, 0.0f, 0.0f, 1.0f).endVertex();
        consumer.vertex(pose, xMin, yMin, z).color(r, g, b, a).uv(0.0f, 1.0f)
                .overlayCoords(packedOverlay).uv2(packedLight).normal(normal, 0.0f, 0.0f, 1.0f).endVertex();
        consumer.vertex(pose, xMin, yMax, z).color(r, g, b, a).uv(0.0f, 0.0f)
                .overlayCoords(packedOverlay).uv2(packedLight).normal(normal, 0.0f, 0.0f, 1.0f).endVertex();
        consumer.vertex(pose, xMax, yMax, z).color(r, g, b, a).uv(1.0f, 0.0f)
                .overlayCoords(packedOverlay).uv2(packedLight).normal(normal, 0.0f, 0.0f, 1.0f).endVertex();
    }

    private static void emitQuad(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                                 float x0, float y0, float z0,
                                 float x1, float y1, float z1,
                                 float x2, float y2, float z2,
                                 float x3, float y3, float z3,
                                 float uMin, float vMax, float uMax, float vMin,
                                 float nx, float ny, float nz,
                                 int packedLight, int packedOverlay) {
        consumer.vertex(pose, x0, y0, z0).color(255, 255, 255, 255).uv(uMin, vMax)
                .overlayCoords(packedOverlay).uv2(packedLight).normal(normal, nx, ny, nz).endVertex();
        consumer.vertex(pose, x1, y1, z1).color(255, 255, 255, 255).uv(uMax, vMax)
                .overlayCoords(packedOverlay).uv2(packedLight).normal(normal, nx, ny, nz).endVertex();
        consumer.vertex(pose, x2, y2, z2).color(255, 255, 255, 255).uv(uMax, vMin)
                .overlayCoords(packedOverlay).uv2(packedLight).normal(normal, nx, ny, nz).endVertex();
        consumer.vertex(pose, x3, y3, z3).color(255, 255, 255, 255).uv(uMin, vMin)
                .overlayCoords(packedOverlay).uv2(packedLight).normal(normal, nx, ny, nz).endVertex();
    }

    @Override
    public boolean shouldRenderOffScreen(SoulwovenBannerBlockEntity blockEntity) {
        return true;
    }
}
