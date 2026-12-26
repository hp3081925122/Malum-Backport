package com.hp.malumbackport.capability;

import com.hp.malumbackport.MalumBackport;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * 附属全部 Forge Capability 的注册、附加、死亡克隆与同步管理。
 */
public class ModCapabilities {

    public static final Capability<GeasSoulCapability> GEAS_SOUL = CapabilityManager.get(new CapabilityToken<>() {});
    public static final Capability<MalignantInfluenceCapability> MALIGNANT_INFLUENCE = CapabilityManager.get(new CapabilityToken<>() {});
    public static final Capability<AvariceMarkCapability> AVARICE_MARK = CapabilityManager.get(new CapabilityToken<>() {});
    public static final Capability<WindTunnelCapability> WIND_TUNNEL = CapabilityManager.get(new CapabilityToken<>() {});

    public static final ResourceLocation GEAS_SOUL_ID = MalumBackport.id("geas_soul");
    public static final ResourceLocation MALIGNANT_INFLUENCE_ID = MalumBackport.id("malignant_influence");
    public static final ResourceLocation AVARICE_MARK_ID = MalumBackport.id("avarice_mark");
    public static final ResourceLocation WIND_TUNNEL_ID = MalumBackport.id("wind_tunnel");

    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.register(GeasSoulCapability.class);
        event.register(MalignantInfluenceCapability.class);
        event.register(AvariceMarkCapability.class);
        event.register(WindTunnelCapability.class);
    }

    public static void onAttachEntityCapabilities(AttachCapabilitiesEvent<Entity> event) {
        Entity entity = event.getObject();
        event.addCapability(WIND_TUNNEL_ID, new SimpleProvider<>(WIND_TUNNEL, new WindTunnelCapability(),
                WindTunnelCapability::serializeNBT, WindTunnelCapability::deserializeNBT));
        if (entity instanceof LivingEntity) {
            event.addCapability(GEAS_SOUL_ID, new SimpleProvider<>(GEAS_SOUL, new GeasSoulCapability(),
                    GeasSoulCapability::serializeNBT, GeasSoulCapability::deserializeNBT));
            event.addCapability(MALIGNANT_INFLUENCE_ID, new SimpleProvider<>(MALIGNANT_INFLUENCE, new MalignantInfluenceCapability(),
                    MalignantInfluenceCapability::serializeNBT, MalignantInfluenceCapability::deserializeNBT));
        } else if (entity instanceof ItemEntity) {
            event.addCapability(AVARICE_MARK_ID, new SimpleProvider<>(AVARICE_MARK, new AvariceMarkCapability(),
                    AvariceMarkCapability::serializeNBT, AvariceMarkCapability::deserializeNBT));
        }
    }

    public static void onPlayerClone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        try {
            getGeasSoul(event.getOriginal()).ifPresent(oldCap ->
                    getGeasSoul(event.getEntity()).ifPresent(newCap -> newCap.copyFrom(oldCap, event.getEntity())));
            getMalignantInfluence(event.getOriginal()).ifPresent(oldCap ->
                    getMalignantInfluence(event.getEntity()).ifPresent(newCap -> newCap.copyFrom(oldCap)));
        } finally {
            event.getOriginal().invalidateCaps();
        }
    }

    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            syncAll(player);
        }
    }

    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            syncAll(player);
        }
    }

    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            syncAll(player);
        }
    }

    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof LivingEntity living) {
            getGeasSoul(living).ifPresent(cap -> cap.syncToClients(living));
            getMalignantInfluence(living).ifPresent(cap -> cap.syncToClients(living));
        } else if (event.getTarget() instanceof ItemEntity itemEntity) {
            getAvariceMark(itemEntity).ifPresent(cap -> {
                if (cap.hasAvariceMark()) {
                    cap.syncToClients(itemEntity);
                }
            });
        }
    }

    public static void syncAll(LivingEntity entity) {
        getGeasSoul(entity).ifPresent(cap -> {
            cap.syncCuriosSlots(entity);
            cap.syncToClients(entity);
        });
        getMalignantInfluence(entity).ifPresent(cap -> cap.syncToClients(entity));
    }

    public static Optional<GeasSoulCapability> getGeasSoul(LivingEntity entity) {
        if (entity == null) {
            return Optional.empty();
        }
        return entity.getCapability(GEAS_SOUL).resolve();
    }

    public static Optional<MalignantInfluenceCapability> getMalignantInfluence(LivingEntity entity) {
        if (entity == null) {
            return Optional.empty();
        }
        return entity.getCapability(MALIGNANT_INFLUENCE).resolve();
    }

    public static Optional<AvariceMarkCapability> getAvariceMark(ItemEntity itemEntity) {
        if (itemEntity == null) {
            return Optional.empty();
        }
        return itemEntity.getCapability(AVARICE_MARK).resolve();
    }

    public static Optional<WindTunnelCapability> getWindTunnel(Entity entity) {
        if (entity == null) {
            return Optional.empty();
        }
        return entity.getCapability(WIND_TUNNEL).resolve();
    }

    private static class SimpleProvider<T> implements ICapabilitySerializable<CompoundTag> {
        private final Capability<T> capability;
        private final T instance;
        private final LazyOptional<T> optional;
        private final java.util.function.Function<T, CompoundTag> serializer;
        private final java.util.function.BiConsumer<T, CompoundTag> deserializer;

        private SimpleProvider(Capability<T> capability, T instance,
                               java.util.function.Function<T, CompoundTag> serializer,
                               java.util.function.BiConsumer<T, CompoundTag> deserializer) {
            this.capability = capability;
            this.instance = instance;
            this.optional = LazyOptional.of(() -> this.instance);
            this.serializer = serializer;
            this.deserializer = deserializer;
        }

        @Override
        public @NotNull <C> LazyOptional<C> getCapability(@NotNull Capability<C> cap, @Nullable Direction side) {
            return cap == capability ? optional.cast() : LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT() {
            return serializer.apply(instance);
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            deserializer.accept(instance, nbt);
        }
    }
}
