package com.hp.malumbackport.content.waveform;

import com.sammy.malum.common.block.curiosities.totem.TotemBaseBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * 波形图腾底座方块（符文木/魂木共用）：在原版图腾底座基础上增加 POWERED 状态，由红石上升沿精准触发图腾仪式。
 */
public class WaveformTotemBaseBlock<T extends WaveformTotemBaseBlockEntity> extends TotemBaseBlock<T> {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public WaveformTotemBaseBlock(Properties properties, boolean corrupted) {
        super(properties, corrupted);
        this.registerDefaultState(this.defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (level instanceof ServerLevel serverLevel) {
            boolean wasPowered = state.getValue(POWERED);
            if (wasPowered != level.hasNeighborSignal(pos)) {
                if (wasPowered) {
                    level.scheduleTick(pos, this, 4);
                } else {
                    level.setBlock(pos, state.cycle(POWERED), 2);
                    if (level.getBlockEntity(pos) instanceof WaveformTotemBaseBlockEntity totemBase) {
                        if (totemBase.canTriggerRite()) {
                            totemBase.triggerRite(serverLevel);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(POWERED) && !level.hasNeighborSignal(pos)) {
            level.setBlock(pos, state.cycle(POWERED), 2);
        }
    }
}
