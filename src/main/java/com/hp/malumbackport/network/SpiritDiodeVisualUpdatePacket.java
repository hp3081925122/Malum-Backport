package com.hp.malumbackport.network;

import com.hp.malumbackport.core.system.WaveformNetInterfaces;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 服务端向客户端同步波形二极管发光过渡与实时信号值的数据包。
 */
public class SpiritDiodeVisualUpdatePacket {

    private final BlockPos pos;
    private final int outputSignal;
    private final int cachedInputSignal;
    private final long visualStartTime;

    public SpiritDiodeVisualUpdatePacket(BlockPos pos, int outputSignal, int cachedInputSignal, long visualStartTime) {
        this.pos = pos;
        this.outputSignal = outputSignal;
        this.cachedInputSignal = cachedInputSignal;
        this.visualStartTime = visualStartTime;
    }

    public static void encode(SpiritDiodeVisualUpdatePacket msg, FriendlyByteBuf buf) {
        buf.writeBlockPos(msg.pos);
        buf.writeVarInt(msg.outputSignal);
        buf.writeVarInt(msg.cachedInputSignal);
        buf.writeVarLong(msg.visualStartTime);
    }

    public static SpiritDiodeVisualUpdatePacket decode(FriendlyByteBuf buf) {
        return new SpiritDiodeVisualUpdatePacket(buf.readBlockPos(), buf.readVarInt(), buf.readVarInt(), buf.readVarLong());
    }

    public static void handle(SpiritDiodeVisualUpdatePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handleClient(msg)));
        ctx.get().setPacketHandled(true);
    }

    private static void handleClient(SpiritDiodeVisualUpdatePacket msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        BlockEntity be = mc.level.getBlockEntity(msg.pos);
        if (be instanceof WaveformNetInterfaces.ISpiritDiodeReceiver receiver) {
            receiver.applyClientDiodeVisual(msg.outputSignal, msg.cachedInputSignal, msg.visualStartTime);
        }
    }
}
