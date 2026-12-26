package com.hp.malumbackport.core.system;

import com.hp.malumbackport.capability.GeasSoulCapability;
import com.hp.malumbackport.capability.ModCapabilities;
import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModMobEffects;
import com.hp.malumbackport.core.geas.pacts.aerial.CloudSkipperGeas;
import com.hp.malumbackport.core.geas.pacts.aerial.ContinuingShotGeas;
import com.hp.malumbackport.core.geas.pacts.aerial.SkyBreakerGeas;
import com.hp.malumbackport.core.geas.pacts.aerial.WindsweptGeas;
import com.hp.malumbackport.core.geas.pacts.aqueous.SelfCareGeas;
import com.hp.malumbackport.core.geas.pacts.aqueous.TidalAffinityGeas;
import com.hp.malumbackport.core.geas.pacts.earthen.ProfaneAsceticGeas;
import com.hp.malumbackport.core.geas.pacts.infernal.BlastweaverGeas;
import com.hp.malumbackport.core.geas.pacts.sacred.LifeweaverGeas;
import com.hp.malumbackport.core.geas.pacts.wicked.WarlockGeas;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.EventPriority;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * 誓约系统核心调度器：负责誓约增删查与全量 Forge 战斗/状态事件派发。
 */
public class GeasEffectHandler {

    public static List<GeasEffect> getGeasEffects(LivingEntity entity) {
        return ModCapabilities.getGeasSoul(entity)
                .map(GeasSoulCapability::getGeasEffects)
                .orElse(Collections.emptyList());
    }

    public static boolean hasGeasEffect(LivingEntity entity, GeasEffectType type) {
        return ModCapabilities.getGeasSoul(entity)
                .map(cap -> cap.hasGeasEffect(type))
                .orElse(false);
    }

    public static Optional<GeasEffect> getGeasEffect(LivingEntity entity, GeasEffectType type) {
        return ModCapabilities.getGeasSoul(entity)
                .flatMap(cap -> cap.getGeasEffect(type));
    }

    public static boolean addGeasEffect(LivingEntity entity, GeasEffectType type) {
        return ModCapabilities.getGeasSoul(entity)
                .map(cap -> cap.tryAddGeasEffect(entity, type))
                .orElse(false);
    }

    public static boolean removeGeasEffect(LivingEntity entity, GeasEffectType type) {
        return ModCapabilities.getGeasSoul(entity)
                .map(cap -> cap.tryRemoveGeasEffect(entity, type))
                .orElse(false);
    }

    /**
     * 在主事件总线上注册全部誓约驱动钩子。
     */
    public static void registerEvents() {
        var bus = MinecraftForge.EVENT_BUS;
        bus.addListener(EventPriority.NORMAL, GeasEffectHandler::onLivingTick);
        bus.addListener(EventPriority.NORMAL, GeasEffectHandler::onLivingHurt);
        bus.addListener(EventPriority.LOWEST, GeasEffectHandler::onLivingDamageFinalized);
        bus.addListener(EventPriority.HIGH, GeasEffectHandler::onLivingDeath);
        bus.addListener(EventPriority.NORMAL, GeasEffectHandler::onLivingHeal);
        bus.addListener(EventPriority.NORMAL, GeasEffectHandler::onLivingKnockback);
        bus.addListener(EventPriority.NORMAL, GeasEffectHandler::onLivingVisibility);
        bus.addListener(EventPriority.NORMAL, GeasEffectHandler::onItemUseStart);
        bus.addListener(EventPriority.NORMAL, GeasEffectHandler::onItemUseFinish);
        bus.addListener(EventPriority.NORMAL, GeasEffectHandler::onBreakSpeed);
        bus.addListener(EventPriority.NORMAL, GeasEffectHandler::onExplosionDetonate);
        bus.addListener(EventPriority.NORMAL, GeasEffectHandler::onProjectileImpact);
    }

    private static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        ModCapabilities.getGeasSoul(entity).ifPresent(cap -> cap.tick(entity));
    }

    private static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide || event.getAmount() <= 0) {
            return;
        }
        Entity causing = event.getSource().getEntity();
        LivingEntity attacker = causing instanceof LivingEntity living ? living : null;
        ItemStack attackerWeapon = attacker != null ? attacker.getMainHandItem() : ItemStack.EMPTY;

        if (attacker != null) {
            for (GeasEffect effect : getGeasEffects(attacker)) {
                effect.outgoingDamageEvent(event, attacker, target, attackerWeapon);
                if (event.isCanceled()) {
                    return;
                }
            }
        }
        for (GeasEffect effect : getGeasEffects(target)) {
            effect.incomingDamageEvent(event, attacker, target, attackerWeapon);
            if (event.isCanceled()) {
                return;
            }
        }
    }

    private static void onLivingDamageFinalized(LivingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide || event.getAmount() <= 0) {
            return;
        }
        Entity causing = event.getSource().getEntity();
        LivingEntity attacker = causing instanceof LivingEntity living ? living : null;
        ItemStack attackerWeapon = attacker != null ? attacker.getMainHandItem() : ItemStack.EMPTY;

        if (attacker != null) {
            for (GeasEffect effect : getGeasEffects(attacker)) {
                effect.finalizedOutgoingDamageEvent(event, attacker, target, attackerWeapon);
            }
        }
        for (GeasEffect effect : getGeasEffects(target)) {
            effect.finalizedIncomingDamageEvent(event, attacker, target, attackerWeapon);
        }
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide) {
            return;
        }
        Entity causing = event.getSource().getEntity();
        LivingEntity attacker = causing instanceof LivingEntity living ? living : null;
        for (GeasEffect effect : getGeasEffects(target)) {
            effect.incomingDeathEvent(event, attacker, target);
            if (event.isCanceled()) {
                return;
            }
        }
    }

    private static void onLivingHeal(LivingHealEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) {
            return;
        }
        AttributeInstance attr = entity.getAttribute(ModAttributes.HEALING_MULTIPLIER.get());
        if (attr != null) {
            float multiplier = (float) Math.max(0.0D, attr.getValue());
            event.setAmount(event.getAmount() * multiplier);
        }
        if (event.getAmount() <= 0.0f) {
            event.setCanceled(true);
            return;
        }
        LifeweaverGeas.onHeal(event);
    }

    private static void onLivingKnockback(LivingKnockBackEvent event) {
        LivingEntity entity = event.getEntity();
        WindsweptGeas.scaleKnockback(event, entity);
        SkyBreakerGeas.scaleKnockback(event, entity);
    }

    private static void onLivingVisibility(LivingEvent.LivingVisibilityEvent event) {
        WarlockGeas.increaseDetection(event);
    }

    private static void onItemUseStart(LivingEntityUseItemEvent.Start event) {
        ContinuingShotGeas.onItemUseStart(event);
        ProfaneAsceticGeas.modifyEating(event);
    }

    private static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        ProfaneAsceticGeas.onEat(event.getEntity(), event.getItem());
        SelfCareGeas.onEat(event.getEntity(), event.getItem());
    }

    private static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        TidalAffinityGeas.modifyBreakSpeed(event);
    }

    private static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        BlastweaverGeas.processExplosion(event);
    }

    private static void onProjectileImpact(ProjectileImpactEvent event) {
        ContinuingShotGeas.onProjectileImpact(event);
    }

    /** 供精魂收集 Mixin 调用，将收集事件派发给全部誓约。 */
    public static void dispatchSpiritCollection(LivingEntity collector, double arcaneResonance, int spiritCount) {
        if (collector == null || collector.level().isClientSide) {
            return;
        }
        for (GeasEffect effect : getGeasEffects(collector)) {
            effect.spiritCollectionEvent(collector, arcaneResonance, spiritCount);
        }
    }

    /** 供精魂掉落数量 Mixin 调用。 */
    public static int dispatchModifySpiritSpoils(LivingEntity attacker, LivingEntity target, int currentBonus) {
        if (attacker == null) {
            return currentBonus;
        }
        int bonus = currentBonus;
        for (GeasEffect effect : getGeasEffects(attacker)) {
            bonus = effect.modifySpiritSpoils(attacker, target, bonus);
        }
        return bonus;
    }

    /** 供浓缩暴食 Mixin 调用。 */
    public static void dispatchModifyGluttony(LivingEntity eater, GeasEffect.GluttonyContext context) {
        if (eater == null) {
            return;
        }
        for (GeasEffect effect : getGeasEffects(eater)) {
            effect.modifyGluttonyProperties(eater, context);
        }
    }

    /** 供 EdgeOfDeliveranceItem Mixin 派发恶毒暴击前/后事件。 */
    public static boolean dispatchMalignantCritPre(MalignantCritEvent.Pre event, LivingEntity attacker) {
        if (attacker != null) {
            for (GeasEffect effect : getGeasEffects(attacker)) {
                effect.malignantCritEvent(event, attacker);
            }
        }
        MinecraftForge.EVENT_BUS.post(event);
        return !event.isCanceled();
    }

    public static void dispatchMalignantCritPost(MalignantCritEvent.Post event, LivingEntity attacker) {
        if (attacker != null) {
            for (GeasEffect effect : getGeasEffects(attacker)) {
                effect.finalizedMalignantCritEvent(event, attacker);
            }
        }
        MinecraftForge.EVENT_BUS.post(event);
    }

    /** 判断实体是否因欢欣靶标权柄而暂停其他药水计时。 */
    public static boolean shouldPausePotionEffect(LivingEntity entity, net.minecraft.world.effect.MobEffect effect) {
        if (entity == null || effect == ModMobEffects.GLEEFUL_TARGET.get()) {
            return false;
        }
        return entity.hasEffect(ModMobEffects.GLEEFUL_TARGET.get())
                && hasGeasEffect(entity, ModGeasEffectTypes.AUTHORITY_OF_THE_GLEEFUL_TARGET);
    }

    /** 供爆炸击退 Mixin 调用（踏云者契约增强爆炸击飞）。 */
    public static double getExplosionKnockbackScale(Entity entity) {
        if (entity instanceof LivingEntity living) {
            return CloudSkipperGeas.getExplosionKnockbackMultiplier(living);
        }
        return 1.0D;
    }

    public static boolean isProfaneAscetic(Player player) {
        return hasGeasEffect(player, ModGeasEffectTypes.PACT_OF_THE_PROFANE_ASCETIC);
    }
}
