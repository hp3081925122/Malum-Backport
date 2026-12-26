package com.hp.malumbackport.capability;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectType;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SyncGeasSoulPacket;
import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 实体誓约灵魂数据能力（对应 1.8.2 GeasSoulData），存储实体的已绑定誓约列表并同步 Curios 槽位。
 */
@AutoRegisterCapability
public class GeasSoulCapability {

    /** 内部同步 Curios geas 槽位时的线程标志，允许程序化写入/移除受保护的 Geas 物品。 */
    public static final ThreadLocal<Boolean> INTERNAL_CURIO_SYNC = ThreadLocal.withInitial(() -> false);

    private static final UUID GEAS_SLOT_MODIFIER_UUID = UUID.fromString("b57a17d4-37c2-432b-8f7a-9b3400a2c7e1");

    private final List<GeasEffect> geasEffects = new ArrayList<>();
    private boolean dirty = false;
    private int lastSyncedSlotLimit = -1;

    public List<GeasEffect> getGeasEffects() {
        return Collections.unmodifiableList(geasEffects);
    }

    public boolean hasGeasEffect(GeasEffectType type) {
        if (type == null) {
            return false;
        }
        for (GeasEffect effect : geasEffects) {
            if (effect.type == type) {
                return true;
            }
        }
        return false;
    }

    public Optional<GeasEffect> getGeasEffect(GeasEffectType type) {
        if (type == null) {
            return Optional.empty();
        }
        for (GeasEffect effect : geasEffects) {
            if (effect.type == type) {
                return Optional.of(effect);
            }
        }
        return Optional.empty();
    }

    public int getGeasLimit(LivingEntity entity) {
        if (entity.getAttribute(ModAttributes.GEAS_LIMIT.get()) == null) {
            return 2;
        }
        return Math.max(0, Mth.floor(entity.getAttributeValue(ModAttributes.GEAS_LIMIT.get())));
    }

    public boolean tryAddGeasEffect(LivingEntity entity, GeasEffectType type) {
        if (type == null || hasGeasEffect(type)) {
            return false;
        }
        int limit = getGeasLimit(entity);
        // 隐藏信条（如噬枯信条）可突破常规上限，其余誓约受 GEAS_LIMIT 限制
        if (!type.isCreed() && countNonCreedEffects() >= limit) {
            return false;
        }
        GeasEffect effect = type.createEffect();
        geasEffects.add(effect);
        effect.setDirty();
        effect.syncAttributeModifiers(entity);
        markDirty();
        syncCuriosSlots(entity);
        return true;
    }

    public boolean tryRemoveGeasEffect(LivingEntity entity, GeasEffectType type) {
        if (type == null) {
            return false;
        }
        for (int i = 0; i < geasEffects.size(); i++) {
            GeasEffect effect = geasEffects.get(i);
            if (effect.type == type) {
                effect.onRemoved(entity);
                geasEffects.remove(i);
                markDirty();
                syncCuriosSlots(entity);
                return true;
            }
        }
        return false;
    }

    public void clearAll(LivingEntity entity) {
        for (GeasEffect effect : geasEffects) {
            effect.onRemoved(entity);
        }
        geasEffects.clear();
        markDirty();
        syncCuriosSlots(entity);
    }

    private int countNonCreedEffects() {
        int count = 0;
        for (GeasEffect effect : geasEffects) {
            if (!effect.type.isCreed()) {
                count++;
            }
        }
        return count;
    }

    public void markDirty() {
        this.dirty = true;
    }

    public void tick(LivingEntity entity) {
        // 先更新属性修饰符与逻辑
        for (int i = 0; i < geasEffects.size(); i++) {
            GeasEffect effect = geasEffects.get(i);
            effect.syncAttributeModifiers(entity);
            effect.update(entity);
        }
        if (!entity.level().isClientSide) {
            int currentLimit = getGeasLimit(entity);
            int targetSlots = Math.max(currentLimit, geasEffects.size());
            if (dirty || (entity instanceof Player && targetSlots != lastSyncedSlotLimit)) {
                syncCuriosSlots(entity);
                lastSyncedSlotLimit = targetSlots;
            }
            if (dirty) {
                syncToClients(entity);
                dirty = false;
            }
        }
    }

    /**
     * 将实体当前誓约列表镜像同步到 Curios 的 geas 槽位，方便玩家在饰品栏直接查看与悬停阅读效果。
     */
    public void syncCuriosSlots(LivingEntity entity) {
        if (entity.level().isClientSide) {
            return;
        }
        CuriosApi.getCuriosInventory(entity).ifPresent(inv -> {
            int limit = getGeasLimit(entity);
            int desiredSlots = Math.max(limit, geasEffects.size());
            // 默认槽位大小为 2，通过瞬态修饰符调整到目标数量
            int delta = desiredSlots - 2;
            inv.removeSlotModifier("geas", GEAS_SLOT_MODIFIER_UUID);
            if (delta != 0) {
                inv.addTransientSlotModifier("geas", GEAS_SLOT_MODIFIER_UUID,
                        MalumBackport.MOD_ID + ":geas_limit", delta, AttributeModifier.Operation.ADDITION);
            }
            inv.getStacksHandler("geas").ifPresent(handler -> {
                IDynamicStackHandler stacks = handler.getStacks();
                int slotCount = stacks.getSlots();
                INTERNAL_CURIO_SYNC.set(true);
                try {
                    for (int i = 0; i < slotCount; i++) {
                        if (i < geasEffects.size()) {
                            GeasEffectType effectType = geasEffects.get(i).type;
                            ItemStack existing = stacks.getStackInSlot(i);
                            String existingId = existing.hasTag() ? existing.getTag().getString("GeasType") : "";
                            if (existing.isEmpty() || !effectType.getId().toString().equals(existingId)) {
                                stacks.setStackInSlot(i, effectType.createDefaultStack());
                            }
                        } else if (!stacks.getStackInSlot(i).isEmpty()) {
                            stacks.setStackInSlot(i, ItemStack.EMPTY);
                        }
                    }
                } finally {
                    INTERNAL_CURIO_SYNC.set(false);
                }
            });
        });
    }

    public void syncToClients(LivingEntity entity) {
        if (!entity.level().isClientSide) {
            ModNetwork.sendToTrackingAndSelf(entity, new SyncGeasSoulPacket(entity.getId(), serializeNBT()));
        }
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (GeasEffect effect : geasEffects) {
            list.add(StringTag.valueOf(effect.type.getId().toString()));
        }
        tag.put("GeasList", list);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        geasEffects.clear();
        if (tag.contains("GeasList", Tag.TAG_LIST)) {
            ListTag list = tag.getList("GeasList", Tag.TAG_STRING);
            for (int i = 0; i < list.size(); i++) {
                ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
                if (id != null) {
                    GeasEffectType type = ModGeasEffectTypes.get(id);
                    if (type != null) {
                        GeasEffect effect = type.createEffect();
                        effect.setDirty();
                        geasEffects.add(effect);
                    }
                }
            }
        }
    }

    public void copyFrom(GeasSoulCapability source, LivingEntity target) {
        deserializeNBT(source.serializeNBT());
        for (GeasEffect effect : geasEffects) {
            effect.setDirty();
            effect.syncAttributeModifiers(target);
        }
        markDirty();
    }
}
