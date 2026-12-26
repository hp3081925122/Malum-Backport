package com.hp.malumbackport.content.entity;

import com.hp.malumbackport.core.system.BlockDropCapture;
import com.hp.malumbackport.registry.ModEntities;
import com.hp.malumbackport.registry.ModSounds;
import com.sammy.malum.common.entity.FloatingEntity;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import com.sammy.malum.visual_effects.SpiritLightSpecs;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.systems.easing.Easing;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 织咒工具采集精魂体：先飞向目标方块，在 BlockDropCapture 捕获上下文中破坏方块并收集掉落物与经验，
 * 随后携带战利品飞回玩家交付；若目标途中消失则自动从备选列表切换下一目标。
 */
public class SpellweaverToolEffectActivatorEntity extends FloatingEntity {

    private static final EntityDataAccessor<String> DATA_SPIRIT_ID = SynchedEntityData.defineId(
            SpellweaverToolEffectActivatorEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> DATA_RETURNING = SynchedEntityData.defineId(
            SpellweaverToolEffectActivatorEntity.class, EntityDataSerializers.BOOLEAN);

    protected ItemStack tool = ItemStack.EMPTY;
    protected float speed = 0.5f;
    protected BlockPos targetBlockPos;
    protected boolean returning = false;
    protected int movementWindUp = 0;

    protected final List<ItemStack> carriedItems = new ArrayList<>();
    protected final List<BlockPos> backupPositions = new ArrayList<>();
    protected int carriedExperience = 0;

    public SpellweaverToolEffectActivatorEntity(Level level) {
        super(ModEntities.SPELLWEAVER_TOOL_EFFECT_ACTIVATOR.get(), level);
        this.maxAge = 4000;
        this.noPhysics = true;
    }

    public SpellweaverToolEffectActivatorEntity(Level level, ItemStack tool, UUID ownerUuid, float speed,
                                                BlockPos targetPos, Vec3 position, Vec3 velocity) {
        this(level);
        this.tool = tool.copy();
        this.speed = speed;
        this.targetBlockPos = targetPos.immutable();
        setOwner(ownerUuid);
        setPos(position.x, position.y, position.z);
        setDeltaMovement(velocity);
        this.maxAge = 800;
    }

    public void addBackupPositions(List<BlockPos> positions) {
        for (BlockPos pos : positions) {
            this.backupPositions.add(pos.immutable());
        }
    }

    public void setSpirit(MalumSpiritType spirit) {
        if (spirit != null) {
            this.entityData.set(DATA_SPIRIT_ID, spirit.identifier);
        }
    }

    public MalumSpiritType getSpiritType() {
        String id = this.entityData.get(DATA_SPIRIT_ID);
        MalumSpiritType found = SpiritTypeRegistry.SPIRITS.get(id);
        return found != null ? found : SpiritTypeRegistry.ARCANE_SPIRIT;
    }

    public boolean isReturning() {
        return this.entityData.get(DATA_RETURNING);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_SPIRIT_ID, SpiritTypeRegistry.ARCANE_SPIRIT.identifier);
        this.entityData.define(DATA_RETURNING, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (DATA_RETURNING.equals(key)) {
            this.returning = this.entityData.get(DATA_RETURNING);
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putString("spiritId", this.entityData.get(DATA_SPIRIT_ID));
        compound.put("tool", this.tool.save(new CompoundTag()));
        compound.putFloat("speed", this.speed);
        compound.putBoolean("returning", this.returning);
        compound.putInt("movementWindUp", this.movementWindUp);
        compound.putInt("carriedExperience", this.carriedExperience);
        if (this.targetBlockPos != null) {
            compound.put("targetBlockPos", NbtUtils.writeBlockPos(this.targetBlockPos));
        }
        ListTag itemsTag = new ListTag();
        for (ItemStack stack : carriedItems) {
            if (!stack.isEmpty()) {
                itemsTag.add(stack.save(new CompoundTag()));
            }
        }
        compound.put("carriedItems", itemsTag);
        ListTag backupTag = new ListTag();
        for (BlockPos pos : backupPositions) {
            backupTag.add(NbtUtils.writeBlockPos(pos));
        }
        compound.put("backupPositions", backupTag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("spiritId", Tag.TAG_STRING)) {
            this.entityData.set(DATA_SPIRIT_ID, compound.getString("spiritId"));
        }
        this.tool = compound.contains("tool", Tag.TAG_COMPOUND)
                ? ItemStack.of(compound.getCompound("tool")) : ItemStack.EMPTY;
        this.speed = compound.contains("speed") ? compound.getFloat("speed") : 0.5f;
        this.returning = compound.getBoolean("returning");
        this.entityData.set(DATA_RETURNING, this.returning);
        this.movementWindUp = compound.getInt("movementWindUp");
        this.carriedExperience = compound.getInt("carriedExperience");
        if (compound.contains("targetBlockPos", Tag.TAG_COMPOUND)) {
            this.targetBlockPos = NbtUtils.readBlockPos(compound.getCompound("targetBlockPos"));
        }
        carriedItems.clear();
        if (compound.contains("carriedItems", Tag.TAG_LIST)) {
            ListTag list = compound.getList("carriedItems", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                ItemStack stack = ItemStack.of(list.getCompound(i));
                if (!stack.isEmpty()) {
                    carriedItems.add(stack);
                }
            }
        }
        backupPositions.clear();
        if (compound.contains("backupPositions", Tag.TAG_LIST)) {
            ListTag list = compound.getList("backupPositions", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                backupPositions.add(NbtUtils.readBlockPos(list.getCompound(i)));
            }
        }
    }

    @Override
    public boolean mayInteract(Level level, BlockPos pos) {
        return false;
    }

    @Override
    public Vec3 getDestination() {
        if (!returning) {
            return targetBlockPos != null ? Vec3.atCenterOf(targetBlockPos) : null;
        }
        if (owner == null && ownerUUID != null && level() instanceof ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(ownerUUID);
            if (entity instanceof LivingEntity living) {
                owner = living;
            }
        }
        if (owner != null) {
            return owner.position().add(0, owner.getBbHeight() * 0.5D, 0);
        }
        return null;
    }

    @Override
    public void tick() {
        age++;
        if (age > maxAge) {
            discard();
            return;
        }
        baseTick();
        hoverOffset = getHoverStart(0);

        if (level() instanceof ServerLevel serverLevel) {
            if (tool.isEmpty()) {
                discard();
                return;
            }
            // 目标方块提前消失时，从备选方块中随机切换下一个有效目标
            if (!returning && targetBlockPos != null && serverLevel.getBlockState(targetBlockPos).isAir()) {
                if (!trySwitchToBackupTarget(serverLevel)) {
                    if (!carriedItems.isEmpty() || carriedExperience > 0) {
                        beginReturning();
                    } else {
                        discard();
                        return;
                    }
                }
            }

            float windUpDuration = getWindUpDuration();
            movementWindUp++;
            float windUpDelta = Mth.clamp(movementWindUp / windUpDuration, 0.0f, 1.0f);

            // 初始蓄势阶段施加轻微扰动使精魂体呈灵动弧线飞出
            double length = getDeltaMovement().length();
            if (length > 1.0E-4D) {
                float disharmony = 0.25f * (1.0f - windUpDelta) / Math.max(speed, 0.1f);
                Vec3 addedOffset = new Vec3(
                        RandomHelper.randomBetween(random, -disharmony, disharmony),
                        RandomHelper.randomBetween(random, -disharmony, disharmony),
                        RandomHelper.randomBetween(random, -disharmony, disharmony)
                );
                Vec3 jittered = getDeltaMovement().add(addedOffset);
                if (jittered.lengthSqr() > 1.0E-6D) {
                    setDeltaMovement(jittered.normalize().scale(length));
                }
            }

            float friction = getFriction();
            setDeltaMovement(getDeltaMovement().scale(friction));

            Vec3 dest = getDestination();
            if (dest != null) {
                double distance = position().distanceTo(dest);
                if (distance < 0.75D) {
                    collect();
                    if (!isAlive()) {
                        return;
                    }
                } else {
                    float moveSpeed = getMovementSpeed(windUpDelta, (float) distance);
                    float easing = getMovementEasing(windUpDelta, (float) distance);
                    Vec3 desired = dest.subtract(position()).normalize().scale(moveSpeed);
                    Vec3 cur = getDeltaMovement();
                    setDeltaMovement(
                            Mth.lerp(easing, cur.x, desired.x),
                            Mth.lerp(easing, cur.y, desired.y),
                            Mth.lerp(easing, cur.z, desired.z)
                    );
                }
            } else if (returning) {
                deliverLootAt(serverLevel, position());
                discard();
                return;
            }
        }

        Vec3 movement = getDeltaMovement();
        double nextX = getX() + movement.x;
        double nextY = getY() + movement.y;
        double nextZ = getZ() + movement.z;
        double horiz = movement.horizontalDistance();
        setXRot(lerpRotation(this.xRotO, (float) (Mth.atan2(movement.y, horiz) * (180.0D / Math.PI))));
        setYRot(lerpRotation(this.yRotO, (float) (Mth.atan2(movement.x, movement.z) * (180.0D / Math.PI))));
        setPos(nextX, nextY, nextZ);
        ProjectileUtil.rotateTowardsMovement(this, 0.2F);

        if (level().isClientSide) {
            Vec3 offsetPos = position().add(0, getYOffset(0), 0);
            spawnParticles(offsetPos.x, offsetPos.y, offsetPos.z);
            for (int i = 0; i < 2; i++) {
                float progress = (i + 1) * 0.5f;
                Vec3 trailPos = getPosition(progress).add(0, getYOffset(progress), 0);
                trail.addTrailPoint(trailPos);
            }
            trail.tickTrailPoints();
        }
    }

    private boolean trySwitchToBackupTarget(ServerLevel level) {
        while (!backupPositions.isEmpty()) {
            int idx = random.nextInt(backupPositions.size());
            BlockPos candidate = backupPositions.remove(idx);
            if (!level.getBlockState(candidate).isAir()) {
                this.targetBlockPos = candidate;
                return true;
            }
        }
        return false;
    }

    private void beginReturning() {
        this.returning = true;
        this.entityData.set(DATA_RETURNING, true);
        if (speed < 1.0f) {
            movementWindUp = 0;
        } else {
            movementWindUp = Mth.ceil(movementWindUp / speed);
        }
    }

    @Override
    public void collect() {
        if (!(level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!returning) {
            SoundHelper.playSound(this, ModSounds.SPELLWOVEN_SPRITE_HARVESTS.get(), 0.5f, 1.0f);
            if (targetBlockPos == null) {
                discard();
                return;
            }
            BlockState state = serverLevel.getBlockState(targetBlockPos);
            if (state.isAir() || state.getDestroySpeed(serverLevel, targetBlockPos) < 0.0f) {
                if (!trySwitchToBackupTarget(serverLevel)) {
                    discard();
                }
                return;
            }
            Entity breaker = ownerUUID != null ? serverLevel.getEntity(ownerUUID) : null;
            if (breaker == null) {
                discard();
                return;
            }
            BlockEntity blockEntity = state.hasBlockEntity() ? serverLevel.getBlockEntity(targetBlockPos) : null;
            int fortune = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, tool);
            int silkTouch = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, tool);
            int expDrop = state.getExpDrop(serverLevel, serverLevel.random, targetBlockPos, fortune, silkTouch);

            List<ItemStack> capturedDrops = new ArrayList<>();
            BlockDropCapture.beginSpellweaverCapture(capturedDrops);
            try {
                serverLevel.levelEvent(2001, targetBlockPos, Block.getId(state));
                Block.dropResources(state, serverLevel, targetBlockPos, blockEntity, breaker, tool);
                serverLevel.setBlock(targetBlockPos, Blocks.AIR.defaultBlockState(), 3);
            } finally {
                BlockDropCapture.endSpellweaverCapture();
            }

            if (breaker instanceof Player player && !player.getAbilities().instabuild) {
                ItemStack mainHand = player.getMainHandItem();
                if (mainHand.is(tool.getItem()) && mainHand.isDamageableItem()) {
                    mainHand.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
                }
            }

            carriedItems.addAll(capturedDrops);
            carriedExperience += Math.max(0, expDrop);
            beginReturning();
        } else {
            SoundHelper.playSound(this, ModSounds.SPELLWOVEN_SPRITE_RETURNS.get(), 0.5f, 1.0f);
            Entity entity = ownerUUID != null ? serverLevel.getEntity(ownerUUID) : null;
            Vec3 deliverPos = entity != null
                    ? entity.position().add(0, entity.getBbHeight() * 0.5D, 0)
                    : position().add(0, getYOffset(0), 0);
            deliverLootAt(serverLevel, deliverPos);
            discard();
        }
    }

    private void deliverLootAt(ServerLevel serverLevel, Vec3 pos) {
        for (ItemStack stack : carriedItems) {
            if (!stack.isEmpty()) {
                ItemEntity itemEntity = new ItemEntity(serverLevel, pos.x, pos.y, pos.z, stack.copy());
                itemEntity.setPickUpDelay(0);
                itemEntity.setDeltaMovement(0.0D, 0.1D, 0.0D);
                serverLevel.addFreshEntity(itemEntity);
            }
        }
        carriedItems.clear();
        if (carriedExperience > 0) {
            ExperienceOrb.award(serverLevel, pos, carriedExperience);
            carriedExperience = 0;
        }
    }

    @Override
    public void spawnParticles(double x, double y, double z) {
        var lightSpecs = SpiritLightSpecs.spiritLightSpecs(level(), new Vec3(x, y, z), getSpiritType());
        lightSpecs.getBuilder().modifyData(b -> b.getScaleData(), d -> d.multiplyValue(0.75f)).multiplyLifetime(0.75f);
        lightSpecs.getBloomBuilder().multiplyLifetime(0.5f);
        lightSpecs.spawnParticles();
    }

    public int getWindUpDuration() {
        return Mth.clamp(Mth.floor(40.0f - speed * 10.0f), 10, 40);
    }

    public float getMovementSpeed(float windUpDelta, float distance) {
        return 0.4f + Easing.EXPO_OUT.ease(windUpDelta, 0.0f, 1.6f + speed * 0.4f, 1.0f);
    }

    public float getMovementEasing(float windUpDelta, float distance) {
        return 0.1f + Easing.EXPO_IN.ease(windUpDelta, 0.0f, 0.4f, 1.0f);
    }

    @Override
    public float getMotionCoefficient() {
        return 0.15f;
    }

    @Override
    public float getFriction() {
        return 0.9f;
    }
}
