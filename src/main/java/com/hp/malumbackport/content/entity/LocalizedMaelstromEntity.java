package com.hp.malumbackport.content.entity;

import com.hp.malumbackport.content.item.CurioHowlingMaelstromRing;
import com.hp.malumbackport.registry.ModEntities;
import com.sammy.malum.common.entity.scythe.AbstractScytheProjectileEntity;
import com.sammy.malum.registry.client.ParticleRegistry;
import com.sammy.malum.registry.common.SoundRegistry;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import team.lodestar.lodestone.handlers.RenderHandler;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.particle.SimpleParticleOptions;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;

/**
 * 局部旋涡实体（由呼啸旋涡之戒在镰刀命中/停留时生成）：
 * 每 5 tick 对周围 2 格内目标造成 20% 物理+魔法伤害并减速 0.7 倍，保留持续时间与双拖尾效果。
 */
public class LocalizedMaelstromEntity extends AbstractScytheProjectileEntity {

    public LocalizedMaelstromEntity(Level level) {
        super(ModEntities.LOCALIZED_MAELSTROM.get(), level);
    }

    public LocalizedMaelstromEntity(Level level, double x, double y, double z) {
        super(ModEntities.LOCALIZED_MAELSTROM.get(), x, y, z, level);
    }

    public float getScytheDamage() {
        return this.damage;
    }

    public float getScytheMagicDamage() {
        return this.magicDamage;
    }

    @Override
    public void tick() {
        super.tick();
        Level level = level();
        if (level instanceof ServerLevel serverLevel) {
            returnTimer--;
            if (returnTimer <= 0) {
                remove(RemovalReason.DISCARDED);
                return;
            }
            if (getOwner() instanceof LivingEntity scytheOwner) {
                CurioHowlingMaelstromRing.handleMaelstrom(serverLevel, scytheOwner, this);
                playSound();
            }
        } else {
            spawnMaelstromParticles();
        }
    }

    public void playSound() {
        if (age % 2 == 0) {
            float pitch = (float) (0.8f + Math.sin(level().getGameTime() * 0.5f) * 0.2f);
            float volumeScalar = Mth.clamp(age / 12.0f, 0.0f, 1.0f);
            if (isInWater()) {
                volumeScalar *= 0.2f;
                pitch *= 0.5f;
            }
            SoundHelper.playSound(this, SoundRegistry.SCYTHE_SWEEP.get(), 0.4f * volumeScalar, pitch);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public void spawnMaelstromParticles() {
        Level level = level();
        if (age % 2 != 0) {
            return;
        }
        Vec3 pos = position();
        double angle = random.nextDouble() * Math.PI * 2.0D;
        double radius = 0.6D + random.nextDouble() * 1.4D;
        double px = pos.x + Math.cos(angle) * radius;
        double py = pos.y + (random.nextDouble() - 0.5D) * 0.6D;
        double pz = pos.z + Math.sin(angle) * radius;
        WorldParticleBuilder.create(ParticleRegistry.SLASH)
                .setRenderTarget(RenderHandler.LATE_DELAYED_RENDER)
                .setTransparencyData(GenericParticleData.create(0.75f, 0.0f).setEasing(Easing.SINE_IN_OUT).build())
                .setScaleData(GenericParticleData.create(0.35f, 0.7f, 0.1f).setEasing(Easing.SINE_OUT, Easing.SINE_IN).build())
                .setSpinData(SpinParticleData.createRandomDirection(random, RandomHelper.randomBetween(random, 0.2f, 0.45f)).randomSpinOffset(random).build())
                .setSpritePicker(SimpleParticleOptions.ParticleSpritePicker.WITH_AGE)
                .setColorData(SpiritTypeRegistry.AERIAL_SPIRIT.createColorData().build())
                .setLifetime(10)
                .setMotion(-Math.sin(angle) * 0.12D, 0.02D, Math.cos(angle) * 0.12D)
                .enableNoClip()
                .spawn(level, px, py, pz)
                .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                .spawn(level, px, py, pz);
    }
}
