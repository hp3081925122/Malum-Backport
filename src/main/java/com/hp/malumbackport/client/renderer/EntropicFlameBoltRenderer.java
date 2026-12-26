package com.hp.malumbackport.client.renderer;

import com.hp.malumbackport.content.entity.EntropicFlameBoltEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.sammy.malum.client.RenderUtils;
import com.sammy.malum.client.renderer.entity.bolt.AbstractBoltEntityRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;

import java.awt.Color;

/**
 * 熵焰弹渲染器（解缚混沌投射物）：渲染三条交错旋转的炽焰与虚空拖尾。
 */
public class EntropicFlameBoltRenderer extends AbstractBoltEntityRenderer<EntropicFlameBoltEntity> {

    private static final Color PRIMARY = new Color(255, 134, 42);
    private static final Color SECONDARY = new Color(172, 34, 212);

    public EntropicFlameBoltRenderer(EntityRendererProvider.Context context) {
        super(context, PRIMARY, SECONDARY);
    }

    @Override
    public void render(EntropicFlameBoltEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferIn, int packedLightIn) {
        if (entity.spawnDelay > 0) {
            return;
        }
        float effectScalar = entity.getVisualEffectScalar();
        float alphaScalar = Mth.clamp(effectScalar * getAlphaMultiplier(), 0.0f, 1.0f);
        VFXBuilders.WorldVFXBuilder builder = VFXBuilders.createWorld().setRenderType(getTrailRenderType());
        RenderUtils.renderEntityTrail(poseStack, builder, entity.longTrailPointBuilder, entity, PRIMARY, SECONDARY, effectScalar, alphaScalar, partialTicks);
        RenderUtils.renderEntityTrail(poseStack, builder, entity.primarySpinningTrailPointBuilder, entity, PRIMARY, SECONDARY, effectScalar * 0.7f, alphaScalar, partialTicks);
        RenderUtils.renderEntityTrail(poseStack, builder, entity.secondarySpinningTrailPointBuilder, entity, SECONDARY, PRIMARY, effectScalar * 0.7f, alphaScalar, partialTicks);
        super.render(entity, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn);
    }
}
