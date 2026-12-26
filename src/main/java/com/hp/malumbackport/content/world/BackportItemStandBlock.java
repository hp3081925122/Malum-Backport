package com.hp.malumbackport.content.world;

import com.sammy.malum.common.block.storage.stand.ItemStandBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * 附属物品展示架方块子类：
 * 修正 1.20.1 原版 ItemStandBlock 默认状态遗漏 WATERLOGGED=false 导致放置或 setblock 默认含水喷水的问题。
 */
public class BackportItemStandBlock extends ItemStandBlock<BackportStorageBlockEntities.Stand> {

    public BackportItemStandBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(BlockStateProperties.FACING, Direction.NORTH)
                .setValue(WATERLOGGED, false));
    }
}
