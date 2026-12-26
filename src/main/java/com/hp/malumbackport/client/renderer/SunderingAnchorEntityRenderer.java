package com.hp.malumbackport.client.renderer;

import com.hp.malumbackport.content.entity.SunderingAnchorProjectileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sammy.malum.client.RenderUtils;
import com.sammy.malum.registry.client.MalumRenderTypeTokens;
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
 * 裂界锚投射物渲染器：渲染高速旋转的裂界锚本体与双层深红/异界拖尾。
 */
public class SunderingAnchorEntityRenderer extends EntityRenderer<SunderingAnchorProjectileEntity> {

    private static final Color PRIMARY_COLOR = new Color(238, 68, 120);
    private static final Color SECONDARY_COLOR = new Color(98, 22, 168);

    private final ItemRenderer itemRenderer;

    public SunderingAnchorEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        this.shadowRadius = 0.0f;
        this.shadowStrength = 0.0f;
    }

    @Override
    public void render(SunderingAnchorProjectileEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        var renderType = LodestoneRenderTypeRegistry.ADDITIVE_ROUNDED_TEXTURE_TRIANGLE.applyAndCache(MalumRenderTypeTokens.CONCENTRATED_TRAIL);
        var builder = VFXBuilders.createWorld().setRenderType(renderType);
        RenderUtils.renderEntityTrail(poseStack, builder, entity.trailPointBuilder, entity, PRIMARY_COLOR, SECONDARY_COLOR, 0.85f, 0.9f, partialTicks);
        RenderUtils.renderEntityTrail(poseStack, builder, entity.spinningTrailPointBuilder, entity, SECONDARY_COLOR, PRIMARY_COLOR, 0.55f, 0.75f, partialTicks);

        ItemStack stack = entity.getItem();
        if (!stack.isEmpty()) {
            poseStack.pushPose();
            float spin = (entity.tickCount + partialTicks) * 42.0f;
            poseStack.translate(0.0D, 0.2D, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(entity.getYRot() + 90.0f));
            poseStack.mulPose(Axis.ZP.rotationDegrees(spin));
            poseStack.scale(1.35f, 1.35f, 1.35f);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY,
                    poseStack, buffer, entity.level(), entity.getId());
            poseStack.popPose();
        }
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(SunderingAnchorProjectileEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
