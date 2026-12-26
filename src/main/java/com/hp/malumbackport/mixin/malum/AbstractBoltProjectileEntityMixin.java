package com.hp.malumbackport.mixin.malum;

import com.hp.malumbackport.core.system.StaffChargeBridge;
import com.sammy.malum.common.entity.bolt.AbstractBoltProjectileEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Comparator;
import java.util.List;

/**
 * 敏锐之眼誓言（Oath of the Overkeen Eye）：赋予法杖弹射物平滑追踪索敌能力。
 */
@Mixin(AbstractBoltProjectileEntity.class)
public abstract class AbstractBoltProjectileEntityMixin {

    @Shadow(remap = false)
    public boolean fadingAway;

    @Shadow(remap = false)
    public int spawnDelay;

    @Inject(method = "tick", at = @At("TAIL"))
    private void malumBackport$applyHoming(CallbackInfo ci) {
        AbstractBoltProjectileEntity self = (AbstractBoltProjectileEntity) (Object) this;
        if (self.level().isClientSide || this.fadingAway || this.spawnDelay > 0) {
            return;
        }
        Entity owner = self.getOwner();
        if (!(owner instanceof LivingEntity livingOwner) || !StaffChargeBridge.hasOverkeenEye(livingOwner)) {
            return;
        }
        Vec3 motion = self.getDeltaMovement();
        double speed = motion.length();
        if (speed < 0.05D) {
            return;
        }
        AABB box = self.getBoundingBox().inflate(7.5D);
        List<LivingEntity> candidates = self.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e.isAlive() && e != livingOwner && !e.isAlliedTo(livingOwner) && !e.isSpectator());
        if (candidates.isEmpty()) {
            return;
        }
        LivingEntity nearest = candidates.stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(self)))
                .orElse(null);
        if (nearest == null) {
            return;
        }
        Vec3 targetPos = nearest.position().add(0.0D, nearest.getBbHeight() * 0.5D, 0.0D);
        Vec3 desired = targetPos.subtract(self.position()).normalize().scale(speed);
        Vec3 blended = motion.lerp(desired, 0.18D).normalize().scale(speed);
        self.setDeltaMovement(blended);
    }
}
