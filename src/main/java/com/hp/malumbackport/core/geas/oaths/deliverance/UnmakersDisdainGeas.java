package com.hp.malumbackport.core.geas.oaths.deliverance;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.DelayedDamageHandler;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.MalignantCritEvent;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.network.SpawnBackportParticlePacket.EffectId;
import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModDamageTypes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModSounds;
import com.sammy.malum.common.item.curiosities.weapons.scythe.MalumScytheItem;
import com.sammy.malum.core.handlers.SoulDataHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDamageEvent;

import java.util.function.Consumer;

/**
 * 破灭轻蔑誓言（Oath of Unmaker's Disdain）：生命高于 80% 触发恶毒暴击时追加与恶毒护盾上限挂钩的多段连击，代价是恶毒护盾上限降低 25% 且低血量无法触发恶毒暴击。
 */
public class UnmakersDisdainGeas extends GeasEffect {

    public UnmakersDisdainGeas() {
        super(ModGeasEffectTypes.OATH_OF_UNMAKERS_DISDAIN);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        addAttributeModifier(modifiers, ModAttributes.MALIGNANT_AEGIS_CAPACITY.get(), -0.25D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("malignant_crit_combo"));
        tooltipAcceptor.accept(positiveEffect("malignant_crit_combo_reinforcement"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }

    @Override
    public void malignantCritEvent(MalignantCritEvent.Pre event, LivingEntity attacker) {
        float healthRatio = attacker.getHealth() / Math.max(0.01f, attacker.getMaxHealth());
        if (healthRatio <= 0.8f) {
            event.setCanceled(true);
        }
    }

    @Override
    public void finalizedOutgoingDamageEvent(LivingDamageEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (attacker.level() instanceof ServerLevel level) {
            DamageSource source = event.getSource();
            if (source.is(ModDamageTypes.UNMAKERS_DISDAIN_COMBO)) {
                boolean vertical = SoulDataHandler.getScytheWeapon(source, attacker).isEmpty() || !MalumScytheItem.canSweep(attacker);
                CompoundTag extra = new CompoundTag();
                extra.putInt("attackerId", attacker.getId());
                extra.putInt("targetId", target.getId());
                extra.putBoolean("vertical", vertical);
                ModNetwork.sendToNear(level, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 48.0D,
                        new SpawnBackportParticlePacket(EffectId.SCYTHE_SLASH,
                                target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), extra));
            }
        }
    }

    @Override
    public void finalizedMalignantCritEvent(MalignantCritEvent.Post event, LivingEntity attacker) {
        LivingEntity target = event.getLivingEntity();
        if (target.level() instanceof ServerLevel serverLevel) {
            float reinforcement = (float) attacker.getAttributeValue(ModAttributes.MALIGNANT_AEGIS_CAPACITY.get()) / 0.75f;
            RandomSource random = target.getRandom();
            int extraHits = 4 + random.nextInt(2) + Mth.floor(reinforcement / 4.0f);
            float damagePerHit = 0.75f + reinforcement * 0.05f;
            AttributeInstance attackAttr = attacker.getAttribute(Attributes.ATTACK_DAMAGE);
            float baseAttack = attackAttr != null ? (float) attackAttr.getValue() : 1.0f;
            float damage = baseAttack * damagePerHit / extraHits;
            for (int i = 0; i < extraHits; i++) {
                int delay = 4 + i;
                DelayedDamageHandler.scheduleSimple(
                        serverLevel, target, attacker,
                        ModDamageTypes.UNMAKERS_DISDAIN_COMBO, damage, delay,
                        ModSounds.MALIGNANT_METAL_COMBO.get(), null
                );
            }
        }
    }
}
