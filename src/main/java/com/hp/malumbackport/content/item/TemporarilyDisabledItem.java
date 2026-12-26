package com.hp.malumbackport.content.item;

import com.hp.malumbackport.content.entity.SunderingAnchorProjectileEntity;
import com.hp.malumbackport.registry.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.helpers.SoundHelper;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * 暂时停用物品占位符（用于锚之灵魂 Soul of the Anchor）：
 * 在 NBT 中保存原始物品栈、过期还原时间与关联投射物 UUID。
 * 再次使用可提前召回投射物；投射物消失或超龄时自动还原原物品，防止丢失。
 */
public class TemporarilyDisabledItem extends Item {

    public static final String NBT_ORIGINAL_ITEM = "DisabledItem";
    public static final String NBT_RESTORE_TIME = "RestoreTime";
    public static final String NBT_DISABLED_TIME = "DisabledTime";
    public static final String NBT_PROJECTILE_UUID = "ProjectileUUID";

    public TemporarilyDisabledItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (player instanceof ServerPlayer serverPlayer && level instanceof ServerLevel serverLevel) {
            CompoundTag tag = stack.getTag();
            if (tag != null && tag.hasUUID(NBT_PROJECTILE_UUID)) {
                UUID projectileUuid = tag.getUUID(NBT_PROJECTILE_UUID);
                Entity projectile = serverLevel.getEntity(projectileUuid);
                if (projectile instanceof SunderingAnchorProjectileEntity anchor && anchor.isAlive()) {
                    anchor.forceReturn();
                    SoundHelper.playSound(player, ModSounds.SUNDERING_ANCHOR_TWISTS.get(), 0.7f, 1.3f);
                    return InteractionResultHolder.success(stack);
                }
            }
            // 投射物已不存在则立即还原原物品
            int slot = usedHand == InteractionHand.OFF_HAND
                    ? player.getInventory().getContainerSize() - 1
                    : player.getInventory().selected;
            enable(serverPlayer, slot);
            return InteractionResultHolder.success(player.getItemInHand(usedHand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (entity instanceof ServerPlayer player && level instanceof ServerLevel serverLevel) {
            CompoundTag tag = stack.getTag();
            if (tag != null && tag.contains(NBT_ORIGINAL_ITEM, Tag.TAG_COMPOUND)) {
                long now = serverLevel.getGameTime();
                long restoreTime = tag.getLong(NBT_RESTORE_TIME);
                if (now >= restoreTime) {
                    enable(player, slotId);
                    return;
                }
                long disabledTime = tag.getLong(NBT_DISABLED_TIME);
                if (now - disabledTime >= 5L && tag.hasUUID(NBT_PROJECTILE_UUID)) {
                    Entity projectile = serverLevel.getEntity(tag.getUUID(NBT_PROJECTILE_UUID));
                    if (projectile == null || !projectile.isAlive()) {
                        enable(player, slotId);
                        return;
                    }
                }
            }
        }
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }

    public static void disable(ServerPlayer player, int slot, Supplier<? extends Item> disabledItemType) {
        disable(player, slot, disabledItemType, null);
    }

    public static void disable(ServerPlayer player, int slot, Supplier<? extends Item> disabledItemType, @Nullable UUID projectileUuid) {
        Inventory inventory = player.getInventory();
        ItemStack original = inventory.getItem(slot);
        if (original.isEmpty()) {
            return;
        }
        ItemStack disabled = new ItemStack(disabledItemType.get());
        CompoundTag tag = disabled.getOrCreateTag();
        tag.put(NBT_ORIGINAL_ITEM, original.copy().save(new CompoundTag()));
        long now = player.level().getGameTime();
        tag.putLong(NBT_DISABLED_TIME, now);
        tag.putLong(NBT_RESTORE_TIME, now + 300L);
        if (projectileUuid != null) {
            tag.putUUID(NBT_PROJECTILE_UUID, projectileUuid);
        }
        inventory.setItem(slot, disabled);
    }

    public static void enable(ServerPlayer player, int slot) {
        enable(player, slot, null);
    }

    public static void enable(ServerPlayer player, int slot, @Nullable UUID projectileUuid) {
        Inventory inventory = player.getInventory();
        if (slot >= 0 && slot < inventory.getContainerSize()) {
            ItemStack candidate = inventory.getItem(slot);
            if (tryRestoreAtSlot(inventory, slot, candidate, projectileUuid)) {
                return;
            }
        }
        // 玩家在投掷期间移动了占位物品槽位时，全背包按 UUID 兜底还原
        if (projectileUuid != null) {
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack candidate = inventory.getItem(i);
                if (tryRestoreAtSlot(inventory, i, candidate, projectileUuid)) {
                    return;
                }
            }
        }
    }

    private static boolean tryRestoreAtSlot(Inventory inventory, int slot, ItemStack candidate, @Nullable UUID expectedUuid) {
        if (!(candidate.getItem() instanceof TemporarilyDisabledItem) || !candidate.hasTag()) {
            return false;
        }
        CompoundTag tag = candidate.getTag();
        if (tag == null || !tag.contains(NBT_ORIGINAL_ITEM, Tag.TAG_COMPOUND)) {
            return false;
        }
        if (expectedUuid != null && tag.hasUUID(NBT_PROJECTILE_UUID) && !expectedUuid.equals(tag.getUUID(NBT_PROJECTILE_UUID))) {
            return false;
        }
        ItemStack original = ItemStack.of(tag.getCompound(NBT_ORIGINAL_ITEM));
        if (!original.isEmpty()) {
            inventory.setItem(slot, original);
            return true;
        }
        return false;
    }

    public static ItemStack getOriginalItem(ItemStack disabledStack) {
        if (disabledStack.hasTag() && disabledStack.getTag() != null
                && disabledStack.getTag().contains(NBT_ORIGINAL_ITEM, Tag.TAG_COMPOUND)) {
            return ItemStack.of(disabledStack.getTag().getCompound(NBT_ORIGINAL_ITEM));
        }
        return ItemStack.EMPTY;
    }
}
