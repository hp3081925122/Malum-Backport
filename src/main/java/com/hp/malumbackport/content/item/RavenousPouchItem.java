package com.hp.malumbackport.content.item;

import com.hp.malumbackport.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.Event;
import org.apache.commons.lang3.math.Fraction;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.helpers.SoundHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * 贪婪之袋（Ravenous Pouch）：
 * 最大容量 512，每物品权重修饰为 8，支持背包界面右键存取、手中右键倾倒（每类保留 1 个作为吞噬模板）、
 * 监听 EntityItemPickupEvent 自动吞噬与袋内模板匹配的掉落物、耐久条显示填充度，并提供 TooltipComponent。
 */
public class RavenousPouchItem extends Item {

    public static final int MAX_STORAGE_SIZE = 512;
    public static final int WEIGHT_MODIFIER = 8;
    public static final String NBT_ITEMS = "PouchItems";
    private static final int BAR_COLOR = Mth.color(0.4F, 0.4F, 1.0F);
    private static final Fraction POUCH_IN_POUCH_WEIGHT = Fraction.getFraction(1, 16);

    public RavenousPouchItem(Properties properties) {
        super(properties);
    }

    /**
     * 在主事件总线注册掉落物自动吞噬监听。
     */
    public static void registerEvents() {
        MinecraftForge.EVENT_BUS.addListener(RavenousPouchItem::onEntityItemPickup);
    }

    public static float getFullnessDisplay(ItemStack stack) {
        return getContents(stack).weight().floatValue();
    }

    public static PouchContents getContents(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag()) {
            return PouchContents.EMPTY;
        }
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(NBT_ITEMS, Tag.TAG_LIST)) {
            return PouchContents.EMPTY;
        }
        ListTag listTag = tag.getList(NBT_ITEMS, Tag.TAG_COMPOUND);
        List<ItemStack> items = new ArrayList<>(listTag.size());
        for (int i = 0; i < listTag.size(); i++) {
            ItemStack loaded = ItemStack.of(listTag.getCompound(i));
            if (!loaded.isEmpty()) {
                items.add(loaded);
            }
        }
        return items.isEmpty() ? PouchContents.EMPTY : new PouchContents(items);
    }

    public static void setContents(ItemStack stack, PouchContents contents) {
        if (contents == null || contents.isEmpty()) {
            if (stack.hasTag()) {
                stack.getTag().remove(NBT_ITEMS);
                if (stack.getTag().isEmpty()) {
                    stack.setTag(null);
                }
            }
            return;
        }
        ListTag listTag = new ListTag();
        for (ItemStack item : contents.getItems()) {
            if (!item.isEmpty()) {
                listTag.add(item.save(new CompoundTag()));
            }
        }
        stack.getOrCreateTag().put(NBT_ITEMS, listTag);
    }

    public static Fraction getItemWeight(ItemStack stack) {
        if (stack.getItem() instanceof RavenousPouchItem) {
            return POUCH_IN_POUCH_WEIGHT.add(getContents(stack).weight());
        }
        return Fraction.getFraction(1, Math.max(1, stack.getMaxStackSize()) * WEIGHT_MODIFIER);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
        if (stack.getCount() != 1 || action != ClickAction.SECONDARY) {
            return false;
        }
        PouchContents contents = getContents(stack);
        ItemStack slotItem = slot.getItem();
        PouchContents.Mutable mutable = contents.mutable();
        if (slotItem.isEmpty()) {
            ItemStack removed = mutable.removeOne();
            if (removed != null) {
                playRemoveOneSound(player);
                ItemStack leftover = slot.safeInsert(removed);
                if (!leftover.isEmpty()) {
                    mutable.tryInsert(leftover);
                }
            }
        } else if (slotItem.getItem().canFitInsideContainerItems()) {
            int moved = mutable.tryTransfer(slot, player);
            if (moved > 0) {
                playInsertSound(player);
            }
        }
        setContents(stack, mutable.immutable());
        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (stack.getCount() != 1 || action != ClickAction.SECONDARY || !slot.allowModification(player)) {
            return false;
        }
        PouchContents contents = getContents(stack);
        PouchContents.Mutable mutable = contents.mutable();
        if (other.isEmpty()) {
            ItemStack removed = mutable.removeOne();
            if (removed != null) {
                playRemoveOneSound(player);
                access.set(removed);
            }
        } else {
            int moved = mutable.tryInsert(other);
            if (moved > 0) {
                playInsertSound(player);
            }
        }
        setContents(stack, mutable.immutable());
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (dropContentsKeepingTemplates(stack, player)) {
            playDropContentsSound(player);
            player.awardStat(Stats.ITEM_USED.get(this));
            player.getCooldowns().addCooldown(this, 200);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return InteractionResultHolder.fail(stack);
    }

    /**
     * 倾倒袋内物品，但每种物品若数量 > 1，则在袋中保留 1 个作为自动吞噬模板。
     */
    protected boolean dropContentsKeepingTemplates(ItemStack stack, Player player) {
        PouchContents contents = getContents(stack);
        if (contents.isEmpty()) {
            return false;
        }
        if (player instanceof ServerPlayer) {
            PouchContents.Mutable mutable = contents.mutable();
            mutable.clearItems();
            for (ItemStack item : contents.getItems()) {
                ItemStack droppedItem = item.copy();
                if (!mutable.containsItem(item.getItem()) && droppedItem.getCount() > 1) {
                    ItemStack template = droppedItem.split(1);
                    mutable.addItem(template);
                }
                player.drop(droppedItem, true);
            }
            setContents(stack, mutable.immutable());
        }
        return true;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getContents(stack).weight().compareTo(Fraction.ZERO) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        Fraction weight = getContents(stack).weight();
        return Math.min(1 + mulAndTruncate(weight, 12), 13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        PouchContents contents = getContents(stack);
        return contents.isEmpty() ? Optional.empty() : Optional.of(contents);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag flag) {
        PouchContents contents = getContents(stack);
        int filled = mulAndTruncate(contents.weight(), MAX_STORAGE_SIZE);
        tooltipComponents.add(Component.translatable("item.minecraft.bundle.fullness", filled, MAX_STORAGE_SIZE)
                .withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(Component.translatable("malum_backport.gui.pouch.positive",
                Component.translatable("malum_backport.gui.pouch.effect.ravenous_pouch_collection"))
                .withStyle(ChatFormatting.BLUE));
        tooltipComponents.add(Component.translatable("malum_backport.gui.pouch.positive",
                Component.translatable("malum_backport.gui.pouch.effect.ravenous_pouch_drop"))
                .withStyle(ChatFormatting.BLUE));
    }

    @Override
    public void onDestroyed(ItemEntity itemEntity) {
        PouchContents contents = getContents(itemEntity.getItem());
        if (!contents.isEmpty()) {
            setContents(itemEntity.getItem(), PouchContents.EMPTY);
            ItemUtils.onContainerDestroyed(itemEntity, contents.getItemsCopy().stream());
        }
    }

    public void playRemoveOneSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    public void playInsertSound(Entity entity) {
        if (!entity.level().isClientSide) {
            SoundHelper.playSound(entity, ModSounds.RAVENOUS_POUCH_EATS.get(), 0.8f,
                    0.8f + entity.level().getRandom().nextFloat() * 0.4F);
        } else {
            entity.playSound(ModSounds.RAVENOUS_POUCH_EATS.get(), 0.8F,
                    0.8F + entity.level().getRandom().nextFloat() * 0.4F);
        }
    }

    public void playDropContentsSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_DROP_CONTENTS, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    /**
     * 玩家拾取掉落物时自动检查背包中所有未冷却的贪婪之袋，吞噬与袋内模板同类的物品。
     */
    public static void onEntityItemPickup(EntityItemPickupEvent event) {
        if (event.isCanceled() || event.getResult() == Event.Result.DENY) {
            return;
        }
        ItemEntity itemEntity = event.getItem();
        if (itemEntity.hasPickUpDelay()) {
            return;
        }
        Player player = event.getEntity();
        ItemStack pickedUp = itemEntity.getItem();
        if (pickedUp.isEmpty()) {
            return;
        }
        int beforeCount = pickedUp.getCount();
        for (NonNullList<ItemStack> compartment : List.of(player.getInventory().items, player.getInventory().offhand)) {
            for (ItemStack slotStack : compartment) {
                if (slotStack.getItem() instanceof RavenousPouchItem pouch) {
                    if (player.getCooldowns().isOnCooldown(pouch)) {
                        continue;
                    }
                    trySwallowItem(player, slotStack, pickedUp);
                    if (pickedUp.isEmpty()) {
                        break;
                    }
                }
            }
            if (pickedUp.isEmpty()) {
                break;
            }
        }
        if (pickedUp.isEmpty() && beforeCount > 0) {
            itemEntity.discard();
            event.setCanceled(true);
        }
    }

    public static void trySwallowItem(Player player, ItemStack pouchStack, ItemStack pickedUp) {
        PouchContents contents = getContents(pouchStack);
        if (!contents.isEmpty() && contents.containsItem(pickedUp.getItem())) {
            PouchContents.Mutable mutable = contents.mutable();
            int inserted = mutable.tryInsert(pickedUp);
            if (inserted > 0) {
                setContents(pouchStack, mutable.immutable());
                if (pouchStack.getItem() instanceof RavenousPouchItem pouch) {
                    pouch.playInsertSound(player);
                }
            }
        }
    }

    private static int mulAndTruncate(Fraction fraction, int factor) {
        return fraction.getNumerator() * factor / fraction.getDenominator();
    }

    /**
     * 贪婪之袋的不可变内容快照与 TooltipComponent，供客户端预览渲染使用。
     */
    public static class PouchContents implements TooltipComponent {

        public static final PouchContents EMPTY = new PouchContents(Collections.emptyList(), Fraction.ZERO);

        private final List<ItemStack> items;
        private final Fraction weight;

        public PouchContents(List<ItemStack> items) {
            this(items, computeWeight(items));
        }

        private PouchContents(List<ItemStack> items, Fraction weight) {
            this.items = Collections.unmodifiableList(items);
            this.weight = weight;
        }

        private static Fraction computeWeight(List<ItemStack> list) {
            Fraction total = Fraction.ZERO;
            for (ItemStack stack : list) {
                total = total.add(getItemWeight(stack).multiplyBy(Fraction.getFraction(stack.getCount(), 1)));
            }
            return total;
        }

        public List<ItemStack> getItems() {
            return items;
        }

        public List<ItemStack> getItemsCopy() {
            List<ItemStack> copies = new ArrayList<>(items.size());
            for (ItemStack stack : items) {
                copies.add(stack.copy());
            }
            return copies;
        }

        public Fraction weight() {
            return weight;
        }

        public int getStorageSize() {
            return MAX_STORAGE_SIZE;
        }

        public boolean isEmpty() {
            return items.isEmpty();
        }

        public int size() {
            return items.size();
        }

        public boolean containsItem(ItemLike item) {
            for (ItemStack stack : items) {
                if (stack.is(item.asItem())) {
                    return true;
                }
            }
            return false;
        }

        public Mutable mutable() {
            return new Mutable(this);
        }

        public static class Mutable {
            private final List<ItemStack> items;
            private Fraction weight;

            public Mutable(PouchContents contents) {
                this.items = new ArrayList<>(contents.items.size());
                for (ItemStack stack : contents.items) {
                    this.items.add(stack.copy());
                }
                this.weight = contents.weight;
            }

            public void clearItems() {
                this.items.clear();
                this.weight = Fraction.ZERO;
            }

            public void addItem(ItemStack stack) {
                if (!stack.isEmpty()) {
                    this.items.add(0, stack);
                    this.weight = this.weight.add(getItemWeight(stack).multiplyBy(Fraction.getFraction(stack.getCount(), 1)));
                }
            }

            public boolean containsItem(ItemLike item) {
                for (ItemStack stack : items) {
                    if (stack.is(item.asItem())) {
                        return true;
                    }
                }
                return false;
            }

            private int findStackIndex(ItemStack stack) {
                if (stack.isStackable()) {
                    for (int i = 0; i < items.size(); i++) {
                        ItemStack existing = items.get(i);
                        if (existing.getCount() < existing.getMaxStackSize()
                                && ItemStack.isSameItemSameTags(existing, stack)) {
                            return i;
                        }
                    }
                }
                return -1;
            }

            private int getMaxAmountToAdd(ItemStack stack) {
                Fraction remaining = Fraction.ONE.subtract(weight);
                if (remaining.compareTo(Fraction.ZERO) <= 0) {
                    return 0;
                }
                return Math.max(remaining.divideBy(getItemWeight(stack)).intValue(), 0);
            }

            public int tryTransfer(Slot slot, Player player) {
                ItemStack slotItem = slot.getItem();
                int maxAdd = getMaxAmountToAdd(slotItem);
                return maxAdd <= 0 ? 0 : tryInsert(slot.safeTake(slotItem.getCount(), maxAdd, player));
            }

            public int tryInsert(ItemStack stack) {
                if (stack.isEmpty() || !stack.getItem().canFitInsideContainerItems()) {
                    return 0;
                }
                int toInsert = Math.min(stack.getCount(), getMaxAmountToAdd(stack));
                if (toInsert <= 0) {
                    return 0;
                }
                Fraction itemWeight = getItemWeight(stack);
                int inserted = 0;
                int remainingToInsert = toInsert;
                while (remainingToInsert > 0) {
                    int idx = findStackIndex(stack);
                    if (idx != -1) {
                        ItemStack existing = items.remove(idx);
                        int transfer = Math.min(remainingToInsert, existing.getMaxStackSize() - existing.getCount());
                        existing.grow(transfer);
                        items.add(0, existing);
                        stack.shrink(transfer);
                        remainingToInsert -= transfer;
                        inserted += transfer;
                    } else {
                        int splitCount = Math.min(remainingToInsert, stack.getMaxStackSize());
                        items.add(0, stack.split(splitCount));
                        remainingToInsert -= splitCount;
                        inserted += splitCount;
                    }
                }
                weight = weight.add(itemWeight.multiplyBy(Fraction.getFraction(inserted, 1)));
                return inserted;
            }

            @Nullable
            public ItemStack removeOne() {
                if (items.isEmpty()) {
                    return null;
                }
                ItemStack removed = items.remove(0).copy();
                weight = weight.subtract(getItemWeight(removed).multiplyBy(Fraction.getFraction(removed.getCount(), 1)));
                if (weight.compareTo(Fraction.ZERO) < 0) {
                    weight = Fraction.ZERO;
                }
                return removed;
            }

            public PouchContents immutable() {
                return items.isEmpty() ? EMPTY : new PouchContents(new ArrayList<>(items));
            }
        }
    }
}
