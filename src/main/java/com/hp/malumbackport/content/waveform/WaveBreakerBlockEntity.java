package com.hp.malumbackport.content.waveform;

import com.hp.malumbackport.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 波形断路器方块实体：额外持久化待输出缓冲信号 pendingSignal。
 */
public class WaveBreakerBlockEntity extends SpiritDiodeBlockEntity {

    public int pendingSignal;

    public WaveBreakerBlockEntity(BlockEntityType<? extends WaveBreakerBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public WaveBreakerBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.WAVEBREAKER.get(), pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("pending", pendingSignal);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        pendingSignal = tag.getInt("pending");
    }
}
