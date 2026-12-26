package com.hp.malumbackport.content.world;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * 灵魂织锦旗帜物品：从 NBT "Pattern" 读取纹样并在物品提示展示纹样名称，放置时将纹样写入方块实体。
 */
public class SoulwovenBannerBlockItem extends BlockItem {

    public SoulwovenBannerBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        SoulwovenBannerPattern pattern = SoulwovenBannerPattern.readFromStack(stack);
        if (!pattern.equals(SoulwovenBannerPattern.DEFAULT)) {
            tooltip.add(Component.translatable(pattern.translationKey()).withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, @Nullable Player player,
                                                 ItemStack stack, BlockState state) {
        boolean updated = super.updateCustomBlockEntityTag(pos, level, player, stack, state);
        if (level.getBlockEntity(pos) instanceof SoulwovenBannerBlockEntity banner) {
            banner.setPattern(SoulwovenBannerPattern.readFromStack(stack));
            return true;
        }
        return updated;
    }

    /**
     * 获取旗帜物品对应的纹样索引（0~13），用于客户端 ItemProperties 模型切换。
     */
    public static float getBannerPattern(ItemStack stack) {
        return SoulwovenBannerPattern.indexOf(SoulwovenBannerPattern.readFromStack(stack));
    }

    /**
     * 生成包含全部 14 种纹样的旗帜物品堆列表，供创造模式物品栏展示。
     */
    public static List<ItemStack> getAllPatternStacks(Item bannerItem) {
        List<ItemStack> stacks = new ArrayList<>(SoulwovenBannerPattern.REGISTERED_PATTERNS.size());
        for (SoulwovenBannerPattern pattern : SoulwovenBannerPattern.REGISTERED_PATTERNS) {
            stacks.add(pattern.createStack(bannerItem));
        }
        return stacks;
    }
}
