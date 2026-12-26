package com.hp.malumbackport.mixin.malum;

import com.hp.malumbackport.content.item.CurioRisingEdgeRing;
import com.sammy.malum.common.enchantment.scythe.AscensionEnchantment;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 挂接镰刀升腾附魔，触发升腾锋刃之戒的无破坏风压爆发与高跃效果。
 */
@Mixin(value = AscensionEnchantment.class, remap = false)
public class AscensionEnchantmentMixin {

    @Inject(method = "triggerAscension", at = @At("TAIL"))
    private static void malumBackport$onAscensionTrigger(Level level, Player player, InteractionHand hand, ItemStack scythe, CallbackInfo ci) {
        CurioRisingEdgeRing.triggerRisingEdge(player, player);
    }
}
