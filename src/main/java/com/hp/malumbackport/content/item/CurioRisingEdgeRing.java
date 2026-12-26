package com.hp.malumbackport.content.item;

import com.hp.malumbackport.core.system.WindBurstHelper;
import com.hp.malumbackport.registry.ModItems;
import com.hp.malumbackport.registry.ModSounds;
import com.sammy.malum.common.item.curiosities.curios.MalumCurioItem;
import com.sammy.malum.common.item.curiosities.weapons.scythe.MalumScytheItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import team.lodestar.lodestone.helpers.CurioHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

import java.util.function.Consumer;

/**
 * 升腾锋刃之戒（Ring of the Rising Edge）：
 * 镰刀升腾命中目标时调用无破坏风压爆发并将其高高挑飞，但升腾基础伤害降低。
 */
public class CurioRisingEdgeRing extends MalumCurioItem {

    public CurioRisingEdgeRing(Properties builder) {
        super(builder, MalumTrinketType.METALLIC);
    }

    @Override
    public void addExtraTooltipLines(Consumer<Component> consumer) {
        consumer.accept(Component.translatable("malum_backport.gui.curio.positive",
                Component.translatable("malum_backport.gui.curio.effect.ascension_launch")).withStyle(ChatFormatting.BLUE));
        consumer.accept(Component.translatable("malum_backport.gui.curio.negative",
                Component.translatable("malum_backport.gui.curio.effect.lower_ascension_damage")).withStyle(ChatFormatting.RED));
    }

    public static boolean hasRisingEdge(LivingEntity entity) {
        return entity != null && CurioHelper.hasCurioEquipped(entity, ModItems.RING_OF_THE_RISING_EDGE.get());
    }

    /**
     * 供 AscensionHandlerMixin / AscensionEnchantmentMixin 在镰刀升腾命中时调用。
     * 若施放者装备升腾锋刃之戒，则对目标触发无破坏风压高跃。
     */
    public static void triggerRisingEdge(LivingEntity attacker, LivingEntity target) {
        if (attacker == null || target == null || !hasRisingEdge(attacker)) {
            return;
        }
        launchEntity(attacker, target);
    }

    /**
     * 直接在目标处释放无破坏风压爆发并赋予额外竖直抬升速度。
     */
    public static void launchEntity(LivingEntity attacker, LivingEntity target) {
        if (attacker.level().isClientSide) {
            return;
        }
        float velocity = 0.5f;
        if (!MalumScytheItem.canSweep(attacker)) {
            velocity += 0.3f;
        }
        WindBurstHelper.triggerWindBurst(
                attacker.level(),
                attacker,
                target.position(),
                1.2f,
                0.5f,
                null,
                false
        );
        SoundHelper.playSound(target, ModSounds.SCYTHE_ASCENSION_LAUNCH.get(), 1.0f,
                RandomHelper.randomBetween(attacker.getRandom(), 0.9f, 1.15f));
        target.setDeltaMovement(target.getDeltaMovement().add(0.0D, velocity, 0.0D));
        target.hurtMarked = true;
    }
}
