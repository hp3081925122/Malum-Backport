package com.hp.malumbackport.network;

import com.hp.malumbackport.core.system.WaveformNetInterfaces;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 客户端向服务端提交波形二极管调谐参数（周期与时间单位）的数据包。
 */
public class SpiritDiodeStateUpdatePacket {

    private final BlockPos pos;
    private final int frequency;
    private final int timeIntervalOrdinal;
    private final boolean keepOpen;

    public SpiritDiodeStateUpdatePacket(BlockPos pos, int frequency, int timeIntervalOrdinal, boolean keepOpen) {
        this.pos = pos;
        this.frequency = frequency;
        this.timeIntervalOrdinal = timeIntervalOrdinal;
        this.keepOpen = keepOpen;
    }

    public static void encode(SpiritDiodeStateUpdatePacket msg, FriendlyByteBuf buf) {
        buf.writeBlockPos(msg.pos);
        buf.writeVarInt(msg.frequency);
        buf.writeVarInt(msg.timeIntervalOrdinal);
        buf.writeBoolean(msg.keepOpen);
    }

    public static SpiritDiodeStateUpdatePacket decode(FriendlyByteBuf buf) {
        return new SpiritDiodeStateUpdatePacket(buf.readBlockPos(), buf.readVarInt(), buf.readVarInt(), buf.readBoolean());
    }

    public static void handle(SpiritDiodeStateUpdatePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null || sender.level() == null) {
                return;
            }
            if (sender.distanceToSqr(msg.pos.getX() + 0.5D, msg.pos.getY() + 0.5D, msg.pos.getZ() + 0.5D) > 100.0D) {
                return;
            }
            BlockEntity be = sender.level().getBlockEntity(msg.pos);
            if (be instanceof WaveformNetInterfaces.ISpiritDiodeReceiver receiver) {
                receiver.applyServerDiodeUpdate(sender, msg.frequency, msg.timeIntervalOrdinal, msg.keepOpen);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
