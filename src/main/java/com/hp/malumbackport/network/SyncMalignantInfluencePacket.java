package com.hp.malumbackport.network;

import com.hp.malumbackport.capability.ModCapabilities;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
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
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handleClient(msg)));
        ctx.get().setPacketHandled(true);
    }

    private static void handleClient(SyncMalignantInfluencePacket msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(msg.entityId);
        if (entity instanceof LivingEntity living) {
            ModCapabilities.getMalignantInfluence(living).ifPresent(cap ->
                    cap.applyClientSync(msg.malignantAegis, msg.aegisCooldown));
        }
    }
}
