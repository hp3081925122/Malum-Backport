package com.hp.malumbackport.network;

import com.hp.malumbackport.client.vfx.BackportVfxHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 通用客户端粒子特效派发数据包，覆盖火盆、全部 9 组 Geas、虚空武器、贪欲与风核特效。
 */
public class SpawnBackportParticlePacket {

    public enum EffectId {
        BRAZIER_START,
        BRAZIER_SACRIFICE,
        BRAZIER_END,
        BERSERKER_IMPACT,
        COMBUSTION_BURN,
        HIGH_PRIEST_PENANCE,
        INVERTED_HEART_IMPACT,
        HEALING_BEAM,
        PATIENCE_REPAID,
        PROSPECTORS_STREAK_BURN,
        WARLOCK_IMPACT,
        WYRD_RECONSTRUCTION_REVIVE,
        SCYTHE_SLASH,
        SUNDERING_ANCHOR_SLASH,
        SUNDERING_ANCHOR_SWEEP,
        UNWINDING_CHAOS_CHARGE,
        ENTROPIC_BOLT_IMPACT,
        AVARICE_FORTUNE,
        WIND_BURST,
        SPIRIT_DIODE_OPEN,
        SPIRIT_DIODE_CLOSE,
        WIND_TRAIL,
        BANNER_APPLY_GLOW,
        BANNER_REMOVE_GLOW,
        SCARSTONE_FORMS,
        SUSPICIOUS_DEVICE_PRIMER
    }

    public final EffectId effectId;
    public final double x;
    public final double y;
    public final double z;
    public final CompoundTag extra;

    public SpawnBackportParticlePacket(EffectId effectId, double x, double y, double z, CompoundTag extra) {
        this.effectId = effectId;
        this.x = x;
        this.y = y;
        this.z = z;
        this.extra = extra == null ? new CompoundTag() : extra;
    }

    public SpawnBackportParticlePacket(EffectId effectId, double x, double y, double z) {
        this(effectId, x, y, z, new CompoundTag());
    }

    public static void encode(SpawnBackportParticlePacket msg, FriendlyByteBuf buf) {
        buf.writeEnum(msg.effectId);
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
        buf.writeNbt(msg.extra);
    }

    public static SpawnBackportParticlePacket decode(FriendlyByteBuf buf) {
        EffectId id = buf.readEnum(EffectId.class);
        double x = buf.readDouble();
        double y = buf.readDouble();
        double z = buf.readDouble();
        CompoundTag nbt = buf.readNbt();
        return new SpawnBackportParticlePacket(id, x, y, z, nbt);
    }

    public static void handle(SpawnBackportParticlePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> BackportVfxHandler.handlePacket(msg)));
        ctx.get().setPacketHandled(true);
    }
}
