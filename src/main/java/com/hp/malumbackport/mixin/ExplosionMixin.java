package com.hp.malumbackport.mixin;

import com.hp.malumbackport.core.geas.pacts.infernal.BlastweaverGeas;
import com.hp.malumbackport.core.system.AvariceHandler;
import com.hp.malumbackport.core.system.BlockDropCapture;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 爆炸钩子：接入爆织契约半径增幅、踏云者契约爆炸击退放大、以及勘探者/爆织契约爆炸掉落贪欲标记。
 * 刻意不与 Malum 1.6.7 的 ExplosionMixin 争抢 popResource 重定向，改用 BlockDropCapture 上下文协同。
 */
@Mixin(Explosion.class)
public abstract class ExplosionMixin {

    @Mutable
    @Shadow
    @Final
    private float radius;

    @Shadow
    @Nullable
    public abstract LivingEntity getIndirectSourceEntity();

    @Unique
    private boolean malumBackport$avariceStarted;

    @Inject(
            method = "<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Explosion$BlockInteraction;)V",
            at = @At("RETURN")
    )
    private void malumBackport$increaseRadius(Level level, Entity source, DamageSource damageSource,
                                              ExplosionDamageCalculator calculator, double x, double y, double z,
                                              float radius, boolean fire, Explosion.BlockInteraction blockInteraction,
                                              CallbackInfo ci) {
        LivingEntity indirect = getIndirectSourceEntity();
        if (indirect != null) {
            this.radius = BlastweaverGeas.increaseExplosionRadius(indirect, this.radius);
        }
    }

    @Redirect(
            method = "explode",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"
            )
    )
    private void malumBackport$scaleExplosionKnockback(Entity entity, Vec3 newMovement) {
        double scale = GeasEffectHandler.getExplosionKnockbackScale(entity);
        if (scale != 1.0D) {
            Vec3 old = entity.getDeltaMovement();
            Vec3 delta = newMovement.subtract(old).scale(scale);
            entity.setDeltaMovement(old.add(delta));
        } else {
            entity.setDeltaMovement(newMovement);
        }
    }

    @Inject(method = "finalizeExplosion", at = @At("HEAD"))
    private void malumBackport$beginExplosionAvarice(boolean spawnParticles, CallbackInfo ci) {
        LivingEntity indirect = getIndirectSourceEntity();
        if (indirect != null && !indirect.level().isClientSide && AvariceHandler.hasProspectorPact(indirect)) {
            BlockDropCapture.beginAvariceContext(indirect, false, 1);
            this.malumBackport$avariceStarted = true;
        }
    }

    @Inject(method = "finalizeExplosion", at = @At("RETURN"))
    private void malumBackport$endExplosionAvarice(boolean spawnParticles, CallbackInfo ci) {
        if (this.malumBackport$avariceStarted) {
            this.malumBackport$avariceStarted = false;
            BlockDropCapture.endAvariceContext();
        }
    }
}
