package com.hp.malumbackport.core.system;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.registry.ModItems;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * 誓约（Geas）类型元数据定义，包含图标、关联精魂、分类及默认实例工厂。
 */
public class GeasEffectType {

    public enum Category {
        PACT,
        OATH,
        AUTHORITY,
        CREED
    }

    private final ResourceLocation id;
    private final ResourceLocation icon;
    private final Category category;
    private final List<MalumSpiritType> spiritTypes;
    private final Supplier<GeasEffect> effectFactory;
    private final boolean hidden;
    private GeasEffect dummyEffect;

    public GeasEffectType(ResourceLocation id, Category category, Supplier<GeasEffect> effectFactory, MalumSpiritType... spiritTypes) {
        this(id, category, false, effectFactory, spiritTypes);
    }

    public GeasEffectType(ResourceLocation id, Category category, boolean hidden, Supplier<GeasEffect> effectFactory, MalumSpiritType... spiritTypes) {
        this.id = id;
        this.icon = MalumBackport.id("textures/item/geas/" + id.getPath() + ".png");
        this.category = category;
        this.hidden = hidden;
        this.spiritTypes = Collections.unmodifiableList(Arrays.asList(spiritTypes));
        this.effectFactory = effectFactory;
    }

    public ResourceLocation getId() {
        return id;
    }

    public ResourceLocation getIcon() {
        return icon;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isOath() {
        return category == Category.OATH;
    }

    public boolean isAuthority() {
        return category == Category.AUTHORITY;
    }

    public boolean isCreed() {
        return category == Category.CREED;
    }

    public boolean isHidden() {
        return hidden;
    }

    public List<MalumSpiritType> getSpiritTypes() {
        return spiritTypes;
    }

    public MalumSpiritType getPrimarySpirit() {
        return spiritTypes.isEmpty() ? null : spiritTypes.get(0);
    }

    public GeasEffect createEffect() {
        return effectFactory.get();
    }

    public GeasEffect getDummyEffect() {
        if (dummyEffect == null) {
            dummyEffect = effectFactory.get();
        }
        return dummyEffect;
    }

    /**
     * 创建一个携带当前誓约数据的 Geas 物品堆栈（用于 Curios 槽位、创造物品栏和 JEI/魔典展示）。
     */
    public ItemStack createDefaultStack() {
        ItemStack stack = new ItemStack(ModItems.GEAS.get());
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString("GeasType", id.toString());
        return stack;
    }

    public String getLangKey() {
        return id.getNamespace() + ".gui.geas." + id.getPath();
    }

    public String getDetailedPros() {
        return getLangKey() + ".pros";
    }

    public String getDetailedCons() {
        return getLangKey() + ".cons";
    }

    public Component getDisplayName() {
        return Component.translatable(getLangKey()).withStyle(getTextColor());
    }

    public ChatFormatting getTextColor() {
        return switch (category) {
            case OATH -> ChatFormatting.LIGHT_PURPLE;
            case AUTHORITY -> ChatFormatting.DARK_PURPLE;
            case CREED -> ChatFormatting.DARK_RED;
            default -> ChatFormatting.GOLD;
        };
    }

    public int countSpiritCost() {
        return switch (category) {
            case OATH -> 2;
            case AUTHORITY -> 3;
            case CREED -> 0;
            default -> 1;
        };
    }
}
