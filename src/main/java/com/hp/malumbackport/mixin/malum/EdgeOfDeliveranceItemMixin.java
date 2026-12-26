package com.hp.malumbackport.mixin.malum;

import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.core.system.MalignantCritEvent;
import com.sammy.malum.common.item.curiosities.weapons.scythe.EdgeOfDeliveranceItem;
import com.sammy.malum.common.item.curiosities.weapons.scythe.MalumScytheItem;
import com.sammy.malum.core.helpers.ParticleHelper;
import com.sammy.malum.registry.common.DamageTypeTagRegistry;
import com.sammy.malum.registry.common.MobEffectRegistry;
import com.sammy.malum.registry.common.ParticleEffectTypeRegistry;
import com.sammy.malum.registry.common.SoundRegistry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.lodestone.helpers.SoundHelper;

/**
 * 挂接 1.20.1 裁决之刃（Edge of Deliverance）恶毒暴击流程，派发 MalignantCritEvent.Pre/Post 支撑 3 项裁决誓言。
 */
@Mixin(value = EdgeOfDeliveranceItem.class, remap = false)
public class EdgeOfDeliveranceItemMixin {

    @Inject(method = "hurtEvent", at = @At("HEAD"), cancellable = true)
    private void malumBackport$handleMalignantCrit(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack, CallbackInfo ci) {
        if (attacker.level().isClientSide()) {
            return;
        }
        var source = event.getSource();
        if (!source.is(DamageTypeTagRegistry.IS_SCYTHE)) {
            return;
        }
        MobEffect effect = MobEffectRegistry.IMMINENT_DELIVERANCE.get();
        if (!target.hasEffect(effect)) {
            return;
        }
        // 先执行父类常规镰刀回调，再接管恶毒暴击事件派发
        EdgeOfDeliveranceItem self = (EdgeOfDeliveranceItem) (Object) this;
        float originalDamage = event.getAmount();
        MalignantCritEvent.Pre pre = new MalignantCritEvent.Pre(target, source, originalDamage, originalDamage);
        if (!GeasEffectHandler.dispatchMalignantCritPre(pre, attacker)) {
            ci.cancel();
            return;
        }
        MalignantCritEvent.Post post = new MalignantCritEvent.Post(target, source, originalDamage, pre.getNewDamage());
        GeasEffectHandler.dispatchMalignantCritPost(post, attacker);

        event.setAmount(post.getNewDamage() * 2.0f);
        SoundHelper.playSound(target, SoundRegistry.MALIGNANT_METAL_MOTIF.get(), 2.0f, 1.25f);
        SoundHelper.playSound(target, SoundRegistry.MALIGNANT_METAL_MOTIF.get(), 3.0f, 1.75f);
        var particle = ParticleHelper.createSlashingEffect(ParticleEffectTypeRegistry.EDGE_OF_DELIVERANCE_CRIT);
        if (!MalumScytheItem.canSweep(attacker)) {
            particle.setVertical();
        }
        particle.spawnTargetBoundSlashingParticle(attacker, target);
        target.removeEffect(effect);
        ci.cancel();
    }
}
