package com.hp.malumbackport.content.world;

import com.hp.malumbackport.registry.ModTags;
import com.sammy.malum.common.block.blight.BlightedSoilBlock;
import com.sammy.malum.registry.common.block.BlockRegistry;
import com.sammy.malum.registry.common.block.BlockTagRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.IForgeShearable;

/**
 * 腐化植物方块（用于腐化珍珠草 blightpearl 与腐化根 blightroot）：
 * 完整还原 1.8.2 BlightedPlantBlock，支持剪刀采集与向下层腐化土传导骨粉催熟。
 */
public class BlightPlantBlock extends BushBlock implements BonemealableBlock, IForgeShearable {

    protected static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 10.0D, 12.0D);

    public BlightPlantBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        return belowState.getBlock() instanceof BlightedSoilBlock blightedSoil
                && blightedSoil.isBonemealSuccess(level, random, belowPos, belowState);
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        if (belowState.getBlock() instanceof BlightedSoilBlock blightedSoil) {
            blightedSoil.performBonemeal(level, random, belowPos, belowState);
        }
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        if (state.is(ModTags.Blocks.BLIGHT_PLACEABLE_ON)
                || state.is(BlockTagRegistry.BLIGHTED_BLOCKS)
                || state.is(BlockRegistry.BLIGHTED_EARTH.get())
                || state.is(BlockRegistry.BLIGHTED_SOIL.get())
                || state.getBlock() instanceof ScarstoneBlock) {
            return true;
        }
        return super.mayPlaceOn(state, level, pos);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Vec3 offset = state.getOffset(level, pos);
        return SHAPE.move(offset.x, offset.y, offset.z);
    }
}
