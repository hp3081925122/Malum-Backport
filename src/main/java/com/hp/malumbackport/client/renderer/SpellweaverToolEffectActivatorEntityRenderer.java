package com.hp.malumbackport.client.renderer;

import com.hp.malumbackport.content.entity.SpellweaverToolEffectActivatorEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.sammy.malum.client.RenderUtils;
import com.sammy.malum.client.SpiritBasedWorldVFXBuilder;
import com.sammy.malum.client.renderer.entity.FloatingItemEntityRenderer;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.client.MalumRenderTypeTokens;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypeRegistry;

/**
 * 织咒采集精魂体渲染器：渲染精魂星光核心与拖尾光带。
 */
public class SpellweaverToolEffectActivatorEntityRenderer extends EntityRenderer<SpellweaverToolEffectActivatorEntity> {

    public SpellweaverToolEffectActivatorEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0f;
        this.shadowStrength = 0.0f;
    }

    @Override
    public void render(SpellweaverToolEffectActivatorEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        MalumSpiritType spirit = entity.getSpiritType();
        if (spirit == null) {
            spirit = SpiritTypeRegistry.ARCANE_SPIRIT;
        }
        var renderType = LodestoneRenderTypeRegistry.ADDITIVE_ROUNDED_TEXTURE_TRIANGLE.applyAndCache(MalumRenderTypeTokens.CONCENTRATED_TRAIL);
        var builder = SpiritBasedWorldVFXBuilder.create(spirit).setRenderType(renderType);
        RenderUtils.renderEntityTrail(poseStack, builder, entity.trail, entity, spirit.getPrimaryColor(), spirit.getSecondaryColor(), 0.7f, partialTicks);

        poseStack.pushPose();
        poseStack.translate(0.0D, entity.getYOffset(partialTicks), 0.0D);
        FloatingItemEntityRenderer.renderSpiritGlimmer(poseStack, spirit, entity.isReturning() ? 1.2f : 0.9f, partialTicks);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(SpellweaverToolEffectActivatorEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
