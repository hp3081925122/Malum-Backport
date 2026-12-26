package com.hp.malumbackport.content.waveform;

import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import team.lodestar.lodestone.helpers.BlockHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.systems.blockentity.LodestoneBlockEntity;

/**
 * 可调谐开启状态方块实体基类：管理 OPEN 状态、自动关闭倒计时、开关音效与粒子特效。
 */
public abstract class OpenStateBlockEntity extends LodestoneBlockEntity {

    /** 调谐界面打开后无心跳续期时的自动关闭倒计时（tick）。 */
    public int closeDelay;

    public OpenStateBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        if (level instanceof ServerLevel serverLevel) {
            if (closeDelay > 0) {
                closeDelay--;
                if (closeDelay == 0) {
                    toggleState(serverLevel, false, resetState());
                }
            }
        }
    }

    /**
     * 构造当前参数的快照，供自动关闭时写回自身状态。
     */
    public abstract InboundInfo<? extends OpenStateBlockEntity> resetState();

    /**
     * 切换方块开启/关闭状态并同步客户端提交的参数。
     */
    public void toggleState(ServerLevel level, boolean newValue, InboundInfo<?> inboundInfo) {
        if (!canTinker()) {
            return;
        }
        OpenStateBlockEntity affected = getTinkeredBlock();
        if (affected != this) {
            affected.toggleState(level, newValue, inboundInfo);
            return;
        }
        BlockState currentState = getBlockState();
        if (!currentState.hasProperty(BlockStateProperties.OPEN)) {
            return;
        }
        boolean currentOpen = currentState.getValue(BlockStateProperties.OPEN);
        if (currentOpen != newValue) {
            level.setBlock(getBlockPos(), currentState.setValue(BlockStateProperties.OPEN, newValue), 3);
            level.playSound(
                    null,
                    getBlockPos(),
                    currentOpen ? ModSounds.SPIRIT_DIODE_CLOSE.get() : ModSounds.SPIRIT_DIODE_OPEN.get(),
                    SoundSource.BLOCKS,
                    0.8f,
                    RandomHelper.randomBetween(level.getRandom(), 0.9f, 1.1f)
            );
            SpawnBackportParticlePacket.EffectId effectId = currentOpen
                    ? SpawnBackportParticlePacket.EffectId.SPIRIT_DIODE_CLOSE
                    : SpawnBackportParticlePacket.EffectId.SPIRIT_DIODE_OPEN;
            double px = getBlockPos().getX() + 0.5D;
            double py = getBlockPos().getY() + (currentOpen ? 0.5D : 1.0D);
            double pz = getBlockPos().getZ() + 0.5D;
            ModNetwork.sendToNear(level, getBlockPos(), 48.0D,
                    new SpawnBackportParticlePacket(effectId, px, py, pz));
        }
        if (inboundInfo != null) {
            inboundInfo.sync(affected);
        }
        affected.setChanged();
        BlockHelper.updateState(level, affected.getBlockPos());
        affected.closeDelay = newValue ? 100 : 0;
    }

    public boolean canTinker() {
        return true;
    }

    public OpenStateBlockEntity getTinkeredBlock() {
        return this;
    }

    /**
     * 客户端提交给服务端的调谐数据包回调接口。
     */
    public interface InboundInfo<T extends LodestoneBlockEntity> {

        @SuppressWarnings("unchecked")
        default void sync(OpenStateBlockEntity entity) {
            sync((T) entity);
        }

        void sync(T entity);
    }
}
