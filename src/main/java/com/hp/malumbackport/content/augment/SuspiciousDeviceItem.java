package com.hp.malumbackport.content.augment;

import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.network.SpawnBackportParticlePacket.EffectId;
import com.hp.malumbackport.registry.ModSounds;
import com.sammy.malum.common.block.the_device.TheDevice;
import com.sammy.malum.common.item.augment.core.AbstractCoreAugmentItem;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * 可疑装置（核心增幅）：融合奥术与异界精魂，提供 +1.0 不稳定性，
 * 在精魂坩埚完成聚焦时触发多轮定时连锁腐化爆破。
 */
public class SuspiciousDeviceItem extends AbstractCoreAugmentItem {

    private static final List<Integer> DETONATION_INTENSITIES = List.of(
            1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8
    );

    public final MalumSpiritType secondarySpiritType;

    public SuspiciousDeviceItem(Properties properties) {
        super(properties, SpiritTypeRegistry.ARCANE_SPIRIT);
        this.secondarySpiritType = SpiritTypeRegistry.ELDRITCH_SPIRIT;
    }

    /**
     * 获取该核心增幅对应的双精魂列表（奥术 + 异界）。
     */
    public List<MalumSpiritType> getSpiritTypes() {
        return List.of(this.spiritType, this.secondarySpiritType);
    }

    @Override
    public float getInstabilityIncrease() {
        return 1.0f;
    }

    /**
     * 在指定精魂坩埚坐标启动可疑装置连锁引爆序列。
     * 若坩埚正下方为“那台装置（TheDevice）”，则触发 50 tick 彩蛋延迟并播放彩蛋音效。
     */
    public static void blowUp(ServerLevel level, BlockPos pos) {
        int delay = 20;
        float pitch = Mth.nextFloat(level.random, 0.8f, 1.2f);
        SoundEvent sound = ModSounds.SUSPICIOUS_DEVICE_DETONATES.get();

        BlockState belowState = level.getBlockState(pos.below());
        if (belowState.is(BlockRegistry.THE_DEVICE.get()) || belowState.getBlock() instanceof TheDevice) {
            delay = 50;
            pitch = 1.0f;
            sound = ModSounds.SWAG_MESSIAH.get();
        }

        CoreAugmentHandler.scheduleSuspiciousDetonation(level, pos, DETONATION_INTENSITIES, 1, delay);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 2.5f, pitch);

        // 对应 1.8.2 CRUCIBLE_CORE_AUGMENT_OFFSET (0, 2.5, 0)，客户端粒子本身会再偏移 +0.6Y
        ModNetwork.sendToNear(level, pos, 64.0D, new SpawnBackportParticlePacket(
                EffectId.SUSPICIOUS_DEVICE_PRIMER,
                pos.getX() + 0.5D,
                pos.getY() + 1.9D,
                pos.getZ() + 0.5D
        ));
    }
}
