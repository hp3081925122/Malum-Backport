package com.hp.malumbackport.content.waveform;

import com.hp.malumbackport.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 波形储存器（Wavebanker）：输入上升或保持时固定 4 tick 响应，输入下降时按调谐周期延迟释放信号。
 */
public class WaveBankerBlock extends SpiritDiodeBlock<WaveBankerBlockEntity> {

    public WaveBankerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean processUpdate(Level level, BlockPos pos, BlockState state, WaveBankerBlockEntity diode, int cachedSignal, int liveSignal) {
        int previousSignal = diode.outputSignal;
        diode.outputSignal = cachedSignal;
        SoundEvent sound = previousSignal > diode.outputSignal
                ? ModSounds.WAVEBANKER_RELEASES.get()
                : ModSounds.WAVEBANKER_STORES.get();
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0f, 1.0f);
        updateState(level, pos, state, diode);
        return diode.outputSignal > 0 && liveSignal == 0;
    }

    @Override
    public boolean shouldUpdateWhenNeighborChanged(Level level, BlockPos pos, BlockState state, WaveBankerBlockEntity diode, int liveSignal) {
        return liveSignal != diode.outputSignal;
    }

    @Override
    public int redstoneTicksUntilUpdate(Level level, BlockPos pos, BlockState state, WaveBankerBlockEntity diode, int cachedSignal, int liveSignal) {
        if (liveSignal >= diode.outputSignal) {
            return 4;
        }
        return super.redstoneTicksUntilUpdate(level, pos, state, diode, cachedSignal, liveSignal);
    }
}
