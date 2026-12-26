package com.hp.malumbackport.client;

import com.hp.malumbackport.capability.ModCapabilities;
import com.hp.malumbackport.core.system.WaveformNetInterfaces;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 客户端专属网络包接收处理器，将 net.minecraft.client.Minecraft 引用完全隔离在 client 包下，避免专用服务端类加载风险。
 */
public final class ClientPacketHandlers {

    private ClientPacketHandlers() {
    }

    public static void handleSyncGeasSoul(int entityId, CompoundTag data) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || data == null) {
            return;
        }
        Entity entity = mc.level.getEntity(entityId);
        if (entity instanceof LivingEntity living) {
            ModCapabilities.getGeasSoul(living).ifPresent(cap -> cap.deserializeNBT(data));
        }
    }

    public static void handleSyncMalignantInfluence(int entityId, int malignantAegis, int aegisCooldown) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(entityId);
        if (entity instanceof LivingEntity living) {
            ModCapabilities.getMalignantInfluence(living).ifPresent(cap -> cap.applyClientSync(malignantAegis, aegisCooldown));
        }
    }

    public static void handleSyncAvariceMark(int entityId, boolean marked, int carriedAvarice) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(entityId);
        if (entity instanceof ItemEntity itemEntity) {
            ModCapabilities.getAvariceMark(itemEntity).ifPresent(cap -> cap.applyClientSync(marked, carriedAvarice));
        }
    }

    public static void handleSyncWindTunnel(int entityId, int activeTime, int directionOrdinal, float strength,
                                            boolean modified, double cx, double cy, double cz) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(entityId);
        if (entity != null) {
            ModCapabilities.getWindTunnel(entity).ifPresent(cap ->
                    cap.applyClientSync(activeTime, directionOrdinal, strength, modified, cx, cy, cz));
        }
    }

    public static void handleSpiritDiodeVisual(BlockPos pos, int outputSignal, int cachedInputSignal, long visualStartTime) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        BlockEntity be = mc.level.getBlockEntity(pos);
        if (be instanceof WaveformNetInterfaces.ISpiritDiodeReceiver receiver) {
            receiver.applyClientDiodeVisual(outputSignal, cachedInputSignal, visualStartTime);
        }
    }
}
