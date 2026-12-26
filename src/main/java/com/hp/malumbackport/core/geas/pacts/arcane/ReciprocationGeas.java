package com.hp.malumbackport.core.geas.pacts.arcane;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.sammy.malum.common.capability.MalumPlayerDataCapability;
import com.sammy.malum.core.handlers.SoulWardHandler;
import com.sammy.malum.registry.common.AttributeRegistry;
import com.sammy.malum.registry.common.SoundRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.registry.common.tag.LodestoneDamageTypeTags;

import java.util.function.Consumer;

/**
 * 互惠契约（Pact of Reciprocation）：取消被动灵魂护盾回复，但大幅提升护盾上限与单次回复量，并在造成魔法伤害时回复灵魂护盾。
 */
public class ReciprocationGeas extends GeasEffect {

    public ReciprocationGeas() {
        super(ModGeasEffectTypes.PACT_OF_RECIPROCATION);
    }

    @Override
    public void outgoingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (attacker instanceof ServerPlayer player) {
            if (event.getSource().is(LodestoneDamageTypeTags.IS_MAGIC)) {
                double attackSpeed = Math.max(attacker.getAttributeValue(Attributes.ATTACK_SPEED), 0.01D);
                recoverSoulWard(player, 0.25D / attackSpeed);
            }
        }
    }

    private static void recoverSoulWard(ServerPlayer player, double baseAmount) {
        AttributeInstance capAttr = player.getAttribute(AttributeRegistry.SOUL_WARD_CAP.get());
        if (capAttr == null || capAttr.getValue() <= 0.0D) {
            return;
        }
        double capacity = capAttr.getValue();
        SoulWardHandler handler = MalumPlayerDataCapability.getCapability(player).soulWardHandler;
        if (handler.soulWard >= capacity) {
            return;
        }
        AttributeInstance gainAttr = player.getAttribute(ModAttributes.SOUL_WARD_RECOVERY_GAIN.get());
        double multiplier = gainAttr != null ? Math.max(0.0D, gainAttr.getValue()) : 1.0D;
        double added = baseAmount * multiplier;
        if (added <= 0.0D) {
            return;
        }
        handler.soulWard = Math.min(capacity, handler.soulWard + added);
        if (!player.isCreative()) {
            var sound = handler.soulWard >= capacity ? SoundRegistry.SOUL_WARD_CHARGE.get() : SoundRegistry.SOUL_WARD_GROW.get();
            double pitchOffset = (handler.soulWard / capacity) * 0.5D + (Mth.ceil(handler.soulWard) % 3) * 0.25D;
            SoundHelper.playSound(player, sound, 0.25f, (float) (1.0f + pitchOffset));
        }
        MalumPlayerDataCapability.syncTrackingAndSelf(player);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("soul_ward_on_hit"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        addAttributeModifier(modifiers, AttributeRegistry.SOUL_WARD_CAP.get(), 12.0D, AttributeModifier.Operation.ADDITION);
        addAttributeModifier(modifiers, ModAttributes.SOUL_WARD_RECOVERY_GAIN.get(), 1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(modifiers, AttributeRegistry.SOUL_WARD_RECOVERY_RATE.get(), -1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }
}
