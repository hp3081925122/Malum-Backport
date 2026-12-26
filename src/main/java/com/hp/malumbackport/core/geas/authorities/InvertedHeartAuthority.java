package com.hp.malumbackport.core.geas.authorities;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.DelayedDamageHandler;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.network.SpawnBackportParticlePacket.EffectId;
import com.hp.malumbackport.registry.ModDamageTypes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModSounds;
import com.hp.malumbackport.registry.ModTags;
import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.registry.common.LodestoneAttributeRegistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;

/**
 * 逆心权柄（Authority of the Inverted Heart）：将自身所受与造成的伤害按视线扩散至奥术共鸣范围内的所有非友军可见生物，代价是魔法抗性骤降 75%。
 */
public class InvertedHeartAuthority extends GeasEffect {

    public WeakHashMap<UUID, LivingEntity> visibleTargets = new WeakHashMap<>();
    private float lastIncomingOriginalDamage = -1.0f;

    public InvertedHeartAuthority() {
        super(ModGeasEffectTypes.AUTHORITY_OF_THE_INVERTED_HEART);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("inverted_heart"));
        tooltipAcceptor.accept(positiveEffect("inverted_heart_arcane_resonance"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        addAttributeModifier(modifiers, LodestoneAttributeRegistry.MAGIC_RESISTANCE.get(), -0.75D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public void incomingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        lastIncomingOriginalDamage = event.getAmount();
    }

    @Override
    public void finalizedIncomingDamageEvent(LivingDamageEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        float originalDamage = lastIncomingOriginalDamage > 0.0f ? lastIncomingOriginalDamage : event.getAmount();
        lastIncomingOriginalDamage = -1.0f;
        if (event.getSource().is(ModTags.DamageTypes.INVERTED_HEART_RETALIATION_BLACKLIST)
                || event.getSource().is(ModDamageTypes.INVERTED_HEART_RETALIATION)) {
            return;
        }
        damageTargets(target, null, ModDamageTypes.INVERTED_HEART_RETALIATION, originalDamage);
    }

    @Override
    public void finalizedOutgoingDamageEvent(LivingDamageEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (event.getSource().is(ModTags.DamageTypes.INVERTED_HEART_PROPAGATION_BLACKLIST)
                || event.getSource().is(ModDamageTypes.INVERTED_HEART_PROPAGATION)) {
            return;
        }
        if (!attacker.equals(event.getSource().getEntity())) {
            return;
        }
        float damage = event.getAmount() / 2.0f;
        damageTargets(attacker, target, ModDamageTypes.INVERTED_HEART_PROPAGATION, damage);
    }

    @Override
    public void update(LivingEntity entity) {
        Level level = entity.level();
        if (level.getGameTime() % 40L == 0) {
            visibleTargets.clear();
            double influence = 8.0D * entity.getAttributeValue(AttributeRegistry.ARCANE_RESONANCE.get());
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(influence * 2.0D, influence, influence * 2.0D))) {
                if (target == entity || target.isSpectator()) {
                    continue;
                }
                if (target instanceof Player player && entity.isInvisibleTo(player)) {
                    continue;
                }
                if (target.getTeam() != null && target.getTeam().isAlliedTo(entity.getTeam())) {
                    if (!target.getTeam().isAllowFriendlyFire()) {
                        continue;
                    }
                }
                if (target instanceof TamableAnimal tamableAnimal && tamableAnimal.isTame()) {
                    continue;
                }
                if (target.hasCustomName()) {
                    continue;
                }
                if (!hasLineOfSight(entity, target)) {
                    continue;
                }
                visibleTargets.put(target.getUUID(), target);
            }
        }
    }

    public void damageTargets(LivingEntity wrathBearer, @Nullable LivingEntity excludedTarget,
                              ResourceKey<DamageType> damageType, float damage) {
        List<LivingEntity> targets = new ArrayList<>(visibleTargets.values());
        Collections.shuffle(targets);

        for (int i = 0; i < targets.size(); i++) {
            LivingEntity target = targets.get(i);
            if (target.equals(excludedTarget)) {
                continue;
            }
            if (target.isAlive() && target.level() instanceof ServerLevel serverLevel) {
                DelayedDamageHandler.scheduleSimple(
                        serverLevel, target, wrathBearer,
                        damageType, damage, 8 + i * 2,
                        ModSounds.INVERTED_HEART_IMPACT.get(),
                        () -> ModNetwork.sendToNear(serverLevel, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 48.0D,
                                new SpawnBackportParticlePacket(EffectId.INVERTED_HEART_IMPACT,
                                        target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ()))
                );
            }
        }
    }

    public boolean hasLineOfSight(Entity wrathBearer, Entity target) {
        Vec3 wrathPosition = new Vec3(wrathBearer.getX(), wrathBearer.getEyeY(), wrathBearer.getZ());
        Vec3 targetPosition = new Vec3(target.getX(), target.getEyeY(), target.getZ());
        var clipResult = wrathBearer.level().clip(new ClipContext(wrathPosition, targetPosition, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, wrathBearer));
        return clipResult.getType() == HitResult.Type.MISS;
    }
}
