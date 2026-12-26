package com.hp.malumbackport.content.item;

import com.hp.malumbackport.registry.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.Event;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

/**
 * 灵魂织锦袋（对应 1.8.2 SoulwovenPouchItem）：
 * 复用贪婪之袋的 NBT 容器引擎，自动收集标签 #malum_backport:soulwoven_pouch_autocollect 内的精魂与灵材，
 * 倾倒时彻底清空全部物品（不保留吞噬模板）。
 */
public class SoulwovenPouchItem extends Item {

    public SoulwovenPouchItem(Properties properties) {
        super(properties);
    }

    public static void registerEvents() {
        MinecraftForge.EVENT_BUS.addListener(SoulwovenPouchItem::onEntityItemPickup);
    }

    public static float getFullnessDisplay(ItemStack stack) {
        return RavenousPouchItem.getFullnessDisplay(stack);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
        if (stack.getCount() != 1 || action != ClickAction.SECONDARY) {
            return false;
        }
        RavenousPouchItem.PouchContents contents = RavenousPouchItem.getContents(stack);
        RavenousPouchItem.PouchContents.Mutable mutable = contents.mutable();
        ItemStack other = slot.getItem();
        if (other.isEmpty()) {
            ItemStack removed = mutable.removeOne();
            if (removed != null && !removed.isEmpty()) {
                player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8f, 0.8f + player.level().getRandom().nextFloat() * 0.4f);
                ItemStack leftover = slot.safeInsert(removed);
                if (!leftover.isEmpty()) {
                    mutable.tryInsert(leftover);
                }
            }
        } else if (other.getItem().canFitInsideContainerItems()) {
            int moved = mutable.tryTransfer(slot, player);
            if (moved > 0) {
                player.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 0.8f + player.level().getRandom().nextFloat() * 0.4f);
            }
        }
        RavenousPouchItem.setContents(stack, mutable.immutable());
        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (stack.getCount() != 1 || action != ClickAction.SECONDARY || !slot.allowModification(player)) {
            return false;
        }
        RavenousPouchItem.PouchContents contents = RavenousPouchItem.getContents(stack);
        RavenousPouchItem.PouchContents.Mutable mutable = contents.mutable();
        if (other.isEmpty()) {
            ItemStack removed = mutable.removeOne();
            if (removed != null && !removed.isEmpty()) {
                player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8f, 0.8f + player.level().getRandom().nextFloat() * 0.4f);
                access.set(removed);
            }
        } else {
            int inserted = mutable.tryInsert(other);
            if (inserted > 0) {
                player.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 0.8f + player.level().getRandom().nextFloat() * 0.4f);
            }
        }
        RavenousPouchItem.setContents(stack, mutable.immutable());
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        RavenousPouchItem.PouchContents contents = RavenousPouchItem.getContents(stack);
        if (contents.isEmpty()) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            for (ItemStack item : contents.getItemsCopy()) {
                player.drop(item, true);
            }
            RavenousPouchItem.setContents(stack, RavenousPouchItem.PouchContents.EMPTY);
            player.getCooldowns().addCooldown(this, 20);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        player.playSound(SoundEvents.BUNDLE_DROP_CONTENTS, 0.8f, 0.8f + level.getRandom().nextFloat() * 0.4f);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !RavenousPouchItem.getContents(stack).isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.min(1 + Math.round(12.0f * getFullnessDisplay(stack)), 13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xA86BFF;
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        RavenousPouchItem.PouchContents contents = RavenousPouchItem.getContents(stack);
        return contents.isEmpty() ? Optional.empty() : Optional.of(contents);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("malum_backport.gui.pouch.soulwoven_pouch_collection").withStyle(ChatFormatting.BLUE));
        tooltip.add(Component.translatable("malum_backport.gui.pouch.soulwoven_pouch_storage").withStyle(ChatFormatting.BLUE));
    }

    private static void onEntityItemPickup(EntityItemPickupEvent event) {
        if (event.isCanceled() || event.getResult() == Event.Result.DENY) {
            return;
        }
        ItemEntity itemEntity = event.getItem();
        if (itemEntity.hasPickUpDelay()) {
            return;
        }
        ItemStack picked = itemEntity.getItem();
        if (picked.isEmpty() || !picked.is(ModTags.Items.SOULWOVEN_POUCH_AUTOCOLLECT)) {
            return;
        }
        Player player = event.getEntity();
        int before = picked.getCount();
        for (NonNullList<ItemStack> list : List.of(player.getInventory().items, player.getInventory().offhand)) {
            for (ItemStack slotStack : list) {
                if (slotStack.getItem() instanceof SoulwovenPouchItem pouch && !player.getCooldowns().isOnCooldown(pouch)) {
                    RavenousPouchItem.PouchContents contents = RavenousPouchItem.getContents(slotStack);
                    RavenousPouchItem.PouchContents.Mutable mutable = contents.mutable();
                    int inserted = mutable.tryInsert(picked);
                    if (inserted > 0) {
                        RavenousPouchItem.setContents(slotStack, mutable.immutable());
                        player.playSound(SoundEvents.BUNDLE_INSERT, 0.7f, 0.9f + player.level().getRandom().nextFloat() * 0.3f);
                    }
                    if (picked.isEmpty()) {
                        break;
                    }
                }
            }
            if (picked.isEmpty()) {
                break;
            }
        }
        if (picked.isEmpty() && before > 0) {
            itemEntity.discard();
            event.setCanceled(true);
        }
    }
}
