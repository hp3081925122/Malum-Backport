package com.hp.malumbackport.core.geas.pacts.infernal;

import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModMobEffects;
import com.hp.malumbackport.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import team.lodestar.lodestone.helpers.EntityHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

import java.util.List;
import java.util.function.Consumer;

/**
 * 爆织者契约（Pact of the Blastweaver）：大幅扩大自身制造的爆炸半径，附近发生爆炸可叠层贪欲，但每层贪欲会提高 20% 所受爆炸伤害。
 */
public class BlastweaverGeas extends GeasEffect {

    public BlastweaverGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_BLASTWEAVER);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("vastly_bigger_explosions"));
        tooltipAcceptor.accept(positiveEffect("explosion_lover"));
        tooltipAcceptor.accept(positiveEffect("avarice_explosions"));
        tooltipAcceptor.accept(negativeEffect("avarice_vulnerability"));
    }

    @Override
    public void incomingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (event.getSource().is(DamageTypeTags.IS_EXPLOSION)) {
            MobEffectInstance effect = attacker != null ? attacker.getEffect(ModMobEffects.AVARICE.get()) : null;
            if (effect == null) {
                effect = target.getEffect(ModMobEffects.AVARICE.get());
            }
            if (effect != null) {
                float modifier = 1.0f + (effect.getAmplifier() + 1) * 0.2f;
                event.setAmount(event.getAmount() * modifier);
            }
        }
    }

    public static void processExplosion(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();
        if (level.isClientSide) {
            return;
        }
        Explosion explosion = event.getExplosion();
        Vec3 center = explosion.getPosition();
        double estimatedRadius = 2.0D;
        for (BlockPos blockPos : event.getAffectedBlocks()) {
            double dist = center.distanceTo(Vec3.atCenterOf(blockPos));
            if (dist > estimatedRadius) {
                estimatedRadius = dist;
            }
        }
        double searchRadius = Math.min(96.0D, estimatedRadius * 20.0D);
        AABB box = new AABB(center, center).inflate(searchRadius);
        List<Player> players = level.getEntitiesOfClass(Player.class, box);
        for (Player player : players) {
            if (GeasEffectHandler.hasGeasEffect(player, ModGeasEffectTypes.PACT_OF_THE_BLASTWEAVER)) {
                applyAvarice(player, 2);
            }
        }
    }

    /**
     * 供爆炸构造 Mixin 调用：按爆织者契约与贪欲层数放大爆炸半径。
     */
    public static float increaseExplosionRadius(LivingEntity source, float original) {
        if (source != null && GeasEffectHandler.hasGeasEffect(source, ModGeasEffectTypes.PACT_OF_THE_BLASTWEAVER)) {
            float bonus = 2.0f;
            MobEffectInstance effect = source.getEffect(ModMobEffects.AVARICE.get());
            if (effect != null) {
                bonus += (effect.getAmplifier() + 1) * 0.1f;
            }
            return original + bonus;
        }
        return original;
    }

    private static void applyAvarice(LivingEntity target, int amount) {
        MobEffect effect = ModMobEffects.AVARICE.get();
        MobEffectInstance instance = target.getEffect(effect);
        float volume = 1.0f;
        if (instance == null) {
            target.addEffect(new MobEffectInstance(effect, 400, amount - 1, true, true, true));
        } else {
            EntityHelper.amplifyEffect(instance, target, amount, 9);
            EntityHelper.extendEffect(instance, target, 400, 2400);
            volume -= Math.min(instance.getAmplifier() * 0.05f, 0.5f);
        }
        if (GeasEffectHandler.hasGeasEffect(target, ModGeasEffectTypes.PACT_OF_THE_PROSPECTOR)) {
            target.heal(amount * 2.0f);
        }
        SoundHelper.playSound(target, ModSounds.AVARICE_COLLECT.get(), volume, 0.8f + target.getRandom().nextFloat() * 0.4f);
    }
}
