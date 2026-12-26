package com.hp.malumbackport.mixin.client;

import com.hp.malumbackport.content.item.TemporarilyDisabledItem;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 第一人称隐藏裂界锚投出后的占位物品（Soul of the Anchor）。
 */
@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {

    @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), index = 6, argsOnly = true)
    private ItemStack malumBackport$hideDisabledInFirstPerson(ItemStack stack) {
        if (stack.getItem() instanceof TemporarilyDisabledItem) {
            return ItemStack.EMPTY;
        }
        return stack;
    }
}
