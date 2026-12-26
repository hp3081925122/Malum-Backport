package com.hp.malumbackport.network;

import com.hp.malumbackport.capability.ModCapabilities;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 同步实体风洞运动状态到客户端的数据包。
 */
public class SyncWindTunnelPacket {

    private final int entityId;
    private final int activeTime;
    private final int directionOrdinal;
    private final float strength;
    private final boolean modified;
    private final double cx;
    private final double cy;
    private final double cz;

    public SyncWindTunnelPacket(int entityId, int activeTime, int directionOrdinal, float strength, boolean modified,
                                double cx, double cy, double cz) {
        this.entityId = entityId;
        this.activeTime = activeTime;
        this.directionOrdinal = directionOrdinal;
        this.strength = strength;
        this.modified = modified;
        this.cx = cx;
        this.cy = cy;
        this.cz = cz;
    }

    public static void encode(SyncWindTunnelPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.entityId);
        buf.writeVarInt(msg.activeTime);
        buf.writeVarInt(msg.directionOrdinal);
        buf.writeFloat(msg.strength);
        buf.writeBoolean(msg.modified);
        buf.writeDouble(msg.cx);
        buf.writeDouble(msg.cy);
        buf.writeDouble(msg.cz);
    }

    public static SyncWindTunnelPacket decode(FriendlyByteBuf buf) {
        return new SyncWindTunnelPacket(
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readFloat(),
                buf.readBoolean(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble()
        );
    }

    public static void handle(SyncWindTunnelPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handleClient(msg)));
        ctx.get().setPacketHandled(true);
    }

    private static void handleClient(SyncWindTunnelPacket msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(msg.entityId);
        if (entity != null) {
            ModCapabilities.getWindTunnel(entity).ifPresent(cap ->
                    cap.applyClientSync(msg.activeTime, msg.directionOrdinal, msg.strength, msg.modified, msg.cx, msg.cy, msg.cz));
        }
    }
}
