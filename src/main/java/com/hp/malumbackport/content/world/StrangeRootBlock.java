package com.hp.malumbackport.content.world;

import com.hp.malumbackport.registry.ModTags;
import com.sammy.malum.registry.common.block.BlockRegistry;
import com.sammy.malum.registry.common.block.BlockTagRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 奇异根方块：瘢石与腐化地表植被，支持放置于腐化土、草方块、瘢石及 BLIGHT_PLACEABLE_ON 标签方块。
 */
public class StrangeRootBlock extends BushBlock {

    protected static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 10.0D, 12.0D);

    public StrangeRootBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        if (state.is(ModTags.Blocks.BLIGHT_PLACEABLE_ON)
                || state.is(BlockTagRegistry.BLIGHTED_BLOCKS)
                || state.is(BlockRegistry.BLIGHTED_EARTH.get())
                || state.is(BlockRegistry.BLIGHTED_SOIL.get())
                || state.is(Blocks.GRASS_BLOCK)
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
