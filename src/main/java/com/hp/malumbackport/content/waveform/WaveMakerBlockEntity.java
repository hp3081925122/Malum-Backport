package com.hp.malumbackport.content.waveform;

import com.hp.malumbackport.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 波形发生器方块实体：维护振荡反相标志 inverted，输出 inverted ? 15 - raw : raw。
 */
public class WaveMakerBlockEntity extends SpiritDiodeBlockEntity {

    public boolean inverted;

    public WaveMakerBlockEntity(BlockEntityType<? extends WaveMakerBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public WaveMakerBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.WAVEMAKER.get(), pos, state);
    }

    @Override
    public void updateAnimation(ServerLevel serverLevel, BlockPos pos, int inputSignal) {
        if (getOutputSignal() == inputSignal) {
            return;
        }
        super.updateAnimation(serverLevel, pos, inputSignal);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("inverted", inverted);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        inverted = tag.getBoolean("inverted");
    }

    @Override
    public int getOutputSignal() {
        int rawSignal = super.getOutputSignal();
        return inverted ? 15 - rawSignal : rawSignal;
    }
}
