package com.hp.malumbackport.core.system;

import com.hp.malumbackport.capability.ModCapabilities;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModMobEffects;
import com.hp.malumbackport.registry.ModSounds;
import com.sammy.malum.registry.common.item.ItemTagRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import team.lodestar.lodestone.helpers.EntityHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

/**
 * 贪欲（Avarice）效果与掉落物标记处理器（对应 1.8.2 AvariceEffect + AvariceMarkData）。
 */
public class AvariceHandler {

    public static void registerEvents() {
        // 掉落物标记由 BlockDropMixin 在 Block.dropResources 首尾配对触发，避免 ThreadLocal 残留
    }

    /**
     * 方块执行 dropResources 时由 BlockDropMixin 调用，配对开启贪欲标记上下文。
     */
    public static boolean onDropResourcesStart(@org.jetbrains.annotations.Nullable Entity breaker) {
        if (breaker instanceof LivingEntity living && !living.level().isClientSide && hasProspectorPact(living)) {
            BlockDropCapture.beginAvariceContext(living, false, 1);
            return true;
        }
        return false;
    }

    public static void onDropResourcesEnd(boolean started) {
        if (started) {
            BlockDropCapture.endAvariceContext();
        }
    }

    public static boolean hasProspectorPact(LivingEntity entity) {
        return GeasEffectHandler.hasGeasEffect(entity, ModGeasEffectTypes.PACT_OF_THE_PROSPECTOR);
    }

    /**
     * 在 Block.popResource 生成 ItemEntity 后调用，决定是否挂载贪欲标记。
     */
    public static void onItemSpawned(ItemEntity itemEntity) {
        BlockDropCapture.AvariceContext ctx = BlockDropCapture.getAvariceContext();
        if (ctx == null) {
            return;
        }
        if (ctx.forceMark() || itemEntity.getItem().is(ItemTagRegistry.PROSPECTORS_TREASURE)) {
            ModCapabilities.getAvariceMark(itemEntity).ifPresent(cap ->
                    cap.enableAvariceMark(itemEntity, ctx.carriedAvarice()));
        }
    }

    /**
     * 玩家拾取带有贪欲标记的掉落物时叠层 AVARICE，并在持有勘探者契约时回复生命。
     */
    public static void onItemPickedUp(Player player, ItemEntity itemEntity, int pickedUpCount) {
        if (player.level().isClientSide || pickedUpCount <= 0) {
            return;
        }
        ModCapabilities.getAvariceMark(itemEntity).ifPresent(cap -> {
            if (!cap.hasAvariceMark()) {
                return;
            }
            int stacks = Math.max(1, cap.getCarriedAvarice());
            MobEffectInstance current = player.getEffect(ModMobEffects.AVARICE.get());
            int newAmp = current == null ? stacks - 1 : Math.min(9, current.getAmplifier() + stacks);
            int newDuration = current == null ? 600 : Math.min(2400, current.getDuration() + 300 * stacks);
            player.addEffect(new MobEffectInstance(ModMobEffects.AVARICE.get(), newDuration, newAmp));
            if (hasProspectorPact(player)) {
                player.heal(stacks * 2.0f);
            }
            SoundHelper.playSound(player, ModSounds.AVARICE_COLLECT.get(), 0.7f, 0.9f + player.getRandom().nextFloat() * 0.3f);
        });
    }

    /**
     * 供 ApplyBonusCountMixin 调用：在战利品时运公式计算前，根据贪欲等级概率补足额外时运等级。
     */
    public static int addAvariceFortune(LootContext context, int baseFortuneLevel) {
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (!(entity instanceof LivingEntity living)) {
            return baseFortuneLevel;
        }
        MobEffectInstance effect = living.getEffect(ModMobEffects.AVARICE.get());
        if (effect == null) {
            return baseFortuneLevel;
        }
        float chance = 0.1f * (effect.getAmplifier() + 1);
        RandomSource random = context.getRandom();
        int bonus = 0;
        if (random.nextFloat() < chance) {
            bonus = Math.max(1, 3 - baseFortuneLevel);
            Vec3 origin = context.getParamOrNull(LootContextParams.ORIGIN);
            if (origin != null && living.level() instanceof ServerLevel serverLevel) {
                serverLevel.playSound(null, origin.x, origin.y, origin.z,
                        ModSounds.AVARICE_FORTUNE.get(), SoundSource.PLAYERS,
                        0.8f, 0.95f + random.nextFloat() * 0.25f);
                ModNetwork.sendToNear(serverLevel, origin.x, origin.y, origin.z, 48.0D,
                        new SpawnBackportParticlePacket(SpawnBackportParticlePacket.EffectId.AVARICE_FORTUNE,
                                origin.x, origin.y, origin.z));
            }
        }
        return baseFortuneLevel + bonus;
    }
}
