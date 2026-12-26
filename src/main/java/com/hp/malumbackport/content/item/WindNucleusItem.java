package com.hp.malumbackport.content.item;

import com.hp.malumbackport.core.system.WindBurstHelper;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 风核（Wind Nucleus）：
 * 右键在玩家视线前方 3 格触发无破坏风压爆发，将范围内实体沿视线方向以至少 2.0 速度推飞，冷却 10 tick。
 */
public class WindNucleusItem extends Item {

    public WindNucleusItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack itemStack = player.getItemInHand(usedHand);
        if (!level.isClientSide) {
            float radius = 1.5f;
            float addedMotion = 2.0f;
            Vec3 look = player.getLookAngle();
            Vec3 pos = player.getEyePosition().add(look.scale(3.0D));
            WindBurstHelper.triggerWindBurst(level, player, pos, radius, addedMotion, look, false);
        }
        player.getCooldowns().addCooldown(this, 10);
        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild) {
            itemStack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide);
    }
}
