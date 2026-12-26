package com.hp.malumbackport.network;

import com.hp.malumbackport.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 同步恶毒护盾数值与冷却到客户端的数据包。
 */
public class SyncMalignantInfluencePacket {

    private final int entityId;
    private final int malignantAegis;
    private final int aegisCooldown;

    public SyncMalignantInfluencePacket(int entityId, int malignantAegis, int aegisCooldown) {
        this.entityId = entityId;
        this.malignantAegis = malignantAegis;
        this.aegisCooldown = aegisCooldown;
    }

    public static void encode(SyncMalignantInfluencePacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.entityId);
        buf.writeVarInt(msg.malignantAegis);
        buf.writeVarInt(msg.aegisCooldown);
    }

    public static SyncMalignantInfluencePacket decode(FriendlyByteBuf buf) {
        return new SyncMalignantInfluencePacket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(SyncMalignantInfluencePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientPacketHandlers.handleSyncMalignantInfluence(msg.entityId, msg.malignantAegis, msg.aegisCooldown)));
        ctx.get().setPacketHandled(true);
    }
}
