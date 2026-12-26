package com.hp.malumbackport.network;

import com.hp.malumbackport.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 同步掉落物贪欲标记到客户端的数据包。
 */
public class SyncAvariceMarkPacket {

    private final int entityId;
    private final boolean marked;
    private final int carriedAvarice;

    public SyncAvariceMarkPacket(int entityId, boolean marked, int carriedAvarice) {
        this.entityId = entityId;
        this.marked = marked;
        this.carriedAvarice = carriedAvarice;
    }

    public static void encode(SyncAvariceMarkPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.entityId);
        buf.writeBoolean(msg.marked);
        buf.writeVarInt(msg.carriedAvarice);
    }

    public static SyncAvariceMarkPacket decode(FriendlyByteBuf buf) {
        return new SyncAvariceMarkPacket(buf.readVarInt(), buf.readBoolean(), buf.readVarInt());
    }

    public static void handle(SyncAvariceMarkPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientPacketHandlers.handleSyncAvariceMark(msg.entityId, msg.marked, msg.carriedAvarice)));
        ctx.get().setPacketHandled(true);
    }
}
