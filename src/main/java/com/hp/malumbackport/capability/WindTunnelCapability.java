package com.hp.malumbackport.capability;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.network.SyncWindTunnelPacket;
import com.hp.malumbackport.registry.ModMobEffects;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;

import java.util.UUID;

/**
 * 实体风洞运动能力（对应 1.8.2 WindTunnelData）：处理风道推力、向心聚拢、减重力与客户端拖尾粒子。
 */
@AutoRegisterCapability
public class WindTunnelCapability {

    public static final UUID WIND_TUNNEL_GRAVITY_UUID = UUID.fromString("c4c152fa-8e23-4ef8-a4a8-19f3d9a871b2");

    private int activeTime;
    private int directionOrdinal = -1;
    private float strength;
    private boolean modified;
    private double centerX;
    private double centerY;
    private double centerZ;
    private boolean dirty;

    public boolean isInWindTunnel() {
        return activeTime > 0 && directionOrdinal >= 0;
    }

    public int getActiveTime() {
        return activeTime;
    }

    public Direction getDirection() {
        return directionOrdinal >= 0 && directionOrdinal < Direction.values().length
                ? Direction.values()[directionOrdinal] : null;
    }

    public float getStrength() {
        return strength;
    }

    public boolean isModified() {
        return modified;
    }

    /**
     * 当实体处于运行中的风道区域内时，由 GustIgniterBlockEntity 每 tick 刷新风道参数。
     */
    public void refreshWindTunnel(Direction direction, float strength, boolean modified, Vec3 axisCenter) {
        this.activeTime = Math.min(this.activeTime + 2, 10);
        this.directionOrdinal = direction.ordinal();
        this.strength = strength;
        this.modified = modified;
        this.centerX = axisCenter.x;
        this.centerY = axisCenter.y;
        this.centerZ = axisCenter.z;
        this.dirty = true;
    }

    public void tick(Entity entity) {
        if (activeTime <= 0 || directionOrdinal < 0) {
            removeGravityModifier(entity);
            return;
        }
        Direction dir = getDirection();
        if (dir == null) {
            activeTime = 0;
            removeGravityModifier(entity);
            return;
        }

        // 1. 施加风道推力与中心轴聚拢
        Vec3 pushDir = Vec3.atLowerCornerOf(dir.getNormal());
        if (modified) {
            pushDir = pushDir.scale(-1.0D);
        }
        double speedFactor = 0.08D + Math.min(strength, 32.0f) * 0.014D;
        Vec3 currentVel = entity.getDeltaMovement();

        // 计算垂直于风向的偏心回正力
        Vec3 pos = entity.position().add(0.0D, entity.getBbHeight() * 0.5D, 0.0D);
        Vec3 toAxis = new Vec3(centerX - pos.x, centerY - pos.y, centerZ - pos.z);
        double along = toAxis.dot(pushDir);
        Vec3 lateral = toAxis.subtract(pushDir.scale(along)).scale(0.06D);

        Vec3 targetVel = currentVel.scale(0.86D).add(pushDir.scale(speedFactor)).add(lateral);
        double maxSpeed = 0.65D + Math.min(strength, 32.0f) * 0.035D;
        if (targetVel.length() > maxSpeed) {
            targetVel = targetVel.normalize().scale(maxSpeed);
        }
        entity.setDeltaMovement(targetVel);
        entity.resetFallDistance();
        if (entity instanceof Player) {
            entity.hurtMarked = true;
        }

        // 2. 应用减重力与升浮（Lifted）效果
        applyGravityModifier(entity);
        if (!entity.level().isClientSide && entity instanceof LivingEntity living) {
            if (modified || dir == Direction.UP) {
                living.addEffect(new MobEffectInstance(ModMobEffects.LIFTED.get(), 25, 0, true, false, true));
            }
        }

        // 3. 服务端按节奏生成风流拖尾粒子
        if (!entity.level().isClientSide && entity.level() instanceof ServerLevel serverLevel) {
            int interval = entity instanceof Player ? 4 : 20;
            if (entity.tickCount % interval == 0) {
                CompoundTag extra = new CompoundTag();
                extra.putDouble("vx", pushDir.x * 0.25D);
                extra.putDouble("vy", pushDir.y * 0.25D);
                extra.putDouble("vz", pushDir.z * 0.25D);
                ModNetwork.sendToNear(serverLevel, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), 48.0D,
                        new SpawnBackportParticlePacket(SpawnBackportParticlePacket.EffectId.WIND_TRAIL,
                                entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), extra));
            }
        }

        activeTime--;
        if (activeTime <= 0) {
            directionOrdinal = -1;
            removeGravityModifier(entity);
            dirty = true;
        }
        if (dirty && !entity.level().isClientSide) {
            syncToClients(entity);
            dirty = false;
        }
    }

    private void applyGravityModifier(Entity entity) {
        if (entity instanceof LivingEntity living) {
            AttributeInstance attr = living.getAttribute(ForgeMod.ENTITY_GRAVITY.get());
            if (attr != null) {
                double reduction = -Math.min(activeTime, 4) / 4.0D * 0.85D;
                AttributeModifier existing = attr.getModifier(WIND_TUNNEL_GRAVITY_UUID);
                if (existing == null || Math.abs(existing.getAmount() - reduction) > 0.05D) {
                    attr.removeModifier(WIND_TUNNEL_GRAVITY_UUID);
                    attr.addTransientModifier(new AttributeModifier(WIND_TUNNEL_GRAVITY_UUID,
                            MalumBackport.MOD_ID + ":wind_tunnel_gravity", reduction, AttributeModifier.Operation.MULTIPLY_TOTAL));
                }
            }
        } else {
            // 非生物实体（物品、箭矢等）直接抵消重力下拉
            entity.setDeltaMovement(entity.getDeltaMovement().add(0.0D, 0.035D, 0.0D));
        }
    }

    private void removeGravityModifier(Entity entity) {
        if (entity instanceof LivingEntity living) {
            AttributeInstance attr = living.getAttribute(ForgeMod.ENTITY_GRAVITY.get());
            if (attr != null && attr.getModifier(WIND_TUNNEL_GRAVITY_UUID) != null) {
                attr.removeModifier(WIND_TUNNEL_GRAVITY_UUID);
            }
        }
    }

    public void syncToClients(Entity entity) {
        if (!entity.level().isClientSide) {
            ModNetwork.sendToTrackingAndSelf(entity, new SyncWindTunnelPacket(
                    entity.getId(), activeTime, directionOrdinal, strength, modified, centerX, centerY, centerZ));
        }
    }

    public void applyClientSync(int activeTime, int directionOrdinal, float strength, boolean modified,
                                double cx, double cy, double cz) {
        this.activeTime = activeTime;
        this.directionOrdinal = directionOrdinal;
        this.strength = strength;
        this.modified = modified;
        this.centerX = cx;
        this.centerY = cy;
        this.centerZ = cz;
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("ActiveTime", activeTime);
        tag.putInt("Dir", directionOrdinal);
        tag.putFloat("Strength", strength);
        tag.putBoolean("Modified", modified);
        tag.putDouble("CX", centerX);
        tag.putDouble("CY", centerY);
        tag.putDouble("CZ", centerZ);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        this.activeTime = tag.getInt("ActiveTime");
        this.directionOrdinal = tag.contains("Dir") ? tag.getInt("Dir") : -1;
        this.strength = tag.getFloat("Strength");
        this.modified = tag.getBoolean("Modified");
        this.centerX = tag.getDouble("CX");
        this.centerY = tag.getDouble("CY");
        this.centerZ = tag.getDouble("CZ");
    }
}
