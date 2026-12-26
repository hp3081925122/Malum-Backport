package com.hp.malumbackport.mixin.client;

import com.hp.malumbackport.content.item.TemporarilyDisabledItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 第三人称隐藏裂界锚投出后的占位物品（Soul of the Anchor）。
 */
@Mixin(ItemInHandLayer.class)
public class ItemInHandLayerMixin {

    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void malumBackport$hideDisabledInThirdPerson(LivingEntity entity, ItemStack stack,
                                                         ItemDisplayContext displayContext, HumanoidArm arm,
                                                         PoseStack poseStack, MultiBufferSource buffer,
                                                         int packedLight, CallbackInfo ci) {
        if (stack.getItem() instanceof TemporarilyDisabledItem) {
            ci.cancel();
        }
    }
}
