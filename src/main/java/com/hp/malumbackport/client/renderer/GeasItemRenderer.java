package com.hp.malumbackport.client.renderer;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.item.GeasItem;
import com.hp.malumbackport.core.system.GeasEffectType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * 誓约（Geas）物品自定义渲染器：根据 NBT 中的誓约类型动态渲染对应 37 种专属图标。
 */
public class GeasItemRenderer extends BlockEntityWithoutLevelRenderer {

    private static final ResourceLocation FALLBACK_ICON = MalumBackport.id("textures/slot/empty_geas_slot.png");
    private static GeasItemRenderer instance;

    public GeasItemRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet modelSet) {
        super(dispatcher, modelSet);
    }

    public static GeasItemRenderer getInstance() {
        if (instance == null) {
            Minecraft mc = Minecraft.getInstance();
            instance = new GeasItemRenderer(mc.getBlockEntityRenderDispatcher(), mc.getEntityModels());
        }
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        GeasEffectType type = GeasItem.getGeasType(stack);
        ResourceLocation texture = type != null ? type.getIcon() : FALLBACK_ICON;

        poseStack.pushPose();
        // 对齐标准物品单位空间 [0, 1] x [0, 1] 居中平面
        poseStack.translate(0.5D, 0.5D, 0.5D);
        int light = displayContext == ItemDisplayContext.GUI ? LightTexture.FULL_BRIGHT : packedLight;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(texture));
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        float half = 0.5f;
        // 正面
        consumer.vertex(pose, -half, -half, 0.0f).color(255, 255, 255, 255).uv(0.0f, 1.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal, 0.0f, 0.0f, 1.0f).endVertex();
        consumer.vertex(pose, half, -half, 0.0f).color(255, 255, 255, 255).uv(1.0f, 1.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal, 0.0f, 0.0f, 1.0f).endVertex();
        consumer.vertex(pose, half, half, 0.0f).color(255, 255, 255, 255).uv(1.0f, 0.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal, 0.0f, 0.0f, 1.0f).endVertex();
        consumer.vertex(pose, -half, half, 0.0f).color(255, 255, 255, 255).uv(0.0f, 0.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal, 0.0f, 0.0f, 1.0f).endVertex();

        // 背面（地面掉落物或手持转动时双面可见）
        if (displayContext != ItemDisplayContext.GUI) {
            consumer.vertex(pose, -half, half, -0.001f).color(255, 255, 255, 255).uv(0.0f, 0.0f)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal, 0.0f, 0.0f, -1.0f).endVertex();
            consumer.vertex(pose, half, half, -0.001f).color(255, 255, 255, 255).uv(1.0f, 0.0f)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal, 0.0f, 0.0f, -1.0f).endVertex();
            consumer.vertex(pose, half, -half, -0.001f).color(255, 255, 255, 255).uv(1.0f, 1.0f)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal, 0.0f, 0.0f, -1.0f).endVertex();
            consumer.vertex(pose, -half, -half, -0.001f).color(255, 255, 255, 255).uv(0.0f, 1.0f)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal, 0.0f, 0.0f, -1.0f).endVertex();
        }
        poseStack.popPose();
    }
}
