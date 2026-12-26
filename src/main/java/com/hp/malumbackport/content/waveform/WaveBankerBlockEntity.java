package com.hp.malumbackport.content.waveform;

import com.hp.malumbackport.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 波形储存器方块实体。
 */
public class WaveBankerBlockEntity extends SpiritDiodeBlockEntity {

    public WaveBankerBlockEntity(BlockEntityType<? extends WaveBankerBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public WaveBankerBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.WAVEBANKER.get(), pos, state);
    }
}
