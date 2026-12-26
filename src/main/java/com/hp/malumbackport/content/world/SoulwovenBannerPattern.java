package com.hp.malumbackport.content.world;

import com.hp.malumbackport.MalumBackport;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 灵魂织锦旗帜纹样注册表（完整对应 1.8.2 全部 14 种纹样）。
 * 1.20.1 使用 ItemStack / BlockEntity NBT 键 "Pattern" 存储纹样路径名。
 */
public record SoulwovenBannerPattern(ResourceLocation id, ResourceLocation texturePath, String translationKey) {

    public static final String NBT_KEY = "Pattern";

    private static final List<SoulwovenBannerPattern> MUTABLE_PATTERNS = new ArrayList<>();
    private static final Map<String, SoulwovenBannerPattern> BY_PATH = new LinkedHashMap<>();

    // 全部 14 种灵魂织锦纹样（与 1.8.2 SoulwovenBannerPatternDataComponent 逐一对应）
    public static final SoulwovenBannerPattern DEFAULT = register("default");

    public static final SoulwovenBannerPattern SACRED = register("sequence");
    public static final SoulwovenBannerPattern WICKED = register("sword");
    public static final SoulwovenBannerPattern ARCANE = register("spawn");
    public static final SoulwovenBannerPattern ELDRITCH = register("sanity");

    public static final SoulwovenBannerPattern AERIAL = register("breeze");
    public static final SoulwovenBannerPattern AQUEOUS = register("breath");
    public static final SoulwovenBannerPattern EARTHEN = register("break");
    public static final SoulwovenBannerPattern INFERNAL = register("burn");

    public static final SoulwovenBannerPattern HUNGER = register("hunger");
    public static final SoulwovenBannerPattern HORNS = register("horns");
    public static final SoulwovenBannerPattern HEFT = register("heft");
    public static final SoulwovenBannerPattern HALLUCINATION = register("hallucination");

    public static final SoulwovenBannerPattern COLORFUL_WORLD = register("colorful_world");

    /** 全部已注册纹样的只读有序列表（共 14 种）。 */
    public static final List<SoulwovenBannerPattern> REGISTERED_PATTERNS = Collections.unmodifiableList(MUTABLE_PATTERNS);

    private static SoulwovenBannerPattern register(String name) {
        ResourceLocation id = MalumBackport.id(name);
        ResourceLocation texture = MalumBackport.id("textures/block/banners/soulwoven_banner_" + name + ".png");
        String translationKey = Util.makeDescriptionId("banner_pattern", id);
        SoulwovenBannerPattern pattern = new SoulwovenBannerPattern(id, texture, translationKey);
        MUTABLE_PATTERNS.add(pattern);
        BY_PATH.put(name, pattern);
        return pattern;
    }

    /**
     * 获取纹样短名（如 "sequence"、"colorful_world"）。
     */
    public String name() {
        return id.getPath();
    }

    /**
     * 按路径名或完整 ResourceLocation 字符串查找纹样，未命中时回退至 DEFAULT。
     */
    public static SoulwovenBannerPattern byName(@Nullable String raw) {
        if (raw == null || raw.isEmpty()) {
            return DEFAULT;
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        int colon = normalized.indexOf(':');
        if (colon >= 0 && colon + 1 < normalized.length()) {
            normalized = normalized.substring(colon + 1);
        }
        return BY_PATH.getOrDefault(normalized, DEFAULT);
    }

    /**
     * 按 ResourceLocation 查找纹样，未命中时回退至 DEFAULT。
     */
    public static SoulwovenBannerPattern byId(@Nullable ResourceLocation id) {
        return id == null ? DEFAULT : byName(id.getPath());
    }

    /**
     * 获取纹样在注册表中的索引（0~13），用于物品模型属性谓词。
     */
    public static int indexOf(@Nullable SoulwovenBannerPattern pattern) {
        if (pattern == null) {
            return 0;
        }
        int idx = MUTABLE_PATTERNS.indexOf(pattern);
        return Math.max(idx, 0);
    }

    /**
     * 创建带有当前纹样 NBT 的旗帜物品堆。
     */
    public ItemStack createStack(Item bannerItem) {
        ItemStack stack = new ItemStack(bannerItem);
        writeToStack(stack);
        return stack;
    }

    /**
     * 将当前纹样写入 ItemStack 的 NBT（默认纹样不额外写入冗余标签）。
     */
    public void writeToStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (this.equals(DEFAULT)) {
            CompoundTag existing = stack.getTag();
            if (existing != null) {
                existing.remove(NBT_KEY);
                if (existing.isEmpty()) {
                    stack.setTag(null);
                }
            }
            return;
        }
        stack.getOrCreateTag().putString(NBT_KEY, this.name());
    }

    /**
     * 从 ItemStack 的 NBT 中读取纹样（兼容根标签 "Pattern" 及 "BlockEntityTag.Pattern"）。
     */
    public static SoulwovenBannerPattern readFromStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return DEFAULT;
        }
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return DEFAULT;
        }
        if (tag.contains(NBT_KEY, Tag.TAG_STRING)) {
            return byName(tag.getString(NBT_KEY));
        }
        if (tag.contains("BlockEntityTag", Tag.TAG_COMPOUND)) {
            return loadFromTag(tag.getCompound("BlockEntityTag"));
        }
        return loadFromTag(tag);
    }

    /**
     * 将纹样写入 CompoundTag。
     */
    public CompoundTag saveToTag(CompoundTag tag) {
        if (!this.equals(DEFAULT)) {
            tag.putString(NBT_KEY, this.name());
        } else {
            tag.remove(NBT_KEY);
        }
        return tag;
    }

    /**
     * 从 CompoundTag 读取纹样（兼容 "Pattern" 与小写 "pattern"）。
     */
    public static SoulwovenBannerPattern loadFromTag(@Nullable CompoundTag tag) {
        if (tag == null) {
            return DEFAULT;
        }
        if (tag.contains(NBT_KEY, Tag.TAG_STRING)) {
            return byName(tag.getString(NBT_KEY));
        }
        if (tag.contains("pattern", Tag.TAG_STRING)) {
            return byName(tag.getString("pattern"));
        }
        return DEFAULT;
    }
}
