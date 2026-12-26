package com.hp.malumbackport.network;

import com.hp.malumbackport.MalumBackport;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

/**
 * 附属网络通道，负责 Capability 同步与客户端粒子特效分发。
 */
public class ModNetwork {

    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            MalumBackport.id("main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int nextId = 0;

    public static void register() {
        CHANNEL.registerMessage(nextId++, SyncGeasSoulPacket.class,
                SyncGeasSoulPacket::encode, SyncGeasSoulPacket::decode, SyncGeasSoulPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextId++, SyncMalignantInfluencePacket.class,
                SyncMalignantInfluencePacket::encode, SyncMalignantInfluencePacket::decode, SyncMalignantInfluencePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextId++, SyncAvariceMarkPacket.class,
                SyncAvariceMarkPacket::encode, SyncAvariceMarkPacket::decode, SyncAvariceMarkPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextId++, SpawnBackportParticlePacket.class,
                SpawnBackportParticlePacket::encode, SpawnBackportParticlePacket::decode, SpawnBackportParticlePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextId++, SyncWindTunnelPacket.class,
                SyncWindTunnelPacket::encode, SyncWindTunnelPacket::decode, SyncWindTunnelPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextId++, SpiritDiodeVisualUpdatePacket.class,
                SpiritDiodeVisualUpdatePacket::encode, SpiritDiodeVisualUpdatePacket::decode, SpiritDiodeVisualUpdatePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextId++, SpiritDiodeStateUpdatePacket.class,
                SpiritDiodeStateUpdatePacket::encode, SpiritDiodeStateUpdatePacket::decode, SpiritDiodeStateUpdatePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextId++, GustGizmoStateUpdatePacket.class,
                GustGizmoStateUpdatePacket::encode, GustGizmoStateUpdatePacket::decode, GustGizmoStateUpdatePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void sendToServer(Object packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void sendToTrackingAndSelf(Entity entity, Object packet) {
        if (entity.level().isClientSide) {
            return;
        }
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), packet);
    }

    public static void sendToTracking(Entity entity, Object packet) {
        if (entity.level().isClientSide) {
            return;
        }
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), packet);
    }

    public static void sendToPlayer(ServerPlayer player, Object packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void sendToNear(ServerLevel level, BlockPos pos, double radius, Object packet) {
        CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, radius, level.dimension())), packet);
    }

    public static void sendToNear(ServerLevel level, double x, double y, double z, double radius, Object packet) {
        CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
                x, y, z, radius, level.dimension())), packet);
    }
}
