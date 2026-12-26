package com.hp.malumbackport.content.entity;

import com.hp.malumbackport.content.item.UnwindingChaosStaffItem;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.registry.ModEntities;
import com.hp.malumbackport.registry.ModItems;
import com.hp.malumbackport.registry.ModSounds;
import com.sammy.malum.common.entity.bolt.AbstractBoltProjectileEntity;
import com.sammy.malum.common.entity.nitrate.EthericNitrateEntity;
import com.sammy.malum.registry.client.ParticleRegistry;
import com.sammy.malum.registry.common.ParticleEffectTypeRegistry;
import com.sammy.malum.visual_effects.SpiritLightSpecs;
import com.sammy.malum.visual_effects.networked.ParticleEffectType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import team.lodestar.lodestone.handlers.RenderHandler;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.particle.SimpleParticleOptions;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.LodestoneWorldParticle;
import team.lodestar.lodestone.systems.particle.world.behaviors.components.SparkBehaviorComponent;
import team.lodestar.lodestone.systems.rendering.trail.TrailPointBuilder;

import java.util.function.Consumer;

/**
 * 熵焰法弹实体（由解缚混沌法杖发射）：携带三条拖尾（主轨迹 + 双反向旋转轨迹），
 * 命中目标点燃 4 秒，最大存活 60 tick，并联动法杖充能冷却缩减。
 */
public class EntropicFlameBoltEntity extends AbstractBoltProjectileEntity {

    /** 扩展长度主拖尾（32 节点）。 */
    public final TrailPointBuilder longTrailPointBuilder = TrailPointBuilder.create(32);
    /** 第一条旋转拖尾（24 节点）。 */
    public final TrailPointBuilder primarySpinningTrailPointBuilder = TrailPointBuilder.create(24);
    /** 第二条反向旋转拖尾（24 节点）。 */
    public final TrailPointBuilder secondarySpinningTrailPointBuilder = TrailPointBuilder.create(24);

    public EntropicFlameBoltEntity(Level level) {
        super(ModEntities.ENTROPIC_FLAME_BOLT.get(), level);
        this.noPhysics = false;
    }

    public EntropicFlameBoltEntity(Level level, double x, double y, double z) {
        this(level);
        setPos(x, y, z);
        this.noPhysics = false;
    }

    @Override
    public float getOrbitingTrailDistance() {
        return 0.2f + random.nextFloat() * 0.4f;
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        AABB boundingBox = getBoundingBox();
        setBoundingBox(boundingBox.deflate(0.25f));
        HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hitResult instanceof BlockHitResult blockHitResult) {
            if (!level().isClientSide && level() instanceof ServerLevel serverLevel && !fadingAway && spawnDelay <= 0) {
                sendImpactEffect(serverLevel, position().add(getDeltaMovement().scale(0.25f)));
            }
            super.onHitBlock(blockHitResult);
        }
        setBoundingBox(boundingBox);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (fadingAway || spawnDelay > 0) {
            return;
        }
        if (result.getEntity() instanceof LivingEntity livingEntity) {
            livingEntity.setSecondsOnFire(4);
        }
        super.onHitEntity(result);
    }

    @Override
    public void onDealDamage(LivingEntity target) {
        if (level() instanceof ServerLevel serverLevel) {
            sendImpactEffect(serverLevel, position().add(getDeltaMovement().scale(0.5f)));
            if (getOwner() instanceof LivingEntity owner) {
                if (target.isDeadOrDying()) {
                    UnwindingChaosStaffItem.onFireKillEntity(serverLevel, owner, target);
                }
            }
        }
    }

    private void sendImpactEffect(ServerLevel serverLevel, Vec3 pos) {
        Vec3 dir = getDeltaMovement().reverse().normalize();
        CompoundTag extra = new CompoundTag();
        extra.putDouble("dx", dir.x);
        extra.putDouble("dy", dir.y);
        extra.putDouble("dz", dir.z);
        ModNetwork.sendToNear(serverLevel, pos.x, pos.y, pos.z, 48.0D,
                new SpawnBackportParticlePacket(SpawnBackportParticlePacket.EffectId.ENTROPIC_BOLT_IMPACT,
                        pos.x, pos.y, pos.z, extra));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (spawnDelay > 0) {
                return;
            }
            float offsetScale = fadingAway ? 0.0f : getOrbitingTrailDistance();
            for (int i = 0; i < 2; i++) {
                float progress = (i + 1) * 0.5f;
                Vec3 pos = getPosition(progress);
                float scalar = (age + progress) / 2.0f;
                double xOffset1 = Math.cos(spinOffset + scalar) * offsetScale;
                double zOffset1 = Math.sin(spinOffset + scalar) * offsetScale;
                double xOffset2 = Math.cos(spinOffset + Math.PI + scalar) * offsetScale;
                double zOffset2 = Math.sin(spinOffset + Math.PI + scalar) * offsetScale;
                longTrailPointBuilder.addTrailPoint(pos);
                primarySpinningTrailPointBuilder.addTrailPoint(pos.add(xOffset1, 0, zOffset1));
                secondarySpinningTrailPointBuilder.addTrailPoint(pos.add(xOffset2, 0, zOffset2));
            }
            longTrailPointBuilder.tickTrailPoints();
            primarySpinningTrailPointBuilder.tickTrailPoints();
            secondarySpinningTrailPointBuilder.tickTrailPoints();
        }
    }

    @Override
    public void playSound(SoundEvent sound, float volume, float pitch) {
        super.playSound(sound, volume, pitch - 0.2f);
        super.playSound(ModSounds.UNWINDING_CHAOS_CHARGE.get(), Math.max(0.05f, volume - 0.2f), pitch + 0.5f);
        super.playSound(ModSounds.UNWINDING_CHAOS_REVERBERATE.get(), Math.max(0.05f, volume - 0.2f), pitch + 0.5f);
    }

    @Override
    public int getMaxAge() {
        return 60;
    }

    @Override
    public ParticleEffectType getImpactParticleEffect() {
        return ParticleEffectTypeRegistry.AURIC_BOLT_IMPACT;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.UNWINDING_CHAOS.get();
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void spawnParticles() {
        Level level = level();
        Vec3 pos = position();
        float scalar = getVisualEffectScalar();
        Vec3 norm = getDeltaMovement().lengthSqr() > 1.0E-6D ? getDeltaMovement().normalize().scale(0.05f) : Vec3.ZERO;
        var lightSpecs = SpiritLightSpecs.spiritLightSpecs(level, pos, UnwindingChaosStaffItem.AURIC_COLOR_DATA);
        lightSpecs.getBuilder()
                .modifyData(b -> b.getScaleData(), d -> d.multiplyValue(3.0f * scalar))
                .setRenderTarget(RenderHandler.LATE_DELAYED_RENDER)
                .multiplyLifetime(2.5f)
                .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                .enableForcedSpawn()
                .setMotion(norm);
        lightSpecs.getBloomBuilder()
                .setRenderTarget(RenderHandler.LATE_DELAYED_RENDER)
                .multiplyLifetime(1.5f)
                .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                .setMotion(norm);
        lightSpecs.spawnParticles();

        Consumer<LodestoneWorldParticle> behavior = p -> p.setParticleSpeed(p.getParticleSpeed().scale(0.98f));
        float min = Math.min(1.0f, 2.0f * scalar);
        WorldParticleBuilder.create(ParticleRegistry.BOLT,
                        new SparkBehaviorComponent(GenericParticleData.create(1.8f * scalar, 2.4f * scalar, 0.1f * scalar).setEasing(Easing.CUBIC_IN).build()))
                .setTransparencyData(GenericParticleData.create(0.5f * min, 0.0f).setEasing(Easing.SINE_IN_OUT, Easing.SINE_IN).build())
                .setScaleData(GenericParticleData.create(1.2f * scalar, 0.1f * scalar).setEasing(Easing.SINE_IN_OUT).build())
                .setSpritePicker(SimpleParticleOptions.ParticleSpritePicker.WITH_AGE)
                .setRenderTarget(RenderHandler.LATE_DELAYED_RENDER)
                .setLifetime(Math.min(2 + age, 16))
                .setColorData(UnwindingChaosStaffItem.AURIC_COLOR_DATA)
                .addTickActor(behavior)
                .enableForcedSpawn()
                .setMotion(norm)
                .enableNoClip()
                .spawn(level, pos.x, pos.y, pos.z);

        WorldParticleBuilder.create(ParticleRegistry.BOLT,
                        new SparkBehaviorComponent(GenericParticleData.create(2.0f * scalar, 2.8f * scalar, 0.3f * scalar).setEasing(Easing.CUBIC_IN).build()))
                .setTransparencyData(GenericParticleData.create(0.6f * min, 0.3f * min, 0.0f).setEasing(Easing.SINE_IN_OUT, Easing.SINE_IN).build())
                .setColorData(ColorParticleData.create(new java.awt.Color(235, 62, 46), new java.awt.Color(158, 22, 74)).setCoefficient(3.0f).build())
                .setScaleData(GenericParticleData.create(1.5f * scalar, 0.3f * scalar).setEasing(Easing.SINE_IN_OUT).build())
                .setSpritePicker(SimpleParticleOptions.ParticleSpritePicker.WITH_AGE)
                .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                .setLifetime(Math.min(3 + age, 24))
                .setMotion(norm.scale(0.5f))
                .addTickActor(behavior)
                .enableForcedSpawn()
                .enableNoClip()
                .spawn(level, pos.x, pos.y, pos.z);
    }
}
