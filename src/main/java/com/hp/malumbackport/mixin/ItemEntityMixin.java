package com.hp.malumbackport.mixin;

import com.hp.malumbackport.capability.ModCapabilities;
import com.hp.malumbackport.client.vfx.BackportVfxHandler;
import com.hp.malumbackport.core.system.AvariceHandler;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 监听掉落物拾取后叠层贪欲效果，并在客户端为带贪欲标记的掉落物渲染金色微光。
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {

    @Shadow
    public abstract ItemStack getItem();

    @Unique
    private int malumBackport$countBeforeTouch;

    @Inject(method = "playerTouch", at = @At("HEAD"))
    private void malumBackport$recordCountBeforePickup(Player player, CallbackInfo ci) {
        ItemEntity self = (ItemEntity) (Object) this;
        if (!self.level().isClientSide) {
            this.malumBackport$countBeforeTouch = this.getItem().getCount();
        }
    }

    @Inject(method = "playerTouch", at = @At("RETURN"))
    private void malumBackport$afterPlayerTouch(Player player, CallbackInfo ci) {
        ItemEntity self = (ItemEntity) (Object) this;
        if (!self.level().isClientSide && this.malumBackport$countBeforeTouch > 0) {
            int afterCount = self.isRemoved() ? 0 : this.getItem().getCount();
            int picked = this.malumBackport$countBeforeTouch - afterCount;
            this.malumBackport$countBeforeTouch = 0;
            if (picked > 0) {
                AvariceHandler.onItemPickedUp(player, self, picked);
            }
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void malumBackport$clientAvariceSparkle(CallbackInfo ci) {
        ItemEntity self = (ItemEntity) (Object) this;
        if (self.level().isClientSide) {
            ModCapabilities.getAvariceMark(self).ifPresent(cap -> {
                if (cap.hasAvariceMark()) {
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                            BackportVfxHandler.spawnAvariceItemParticle(self.level(), self.position()));
                }
            });
        }
    }
}
