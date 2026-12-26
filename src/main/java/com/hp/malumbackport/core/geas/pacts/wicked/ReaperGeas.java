package com.hp.malumbackport.core.geas.pacts.wicked;

import com.hp.malumbackport.core.system.DelayedDamageHandler;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.network.SpawnBackportParticlePacket.EffectId;
import com.hp.malumbackport.registry.ModDamageTypes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModSounds;
import com.hp.malumbackport.registry.ModTags;
import com.sammy.malum.common.entity.scythe.ScytheBoomerangEntity;
import com.sammy.malum.common.item.curiosities.weapons.scythe.MalumScytheItem;
import com.sammy.malum.registry.common.DamageTypeRegistry;
import com.sammy.malum.registry.common.DamageTypeTagRegistry;
import com.sammy.malum.registry.common.item.ItemRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import team.lodestar.lodestone.helpers.CurioHelper;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.registry.common.LodestoneAttributeRegistry;

import java.util.function.Consumer;

/**
 * 收割者契约（Pact of the Reaper）：镰刀攻击概率触发多段连击斩击，代价是使用非镰刀武器攻击伤害暴跌 90% 且急剧损耗耐久。
 */
public class ReaperGeas extends GeasEffect {

    public ReaperGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_REAPER);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("scythe_combo"));
        tooltipAcceptor.accept(negativeEffect("only_scythe"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }

    @Override
    public void outgoingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (!(attacker.level() instanceof ServerLevel level)) {
            return;
        }
        DamageSource source = event.getSource();
        if (source.is(ModDamageTypes.SCYTHE_COMBO)) {
            return;
        }
        ItemStack heldItem = attacker.getMainHandItem();
        if (source.is(DamageTypes.PLAYER_ATTACK) || source.is(ModDamageTypes.TYRVING)) {
            if (!heldItem.isEmpty()) {
                event.setAmount(event.getAmount() * 0.1f);
                if (heldItem.isDamageableItem()) {
                    heldItem.hurtAndBreak(10, attacker, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
                }
            }
            return;
        }
        boolean triggersCombo = source.is(ModTags.DamageTypes.TRIGGERS_SCYTHE_COMBO)
                || source.is(DamageTypeRegistry.SCYTHE_MELEE)
                || source.is(DamageTypeRegistry.SCYTHE_SWEEP)
                || source.is(DamageTypeTagRegistry.IS_SCYTHE);
        if (triggersCombo) {
            boolean isBoomerang = source.getDirectEntity() instanceof ScytheBoomerangEntity;
            float physicalDamage = getScythePhysicalDamage(attacker, event.getAmount(), isBoomerang);
            float magicDamage = getScytheMagicDamage(attacker);
            float damageScalar = 0.1f;
            float chance = 0.3f;
            int extraHits = 2;
            if (isBoomerang) {
                chance *= 2.0f;
            }
            float average = Math.max(0.01f, (physicalDamage + magicDamage) / 2.0f);
            physicalDamage *= (physicalDamage / average) * damageScalar;
            magicDamage *= (magicDamage / average) * damageScalar;
            if (isEnhancedScythe(attacker)) {
                extraHits++;
                chance += 0.1f;
            }
            if (attacker.getRandom().nextFloat() < chance) {
                for (int i = 0; i < extraHits; i++) {
                    int delay = 4 + i * 3;
                    if (physicalDamage > 0.0f) {
                        DelayedDamageHandler.scheduleSimple(
                                level, target, attacker,
                                ModDamageTypes.SCYTHE_COMBO, physicalDamage, delay,
                                ModSounds.REAPER_CUT.get(), null
                        );
                    }
                    if (magicDamage > 0.0f) {
                        DelayedDamageHandler.scheduleSimple(
                                level, target, attacker,
                                DamageTypeRegistry.VOODOO, magicDamage, delay,
                                null, null
                        );
                    }
                }
            }
        }
    }

    @Override
    public void finalizedOutgoingDamageEvent(LivingDamageEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (!(attacker.level() instanceof ServerLevel level)) {
            return;
        }
        DamageSource source = event.getSource();
        if (source.is(ModDamageTypes.SCYTHE_COMBO)) {
            boolean canSweep = MalumScytheItem.canSweep(attacker);
            CompoundTag extra = new CompoundTag();
            extra.putInt("attackerId", attacker.getId());
            extra.putInt("targetId", target.getId());
            extra.putBoolean("vertical", !canSweep);
            ModNetwork.sendToNear(level, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 48.0D,
                    new SpawnBackportParticlePacket(EffectId.SCYTHE_SLASH,
                            target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), extra));
            if (canSweep) {
                trySweep(attacker, target, event.getAmount());
            }
        }
    }

    public static boolean isEnhancedScythe(LivingEntity attacker) {
        return CurioHelper.hasCurioEquipped(attacker, ItemRegistry.NECKLACE_OF_THE_NARROW_EDGE.get());
    }

    public static float getScythePhysicalDamage(LivingEntity attacker, float eventAmount, boolean isBoomerang) {
        if (isBoomerang) {
            return Math.max(eventAmount, (float) attacker.getAttributeValue(Attributes.ATTACK_DAMAGE));
        }
        var attr = attacker.getAttribute(Attributes.ATTACK_DAMAGE);
        return attr != null ? (float) attr.getValue() : eventAmount;
    }

    public static float getScytheMagicDamage(LivingEntity attacker) {
        var attr = attacker.getAttribute(LodestoneAttributeRegistry.MAGIC_DAMAGE.get());
        return attr != null ? (float) attr.getValue() : 0.0f;
    }

    /**
     * 复刻 1.8.2 MalumScytheItem.trySweep 的镰刀连击横扫逻辑。
     */
    public static void trySweep(LivingEntity attacker, LivingEntity target, float baseDamage) {
        var level = attacker.level();
        int sweeping = EnchantmentHelper.getEnchantmentLevel(Enchantments.SWEEPING_EDGE, attacker);
        float sweepingRatio = EnchantmentHelper.getSweepingDamageRatio(attacker);
        float damage = baseDamage * (0.5f + sweepingRatio * 0.33f);
        float radius = 1.0f + sweeping * 0.25f;
        level.getEntities(attacker, target.getBoundingBox().inflate(radius)).forEach(e -> {
            if (e instanceof LivingEntity sweepTarget && sweepTarget.isAlive() && sweepTarget != target) {
                sweepTarget.hurt(DamageTypeHelper.create(level, DamageTypeRegistry.SCYTHE_SWEEP, attacker), damage);
                sweepTarget.knockback(0.4F,
                        Mth.sin(attacker.getYRot() * ((float) Math.PI / 180F)),
                        -Mth.cos(attacker.getYRot() * ((float) Math.PI / 180F)));
            }
        });
    }
}
