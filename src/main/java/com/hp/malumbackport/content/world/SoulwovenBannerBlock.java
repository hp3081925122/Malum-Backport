package com.hp.malumbackport.content.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.systems.block.LodestoneEntityBlock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 灵魂织锦旗帜方块：支持 2 种吊挂形态（HANGING_X/Z）与 4 种贴墙形态（MOUNTED_NORTH/SOUTH/WEST/EAST），
 * 完整还原附着面存活校验、破坏保留纹样 NBT 掉落与中键取块保留纹样。
 */
public class SoulwovenBannerBlock extends LodestoneEntityBlock<SoulwovenBannerBlockEntity> {

    public static final EnumProperty<BannerType> BANNER_TYPE = EnumProperty.create("banner_type", BannerType.class);

    private static final VoxelShape HANGING_SHAPE_X = Block.box(6.0D, 9.0D, 0.0D, 10.0D, 16.0D, 16.0D);
    private static final VoxelShape HANGING_SHAPE_Z = Block.box(0.0D, 9.0D, 6.0D, 16.0D, 16.0D, 10.0D);

    private static final VoxelShape MOUNTED_NORTH_SHAPE = Block.box(0.0D, 6.0D, 14.0D, 16.0D, 16.0D, 16.0D);
    private static final VoxelShape MOUNTED_SOUTH_SHAPE = Block.box(0.0D, 6.0D, 0.0D, 16.0D, 16.0D, 2.0D);
    private static final VoxelShape MOUNTED_WEST_SHAPE = Block.box(14.0D, 6.0D, 0.0D, 16.0D, 16.0D, 16.0D);
    private static final VoxelShape MOUNTED_EAST_SHAPE = Block.box(0.0D, 6.0D, 0.0D, 2.0D, 16.0D, 16.0D);

    public SoulwovenBannerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(BANNER_TYPE, BannerType.HANGING_Z));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BANNER_TYPE);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        // 挂杆与随风摆动的旗帜布面统一由 SoulwovenBannerRenderer 渲染
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.getBlockEntity(pos) instanceof SoulwovenBannerBlockEntity banner) {
            banner.setPattern(SoulwovenBannerPattern.readFromStack(stack));
        }
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
        ItemStack stack = super.getCloneItemStack(state, target, level, pos, player);
        if (level.getBlockEntity(pos) instanceof SoulwovenBannerBlockEntity banner) {
            banner.pattern.writeToStack(stack);
        }
        return stack;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> drops = new ArrayList<>(super.getDrops(state, builder));
        BlockEntity blockEntity = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (blockEntity instanceof SoulwovenBannerBlockEntity banner) {
            boolean foundBannerItem = false;
            for (ItemStack drop : drops) {
                if (drop.is(this.asItem())) {
                    banner.pattern.writeToStack(drop);
                    foundBannerItem = true;
                }
            }
            // 若战利品表尚未配置为空表，兜底掉落带纹样 NBT 的旗帜本体
            if (!foundBannerItem && drops.isEmpty()) {
                ServerLevel serverLevel = builder.getLevel();
                LootTable table = serverLevel.getServer().getLootData().getLootTable(this.getLootTable());
                if (table == LootTable.EMPTY) {
                    drops.add(banner.pattern.createStack(this.asItem()));
                }
            }
        }
        return drops;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState,
                                  LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        return !state.canSurvive(level, currentPos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BannerType type = state.getValue(BANNER_TYPE);
        Direction attachDirection = type.direction.getOpposite();
        return Block.canSupportCenter(level, pos.relative(attachDirection), attachDirection.getOpposite());
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter reader, BlockPos pos) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(BANNER_TYPE)) {
            case HANGING_X -> HANGING_SHAPE_X;
            case HANGING_Z -> HANGING_SHAPE_Z;
            case MOUNTED_NORTH -> MOUNTED_NORTH_SHAPE;
            case MOUNTED_SOUTH -> MOUNTED_SOUTH_SHAPE;
            case MOUNTED_WEST -> MOUNTED_WEST_SHAPE;
            case MOUNTED_EAST -> MOUNTED_EAST_SHAPE;
        };
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clickedFace = context.getClickedFace();
        if (clickedFace == Direction.DOWN) {
            BannerType hanging = context.getHorizontalDirection().getAxis() == Direction.Axis.X
                    ? BannerType.HANGING_X
                    : BannerType.HANGING_Z;
            BlockState candidate = defaultBlockState().setValue(BANNER_TYPE, hanging);
            return candidate.canSurvive(context.getLevel(), context.getClickedPos()) ? candidate : null;
        }
        if (clickedFace.getAxis().isHorizontal()) {
            BannerType mounted = BannerType.fromHorizontalDirection(clickedFace);
            if (mounted != null) {
                BlockState candidate = defaultBlockState().setValue(BANNER_TYPE, mounted);
                return candidate.canSurvive(context.getLevel(), context.getClickedPos()) ? candidate : null;
            }
        }
        return null;
    }

    /**
     * 灵魂织锦旗帜的 6 种挂放形态枚举。
     */
    public enum BannerType implements StringRepresentable {
        HANGING_X(Direction.DOWN),
        HANGING_Z(Direction.DOWN),
        MOUNTED_NORTH(Direction.NORTH),
        MOUNTED_SOUTH(Direction.SOUTH),
        MOUNTED_WEST(Direction.WEST),
        MOUNTED_EAST(Direction.EAST);

        private static final Map<Direction, BannerType> DIRECTION_MAP = Arrays.stream(values())
                .filter(type -> type.direction.getAxis().isHorizontal())
                .collect(Collectors.toMap(type -> type.direction, type -> type));

        public final Direction direction;
        private final String serializedName;

        BannerType(Direction direction) {
            this.direction = direction;
            this.serializedName = name().toLowerCase(Locale.ROOT);
        }

        @Nullable
        public static BannerType fromHorizontalDirection(Direction direction) {
            return DIRECTION_MAP.get(direction);
        }

        @Override
        public @NotNull String getSerializedName() {
            return serializedName;
        }
    }
}
