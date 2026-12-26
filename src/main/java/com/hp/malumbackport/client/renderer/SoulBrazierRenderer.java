package com.hp.malumbackport.client.renderer;

import com.hp.malumbackport.content.brazier.SoulBrazierBlockEntity;
import com.hp.malumbackport.core.system.GeasEffectType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.sammy.malum.client.renderer.entity.FloatingItemEntityRenderer;
import com.sammy.malum.common.item.spirit.SpiritShardItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import team.lodestar.lodestone.systems.blockentity.LodestoneBlockEntityInventory;
import team.lodestar.lodestone.systems.easing.Easing;

/**
 * 魂缚火盆方块实体渲染器：渲染主料、环绕副料、精魂微光以及仪式激活时悬浮上方的誓约图标公告板。
 */
public class SoulBrazierRenderer implements BlockEntityRenderer<SoulBrazierBlockEntity> {

    private final ItemRenderer itemRenderer;

    public SoulBrazierRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(SoulBrazierBlockEntity brazier, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = brazier.getLevel();
        if (level == null) {
            return;
        }
        float gameTime = level.getGameTime() + partialTicks;
        float spinMultiplier = 1.0f + brazier.getSpinUp(Easing.SINE_IN_OUT) * 4.0f;

        // 1. 渲染主槽物品（槽 0）
        LodestoneBlockEntityInventory inv = brazier.inventory;
        ItemStack mainStack = inv.getStackInSlot(0);
        if (!mainStack.isEmpty()) {
            poseStack.pushPose();
            Vec3 base = SoulBrazierBlockEntity.BRAZIER_ITEM_OFFSET;
            double bob = Math.sin(gameTime * 0.08D) * 0.06D;
            poseStack.translate(base.x, base.y + bob, base.z);
            poseStack.mulPose(Axis.YP.rotationDegrees((gameTime * 2.5f * spinMultiplier) % 360.0f));
            poseStack.scale(0.65f, 0.65f, 0.65f);
            itemRenderer.renderStatic(mainStack, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY,
                    poseStack, buffer, level, 0);
            poseStack.popPose();
        }

        // 2. 渲染副槽环绕物品（槽 1~8）
        for (int i = 1; i < inv.slotCount; i++) {
            ItemStack extra = inv.getStackInSlot(i);
            if (extra.isEmpty()) {
                continue;
            }
            poseStack.pushPose();
            Vec3 offset = brazier.getExtrasOffset(i - 1, partialTicks);
            poseStack.translate(offset.x, offset.y, offset.z);
            poseStack.mulPose(Axis.YP.rotationDegrees((gameTime * 3.0f * spinMultiplier + i * 40.0f) % 360.0f));
            poseStack.scale(0.45f, 0.45f, 0.45f);
            itemRenderer.renderStatic(extra, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY,
                    poseStack, buffer, level, i);
            poseStack.popPose();
        }

        // 3. 渲染精魂容器中的精魂及星光晕染
        LodestoneBlockEntityInventory spiritInv = brazier.spiritInventory;
        for (int i = 0; i < spiritInv.slotCount; i++) {
            ItemStack spiritStack = spiritInv.getStackInSlot(i);
            if (spiritStack.isEmpty()) {
                continue;
            }
            poseStack.pushPose();
            Vec3 offset = brazier.getSpiritOffset(i, partialTicks);
            poseStack.translate(offset.x, offset.y, offset.z);
            if (spiritStack.getItem() instanceof SpiritShardItem shardItem) {
                FloatingItemEntityRenderer.renderSpiritGlimmer(poseStack, shardItem.type, 0.85f, partialTicks);
            }
            poseStack.mulPose(Axis.YP.rotationDegrees((gameTime * 4.0f * spinMultiplier + i * 60.0f) % 360.0f));
            poseStack.scale(0.48f, 0.48f, 0.48f);
            itemRenderer.renderStatic(spiritStack, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                    poseStack, buffer, level, 100 + i);
            poseStack.popPose();
        }

        // 4. 匹配到誓约配方时，在火盆上方悬浮渲染誓约图标公告板
        if (brazier.recipe != null && brazier.recipe.result != null) {
            GeasEffectType geasType = brazier.recipe.result;
            float alpha = brazier.isActive() ? 0.95f : 0.65f;
            float size = brazier.isActive() ? 0.55f + brazier.getSpinUp(Easing.SINE_OUT) * 0.2f : 0.42f;
            Vec3 iconOffset = SoulBrazierBlockEntity.BRAZIER_GEAS_ICON_OFFSET;
            double floatY = Math.sin(gameTime * 0.06D) * 0.12D;

            poseStack.pushPose();
            poseStack.translate(iconOffset.x, iconOffset.y + floatY, iconOffset.z);
            poseStack.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0f));

            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(geasType.getIcon()));
            Matrix4f pose = poseStack.last().pose();
            Matrix3f normal = poseStack.last().normal();
            int a = (int) (alpha * 255.0f);

            consumer.vertex(pose, -size, -size, 0.0f).color(255, 255, 255, a).uv(0.0f, 1.0f)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, 0.0f, 0.0f, 1.0f).endVertex();
            consumer.vertex(pose, size, -size, 0.0f).color(255, 255, 255, a).uv(1.0f, 1.0f)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, 0.0f, 0.0f, 1.0f).endVertex();
            consumer.vertex(pose, size, size, 0.0f).color(255, 255, 255, a).uv(1.0f, 0.0f)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, 0.0f, 0.0f, 1.0f).endVertex();
            consumer.vertex(pose, -size, size, 0.0f).color(255, 255, 255, a).uv(0.0f, 0.0f)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(normal, 0.0f, 0.0f, 1.0f).endVertex();
            poseStack.popPose();
        }
    }

    @Override
    public boolean shouldRenderOffScreen(SoulBrazierBlockEntity blockEntity) {
        return true;
    }
}
