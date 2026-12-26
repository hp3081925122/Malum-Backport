package com.hp.malumbackport.content.item;

import com.hp.malumbackport.registry.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import team.lodestar.lodestone.helpers.SoundHelper;

/**
 * 织咒工具公共接口：定义搜索模式（就近/最远）及 primed/dampened NBT 状态切换与衰减辅助方法。
 */
public interface ISpellweavingTool {

    String NBT_PRIMED = "SpellweavingPrimed";
    String NBT_TIMER = "SpellweavingTimer";

    /**
     * 方块扩散优先级模式：镐优先近处（NEAREST），斧优先远处树冠（FURTHEST）。
     */
    enum SearchMode {
        NEAREST,
        FURTHEST
    }

    SearchMode getSearchMode();

    /**
     * 判断目标方块是否适合由该织咒工具触发精魂连锁挖掘。
     */
    default boolean isValidSpellweavingBlock(BlockState state, ItemStack stack) {
        return stack.isCorrectToolForDrops(state) || stack.getDestroySpeed(state) > 1.0f;
    }

    static boolean isPrimed(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag()) {
            return false;
        }
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(NBT_PRIMED);
    }

    static void setPrimed(ItemStack stack, boolean primed, int timer) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putBoolean(NBT_PRIMED, primed);
        tag.putInt(NBT_TIMER, timer);
    }

    static int getPrimedTimer(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag() || stack.getTag() == null) {
            return 0;
        }
        return stack.getTag().getInt(NBT_TIMER);
    }

    /**
     * 供物品模型谓词查询：激活态返回 1，休眠态返回 -1。
     */
    static int getStateDisplay(ItemStack stack) {
        return isPrimed(stack) ? 1 : -1;
    }

    /**
     * 右键切换工具的激活（primed）/ 熄灭（dampened）状态并施加 8 tick 冷却。
     */
    static boolean toggleState(Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        boolean wasPrimed = isPrimed(stack);
        SoundEvent sound = wasPrimed ? ModSounds.SPELLWEAVING_DAMPENED.get() : ModSounds.SPELLWEAVING_PRIMED.get();
        setPrimed(stack, !wasPrimed, 0);
        SoundHelper.playSound(player, sound, 1.0f, 1.0f);
        player.swing(usedHand, true);
        ItemCooldowns cooldowns = player.getCooldowns();
        boolean wasOnCooldown = cooldowns.isOnCooldown(stack.getItem());
        cooldowns.addCooldown(stack.getItem(), 8);
        return !wasOnCooldown;
    }

    /**
     * 背包内每 tick 更新：若处于激活状态但连续 40 tick 未被选中，自动熄灭并播放音效。
     */
    static void tickSpellweavingState(ItemStack stack, Entity entity, boolean isSelected) {
        if (!isPrimed(stack)) {
            return;
        }
        int timer = isSelected ? 0 : getPrimedTimer(stack) + 1;
        if (timer >= 40) {
            setPrimed(stack, false, 0);
            SoundHelper.playSound(entity, ModSounds.SPELLWEAVING_DAMPENED.get(), 1.0f, 1.0f);
        } else {
            setPrimed(stack, true, timer);
        }
    }
}
