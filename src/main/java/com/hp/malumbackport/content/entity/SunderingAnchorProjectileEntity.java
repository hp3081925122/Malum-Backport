package com.hp.malumbackport.content.entity;

import com.hp.malumbackport.content.item.SunderingAnchorItem;
import com.hp.malumbackport.content.item.TemporarilyDisabledItem;
import com.hp.malumbackport.core.system.DelayedDamageHandler;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.registry.ModDamageTypes;
import com.hp.malumbackport.registry.ModEntities;
import com.hp.malumbackport.registry.ModItems;
import com.hp.malumbackport.registry.ModMobEffects;
import com.hp.malumbackport.registry.ModSounds;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.client.ParticleRegistry;
import com.sammy.malum.registry.common.DamageTypeRegistry;
import com.sammy.malum.visual_effects.SpiritLightSpecs;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import team.lodestar.lodestone.handlers.RenderHandler;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.particle.SimpleParticleOptions;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.LodestoneWorldParticle;
import team.lodestar.lodestone.systems.particle.world.behaviors.components.DirectionalBehaviorComponent;
import team.lodestar.lodestone.systems.rendering.trail.TrailPointBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * 裂界锚投射物实体：最多弹跳 20 次、单目标最多命中 5 次、80 tick 自动返航，
 * 使用膨胀碰撞箱手动检测目标并触发 5 段物理+魔法延迟连击与憎恨叠加，返航时归还原物品。
 */
public class SunderingAnchorProjectileEntity extends ThrowableItemProjectile {

    private static final EntityDataAccessor<Boolean> DATA_RETURNING = SynchedEntityData.defineId(
            SunderingAnchorProjectileEntity.class, EntityDataSerializers.BOOLEAN);

    public final TrailPointBuilder trailPointBuilder = TrailPointBuilder.create(60);
    public final TrailPointBuilder spinningTrailPointBuilder = TrailPointBuilder.create(8);
    public float spinOffset = (float) (random.nextFloat() * Math.PI * 2);

    protected float damage;
    protected float magicDamage;
    public int age;

    public int reboundDelay;
    public int bounceCount;

    public boolean isReturning;
    public int returnTimer;

    public int slot;

    private final List<Entity> ignoredTargets = new ArrayList<>();
    private final Object2IntOpenHashMap<Entity> hitCount = new Object2IntOpenHashMap<>();
    private LivingEntity forcedTarget;

    public SunderingAnchorProjectileEntity(Level level) {
        super(ModEntities.SUNDERING_ANCHOR.get(), level);
        this.noPhysics = false;
    }

    public SunderingAnchorProjectileEntity(Level level, double x, double y, double z) {
        this(level);
        setPos(x, y, z);
        this.noPhysics = true;
    }

    public void setData(LivingEntity owner, float damage, float magicDamage, int slot) {
        setOwner(owner);
        this.damage = damage;
        this.magicDamage = magicDamage;
        this.slot = slot;
    }

    /**
     * 立即强制进入返航状态（供玩家再次右键锚之灵魂提前召回）。
     */
    public void forceReturn() {
        this.isReturning = true;
        this.forcedTarget = null;
        this.entityData.set(DATA_RETURNING, true);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_RETURNING, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (DATA_RETURNING.equals(key)) {
            this.isReturning = this.entityData.get(DATA_RETURNING);
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.SUNDERING_ANCHOR.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if (damage != 0) {
            compound.putFloat("damage", damage);
        }
        if (magicDamage != 0) {
            compound.putFloat("magicDamage", magicDamage);
        }
        if (age != 0) {
            compound.putInt("age", age);
        }
        if (reboundDelay != 0) {
            compound.putInt("reboundDelay", reboundDelay);
        }
        if (bounceCount != 0) {
            compound.putInt("bounceCount", bounceCount);
        }
        if (isReturning) {
            compound.putBoolean("isReturning", true);
        }
        if (returnTimer != 0) {
            compound.putInt("returnTimer", returnTimer);
        }
        if (slot != 0) {
            compound.putInt("slot", slot);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        damage = compound.getFloat("damage");
        magicDamage = compound.getFloat("magicDamage");
        age = compound.getInt("age");
        reboundDelay = compound.getInt("reboundDelay");
        bounceCount = compound.getInt("bounceCount");
        isReturning = compound.getBoolean("isReturning");
        entityData.set(DATA_RETURNING, isReturning);
        returnTimer = compound.getInt("returnTimer");
        slot = compound.getInt("slot");
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        revalidateTarget();
        bounce();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (isReturning) {
            return;
        }
        if (forcedTarget != null && forcedTarget.isAlive()) {
            if (position().distanceTo(forcedTarget.position()) < 2.0f) {
                return;
            }
        }
        super.onHitBlock(result);
        if (result.getDirection().getAxis().isVertical()) {
            setDeltaMovement(getDeltaMovement().multiply(1, -1, 1));
        } else if (result.getDirection().getAxis() == Direction.Axis.X) {
            setDeltaMovement(getDeltaMovement().multiply(-1, 1, 1));
        } else if (result.getDirection().getAxis() == Direction.Axis.Z) {
            setDeltaMovement(getDeltaMovement().multiply(1, 1, -1));
        }
        jumbleMovement(0.2f);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (level() instanceof ServerLevel serverLevel) {
            hitTarget(serverLevel, result.getEntity());
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        // 禁用原版窄碰撞检测，统一由 tick 中的膨胀盒检测接管，避免弹跳死循环
        return false;
    }

    protected boolean canHitEntityCustom(Entity target) {
        if (target.equals(getOwner())) {
            return false;
        }
        if (target instanceof SunderingAnchorProjectileEntity) {
            return false;
        }
        if (ignoredTargets.contains(target)) {
            return false;
        }
        if (hitCount.getInt(target) >= 5) {
            return false;
        }
        return super.canHitEntity(target);
    }

    @Override
    public void tick() {
        Vec3 prevMovement = getDeltaMovement();
        super.tick();
        Vec3 currentMovement = getDeltaMovement();
        if (currentMovement.lengthSqr() > 1.0E-6D && prevMovement.lengthSqr() > 1.0E-6D) {
            setDeltaMovement(currentMovement.normalize().scale(prevMovement.length()));
        }

        age++;
        returnTimer++;
        if (level() instanceof ServerLevel serverLevel) {
            AABB aabb = getBoundingBox().inflate(2.0D);
            for (Entity target : serverLevel.getEntities(this, aabb, this::canHitEntityCustom)) {
                if (getOwner() instanceof LivingEntity owner && target.isAlliedTo(owner)) {
                    continue;
                }
                onHit(new EntityHitResult(target));
            }
            if (age % 20 == 0) {
                revalidateTarget();
                selectNearestTarget(serverLevel);
            }
            if (isReturning) {
                if (getOwner() instanceof LivingEntity owner && owner.isAlive() && owner.level() == serverLevel) {
                    Vec3 ownerPos = owner.position().add(0, owner.getBbHeight() * 0.6f, 0);
                    float velocityLimit = 3.0f;
                    Vec3 motion = getDeltaMovement();
                    double velocity = Mth.clamp(motion.length() * 1.25f, 0.5f, velocityLimit);
                    Vec3 returnMotion = ownerPos.subtract(position()).normalize().scale(velocity);
                    setDeltaMovement(motion.lerp(returnMotion, 0.3f));

                    if (isAlive() && distanceTo(owner) < 2.5f) {
                        SoundHelper.playSound(owner, ModSounds.SUNDERING_ANCHOR_RETURNS.get(), 0.5f,
                                RandomHelper.randomBetween(serverLevel.getRandom(), 1.5f, 2.0f));
                        if (owner instanceof ServerPlayer player) {
                            float cooldownScalar = hitCount.isEmpty() ? 0.25f : 1.0f;
                            TemporarilyDisabledItem.enable(player, slot, getUUID());
                            SunderingAnchorItem.applyCooldown(getItem(), player, cooldownScalar);
                        }
                        remove(RemovalReason.DISCARDED);
                    }
                } else if (age > 200) {
                    remove(RemovalReason.DISCARDED);
                }
            } else {
                if (bounceCount >= 20 || returnTimer > 80) {
                    returnToOwner();
                }
                if (reboundDelay > 0) {
                    reboundDelay--;
                    if (reboundDelay == 0) {
                        selectNearestTarget(serverLevel);
                    }
                }
                homeIn(serverLevel);
            }
        } else {
            spawnParticles();
            Vec3 projectileDirection = getDeltaMovement().normalize();
            if (projectileDirection.lengthSqr() > 1.0E-6D) {
                float yRot = (float) (Mth.atan2(projectileDirection.x, projectileDirection.z) * (180.0D / Math.PI));
                float yaw = (float) Math.toRadians(yRot);
                Vec3 left = new Vec3(-Math.cos(yaw), 0, Math.sin(yaw));
                Vec3 up = left.cross(projectileDirection);
                Vec3 newMotion = left.scale(0.1f - random.nextFloat() * 0.2f).add(up.scale(0.1f - random.nextFloat() * 0.2f));
                setDeltaMovement(getDeltaMovement().lerp(newMotion, 0.2f));
                float offsetScale = Mth.clampedLerp(0.1f, 0.3f, getVisualEffectScalar());
                for (int i = 0; i < 2; i++) {
                    float progress = (i + 1) * 0.5f;
                    Vec3 position = getPosition(progress);
                    float scalar = (age + progress) / 2.0f;
                    double xOffset = Math.cos(spinOffset + scalar) * offsetScale;
                    double zOffset = Math.sin(spinOffset + scalar) * offsetScale;
                    trailPointBuilder.addTrailPoint(position);
                    spinningTrailPointBuilder.addTrailPoint(position.add(left.scale(xOffset)).add(up.scale(zOffset)));
                }
            }
            trailPointBuilder.tickTrailPoints();
            spinningTrailPointBuilder.tickTrailPoints();
        }
    }

    @Override
    public @NotNull SoundSource getSoundSource() {
        return getOwner() != null ? getOwner().getSoundSource() : SoundSource.PLAYERS;
    }

    @Override
    public void shootFromRotation(@NotNull Entity shooter, float rotationPitch, float rotationYaw, float pitchOffset, float velocity, float inaccuracy) {
        float f = -Mth.sin(rotationYaw * ((float) Math.PI / 180F)) * Mth.cos(rotationPitch * ((float) Math.PI / 180F));
        float f1 = -Mth.sin((rotationPitch + pitchOffset) * ((float) Math.PI / 180F));
        float f2 = Mth.cos(rotationYaw * ((float) Math.PI / 180F)) * Mth.cos(rotationPitch * ((float) Math.PI / 180F));
        this.shoot(f, f1, f2, velocity, inaccuracy);
    }

    public void jumbleMovement(float weight) {
        float randomRotationX = (float) (Math.random() * Math.PI * 2);
        float randomRotationY = (float) (Math.random() * Math.PI * 2);
        float randomRotationZ = (float) (Math.random() * Math.PI * 2);
        Vec3 motion = getDeltaMovement();
        Vec3 newMotion = motion.xRot(randomRotationX).yRot(randomRotationY);
        double cosZ = Math.cos(randomRotationZ);
        double sinZ = Math.sin(randomRotationZ);
        double x = newMotion.x * cosZ - newMotion.y * sinZ;
        double y = newMotion.x * sinZ + newMotion.y * cosZ;
        double z = newMotion.z;
        Vec3 lerp = motion.lerp(new Vec3(x, y, z), weight);
        if (lerp.lengthSqr() > 1.0E-6D) {
            setDeltaMovement(lerp.normalize().scale(motion.length()));
        }
    }

    public void selectNearestTarget(ServerLevel level) {
        Entity owner = getOwner();
        if (owner == null) {
            return;
        }
        List<LivingEntity> entities = getTargets(level, target -> hitCount.getInt(target) < 5);
        if (entities.isEmpty()) {
            forcedTarget = null;
            returnToOwner();
            return;
        }
        if (entities.size() == 1) {
            forcedTarget = entities.get(0);
        } else {
            forcedTarget = entities.stream()
                    .filter(e -> !ignoredTargets.contains(e))
                    .min(Comparator.comparingDouble(e -> e.distanceToSqr(this)))
                    .orElse(null);
        }
        if (forcedTarget != null) {
            double speed = getDeltaMovement().length();
            for (int i = 0; i < 3; i++) {
                Vec3 distance = forcedTarget.position().subtract(position());
                if (distance.lengthSqr() > 1.0E-6D) {
                    Vec3 newMotion = getDeltaMovement().lerp(distance.normalize(), 0.3f);
                    if (newMotion.lengthSqr() > 1.0E-6D) {
                        setDeltaMovement(newMotion.normalize());
                    }
                }
            }
            setDeltaMovement(getDeltaMovement().scale(speed));
        }
    }

    public void hitTarget(ServerLevel level, Entity target) {
        if (getOwner() instanceof LivingEntity owner) {
            ignoredTargets.add(target);
            hitCount.addTo(target, 1);
            target.invulnerableTime = 0;
            DamageSource source = DamageTypeHelper.create(level(), DamageTypeRegistry.VOODOO, this, owner);
            float splitMagic = Math.max(this.magicDamage - 1.0f, 0.25f);
            boolean success = target.hurt(source, 1.0f);
            if (success && target instanceof LivingEntity livingEntity) {
                int slashCount = 5;
                int baseDelay = 8;
                float pitch = RandomHelper.randomBetween(level.getRandom(), 1.5f, 2.0f);
                SoundHelper.playSound(this, ModSounds.SUNDERING_ANCHOR_CUTS.get(), 2.0f, pitch);
                SunderingAnchorItem.applyHatred(livingEntity);
                for (int j = 0; j < slashCount; j++) {
                    int comboDelay = baseDelay + j;
                    DelayedDamageHandler.schedule(
                            level,
                            livingEntity,
                            owner,
                            ModDamageTypes.SUNDERING_ANCHOR_PHYSICAL_COMBO,
                            damage / slashCount,
                            splitMagic / slashCount,
                            comboDelay,
                            ModSounds.SUNDERING_ANCHOR_LASHES.get(),
                            () -> {
                                if (livingEntity.isAlive()) {
                                    CompoundTag extra = new CompoundTag();
                                    extra.putString("spirit", SunderingAnchorItem.getSunderingAnchorSpirit().identifier);
                                    ModNetwork.sendToNear(level, livingEntity.getX(),
                                            livingEntity.getY() + livingEntity.getBbHeight() * 0.5D,
                                            livingEntity.getZ(), 48.0D,
                                            new SpawnBackportParticlePacket(
                                                    SpawnBackportParticlePacket.EffectId.SUNDERING_ANCHOR_SWEEP,
                                                    livingEntity.getX(),
                                                    livingEntity.getY() + livingEntity.getBbHeight() * 0.5D,
                                                    livingEntity.getZ(),
                                                    extra));
                                }
                            }
                    );
                }
                selectNearestTarget(level);
                jumbleMovement(0.8f);
            }
        }
    }

    public void homeIn(ServerLevel level) {
        Vec3 motion = getDeltaMovement();
        Entity owner = getOwner();
        if (owner == null) {
            return;
        }
        Entity nearest;
        boolean demandAccuracy = true;

        if (forcedTarget != null && forcedTarget.isAlive() && !ignoredTargets.contains(forcedTarget)) {
            nearest = forcedTarget;
            demandAccuracy = false;
        } else if (owner.position().distanceTo(position()) > 30.0f) {
            nearest = owner;
            demandAccuracy = false;
        } else {
            List<LivingEntity> targets = getTargets(level, target -> !ignoredTargets.contains(target) && hitCount.getInt(target) < 5);
            nearest = targets.stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(this))).orElse(null);
        }
        if (nearest != null) {
            Vec3 nearestPosition = nearest.position().add(0, nearest.getBbHeight() / 2.0D, 0);
            Vec3 distance = nearestPosition.subtract(position());
            double speed = motion.length();
            Vec3 nextPosition = position().add(getDeltaMovement());
            if (demandAccuracy && nearest.distanceToSqr(nextPosition) > nearest.distanceToSqr(position())) {
                return;
            }
            if (distance.lengthSqr() < 1.0E-6D) {
                return;
            }
            Vec3 newMotion = distance.normalize();
            double dot = motion.lengthSqr() > 1.0E-6D ? motion.normalize().dot(newMotion) : 0.0D;
            if (demandAccuracy && dot < 0.1f) {
                return;
            }
            float angleScalar = Math.max(((Mth.abs((float) (0.5f - dot)) - 0.2f) * 2.5f), 0.4f);
            float factor = 0.125f * angleScalar;
            if (!demandAccuracy) {
                factor = Mth.clamp((float) (1.0D - distance.length() / 80.0D) * 2.0f, 0.1f, 0.5f);
            }
            double x = Mth.clampedLerp(motion.x, newMotion.x, factor);
            double y = Mth.clampedLerp(motion.y, newMotion.y, factor);
            double z = Mth.clampedLerp(motion.z, newMotion.z, factor);
            Vec3 blended = new Vec3(x, y, z);
            if (blended.lengthSqr() > 1.0E-6D) {
                setDeltaMovement(blended.normalize().scale(speed));
            }
        }
    }

    public List<LivingEntity> getTargets(ServerLevel level, Predicate<LivingEntity> extraFilter) {
        Entity owner = getOwner();
        if (owner == null) {
            return Collections.emptyList();
        }
        AABB aabb = getBoundingBox().inflate(30.0D);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, aabb,
                target -> isValidTarget(level, target, owner) && extraFilter.test(target));

        if (!targets.stream().allMatch(t -> t instanceof Player)) {
            // 除非周围全是玩家，否则过滤掉未携带憎恨效果的玩家目标
            targets.removeIf(t -> t instanceof Player player && !player.hasEffect(ModMobEffects.HATRED.get()));
        }
        return targets;
    }

    public boolean isValidTarget(ServerLevel level, LivingEntity target, Entity owner) {
        if (target == owner || target.isDeadOrDying() || target.isAlliedTo(owner)) {
            return false;
        }
        if (target instanceof TamableAnimal tamableAnimal && tamableAnimal.isTame()) {
            return false;
        }
        return hasLineOfSight(level, target);
    }

    public void returnToOwner() {
        if (age > 30) {
            isReturning = true;
            entityData.set(DATA_RETURNING, true);
        }
    }

    public void bounce() {
        bounceCount++;
        reboundDelay = 3;
        returnTimer -= 10;
    }

    public void revalidateTarget() {
        if (!ignoredTargets.isEmpty()) {
            float chance = 0.8f - ignoredTargets.size() * 0.1f;
            if (random.nextFloat() < chance) {
                ignoredTargets.remove(random.nextInt(ignoredTargets.size()));
            }
        }
    }

    public boolean hasLineOfSight(ServerLevel level, Entity target) {
        Vec3 from = new Vec3(getX(), getEyeY(), getZ());
        Vec3 to = new Vec3(target.getX(), target.getEyeY(), target.getZ());
        BlockHitResult clipResult = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        return clipResult.getType() == HitResult.Type.MISS;
    }

    public float getVisualEffectScalar() {
        return age < 8 ? age / 8.0f : 1.0f;
    }

    @OnlyIn(Dist.CLIENT)
    public void spawnParticles() {
        Level level = level();
        float scalar = getVisualEffectScalar();
        Vec3 direction = getDeltaMovement();
        Vec3 norm = direction.lengthSqr() > 1.0E-6D ? direction.normalize().scale(0.05f) : Vec3.ZERO;
        MalumSpiritType spirit = SunderingAnchorItem.getSunderingAnchorSpirit();
        var lightSpecs = SpiritLightSpecs.spiritLightSpecs(level, position(), spirit);
        lightSpecs.getBuilder()
                .setRenderTarget(RenderHandler.LATE_DELAYED_RENDER)
                .multiplyLifetime(5.0f)
                .setMotion(norm);
        lightSpecs.getBloomBuilder()
                .setRenderTarget(RenderHandler.LATE_DELAYED_RENDER)
                .multiplyLifetime(5.0f)
                .setMotion(norm);
        lightSpecs.spawnParticles();

        Consumer<LodestoneWorldParticle> behavior = p -> p.setParticleSpeed(p.getParticleSpeed().scale(0.95f));
        Vec3 dirNorm = direction.lengthSqr() > 1.0E-6D ? direction.normalize() : new Vec3(0, 0, 1);
        float count = 1.0f + (float) direction.length() * 3.0f;
        for (int i = 0; i < count; i++) {
            spirit = SunderingAnchorItem.getSunderingAnchorSpirit();
            Vec3 pos = getPosition(i / count);
            WorldParticleBuilder.create(ParticleRegistry.SLASH, new DirectionalBehaviorComponent(dirNorm))
                    .setTransparencyData(GenericParticleData.create(0.9f * scalar, 0.7f * scalar, 0.0f).setEasing(Easing.SINE_IN_OUT, Easing.SINE_IN).build())
                    .setSpinData(SpinParticleData.createRandomDirection(random, RandomHelper.randomBetween(random, 0.25f, 0.5f)).randomSpinOffset(random).build())
                    .setScaleData(GenericParticleData.create(0.2f * scalar, 0.4f * scalar).setEasing(Easing.SINE_IN_OUT).build())
                    .setSpritePicker(SimpleParticleOptions.ParticleSpritePicker.WITH_AGE)
                    .setRenderTarget(RenderHandler.LATE_DELAYED_RENDER)
                    .setColorData(spirit.createColorData().build())
                    .setLifetime(Math.min(5 + age * 2, 20))
                    .addTickActor(behavior)
                    .enableForcedSpawn()
                    .enableNoClip()
                    .spawn(level, pos.x, pos.y, pos.z)
                    .setScaleData(GenericParticleData.create(0.3f * scalar, 0.5f * scalar).setEasing(Easing.SINE_IN_OUT).build())
                    .setTransparencyData(GenericParticleData.create(0.6f * scalar, 0.5f * scalar, 0.0f).setEasing(Easing.SINE_IN_OUT, Easing.SINE_IN).build())
                    .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                    .setColorData(ColorParticleData.create(ColorHelper.darker(spirit.getPrimaryColor(), 2)).build())
                    .spawn(level, pos.x, pos.y, pos.z);
        }
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public float getPickRadius() {
        return 4.0f;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean ignoreExplosion() {
        return true;
    }
}
