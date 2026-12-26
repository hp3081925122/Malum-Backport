package com.hp.malumbackport.content.world;

import com.hp.malumbackport.registry.ModBlockEntities;
import com.sammy.malum.common.block.storage.pedestal.ItemPedestalBlockEntity;
import com.sammy.malum.common.block.storage.stand.ItemStandBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 附属镀金符文木/华丽魂木物品底座与展示架的方块实体子类。
 * 直接继承 1.20.1 Malum 基类，保证原版精魂祭坛自动识别并与原版渲染器无缝兼容。
 */
public final class BackportStorageBlockEntities {

    private BackportStorageBlockEntities() {
    }

    public static class Pedestal extends ItemPedestalBlockEntity {
        public Pedestal(BlockPos pos, BlockState state) {
            super(ModBlockEntities.BACKPORT_ITEM_PEDESTAL.get(), pos, state);
        }
    }

    public static class Stand extends ItemStandBlockEntity {
        public Stand(BlockPos pos, BlockState state) {
            super(ModBlockEntities.BACKPORT_ITEM_STAND.get(), pos, state);
        }
    }
}
