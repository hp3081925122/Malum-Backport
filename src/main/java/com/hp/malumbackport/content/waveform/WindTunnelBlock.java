package com.hp.malumbackport.content.waveform;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * 风洞方块（Wind Tunnel）：支持相邻同向风洞无缝合并（UP/DOWN/LEFT/RIGHT），由阵风点火器统一驱动。
 */
public class WindTunnelBlock extends AbstractGustGizmoBlock<WindTunnelBlockEntity> {

    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");

    public WindTunnelBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(UP, false)
                .setValue(DOWN, false)
                .setValue(LEFT, false)
                .setValue(RIGHT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UP, DOWN, LEFT, RIGHT);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction direction = context.getClickedFace().getOpposite();
        if (level.getBlockEntity(pos.relative(direction)) instanceof WindTunnelBlockEntity tunnel) {
            state = state.setValue(FACING, tunnel.getBlockState().getValue(FACING));
        }
        return updateOcclusion(level, state, pos);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        Direction direction = directionFromDelta(fromPos.getX() - pos.getX(), fromPos.getY() - pos.getY(), fromPos.getZ() - pos.getZ());
        if (direction != null) {
            BlockState updated = updateOcclusion(level, state, pos);
            if (!updated.equals(state)) {
                level.setBlock(pos, updated, 3);
            }
        }
    }

    private static @Nullable Direction directionFromDelta(int dx, int dy, int dz) {
        if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) != 1) {
            return null;
        }
        for (Direction dir : Direction.values()) {
            if (dir.getStepX() == dx && dir.getStepY() == dy && dir.getStepZ() == dz) {
                return dir;
            }
        }
        return null;
    }

    public BlockState updateOcclusion(Level level, BlockState state, BlockPos pos) {
        Direction[] toCheck = getRelevantFaces(state);
        for (int i = 0; i < toCheck.length; i++) {
            Direction direction = toCheck[i];
            BooleanProperty property = getDirectionProperty(i);
            BlockPos relative = pos.relative(direction);
            BlockState neighborState = level.getBlockState(relative);
            boolean isValidNeighbor = neighborState.getBlock() instanceof WindTunnelBlock
                    && neighborState.getValue(FACING).equals(state.getValue(FACING));
            state = state.setValue(property, isValidNeighbor);
            if (!isValidNeighbor) {
                continue;
            }
            if (!state.getValue(POWERED) && neighborState.getValue(POWERED)) {
                if (level.getBlockEntity(relative) instanceof WindTunnelBlockEntity neighborTunnel) {
                    Optional<GustIgniterBlockEntity> optional = neighborTunnel.getIgniter();
                    if (optional.isPresent()) {
                        GustIgniterBlockEntity igniter = optional.get();
                        state = state.setValue(POWERED, true);
                        level.scheduleTick(igniter.getBlockPos(), igniter.getBlockState().getBlock(), 1);
                    }
                }
            }
        }
        return state;
    }

    public static boolean isActive(BlockState state) {
        if (!(state.getBlock() instanceof AbstractGustGizmoBlock<?>)) {
            return false;
        }
        return state.getValue(POWERED) && !state.getValue(OPEN);
    }

    public static Direction[] getRelevantFaces(BlockState state) {
        Direction[] toCheck = new Direction[4];
        Direction facing = state.getValue(FACING);
        if (facing.getAxis().isHorizontal()) {
            toCheck[2] = Direction.UP;
            toCheck[0] = Direction.DOWN;
            toCheck[1] = facing.getClockWise();
            toCheck[3] = facing.getCounterClockWise();
        } else {
            for (int i = 0; i < 4; i++) {
                toCheck[i] = Direction.from2DDataValue(i);
            }
            if (facing.equals(Direction.DOWN)) {
                toCheck[1] = toCheck[1].getOpposite();
                toCheck[3] = toCheck[3].getOpposite();
            }
        }
        return toCheck;
    }

    public static BooleanProperty getDirectionProperty(int direction) {
        return switch (direction) {
            case 2 -> UP;
            case 0 -> DOWN;
            case 1 -> LEFT;
            case 3 -> RIGHT;
            default -> throw new IllegalStateException("非法方向索引: " + direction);
        };
    }
}
