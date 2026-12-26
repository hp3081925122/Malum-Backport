package com.hp.malumbackport.network;

import com.hp.malumbackport.core.system.WaveformNetInterfaces;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 客户端向服务端提交阵风点火器风力强度与反转模式的数据包。
 */
public class GustGizmoStateUpdatePacket {

    private final BlockPos pos;
    private final int strength;
    private final boolean modified;
    private final boolean keepOpen;

    public GustGizmoStateUpdatePacket(BlockPos pos, int strength, boolean modified, boolean keepOpen) {
        this.pos = pos;
        this.strength = strength;
        this.modified = modified;
        this.keepOpen = keepOpen;
    }

    public static void encode(GustGizmoStateUpdatePacket msg, FriendlyByteBuf buf) {
        buf.writeBlockPos(msg.pos);
        buf.writeVarInt(msg.strength);
        buf.writeBoolean(msg.modified);
        buf.writeBoolean(msg.keepOpen);
    }

    public static GustGizmoStateUpdatePacket decode(FriendlyByteBuf buf) {
        return new GustGizmoStateUpdatePacket(buf.readBlockPos(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean());
    }

    public static void handle(GustGizmoStateUpdatePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null || sender.level() == null) {
                return;
            }
            if (sender.distanceToSqr(msg.pos.getX() + 0.5D, msg.pos.getY() + 0.5D, msg.pos.getZ() + 0.5D) > 100.0D) {
                return;
            }
            BlockEntity be = sender.level().getBlockEntity(msg.pos);
            if (be instanceof WaveformNetInterfaces.IGustGizmoReceiver receiver) {
                receiver.applyServerGizmoUpdate(sender, msg.strength, msg.modified, msg.keepOpen);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
