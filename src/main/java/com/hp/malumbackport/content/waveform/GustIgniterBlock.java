package com.hp.malumbackport.content.waveform;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 阵风点火器（Gust Igniter）：接收红石信号后驱动相连风洞，或在未连接风洞时向前释放风压爆发。
 */
public class GustIgniterBlock extends AbstractGustGizmoBlock<GustIgniterBlockEntity> {

    public GustIgniterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction direction = context.getClickedFace().getOpposite();
        if (level.getBlockEntity(pos.relative(direction)) instanceof WindTunnelBlockEntity) {
            state = state.setValue(FACING, direction);
        }

        boolean powered = level.hasNeighborSignal(pos);
        level.scheduleTick(pos, this, 2);
        return state.setValue(POWERED, powered);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide) {
            boolean wasPowered = state.getValue(POWERED);
            if (wasPowered != level.hasNeighborSignal(pos)) {
                if (wasPowered) {
                    level.scheduleTick(pos, this, 4);
                } else {
                    activate(level, pos, true);
                    level.setBlock(pos, state.cycle(POWERED), 2);
                }
            }
            if (wasPowered) {
                activate(level, pos, true);
            }
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(POWERED)) {
            if (!level.hasNeighborSignal(pos)) {
                state = state.cycle(POWERED);
                level.setBlock(pos, state, 2);
            }
            activate(level, pos, state.getValue(POWERED));
        }
    }

    public static void activate(Level level, BlockPos pos, boolean powered) {
        if (!(level.getBlockEntity(pos) instanceof GustIgniterBlockEntity igniter)) {
            return;
        }
        igniter.activate(powered);
    }
}
