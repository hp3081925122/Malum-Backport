package com.hp.malumbackport.core.system;

import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.registry.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 1.20.1 无破坏风压冲击波工具（替代 1.21 SimpleExplosionDamageCalculator / WindCharge 爆炸）。
 * 供风核（WindNucleusItem）与升腾锋刃之戒（CurioRisingEdgeRing）共用。
 */
public class WindBurstHelper {

    /**
     * 在指定位置触发无方块破坏的风压爆发。
     *
     * @param level            世界
     * @param source           施放者（可空）
     * @param center           爆发中心
     * @param radius           影响半径
     * @param knockbackPower   击退/抬升力度
     * @param directionalPush  若非空，则将受影响实体朝该方向施加定向推力（风核逻辑）；否则按径向弹飞
     * @param affectSelf       是否对施放者自身生效
     */
    public static void triggerWindBurst(Level level, @Nullable Entity source, Vec3 center,
                                        float radius, float knockbackPower,
                                        @Nullable Vec3 directionalPush, boolean affectSelf) {
        if (level.isClientSide) {
            return;
        }
        level.playSound(null, center.x, center.y, center.z,
                ModSounds.WIND_BURST.get(), SoundSource.PLAYERS,
                1.0f, 0.85f + level.random.nextFloat() * 0.3f);

        if (level instanceof ServerLevel serverLevel) {
            CompoundTag extra = new CompoundTag();
            extra.putFloat("radius", radius);
            ModNetwork.sendToNear(serverLevel, center.x, center.y, center.z, 64.0D,
                    new SpawnBackportParticlePacket(SpawnBackportParticlePacket.EffectId.WIND_BURST,
                            center.x, center.y, center.z, extra));
        }

        AABB box = new AABB(center, center).inflate(radius);
        List<Entity> entities = level.getEntities((Entity) null, box, e -> e.isAlive() && !e.isSpectator());
        for (Entity entity : entities) {
            if (!affectSelf && entity == source) {
                continue;
            }
            double dist = entity.position().add(0, entity.getBbHeight() * 0.5D, 0).distanceTo(center);
            if (dist > radius) {
                continue;
            }
            double falloff = 1.0D - (dist / radius) * 0.45D;
            double scale = GeasEffectHandler.getExplosionKnockbackScale(entity);
            Vec3 impulse;
            if (directionalPush != null && directionalPush.lengthSqr() > 1.0E-4D) {
                double targetSpeed = Math.max(entity.getDeltaMovement().length(), knockbackPower) * scale;
                impulse = directionalPush.normalize().scale(targetSpeed);
                entity.setDeltaMovement(impulse);
            } else {
                Vec3 dir = entity.position().add(0, entity.getBbHeight() * 0.5D, 0).subtract(center);
                if (dir.lengthSqr() < 1.0E-4D) {
                    dir = new Vec3(0.0D, 1.0D, 0.0D);
                } else {
                    dir = dir.normalize();
                }
                double vy = Math.max(dir.y * knockbackPower * falloff, 0.55D * knockbackPower) * scale;
                impulse = new Vec3(dir.x * knockbackPower * falloff * scale, vy, dir.z * knockbackPower * falloff * scale);
                entity.setDeltaMovement(entity.getDeltaMovement().add(impulse));
            }
            entity.hurtMarked = true;
            if (entity instanceof LivingEntity living) {
                living.resetFallDistance();
            }
        }
    }
}
