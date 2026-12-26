package com.hp.malumbackport.content.world;

import com.hp.malumbackport.registry.ModBlockEntities;
import com.hp.malumbackport.registry.ModBlocks;
import com.hp.malumbackport.registry.ModItems;
import com.sammy.malum.common.block.curiosities.obelisk.ObeliskComponentBlock;
import com.sammy.malum.common.block.curiosities.obelisk.ObeliskCoreBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 奥术塔尖（Arcana Pylon）主方块与顶部组件方块定义（继承 1.20.1 ObeliskCoreBlock / ObeliskComponentBlock）。
 */
public class ArcanaPylonBlock extends ObeliskCoreBlock<ArcanaPylonBlockEntity> {

    private static final VoxelShape SHAPE = Shapes.or(
            box(1.0D, 0.0D, 1.0D, 15.0D, 4.0D, 15.0D),
            box(3.0D, 4.0D, 3.0D, 13.0D, 16.0D, 13.0D)
    );

    public ArcanaPylonBlock(Properties properties) {
        super(properties, ModBlockEntities.ARCANA_PYLON);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** 奥术塔尖顶部多方块组件。 */
    public static class ComponentBlock extends ObeliskComponentBlock {
        private static final VoxelShape TOP_SHAPE = Shapes.or(
                box(3.0D, 0.0D, 3.0D, 13.0D, 10.0D, 13.0D),
                box(4.0D, 10.0D, 4.0D, 12.0D, 14.0D, 12.0D)
        );

        public ComponentBlock(Properties properties) {
            super(properties, ModItems.ARCANA_PYLON);
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return TOP_SHAPE;
        }

        @Override
        public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
            return new ItemStack(ModBlocks.ARCANA_PYLON.get());
        }
    }
}
