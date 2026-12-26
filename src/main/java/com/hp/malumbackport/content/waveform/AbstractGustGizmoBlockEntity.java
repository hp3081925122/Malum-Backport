package com.hp.malumbackport.content.waveform;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 阵风装置抽象方块实体基类：定义风力强度与模式切换的同步数据结构 GustGizmoInfo。
 */
public abstract class AbstractGustGizmoBlockEntity extends OpenStateBlockEntity {

    public record GustGizmoInfo(int strength, boolean modified) implements InboundInfo<AbstractGustGizmoBlockEntity> {
        @Override
        public void sync(AbstractGustGizmoBlockEntity entity) {
            entity.setInfo(this);
        }
    }

    public AbstractGustGizmoBlockEntity(BlockEntityType<? extends AbstractGustGizmoBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /**
     * 应用客户端同步过来的风力强度与模式标志。
     */
    public abstract void setInfo(GustGizmoInfo info);
}
