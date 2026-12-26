package com.hp.malumbackport.network;

import com.hp.malumbackport.capability.ModCapabilities;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 同步实体誓约列表到客户端的数据包。
 */
public class SyncGeasSoulPacket {

    private final int entityId;
    private final CompoundTag data;

    public SyncGeasSoulPacket(int entityId, CompoundTag data) {
        this.entityId = entityId;
        this.data = data;
    }

    public static void encode(SyncGeasSoulPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.entityId);
        buf.writeNbt(msg.data);
    }

    public static SyncGeasSoulPacket decode(FriendlyByteBuf buf) {
        return new SyncGeasSoulPacket(buf.readVarInt(), buf.readNbt());
    }

    public static void handle(SyncGeasSoulPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handleClient(msg)));
        ctx.get().setPacketHandled(true);
    }

    private static void handleClient(SyncGeasSoulPacket msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || msg.data == null) {
            return;
        }
        Entity entity = mc.level.getEntity(msg.entityId);
        if (entity instanceof LivingEntity living) {
            ModCapabilities.getGeasSoul(living).ifPresent(cap -> cap.deserializeNBT(msg.data));
        }
    }
}
