package com.hp.malumbackport.content.waveform;

import com.hp.malumbackport.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 波形发生器（Wavemaker）：持续循环振荡脉冲，按调谐周期输出反相脉冲（高电平固定维持 8 tick）。
 */
public class WaveMakerBlock extends SpiritDiodeBlock<WaveMakerBlockEntity> {

    public WaveMakerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (oldState.getBlock().equals(this)) {
            return;
        }
        level.scheduleTick(pos, this, 20);
    }

    @Override
    public int redstoneTicksUntilUpdate(Level level, BlockPos pos, BlockState state, WaveMakerBlockEntity diode, int cachedSignal, int liveSignal) {
        return diode.inverted ? 8 : super.redstoneTicksUntilUpdate(level, pos, state, diode, cachedSignal, liveSignal);
    }

    @Override
    public boolean processUpdate(Level level, BlockPos pos, BlockState state, WaveMakerBlockEntity diode, int cachedSignal, int liveSignal) {
        diode.outputSignal = liveSignal;

        if (!diode.inverted) {
            level.playSound(null, pos, ModSounds.WAVEMAKER_PULSES.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
        }
        diode.inverted = !diode.inverted;

        updateState(level, pos, state, diode);
        return true;
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        // 发生器在自身的循环计划刻中轮询输入信号，无需在邻接更新时额外调度
    }

    @Override
    public boolean shouldUpdateWhenNeighborChanged(Level level, BlockPos pos, BlockState state, WaveMakerBlockEntity diode, int liveSignal) {
        return false;
    }
}
