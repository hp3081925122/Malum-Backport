package com.hp.malumbackport.content.waveform;

import com.hp.malumbackport.capability.ModCapabilities;
import com.hp.malumbackport.core.system.WaveformNetInterfaces;
import com.hp.malumbackport.core.system.WindBurstHelper;
import com.hp.malumbackport.registry.ModBlockEntities;
import com.hp.malumbackport.registry.ModMobEffects;
import com.sammy.malum.registry.common.MobEffectRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.helpers.BlockHelper;

import java.util.HashSet;
import java.util.List;

import static com.hp.malumbackport.content.waveform.WindTunnelHandler.MAX_STRENGTH;

/**
 * 阵风点火器方块实体：维护风力强度（1~32）、遮挡限长、反向/滑翔模式、绑定风洞集合与作用风区。
 */
public class GustIgniterBlockEntity extends AbstractGustGizmoBlockEntity implements WaveformNetInterfaces.IGustGizmoReceiver {

    public int strength = 1;
    public int limiter = -1;
    public boolean modified = false;

    public HashSet<BlockPos> windTunnels = new HashSet<>();
    public AABB windArea;
    public Direction windDirection;

    public GustIgniterBlockEntity(BlockEntityType<? extends GustIgniterBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public GustIgniterBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.GUST_IGNITER.get(), pos, state);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        int loadedStrength = tag.getInt("strength");
        strength = loadedStrength > 0 ? Mth.clamp(loadedStrength, 1, (int) MAX_STRENGTH) : 1;
        limiter = tag.contains("limiter") ? tag.getInt("limiter") : -1;
        modified = tag.getBoolean("modified");

        windTunnels.clear();
        windArea = null;
        windDirection = null;

        CompoundTag windData = tag.getCompound("windArea");
        if (!windData.isEmpty()) {
            int amount = windData.getInt("windTunnelAmount");
            for (int i = 0; i < amount; i++) {
                if (windData.contains("windTunnelPosition_" + i)) {
                    BlockPos pos = NbtUtils.readBlockPos(windData.getCompound("windTunnelPosition_" + i));
                    windTunnels.add(pos);
                }
            }
            if (windData.contains("minX")) {
                windArea = new AABB(
                        windData.getDouble("minX"),
                        windData.getDouble("minY"),
                        windData.getDouble("minZ"),
                        windData.getDouble("maxX"),
                        windData.getDouble("maxY"),
                        windData.getDouble("maxZ")
                );
            }
            if (windData.contains("windDirection")) {
                windDirection = Direction.byName(windData.getString("windDirection"));
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("strength", strength);
        tag.putInt("limiter", limiter);
        tag.putBoolean("modified", modified);

        CompoundTag windData = new CompoundTag();
        if (!windTunnels.isEmpty()) {
            windData.putInt("windTunnelAmount", windTunnels.size());
            int index = 0;
            for (BlockPos pos : windTunnels) {
                windData.put("windTunnelPosition_" + index, NbtUtils.writeBlockPos(pos));
                index++;
            }
        }
        if (windArea != null) {
            windData.putDouble("minX", windArea.minX);
            windData.putDouble("minY", windArea.minY);
            windData.putDouble("minZ", windArea.minZ);
            windData.putDouble("maxX", windArea.maxX);
            windData.putDouble("maxY", windArea.maxY);
            windData.putDouble("maxZ", windArea.maxZ);
        }
        if (windDirection != null) {
            windData.putString("windDirection", windDirection.getName());
        }
        if (!windData.isEmpty()) {
            tag.put("windArea", windData);
        }
    }

    @Override
    public void setInfo(GustGizmoInfo info) {
        this.strength = Mth.clamp(info.strength(), 1, (int) MAX_STRENGTH);
        this.modified = info.modified();
    }

    @Override
    public void onBreak(@Nullable Player player) {
        deactivate();
    }

    @Override
    public InboundInfo<? extends OpenStateBlockEntity> resetState() {
        return new GustGizmoInfo(strength, modified);
    }

    @Override
    public void toggleState(ServerLevel level, boolean newValue, InboundInfo<?> inboundInfo) {
        super.toggleState(level, newValue, inboundInfo);
        WindTunnelHandler.modifyTunnels(level, this, b -> b.setValue(WindTunnelBlock.OPEN, newValue));
        if (!newValue && getBlockState().getValue(GustIgniterBlock.POWERED)) {
            activate(true);
        }
    }

    @Override
    public void applyServerGizmoUpdate(ServerPlayer sender, int strength, boolean modified, boolean keepOpen) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int clamped = Mth.clamp(strength, 1, (int) MAX_STRENGTH);
        toggleState(serverLevel, keepOpen, new GustGizmoInfo(clamped, modified));
    }

    @Override
    public void tick() {
        super.tick();
        if (level instanceof ServerLevel serverLevel) {
            BlockState state = getBlockState();
            if (windArea != null && windDirection != null
                    && state.getValue(GustIgniterBlock.POWERED)
                    && !state.getValue(GustIgniterBlock.OPEN)) {
                int tunnelLength = getTunnelLength();
                if (tunnelLength <= 0) {
                    return;
                }
                List<Entity> affected = serverLevel.getEntities((Entity) null, windArea,
                        e -> e.isAlive() && !e.isSpectator());
                for (Entity entity : affected) {
                    BlockPos matchedTunnel = WindTunnelHandler.findMatchingTunnel(entity, windArea, windDirection, windTunnels);
                    if (matchedTunnel != null) {
                        Vec3 axisCenter = Vec3.atCenterOf(matchedTunnel);
                        ModCapabilities.getWindTunnel(entity).ifPresent(cap ->
                                cap.refreshWindTunnel(windDirection, tunnelLength, modified, axisCenter));
                    }
                }
            }
        }
    }

    public void activate(boolean powered) {
        if (level == null) {
            return;
        }
        if (WindTunnelHandler.modifyTunnels(level, this, b -> b.setValue(WindTunnelBlock.POWERED, powered))) {
            return;
        }
        if (!getBlockState().getValue(GustIgniterBlock.POWERED) && powered) {
            createWindGust();
        }
    }

    public void deactivate() {
        if (level == null) {
            return;
        }
        WindTunnelHandler.modifyTunnels(level, this, b -> b.setValue(WindTunnelBlock.POWERED, false));
    }

    public void bind(WindTunnelBlockEntity tunnel) {
        tunnel.bind(this);
        windTunnels.add(tunnel.getBlockPos());
    }

    public void unbind(WindTunnelBlockEntity tunnel) {
        tunnel.unbind();
        windTunnels.remove(tunnel.getBlockPos());
    }

    public int getTunnelLength() {
        if (limiter == -1) {
            return strength;
        }
        return Math.min(strength, limiter);
    }

    public float getTunnelStrength() {
        return Mth.lerp(getTunnelLength() / MAX_STRENGTH, 0.05f, 0.2f);
    }

    /**
     * 未连接风洞时触发定向风压爆发并赋予浮空或升腾效果。
     */
    public void createWindGust() {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = getBlockState();
        BlockPos pos = getBlockPos();
        Direction facing = state.getValue(GustIgniterBlock.FACING);
        boolean isGlider = modified;
        float radius = 1.75f;
        float delta = strength / MAX_STRENGTH;
        float force = (isGlider ? 0.2f : 0.4f) + delta * 0.4f;
        MobEffect appliedEffect = isGlider ? ModMobEffects.LIFTED.get() : MobEffectRegistry.ASCENSION.get();
        int effectDuration = isGlider ? 100 : 40;
        int effectAmplifier = isGlider ? 2 : 4;

        Vec3 explosionPos = Vec3.atCenterOf(pos.relative(facing));
        Vec3 direction = new Vec3(facing.getStepX(), facing.getStepY(), facing.getStepZ());

        // 记录受影响实体当前速度，用于在风爆音画后精确套用 1.8.2 定向推力公式
        AABB box = new AABB(explosionPos, explosionPos).inflate(radius);
        List<Entity> affectedEntities = level.getEntities((Entity) null, box,
                e -> e.isAlive() && !e.isSpectator()
                        && e.position().add(0.0D, e.getBbHeight() * 0.5D, 0.0D).distanceTo(explosionPos) <= radius);

        // 先触发风爆音效、无破坏粒子与基础冲击
        WindBurstHelper.triggerWindBurst(level, null, explosionPos, radius, force * 2.0f, direction, true);

        for (Entity entity : affectedEntities) {
            Vec3 velocity = entity.getDeltaMovement();
            double appliedForce = force;
            if (velocity.length() < 0.1D) {
                appliedForce *= 1.5D;
            }
            if (velocity.y < 0.0D) {
                appliedForce += Math.abs(velocity.y);
            }

            Vec3 multiplier = new Vec3(
                    Math.max(0.25D, Math.abs(direction.x)),
                    Math.max(0.25D, Math.abs(direction.y)),
                    Math.max(0.25D, Math.abs(direction.z))
            );
            Vec3 addedVelocity = direction.scale(appliedForce);
            Vec3 result = velocity.add(addedVelocity).multiply(multiplier);
            double limit = Math.min(result.length(), appliedForce) * 2.0D;
            if (result.lengthSqr() > 1.0E-6D) {
                entity.setDeltaMovement(result.normalize().scale(limit));
            }
            entity.resetFallDistance();
            entity.hurtMarked = true;

            if (entity instanceof LivingEntity livingEntity && appliedEffect != null) {
                livingEntity.addEffect(new MobEffectInstance(appliedEffect, effectDuration, effectAmplifier));
            }
            if (entity instanceof ServerPlayer serverPlayer) {
                serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
            }
        }
        setChanged();
        BlockHelper.updateState(level, worldPosition);
    }
}
