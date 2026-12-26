package com.hp.malumbackport.network;

import com.hp.malumbackport.capability.ModCapabilities;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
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
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handleClient(msg)));
        ctx.get().setPacketHandled(true);
    }

    private static void handleClient(SyncAvariceMarkPacket msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(msg.entityId);
        if (entity instanceof ItemEntity itemEntity) {
            ModCapabilities.getAvariceMark(itemEntity).ifPresent(cap ->
                    cap.applyClientSync(msg.marked, msg.carriedAvarice));
        }
    }
}
