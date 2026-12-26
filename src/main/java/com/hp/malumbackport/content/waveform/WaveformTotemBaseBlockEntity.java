package com.hp.malumbackport.content.waveform;

import com.hp.malumbackport.registry.ModBlockEntities;
import com.sammy.malum.common.block.curiosities.totem.TotemBaseBlockEntity;
import com.sammy.malum.common.block.curiosities.totem.TotemPoleBlockEntity;
import com.sammy.malum.common.spiritrite.TotemicRiteType;
import com.sammy.malum.registry.common.SpiritRiteRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import team.lodestar.lodestone.helpers.BlockHelper;

/**
 * 波形图腾底座方块实体：
 * 兼容 1.20.1 Malum 图腾组装与仪式执行流程，激活后不自动轮询，改为等待红石上升沿触发一次仪式并在冷却归零时通知比较器与侦测器。
 */
public class WaveformTotemBaseBlockEntity extends TotemBaseBlockEntity {

    public WaveformTotemBaseBlockEntity(BlockEntityType<? extends WaveformTotemBaseBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public WaveformTotemBaseBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.WAVEFORM_TOTEM_BASE.get(), pos, state);
    }

    @Override
    public void tick() {
        if (level == null) {
            return;
        }
        if (!level.isClientSide) {
            switch (state) {
                case ACTIVE -> {
                    // 冷却倒计时：归零时通知周围比较器与侦测器，标示已就绪可接受下一次红石脉冲
                    if (timer > 0) {
                        timer--;
                        if (timer == 0) {
                            notifyObservers();
                        }
                    }
                }
                case ASSEMBLING -> {
                    timer--;
                    if (timer <= 0) {
                        BlockPos polePos = worldPosition.above(totemPolePositions.size() + 1);
                        if (level.getBlockEntity(polePos) instanceof TotemPoleBlockEntity pole) {
                            timer = 20;
                            addTotemPole(pole);
                        } else {
                            TotemicRiteType rite = SpiritRiteRegistry.getRite(getSpirits());
                            if (rite == null) {
                                setState(TotemRiteState.IDLE);
                            } else {
                                activeRite = rite;
                                modifyTotemPoles(TotemPoleBlockEntity.TotemPoleState.ACTIVE);
                                setState(TotemRiteState.ACTIVE);
                                deactivateOtherRites();
                                notifyObservers();
                            }
                        }
                    }
                }
                default -> {
                }
            }
        } else {
            // 客户端保持图腾法杖仪式范围可视化过渡逻辑
            if (state.equals(TotemRiteState.IDLE) && radiusVisibility > 0) {
                radiusVisibility--;
                if (radiusVisibility == 0) {
                    cachedRadiusRite = null;
                }
            } else if (state.equals(TotemRiteState.ACTIVE) && radiusVisibility < 40) {
                if (activeRite != null && cachedRadiusRite == null) {
                    cachedRadiusRite = activeRite;
                }
                radiusVisibility++;
            }
        }
    }

    /**
     * 判断图腾底座是否已完成组装且冷却结束，可以响应红石脉冲。
     */
    public boolean canTriggerRite() {
        return state == TotemRiteState.ACTIVE && activeRite != null && timer <= 0;
    }

    /**
     * 响应红石上升沿脉冲，立即执行一次 1.20.1 图腾仪式并开始冷却。
     */
    public void triggerRite(ServerLevel serverLevel) {
        if (activeRite == null) {
            return;
        }
        int cooldown = Math.max(10, activeRite.getRiteEffect(isSoulwood).getRiteEffectTickRate());
        this.timer = cooldown;
        activeRite.executeRite(this);
        notifyObservers();
    }

    /**
     * 向邻接方块、侦测器与比较器广播状态变更。
     */
    public void notifyObservers() {
        if (level == null || level.isClientSide) {
            return;
        }
        setChanged();
        BlockHelper.updateAndNotifyState(level, worldPosition);
        level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }
}
