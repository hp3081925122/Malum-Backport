package com.hp.malumbackport.client.renderer;

import com.hp.malumbackport.content.world.ArcanaPylonBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sammy.malum.client.renderer.entity.FloatingItemEntityRenderer;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 奥术塔尖方块实体渲染器：在塔顶悬浮旋转渲染嵌入的精魂碎片与精魂星光晕染。
 */
public class ArcanaPylonRenderer implements BlockEntityRenderer<ArcanaPylonBlockEntity> {

    private final ItemRenderer itemRenderer;

    public ArcanaPylonRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(ArcanaPylonBlockEntity pylon, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = pylon.getLevel();
        if (level == null) {
            return;
        }
        ItemStack stack = pylon.inventory.getStackInSlot(0);
        MalumSpiritType spirit = pylon.getSpirit();
        if (stack.isEmpty() && spirit == null) {
            return;
        }
        float gameTime = level.getGameTime() + partialTicks;
        Vec3 offset = pylon.getCentralItemOffset();
        double bob = Math.sin(gameTime * 0.08D) * 0.08D;

        poseStack.pushPose();
        poseStack.translate(offset.x, offset.y + bob, offset.z);
        if (spirit != null) {
            FloatingItemEntityRenderer.renderSpiritGlimmer(poseStack, spirit, 0.9f + pylon.getGlowDelta() * 0.35f, partialTicks);
        }
        if (!stack.isEmpty()) {
            poseStack.mulPose(Axis.YP.rotationDegrees((gameTime * 3.0f) % 360.0f));
            poseStack.scale(0.6f, 0.6f, 0.6f);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                    poseStack, buffer, level, 0);
        }
        poseStack.popPose();
    }
}
