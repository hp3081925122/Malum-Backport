package com.hp.malumbackport.content.waveform;

import com.hp.malumbackport.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 波形断路器（Wavebreaker）：接收非零信号时先暂存至 pendingSignal 并延迟调谐周期再输出，归零固定延迟 4 tick。
 */
public class WaveBreakerBlock extends SpiritDiodeBlock<WaveBreakerBlockEntity> {

    public WaveBreakerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean processUpdate(Level level, BlockPos pos, BlockState state, WaveBreakerBlockEntity diode, int cachedSignal, int liveSignal) {
        if (diode.outputSignal == diode.pendingSignal) {
            if (cachedSignal != diode.pendingSignal) {
                diode.pendingSignal = cachedSignal;
                diode.setChanged();
                return true;
            }
            return false;
        }
        diode.outputSignal = diode.pendingSignal;

        SoundEvent sound = diode.pendingSignal == 0
                ? ModSounds.WAVEBREAKER_RELEASES.get()
                : ModSounds.WAVEBREAKER_STORES.get();
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0f, 1.0f);
        updateState(level, pos, state, diode);
        return cachedSignal != diode.outputSignal;
    }

    @Override
    public int redstoneTicksUntilUpdate(Level level, BlockPos pos, BlockState state, WaveBreakerBlockEntity diode, int cachedSignal, int liveSignal) {
        if (liveSignal == 0) {
            return 4;
        }
        return super.redstoneTicksUntilUpdate(level, pos, state, diode, cachedSignal, liveSignal);
    }

    @Override
    public boolean shouldUpdateWhenNeighborChanged(Level level, BlockPos pos, BlockState state, WaveBreakerBlockEntity diode, int liveSignal) {
        return liveSignal != diode.pendingSignal;
    }
}
