package com.hp.malumbackport.content.brazier;

import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.network.SpawnBackportParticlePacket.EffectId;
import com.hp.malumbackport.registry.ModBlockEntities;
import com.hp.malumbackport.registry.ModDamageTypes;
import com.hp.malumbackport.registry.ModItems;
import com.hp.malumbackport.registry.ModSounds;
import com.sammy.malum.common.block.MalumBlockEntityInventory;
import com.sammy.malum.common.item.spirit.SpiritShardItem;
import com.sammy.malum.core.systems.recipe.SpiritWithCount;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import com.sammy.malum.registry.common.item.ItemRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.helpers.BlockHelper;
import team.lodestar.lodestone.systems.blockentity.LodestoneBlockEntity;
import team.lodestar.lodestone.systems.blockentity.LodestoneBlockEntityInventory;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.recipe.IngredientWithCount;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 魂缚火盆方块实体：管理双容器、配方匹配、600 tick 仪式进度、献祭与誓约绑定/解除结算。
 */
public class SoulBrazierBlockEntity extends LodestoneBlockEntity {

    public static final StringRepresentable.EnumCodec<BrazierState> CODEC = StringRepresentable.fromEnum(BrazierState::values);

    public enum BrazierState implements StringRepresentable {
        IDLE("idle"),
        BINDING("binding"),
        UNBINDING("unbinding");

        public final String name;

        BrazierState(String name) {
            this.name = name;
        }

        @Override
        public @NotNull String getSerializedName() {
            return name;
        }
    }

    public static final Vec3 BRAZIER_ITEM_OFFSET = new Vec3(0.5f, 1.125f, 0.5f);
    public static final Vec3 BRAZIER_GEAS_ICON_OFFSET = new Vec3(0.5f, 4.0f, 0.5f);
    private static final int WARMUP_DURATION = 40;
    private static final int SOULBINDING_DURATION = 600;

    public LodestoneBlockEntityInventory inventory;
    public LodestoneBlockEntityInventory spiritInventory;

    public LazyOptional<IItemHandler> exposedInventory;

    public SoulBindingRecipe recipe;
    public BrazierState state = BrazierState.IDLE;

    public float warmupTimer;
    public int progress;
    public boolean isReady;

    public List<UUID> sacrificedTargets = new ArrayList<>();

    public float extrasAmount = 1.0f;
    public float extrasSpin;
    public float spiritAmount = 1.0f;
    public float spiritSpin;

    public SoulBrazierBlockEntity(BlockEntityType<? extends SoulBrazierBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        initInventories();
    }

    public SoulBrazierBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.SOULBINDING_BRAZIER.get(), pos, state);
    }

    private void initInventories() {
        inventory = new MalumBlockEntityInventory(9, 64, stack -> !(stack.getItem() instanceof SpiritShardItem)) {
            @Override
            public void onContentsChanged(int slot) {
                super.onContentsChanged(slot);
                updateRecipe();
                if (level != null) {
                    BlockHelper.updateAndNotifyState(level, worldPosition);
                }
            }
        };
        spiritInventory = new MalumBlockEntityInventory(SpiritTypeRegistry.SPIRITS.size(), 64) {
            @Override
            public void onContentsChanged(int slot) {
                super.onContentsChanged(slot);
                updateRecipe();
                if (level != null) {
                    BlockHelper.updateAndNotifyState(level, worldPosition);
                }
            }

            @Override
            public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                if (!(stack.getItem() instanceof SpiritShardItem spiritItem)) {
                    return false;
                }
                for (int i = 0; i < getSlots(); i++) {
                    if (i != slot) {
                        ItemStack existing = getStackInSlot(i);
                        if (!existing.isEmpty() && existing.getItem() == spiritItem) {
                            return false;
                        }
                    }
                }
                return true;
            }
        };
        exposedInventory = LazyOptional.of(() -> new CombinedInvWrapper(inventory, spiritInventory));
    }

    @Override
    protected void saveAdditional(CompoundTag compound) {
        inventory.save(compound);
        spiritInventory.save(compound, "spiritInventory");

        compound.putString("state", state.name);
        compound.putFloat("warmupTimer", warmupTimer);
        compound.putInt("progress", progress);
        compound.putBoolean("isReady", isReady);

        ListTag list = new ListTag();
        for (UUID uuid : sacrificedTargets) {
            list.add(NbtUtils.createUUID(uuid));
        }
        compound.put("sacrificedTargets", list);
        super.saveAdditional(compound);
    }

    @Override
    public void load(CompoundTag compound) {
        inventory.load(compound);
        spiritInventory.load(compound, "spiritInventory");

        BrazierState parsed = compound.contains("state") ? CODEC.byName(compound.getString("state")) : BrazierState.IDLE;
        state = parsed != null ? parsed : BrazierState.IDLE;
        warmupTimer = compound.getFloat("warmupTimer");
        progress = compound.getInt("progress");
        isReady = compound.getBoolean("isReady");

        sacrificedTargets.clear();
        for (Tag tag : compound.getList("sacrificedTargets", Tag.TAG_INT_ARRAY)) {
            sacrificedTargets.add(NbtUtils.loadUUID(tag));
        }

        if (level != null) {
            updateRecipe();
            if (level.isClientSide && isActive()) {
                startClientLoopSound();
            }
        }
        super.load(compound);
    }

    @Override
    public void init() {
        updateRecipe();
        if (level != null && level.isClientSide && isActive()) {
            startClientLoopSound();
        }
    }

    @Override
    public void onBreak(@Nullable Player player) {
        if (level != null) {
            inventory.dumpItems(level, worldPosition);
            spiritInventory.dumpItems(level, worldPosition);
        }
    }

    @Override
    public InteractionResult onUse(Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        if (attemptSoulbinding(serverLevel, player, player.getItemInHand(hand))) {
            return InteractionResult.SUCCESS;
        }
        if (isActive()) {
            if (addSacrifice(serverLevel, player)) {
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }
        ItemStack spiritResult = spiritInventory.interact(serverLevel, player, hand);
        if (!spiritResult.isEmpty()) {
            return InteractionResult.SUCCESS;
        }
        ItemStack itemResult = inventory.interact(serverLevel, player, hand);
        if (!itemResult.isEmpty()) {
            return InteractionResult.SUCCESS;
        }
        return super.onUse(player, hand);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null) {
            return;
        }

        // 公共预热计时器更新
        if (isReady) {
            warmupTimer++;
        } else {
            warmupTimer = Mth.clamp(warmupTimer - 1, 0, WARMUP_DURATION);
        }

        if (level.isClientSide) {
            tickClient();
        } else if (level instanceof ServerLevel serverLevel) {
            tickServer(serverLevel);
        }
    }

    private void tickClient() {
        if (isActive()) {
            progress++;
        }
        spiritAmount = Math.max(1.0f, Mth.lerp(0.1f, spiritAmount, spiritInventory.nonEmptyItemAmount));
        extrasAmount = Math.max(1.0f, Mth.lerp(0.1f, extrasAmount, Math.max(0, inventory.nonEmptyItemAmount - 1)));
        float extraSpeed = Math.min(progress / 100.0f, 5.0f) * getSpinUp(Easing.BOUNCE_IN_OUT);
        float speed = 1.0f + getSpinUp(Easing.SINE_IN_OUT) * 0.4f + extraSpeed;
        spiritSpin += speed;
        extrasSpin -= speed;
    }

    private void tickServer(ServerLevel serverLevel) {
        if ((!isReady && recipe != null) || (isReady && recipe == null)) {
            isReady = !isReady;
            BlockHelper.updateAndNotifyState(serverLevel, worldPosition);
            setChanged();
        }
        if (isActive()) {
            progress++;
            if (recipe == null) {
                updateRecipe();
                if (recipe == null) {
                    state = BrazierState.IDLE;
                    serverLevel.setBlock(worldPosition, getBlockState().setValue(SoulBrazierBlock.LIT, false), 3);
                    BlockHelper.updateAndNotifyState(serverLevel, worldPosition);
                    setChanged();
                    return;
                }
            }
            if (progress % 20 == 0) {
                AABB radius = new AABB(worldPosition).inflate(4.0D);
                List<LivingEntity> entities = serverLevel.getEntitiesOfClass(LivingEntity.class, radius);
                for (LivingEntity entity : entities) {
                    if (entity.hasEffect(MobEffects.WEAKNESS)) {
                        addSacrifice(serverLevel, entity);
                    }
                }
            }
            if (progress > SOULBINDING_DURATION) {
                List<LivingEntity> targets = new ArrayList<>();
                for (UUID uuid : sacrificedTargets) {
                    if (serverLevel.getEntity(uuid) instanceof LivingEntity entity) {
                        targets.add(entity);
                    }
                }
                completeSoulBinding(serverLevel, targets);
            }
        } else {
            sacrificedTargets.clear();
            progress = Math.max(progress - 10, 0);
        }
    }

    /**
     * 尝试使用以太或逆因果之焰启动誓约绑定或解除仪式。
     */
    public boolean attemptSoulbinding(ServerLevel serverLevel, @Nullable Player player, ItemStack stack) {
        if (recipe == null || isActive()) {
            return false;
        }
        Item item = stack.getItem();
        if (item.equals(ItemRegistry.ETHER.get())) {
            beginSoulbinding(serverLevel, BrazierState.BINDING);
        } else if (item.equals(ModItems.PARACAUSAL_FLAME.get())) {
            beginSoulbinding(serverLevel, BrazierState.UNBINDING);
        }
        if (isIdle()) {
            return false;
        }
        if (player != null && !player.isCreative()) {
            stack.shrink(1);
        }
        return true;
    }

    public void beginSoulbinding(ServerLevel serverLevel, BrazierState newState) {
        state = newState;
        sacrificedTargets.clear();
        serverLevel.playSound(null, worldPosition, ModSounds.BRAZIER_START.get(), SoundSource.BLOCKS, 2.0f, 1.3f + serverLevel.random.nextFloat() * 0.3f);
        serverLevel.playSound(null, worldPosition, ModSounds.BRAZIER_START.get(), SoundSource.BLOCKS, 2.0f, 0.9f + serverLevel.random.nextFloat() * 0.3f);

        CompoundTag extra = buildSpiritParticleTag();
        extra.putString("state", state.name);
        ModNetwork.sendToNear(serverLevel, worldPosition, 64.0D,
                new SpawnBackportParticlePacket(EffectId.BRAZIER_START,
                        worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D, extra));

        serverLevel.setBlock(worldPosition, getBlockState().setValue(SoulBrazierBlock.LIT, true), 3);
        BlockHelper.updateAndNotifyState(serverLevel, worldPosition);
        setChanged();
    }

    /**
     * 将生物加入本次仪式的献祭名单，并立即施加最大生命值 1/4 的因果伤害。
     */
    public boolean addSacrifice(ServerLevel serverLevel, LivingEntity entity) {
        UUID uuid = entity.getUUID();
        if (!sacrificedTargets.contains(uuid)) {
            sacrificedTargets.add(uuid);
            entity.hurt(ModDamageTypes.create(serverLevel, ModDamageTypes.KARMIC), entity.getMaxHealth() / 4.0f);
            serverLevel.playSound(null, worldPosition, ModSounds.BRAZIER_SACRIFICE.get(), SoundSource.BLOCKS, 1.0f, 0.9f + serverLevel.random.nextFloat() * 0.2f);

            CompoundTag extra = buildSpiritParticleTag();
            extra.putInt("targetId", entity.getId());
            extra.putString("state", state.name);
            ModNetwork.sendToNear(serverLevel, worldPosition, 64.0D,
                    new SpawnBackportParticlePacket(EffectId.BRAZIER_SACRIFICE,
                            worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D, extra));

            BlockHelper.updateAndNotifyState(serverLevel, worldPosition);
            setChanged();
            return true;
        }
        return false;
    }

    /**
     * 仪式完成：消耗材料与精魂，对全部献祭目标应用或解除目标誓约，失败则施加最大生命值 1/2 的因果反噬。
     */
    public void completeSoulBinding(ServerLevel serverLevel, List<LivingEntity> targets) {
        sacrificedTargets.clear();
        if (recipe == null) {
            updateRecipe();
            if (recipe == null) {
                state = BrazierState.IDLE;
                serverLevel.setBlock(worldPosition, getBlockState().setValue(SoulBrazierBlock.LIT, false), 3);
                BlockHelper.updateAndNotifyState(serverLevel, worldPosition);
                setChanged();
                return;
            }
        }
        SoulBindingRecipe completedRecipe = recipe;
        BrazierState completedState = state;

        for (SpiritWithCount spirit : completedRecipe.spirits) {
            for (int i = 0; i < spiritInventory.slotCount; i++) {
                ItemStack spiritStack = spiritInventory.getStackInSlot(i);
                if (spirit.matches(spiritStack)) {
                    spiritStack.shrink(spirit.count);
                    break;
                }
            }
        }
        inventory.getStackInSlot(0).shrink(completedRecipe.input.count);
        for (IngredientWithCount ingredient : completedRecipe.extraInputs) {
            for (int i = 1; i < inventory.slotCount; i++) {
                ItemStack stack = inventory.getStackInSlot(i);
                if (ingredient.matches(stack)) {
                    stack.shrink(ingredient.count);
                    break;
                }
            }
        }
        inventory.updateData();
        spiritInventory.updateData();

        for (LivingEntity target : targets) {
            boolean success = false;
            if (completedState == BrazierState.BINDING) {
                success = GeasEffectHandler.addGeasEffect(target, completedRecipe.result);
            } else if (completedState == BrazierState.UNBINDING) {
                success = GeasEffectHandler.removeGeasEffect(target, completedRecipe.result);
            }
            if (!success) {
                target.hurt(ModDamageTypes.create(serverLevel, ModDamageTypes.KARMIC), target.getMaxHealth() / 2.0f);
            }
        }

        CompoundTag extra = buildSpiritParticleTag(completedRecipe);
        extra.putString("state", completedState.name);
        ModNetwork.sendToNear(serverLevel, worldPosition, 64.0D,
                new SpawnBackportParticlePacket(EffectId.BRAZIER_END,
                        worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D, extra));

        serverLevel.playSound(null, worldPosition, ModSounds.BRAZIER_FINISH.get(), SoundSource.BLOCKS, 1.0f, 0.9f + serverLevel.random.nextFloat() * 0.2f);
        serverLevel.setBlock(worldPosition, getBlockState().setValue(SoulBrazierBlock.LIT, false), 3);
        state = BrazierState.IDLE;
        progress = 0;
        updateRecipe();
        BlockHelper.updateAndNotifyState(serverLevel, worldPosition);
        setChanged();
    }

    public void updateRecipe() {
        inventory.updateData();
        spiritInventory.updateData();
        if (level == null) {
            recipe = null;
            return;
        }
        recipe = SoulBindingRecipe.getRecipe(level, inventory.nonEmptyItemStacks, spiritInventory.nonEmptyItemStacks);
    }

    public boolean isActive() {
        return state != BrazierState.IDLE && recipe != null;
    }

    public boolean isIdle() {
        return state == BrazierState.IDLE;
    }

    public Vec3 getItemPos() {
        return new Vec3(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ()).add(BRAZIER_ITEM_OFFSET);
    }

    public Vec3 getSpiritOffset(int slot, float partialTicks) {
        float projectedSpin = spiritSpin + 1.0f + getSpinUp(Easing.SINE_IN_OUT) * 0.05f;
        float spinLerp = spiritSpin + partialTicks * (projectedSpin - spiritSpin);
        float distance = 1.25f - getSpinUp(Easing.SINE_OUT) * 0.25f + Mth.sin((spinLerp / 20.0f) % 6.28f) * 0.025f;
        float height = 1.0f + getSpinUp(Easing.QUARTIC_OUT) * getSpinUp(Easing.BACK_OUT) * 0.9f;
        return rotatingRadialOffset(0.5D, height, 0.5D, distance, slot, spiritAmount, spinLerp, 360.0f);
    }

    public Vec3 getExtrasOffset(int slot, float partialTicks) {
        float projectedSpin = extrasSpin - 1.0f - getSpinUp(Easing.SINE_IN_OUT) * 0.05f;
        float spinLerp = extrasSpin + partialTicks * (projectedSpin - extrasSpin);
        float distance = 1.1f - getSpinUp(Easing.SINE_OUT) * 0.25f + Mth.sin((spinLerp / 20.0f) % 6.28f) * 0.025f;
        float height = 0.8f + getSpinUp(Easing.QUARTIC_OUT) * getSpinUp(Easing.BACK_OUT) * 0.7f;
        return rotatingRadialOffset(0.5D, height, 0.5D, distance, slot, extrasAmount, spinLerp, 360.0f);
    }

    public float getSpinUp(Easing easing) {
        if (warmupTimer >= WARMUP_DURATION) {
            return 1.0f;
        }
        return easing.ease(warmupTimer / WARMUP_DURATION, 0.0f, 1.0f, 1.0f);
    }

    private static Vec3 rotatingRadialOffset(double centerX, double centerY, double centerZ,
                                             float distance, int index, float total, float spin, float period) {
        float safeTotal = Math.max(1.0f, total);
        double angle = (index / (double) safeTotal) * (Math.PI * 2.0D) + ((spin % period) / (double) period) * (Math.PI * 2.0D);
        double x = centerX + Math.cos(angle) * distance;
        double z = centerZ + Math.sin(angle) * distance;
        return new Vec3(x, centerY, z);
    }

    private CompoundTag buildSpiritParticleTag() {
        return buildSpiritParticleTag(this.recipe);
    }

    private CompoundTag buildSpiritParticleTag(@Nullable SoulBindingRecipe sourceRecipe) {
        CompoundTag tag = new CompoundTag();
        ListTag spiritsTag = new ListTag();
        if (sourceRecipe != null) {
            for (SpiritWithCount spirit : sourceRecipe.spirits) {
                spiritsTag.add(StringTag.valueOf(spirit.type.identifier));
            }
        }
        tag.put("spirits", spiritsTag);
        return tag;
    }

    private void startClientLoopSound() {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> BrazierSoundInstance.playSound(this));
    }

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return exposedInventory.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        exposedInventory.invalidate();
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(
                worldPosition.getX() - 2, worldPosition.getY(), worldPosition.getZ() - 2,
                worldPosition.getX() + 3, worldPosition.getY() + 5, worldPosition.getZ() + 3
        );
    }
}
