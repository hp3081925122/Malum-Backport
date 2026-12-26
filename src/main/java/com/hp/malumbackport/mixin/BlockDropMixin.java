package com.hp.malumbackport.mixin;

import com.hp.malumbackport.core.system.AvariceHandler;
import com.hp.malumbackport.core.system.BlockDropCapture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

/**
 * 拦截方块掉落生成：支撑织咒精魂体截获掉落物以及贪欲系统标记矿藏掉落物。
 */
@Mixin(Block.class)
public class BlockDropMixin {

    @Unique
    private static final ThreadLocal<Boolean> MALUM_BACKPORT_AVARICE_STARTED = ThreadLocal.withInitial(() -> false);

    @Inject(
            method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;Z)V",
            at = @At("HEAD"),
            remap = false
    )
    private static void malumBackport$onDropResourcesHead(BlockState state, Level level, BlockPos pos,
                                                          BlockEntity blockEntity, Entity entity, ItemStack tool,
                                                          boolean dropXp, CallbackInfo ci) {
        if (!level.isClientSide) {
            boolean started = AvariceHandler.onDropResourcesStart(entity);
            if (started) {
                MALUM_BACKPORT_AVARICE_STARTED.set(true);
            }
        }
    }

    @Inject(
            method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;Z)V",
            at = @At("RETURN"),
            remap = false
    )
    private static void malumBackport$onDropResourcesReturn(BlockState state, Level level, BlockPos pos,
                                                            BlockEntity blockEntity, Entity entity, ItemStack tool,
                                                            boolean dropXp, CallbackInfo ci) {
        if (MALUM_BACKPORT_AVARICE_STARTED.get()) {
            MALUM_BACKPORT_AVARICE_STARTED.remove();
            AvariceHandler.onDropResourcesEnd(true);
        }
    }

    @Inject(
            method = "popResource(Lnet/minecraft/world/level/Level;Ljava/util/function/Supplier;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void malumBackport$captureSpellweaverDrop(Level level, Supplier<ItemEntity> itemEntitySupplier,
                                                             ItemStack stack, CallbackInfo ci) {
        if (!level.isClientSide && BlockDropCapture.tryCaptureForSpellweaver(stack)) {
            ci.cancel();
        }
    }

    @ModifyVariable(
            method = "popResource(Lnet/minecraft/world/level/Level;Ljava/util/function/Supplier;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/item/ItemEntity;setDefaultPickUpDelay()V"
            ),
            ordinal = 0
    )
    private static ItemEntity malumBackport$markSpawnedItem(ItemEntity itemEntity) {
        if (itemEntity != null && !itemEntity.level().isClientSide) {
            AvariceHandler.onItemSpawned(itemEntity);
        }
        return itemEntity;
    }
}
