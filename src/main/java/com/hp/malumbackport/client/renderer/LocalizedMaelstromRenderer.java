package com.hp.malumbackport.client.renderer;

import com.hp.malumbackport.content.entity.LocalizedMaelstromEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sammy.malum.client.RenderUtils;
import com.sammy.malum.registry.client.MalumRenderTypeTokens;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypeRegistry;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;

import java.awt.Color;

/**
 * 局部漩涡实体渲染器（呼啸漩涡之戒）：渲染高速水平旋转的镰刀幻影与双风旋拖尾。
 */
public class LocalizedMaelstromRenderer extends EntityRenderer<LocalizedMaelstromEntity> {

    private final ItemRenderer itemRenderer;

    public LocalizedMaelstromRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        this.shadowRadius = 0.0f;
        this.shadowStrength = 0.0f;
    }

    @Override
    public void render(LocalizedMaelstromEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        Color c1 = SpiritTypeRegistry.AERIAL_SPIRIT.getPrimaryColor();
        Color c2 = SpiritTypeRegistry.AERIAL_SPIRIT.getSecondaryColor();
        var renderType = LodestoneRenderTypeRegistry.ADDITIVE_ROUNDED_TEXTURE_TRIANGLE.applyAndCache(MalumRenderTypeTokens.CONCENTRATED_TRAIL);
        var builder = VFXBuilders.createWorld().setRenderType(renderType);
        RenderUtils.renderEntityTrail(poseStack, builder, entity.theFormer, entity, c1, c2, 0.8f, 0.85f, partialTicks);
        RenderUtils.renderEntityTrail(poseStack, builder, entity.theLatter, entity, c2, c1, 0.8f, 0.85f, partialTicks);

        ItemStack stack = entity.getItem();
        if (!stack.isEmpty()) {
            poseStack.pushPose();
            float spin = (entity.age + partialTicks) * 55.0f;
            poseStack.translate(0.0D, 0.35D, 0.0D);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
            poseStack.mulPose(Axis.ZP.rotationDegrees(spin));
            poseStack.scale(1.65f, 1.65f, 1.65f);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY,
                    poseStack, buffer, entity.level(), entity.getId());
            poseStack.popPose();
        }
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(LocalizedMaelstromEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
