package com.hp.malumbackport.content.waveform;

import com.hp.malumbackport.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 波形充能器方块实体。
 */
public class WaveChargerBlockEntity extends SpiritDiodeBlockEntity {

    public WaveChargerBlockEntity(BlockEntityType<? extends WaveChargerBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public WaveChargerBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.WAVECHARGER.get(), pos, state);
    }
}
