package com.hp.malumbackport.content.augment;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.core.system.CrucibleBackportHooks;
import com.hp.malumbackport.registry.ModSounds;
import com.sammy.malum.common.block.curiosities.spirit_crucible.CrucibleAccelerationData;
import com.sammy.malum.common.block.curiosities.spirit_crucible.CrucibleTuning;
import com.sammy.malum.common.block.curiosities.spirit_crucible.SpiritCrucibleCoreBlockEntity;
import com.sammy.malum.common.item.augment.AbstractAugmentItem;
import com.sammy.malum.common.worldevent.ActiveBlightEvent;
import com.sammy.malum.common.worldgen.tree.SoulwoodTreeFeature;
import com.sammy.malum.registry.common.ParticleEffectTypeRegistry;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import com.sammy.malum.registry.common.block.BlockRegistry;
import com.sammy.malum.visual_effects.networked.data.ColorEffectData;
import com.sammy.malum.visual_effects.networked.data.PositionEffectData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.server.ServerLifecycleHooks;
import team.lodestar.lodestone.systems.worldgen.LodestoneBlockFiller;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 二期 4 项精魂坩埚核心增幅统一运行时处理器：
 * 1. 同情驱动器（SympathyDriveItem）受损叠层、修复额外回耐与 3 周期全局属性加成及 NBT 持久化；
 * 2. 腐蚀催化剂（CausticCatalystItem）不稳定性双倍转化为调谐效能；
 * 3. 共振调谐器（ResonanceTunerItem）聚焦速度最高 -80% 换取不稳定性削减；
 * 4. 可疑装置（SuspiciousDeviceItem）定时多段连锁腐化爆破世界事件队列。
 */
public class CoreAugmentHandler implements CrucibleBackportHooks.ICoreAugmentHandler {

    private static final String NBT_SYMPATHY_TAG = "malumBackportSympathy";
    private static final String NBT_DAMAGE_STACKS = "sympathyDamageStacks";
    private static final String NBT_BUFF_STRENGTH = "sympathyBuffStrength";
    private static final String NBT_BUFFED_CYCLES = "sympathyBuffedCycles";
    private static final String NBT_APPLIED_BONUS = "sympathyAppliedBonus";

    private static final CoreAugmentHandler INSTANCE = new CoreAugmentHandler();
    private static boolean registered = false;

    /** 保存每个 CrucibleAccelerationData 对应的同情驱动器状态，随加速数据回收自动释放。 */
    private static final Map<CrucibleAccelerationData, SympathyState> SYMPATHY_STATES =
            Collections.synchronizedMap(new WeakHashMap<>());

    /** 保存按维度隔离的可疑装置连锁引爆队列。 */
    private static final Map<ResourceKey<Level>, List<SuspiciousDeviceTrigger>> ACTIVE_TRIGGERS =
            new ConcurrentHashMap<>();

    // 反射句柄缓存：用于安全调整 1.20.1 CrucibleAccelerationData.TunedValue 内部数值
    private static final Field TUNED_VALUE_FIELD = findField(CrucibleAccelerationData.TunedValue.class, "value");
    private static final Field TUNED_MULTIPLIER_FIELD = findField(CrucibleAccelerationData.TunedValue.class, "multiplier");
    private static final Field TUNING_POTENCY_FIELD = findField(CrucibleTuning.TuningModifier.class, "tuningPotency");

    private CoreAugmentHandler() {
    }

    /**
     * 将本处理器接入 CrucibleBackportHooks，并注册服务端 Tick、清理与物品提示事件。
     */
    public static void register() {
        CrucibleBackportHooks.setHandler(INSTANCE);
        if (registered) {
            return;
        }
        registered = true;

        IEventBus forgeBus = MinecraftForge.EVENT_BUS;
        forgeBus.addListener(CoreAugmentHandler::onServerTick);
        forgeBus.addListener(CoreAugmentHandler::onLevelUnload);
        forgeBus.addListener(CoreAugmentHandler::onServerStopping);
        forgeBus.addListener(EventPriority.LOW, CoreAugmentHandler::onItemTooltip);
    }

    /**
     * 供可疑装置入队一次多段连锁引爆事件。
     */
    public static void scheduleSuspiciousDetonation(ServerLevel level, BlockPos pos, List<Integer> intensities, int frequency, int delay) {
        List<SuspiciousDeviceTrigger> list = ACTIVE_TRIGGERS.computeIfAbsent(
                level.dimension(),
                key -> Collections.synchronizedList(new ArrayList<>())
        );
        list.add(new SuspiciousDeviceTrigger(pos.immutable(), intensities, frequency, delay));
    }

    private static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || ACTIVE_TRIGGERS.isEmpty()) {
            return;
        }
        for (ServerLevel level : server.getAllLevels()) {
            INSTANCE.tickServerWorldEvents(level);
        }
    }

    private static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            ACTIVE_TRIGGERS.remove(serverLevel.dimension());
        }
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        ACTIVE_TRIGGERS.clear();
    }

    /**
     * 在 1.20.1 Malum 自身增幅提示之后补充 1.8.2 新增的 3 项核心增幅专属属性行。
     */
    private static void onItemTooltip(ItemTooltipEvent event) {
        Item item = event.getItemStack().getItem();
        if (item instanceof SympathyDriveItem sympathyDrive) {
            sympathyDrive.appendCoreAugmentTooltip(event.getToolTip());
        } else if (item instanceof CausticCatalystItem causticCatalyst) {
            causticCatalyst.appendCoreAugmentTooltip(event.getToolTip());
        } else if (item instanceof ResonanceTunerItem resonanceTuner) {
            resonanceTuner.appendCoreAugmentTooltip(event.getToolTip());
        }
    }

    @Override
    public void onRecalculateAcceleration(CrucibleAccelerationData data, List<AbstractAugmentItem> augments) {
        if (data == null || data == CrucibleAccelerationData.DEFAULT || augments == null || augments.isEmpty()) {
            return;
        }

        // 1. 腐蚀催化剂：先将当前不稳定性按双倍转化为额外调谐效能，重算所有受调谐属性
        float causticSynergy = 0.0f;
        float resonanceTuning = 0.0f;
        for (AbstractAugmentItem augment : augments) {
            if (augment instanceof CausticCatalystItem catalyst) {
                causticSynergy += catalyst.getCausticSynergy();
            } else if (augment instanceof ResonanceTunerItem tuner) {
                resonanceTuning += tuner.getResonanceTuning();
            }
        }

        if (causticSynergy > 0.0f) {
            applyCausticCatalyst(data, causticSynergy);
        }

        // 2. 共振调谐器：在调谐结算后按比例牺牲聚焦速度（最高 -80%）换取不稳定性大幅削减
        if (resonanceTuning > 0.0f) {
            applyResonanceTuner(data, resonanceTuning);
        }
    }

    @Override
    public float getBonusTuningStrength(List<AbstractAugmentItem> augments, float baseInstability) {
        if (augments == null || augments.isEmpty() || baseInstability <= 0.0f) {
            return 0.0f;
        }
        float causticSynergy = 0.0f;
        for (AbstractAugmentItem augment : augments) {
            if (augment instanceof CausticCatalystItem catalyst) {
                causticSynergy += catalyst.getCausticSynergy();
            }
        }
        return causticSynergy > 0.0f ? baseInstability * causticSynergy * 2.0f : 0.0f;
    }

    @Override
    public void onCrucibleCraft(SpiritCrucibleCoreBlockEntity crucible, ItemStack impetusStack, boolean repairedThisCycle, int durabilityLost) {
        if (crucible == null || !(crucible.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }

        ItemStack coreStack = crucible.getCoreAugment();
        if (coreStack.isEmpty()) {
            return;
        }

        // 可疑装置：每次聚焦完成立刻触发定时多段连锁腐化爆破
        if (coreStack.getItem() instanceof SuspiciousDeviceItem) {
            SuspiciousDeviceItem.blowUp(serverLevel, crucible.getBlockPos());
        }

        // 同情驱动器：完整维护受损叠层、触发修复时的额外耐久回复与 3 周期全局属性增益
        if (coreStack.getItem() instanceof SympathyDriveItem sympathyDrive) {
            CrucibleAccelerationData data = crucible.getAccelerationData();
            if (data == null || data == CrucibleAccelerationData.DEFAULT) {
                return;
            }
            SympathyState state = getOrCreateSympathyState(data);
            boolean skippedForward = crucible.progress > 0.0f;
            float misfortuneReversal = sympathyDrive.getMisfortuneReversal();

            // 对应 1.8.2 SympathyDrive.completeCycle：未跳过周期时叠层并消耗 1 个增益周期
            if (!skippedForward) {
                if (misfortuneReversal > 0.0f && durabilityLost > 0) {
                    state.sympathyDamageStacks += durabilityLost;
                }
                if (state.sympathyBuffedCycles > 0) {
                    state.sympathyBuffedCycles--;
                    if (state.sympathyBuffedCycles <= 0) {
                        state.sympathyBuffedCycles = 0;
                        state.sympathyBuffStrength = 0.0f;
                    }
                }
            }

            // 对应 1.8.2 SympathyDrive.repairImpetus：当本周期触发修复时额外回复 1% * stacks 耐久并开启 3 周期增益
            if (repairedThisCycle && impetusStack != null && !impetusStack.isEmpty() && impetusStack.isDamageableItem()) {
                int stacks = state.sympathyDamageStacks;
                if (stacks > 0 && misfortuneReversal > 0.0f) {
                    float repairPercentage = 0.01f * misfortuneReversal * stacks;
                    int extraRepair = Mth.ceil(impetusStack.getMaxDamage() * repairPercentage);
                    impetusStack.setDamageValue(Math.max(impetusStack.getDamageValue() - extraRepair, 0));
                }
                float buffStrength = 0.2f + stacks * 0.05f;
                state.sympathyDamageStacks = 0;
                state.sympathyBuffedCycles = 3;
                state.sympathyBuffStrength = buffStrength;
            }

            // 将同情增益叠加到 globalAttributeModifier，同时兼容扭曲引擎（WarpingEngine）的链式累加
            float baseGlobal = skippedForward
                    ? Math.max(0.0f, data.globalAttributeModifier - state.appliedGlobalBonus)
                    : 0.0f;
            float newBonus = state.sympathyBuffedCycles > 0 ? state.sympathyBuffStrength : 0.0f;
            data.globalAttributeModifier = baseGlobal + newBonus;
            state.appliedGlobalBonus = newBonus;
            crucible.setChanged();
        }
    }

    @Override
    public void onSaveAcceleration(CrucibleAccelerationData data, CompoundTag tag) {
        if (data == null || data == CrucibleAccelerationData.DEFAULT || tag == null) {
            return;
        }
        SympathyState state = SYMPATHY_STATES.get(data);
        if (state == null || state.isEmpty()) {
            return;
        }
        CompoundTag sympathyTag = new CompoundTag();
        sympathyTag.putInt(NBT_DAMAGE_STACKS, state.sympathyDamageStacks);
        sympathyTag.putFloat(NBT_BUFF_STRENGTH, state.sympathyBuffStrength);
        sympathyTag.putInt(NBT_BUFFED_CYCLES, state.sympathyBuffedCycles);
        sympathyTag.putFloat(NBT_APPLIED_BONUS, state.appliedGlobalBonus);
        tag.put(NBT_SYMPATHY_TAG, sympathyTag);
    }

    @Override
    public void onLoadAcceleration(CrucibleAccelerationData data, CompoundTag tag) {
        if (data == null || data == CrucibleAccelerationData.DEFAULT || tag == null || !tag.contains(NBT_SYMPATHY_TAG)) {
            return;
        }
        CompoundTag sympathyTag = tag.getCompound(NBT_SYMPATHY_TAG);
        SympathyState state = getOrCreateSympathyState(data);
        state.sympathyDamageStacks = Math.max(0, sympathyTag.getInt(NBT_DAMAGE_STACKS));
        state.sympathyBuffStrength = Math.max(0.0f, sympathyTag.getFloat(NBT_BUFF_STRENGTH));
        state.sympathyBuffedCycles = Math.max(0, sympathyTag.getInt(NBT_BUFFED_CYCLES));
        state.appliedGlobalBonus = Math.max(0.0f, sympathyTag.getFloat(NBT_APPLIED_BONUS));

        // 兜底：若读档时处于增益期但旧档未记录已叠加值，则补齐一次全局属性加成
        if (state.sympathyBuffedCycles > 0 && state.sympathyBuffStrength > 0.0f && state.appliedGlobalBonus <= 0.0f) {
            data.globalAttributeModifier += state.sympathyBuffStrength;
            state.appliedGlobalBonus = state.sympathyBuffStrength;
        }
    }

    @Override
    public void tickServerWorldEvents(ServerLevel level) {
        List<SuspiciousDeviceTrigger> triggers = ACTIVE_TRIGGERS.get(level.dimension());
        if (triggers == null || triggers.isEmpty()) {
            return;
        }
        synchronized (triggers) {
            Iterator<SuspiciousDeviceTrigger> iterator = triggers.iterator();
            while (iterator.hasNext()) {
                SuspiciousDeviceTrigger trigger = iterator.next();
                if (trigger.tick(level)) {
                    iterator.remove();
                }
            }
        }
    }

    /**
     * 执行腐蚀催化剂的调谐效能提升：tuningPotency += instability * causticSynergy * 2.0f。
     */
    private static void applyCausticCatalyst(CrucibleAccelerationData data, float causticSynergy) {
        float instability = data.damageChance.getValue(data);
        float bonusPotency = instability * causticSynergy * 2.0f;
        if (bonusPotency <= 0.0f) {
            return;
        }

        CrucibleAccelerationData.TunedValue[] allValues = new CrucibleAccelerationData.TunedValue[]{
                data.focusingSpeed,
                data.damageChance,
                data.bonusYieldChance,
                data.fuelUsageRate,
                data.chainFocusingChance,
                data.damageAbsorptionChance,
                data.restorationChance
        };

        for (CrucibleAccelerationData.TunedValue tunedValue : allValues) {
            if (tunedValue == null || tunedValue.tuning == null) {
                continue;
            }
            CrucibleTuning.TuningModifier modifier = tunedValue.tuning;
            float oldPotency = modifier.tuningPotency;
            float newPotency = oldPotency + bonusPotency;

            if (modifier.appliedTuningType != CrucibleTuning.AppliedTuningType.NONE) {
                float baseDirectionMultiplier = modifier.appliedTuningType.multiplierGetter.apply(modifier);
                float oldFactor = 1.0f + baseDirectionMultiplier * oldPotency;
                float newFactor = Math.max(0.0f, 1.0f + baseDirectionMultiplier * newPotency);
                if (Math.abs(oldFactor) > 1.0e-4f) {
                    scaleTunedValue(tunedValue, newFactor / oldFactor);
                }
            }
            setFloatField(TUNING_POTENCY_FIELD, modifier, newPotency);
        }
    }

    /**
     * 执行共振调谐器的速度与稳定性转换（逐行还原 1.8.2 ResonanceTuner.exchangeSpeed）：
     * 目标转换量 goal = min(instability * resonanceTuning, speed) * 2
     * 稳定性转化率 conversion = clampedLerp(0, 1, speed / goal)
     * 聚焦速度代价 toll = clamp(goal / speed, 0, 1) * 0.8（最高削减 80%）
     */
    private static void applyResonanceTuner(CrucibleAccelerationData data, float resonanceTuning) {
        float speed = data.focusingSpeed.getValue(data);
        float instability = data.damageChance.getValue(data);
        float goal = Math.min(instability * resonanceTuning, speed) * 2.0f;
        if (goal <= 0.0f || speed <= 0.0f) {
            return;
        }

        float conversion = Mth.clampedLerp(0.0f, 1.0f, speed / goal);
        if (conversion > 0.0f) {
            float toll = Mth.clamp(goal / speed, 0.0f, 1.0f) * 0.8f;
            scaleTunedValue(data.focusingSpeed, Math.max(0.0f, 1.0f - toll));
            scaleTunedValue(data.damageChance, Math.max(0.0f, 1.0f - conversion));
        }
    }

    /**
     * 按给定倍率缩放 TunedValue；优先更新底层 value 以精确维持 1.8.2 乘性调谐模型，失败时退化调整 multiplier。
     */
    private static void scaleTunedValue(CrucibleAccelerationData.TunedValue tunedValue, float factor) {
        float clampedFactor = Math.max(0.0f, factor);
        if (TUNED_VALUE_FIELD != null) {
            try {
                float current = TUNED_VALUE_FIELD.getFloat(tunedValue);
                TUNED_VALUE_FIELD.setFloat(tunedValue, current * clampedFactor);
                return;
            } catch (IllegalAccessException e) {
                MalumBackport.LOGGER.warn("Failed to scale TunedValue.value via reflection, falling back to multiplier", e);
            }
        }
        if (TUNED_MULTIPLIER_FIELD != null) {
            try {
                float currentMult = TUNED_MULTIPLIER_FIELD.getFloat(tunedValue);
                boolean inverse = tunedValue.tuning instanceof CrucibleTuning.InverseTuningModifier;
                float delta = clampedFactor - 1.0f;
                float nextMult = inverse ? currentMult - delta : currentMult + delta;
                TUNED_MULTIPLIER_FIELD.setFloat(tunedValue, nextMult);
            } catch (IllegalAccessException e) {
                MalumBackport.LOGGER.error("Failed to adjust TunedValue.multiplier", e);
            }
        }
    }

    private static Field findField(Class<?> clazz, String name) {
        try {
            Field field = clazz.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            MalumBackport.LOGGER.error("Cannot locate field {}.{}", clazz.getName(), name, e);
            return null;
        }
    }

    private static void setFloatField(Field field, Object target, float value) {
        if (field == null) {
            return;
        }
        try {
            field.setFloat(target, value);
        } catch (IllegalAccessException e) {
            MalumBackport.LOGGER.warn("Failed to set field {}", field.getName(), e);
        }
    }

    private static SympathyState getOrCreateSympathyState(CrucibleAccelerationData data) {
        synchronized (SYMPATHY_STATES) {
            return SYMPATHY_STATES.computeIfAbsent(data, ignored -> new SympathyState());
        }
    }

    /**
     * 同情驱动器运行状态记录。
     */
    private static final class SympathyState {
        int sympathyDamageStacks;
        float sympathyBuffStrength;
        int sympathyBuffedCycles;
        float appliedGlobalBonus;

        boolean isEmpty() {
            return sympathyDamageStacks == 0
                    && sympathyBuffStrength == 0.0f
                    && sympathyBuffedCycles == 0
                    && appliedGlobalBonus == 0.0f;
        }
    }

    /**
     * 可疑装置多段定时连锁爆破事件（对应 1.8.2 SuspiciousDeviceTriggerWorldEvent + ActiveBlightWorldEvent）。
     */
    private static final class SuspiciousDeviceTrigger {
        private final BlockPos position;
        private final Deque<Integer> intensityQueue;
        private final int frequency;
        private int delay;
        private int timer;
        private Map<Integer, Double> blightNoiseValues;

        private SuspiciousDeviceTrigger(BlockPos position, List<Integer> intensities, int frequency, int delay) {
            this.position = position;
            this.intensityQueue = new ArrayDeque<>(intensities);
            this.frequency = Math.max(1, frequency);
            this.delay = Math.max(0, delay);
            this.timer = 0;
        }

        /**
         * 推进 1 tick；返回 true 表示全部爆破轮次已完成，可移出队列。
         */
        private boolean tick(ServerLevel level) {
            if (delay > 0) {
                delay--;
                return false;
            }
            if (timer == 0) {
                timer = frequency;
                if (intensityQueue.isEmpty()) {
                    return true;
                }
                int currentIntensity = intensityQueue.removeFirst();
                detonateStep(level, currentIntensity);
            }
            timer--;
            return false;
        }

        private void detonateStep(ServerLevel level, int intensity) {
            RandomSource random = level.random;
            level.playSound(
                    null,
                    position,
                    ModSounds.SUSPICIOUS_DEVICE_DETONATES_AGAIN.get(),
                    SoundSource.BLOCKS,
                    0.5f,
                    Mth.nextFloat(random, 0.8f, 1.2f)
            );

            Vec3 center = new Vec3(position.getX() + 0.5D, position.getY() + 3.0D, position.getZ() + 0.5D);
            ParticleEffectTypeRegistry.ETHERIC_NITRATE_IMPACT.createPositionedEffect(
                    level,
                    new PositionEffectData(center),
                    new ColorEffectData(
                            SpiritTypeRegistry.ARCANE_SPIRIT.getPrimaryColor(),
                            SpiritTypeRegistry.ELDRITCH_SPIRIT.getPrimaryColor()
                    )
            );

            // 若精魂坩埚仍在原位，先清理多方块结构与核心本体
            if (level.getBlockEntity(position) instanceof SpiritCrucibleCoreBlockEntity crucible) {
                crucible.onBreak(null);
                BlockPos upperPos = position.above();
                if (level.getBlockState(upperPos).is(BlockRegistry.SPIRIT_CRUCIBLE_COMPONENT.get())) {
                    level.destroyBlock(upperPos, false);
                }
                level.destroyBlock(position, false);
                level.updateNeighborsAt(position, BlockRegistry.SPIRIT_CRUCIBLE.get());
            }

            // 触发破坏性火焰爆炸（强度 1.9F，与 1.8.2 完全一致）
            level.explode(
                    null,
                    null,
                    null,
                    center.x + Mth.nextDouble(random, -2.0D, 2.0D),
                    center.y + Mth.nextDouble(random, -2.0D, 2.0D),
                    center.z + Mth.nextDouble(random, -2.0D, 2.0D),
                    1.9F,
                    true,
                    Level.ExplosionInteraction.TNT
            );

            // 同步扩散腐化（复用 1.20.1 灵灾腐化生成与粒子效果）
            LodestoneBlockFiller filler = new LodestoneBlockFiller(
                    new LodestoneBlockFiller.LodestoneBlockFillerLayer(SoulwoodTreeFeature.BLIGHT)
            );
            if (blightNoiseValues == null) {
                blightNoiseValues = SoulwoodTreeFeature.generateBlight(level, filler, position, intensity);
            } else {
                SoulwoodTreeFeature.generateBlight(level, filler, blightNoiseValues, position, intensity);
            }
            ActiveBlightEvent.createBlightVFX(level, filler);
        }
    }
}
