package com.hp.malumbackport.core.system;

import net.minecraft.server.level.ServerPlayer;

/**
 * 波形红石与风道方块实体的解耦网络接收接口，供 C2S/S2C 网络包调用而无需反向依赖实现包。
 */
public final class WaveformNetInterfaces {

    private WaveformNetInterfaces() {
    }

    /** 波形二极管方块实体实现此接口以接收客户端调谐配置与视觉同步。 */
    public interface ISpiritDiodeReceiver {
        void applyServerDiodeUpdate(ServerPlayer sender, int frequency, int timeIntervalOrdinal, boolean keepOpen);

        void applyClientDiodeVisual(int outputSignal, int cachedInputSignal, long visualStartTime);
    }

    /** 阵风点火器等风道装置方块实体实现此接口以接收客户端强度与反转模式更新。 */
    public interface IGustGizmoReceiver {
        void applyServerGizmoUpdate(ServerPlayer sender, int strength, boolean modified, boolean keepOpen);
    }
}
