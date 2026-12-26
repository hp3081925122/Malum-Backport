package com.hp.malumbackport.content.brazier;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import team.lodestar.lodestone.systems.block.LodestoneEntityBlock;

/**
 * 魂缚火盆方块，负责承载誓约绑定与解除仪式方块实体，并通过 LIT 状态切换点亮材质与光照。
 */
public class SoulBrazierBlock<T extends SoulBrazierBlockEntity> extends LodestoneEntityBlock<T> {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public SoulBrazierBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
        super.createBlockStateDefinition(builder);
    }
}
