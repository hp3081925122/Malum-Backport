package com.hp.malumbackport.content.waveform;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;

/**
 * 工匠之爪（Artificer's Claw）调谐工具物品：允许潜行时直接与可交互方块交互。
 */
public class TinkeringToolItem extends Item {

    public TinkeringToolItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
        return true;
    }
}
