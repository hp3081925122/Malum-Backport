package com.hp.malumbackport.core.system;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.Cancelable;

/**
 * 恶毒暴击事件（1.8.2 MalignantCritEvent 的 1.20.1 Forge 等价实现）。
 * 由 EdgeOfDeliveranceItem Mixin 在触发临近裁决暴击时派发。
 */
public class MalignantCritEvent extends LivingEvent {

    private final DamageSource source;
    private final float originalDamage;
    private float newDamage;

    public MalignantCritEvent(LivingEntity target, DamageSource source, float originalDamage, float newDamage) {
        super(target);
        this.source = source;
        this.originalDamage = originalDamage;
        this.newDamage = newDamage;
    }

    public LivingEntity getLivingEntity() {
        return getEntity();
    }

    public DamageSource getSource() {
        return source;
    }

    public float getOriginalDamage() {
        return originalDamage;
    }

    public float getNewDamage() {
        return newDamage;
    }

    public void setNewDamage(float newDamage) {
        this.newDamage = newDamage;
    }

    @Cancelable
    public static class Pre extends MalignantCritEvent {
        public Pre(LivingEntity target, DamageSource source, float originalDamage, float newDamage) {
            super(target, source, originalDamage, newDamage);
        }
    }

    public static class Post extends MalignantCritEvent {
        public Post(LivingEntity target, DamageSource source, float originalDamage, float newDamage) {
            super(target, source, originalDamage, newDamage);
        }
    }
}
