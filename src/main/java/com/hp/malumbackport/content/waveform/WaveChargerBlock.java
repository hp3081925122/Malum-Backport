package com.hp.malumbackport.content.waveform;

import com.hp.malumbackport.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 波形充能器（Wavecharger）：按设定周期每次 ±1 逐步逼近输入红石信号强度。
 */
public class WaveChargerBlock extends SpiritDiodeBlock<WaveChargerBlockEntity> {

    public WaveChargerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean processUpdate(Level level, BlockPos pos, BlockState state, WaveChargerBlockEntity diode, int cachedSignal, int liveSignal) {
        int startingSignal = diode.outputSignal;
        if (startingSignal > liveSignal) {
            diode.outputSignal--;
            level.playSound(null, pos, ModSounds.WAVECHARGER_RELEASES.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
        } else if (startingSignal < liveSignal) {
            diode.outputSignal++;
            level.playSound(null, pos, ModSounds.WAVECHARGER_CHARGES.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
        } else {
            return false;
        }

        updateState(level, pos, state, diode);
        return diode.outputSignal != liveSignal;
    }

    @Override
    public boolean shouldUpdateWhenNeighborChanged(Level level, BlockPos pos, BlockState state, WaveChargerBlockEntity diode, int liveSignal) {
        return liveSignal != diode.outputSignal;
    }
}
