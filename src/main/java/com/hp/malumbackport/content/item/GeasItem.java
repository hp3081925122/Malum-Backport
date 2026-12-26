package com.hp.malumbackport.content.item;

import com.hp.malumbackport.capability.GeasSoulCapability;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.core.system.GeasEffectType;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.Collections;
import java.util.List;

/**
 * 誓约（Geas）饰品载体物品：从 NBT "GeasType" 读取誓约类型，
 * 生存模式下禁止手动穿脱（仅允许能力系统内部同步或创造模式操作），死亡必定保留。
 */
public class GeasItem extends Item implements ICurioItem {

    public static final String NBT_GEAS_TYPE = "GeasType";
    public static final String NBT_CREATIVE = "CreativeGeas";

    public GeasItem(Properties properties) {
        super(properties);
    }

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return com.hp.malumbackport.client.renderer.GeasItemRenderer.getInstance();
            }
        });
    }

    @Nullable
    public static GeasEffectType getGeasType(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag()) {
            return null;
        }
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(NBT_GEAS_TYPE, Tag.TAG_STRING)) {
            return null;
        }
        ResourceLocation id = ResourceLocation.tryParse(tag.getString(NBT_GEAS_TYPE));
        return id != null ? ModGeasEffectTypes.get(id) : null;
    }

    public static void setGeasType(ItemStack stack, GeasEffectType type) {
        if (type != null) {
            stack.getOrCreateTag().putString(NBT_GEAS_TYPE, type.getId().toString());
        }
    }

    public static boolean isCreativeStack(ItemStack stack) {
        return stack.hasTag() && stack.getTag() != null && stack.getTag().getBoolean(NBT_CREATIVE);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        GeasEffectType type = getGeasType(stack);
        if (type == null || !player.getAbilities().instabuild) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            if (GeasEffectHandler.hasGeasEffect(player, type)) {
                GeasEffectHandler.removeGeasEffect(player, type);
            } else {
                GeasEffectHandler.addGeasEffect(player, type);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        if (Boolean.TRUE.equals(GeasSoulCapability.INTERNAL_CURIO_SYNC.get())) {
            return true;
        }
        LivingEntity entity = slotContext.entity();
        return entity instanceof Player player && player.getAbilities().instabuild;
    }

    @Override
    public boolean canUnequip(SlotContext slotContext, ItemStack stack) {
        if (Boolean.TRUE.equals(GeasSoulCapability.INTERNAL_CURIO_SYNC.get())) {
            return true;
        }
        LivingEntity entity = slotContext.entity();
        return entity instanceof Player player && player.getAbilities().instabuild;
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return false;
    }

    @Override
    public @NotNull ICurio.DropRule getDropRule(SlotContext slotContext, DamageSource source, int lootingLevel, boolean recentlyHit, ItemStack stack) {
        return ICurio.DropRule.ALWAYS_KEEP;
    }

    @Override
    public List<Component> getSlotsTooltip(List<Component> tooltips, ItemStack stack) {
        return Collections.emptyList();
    }

    @Override
    public Component getName(ItemStack stack) {
        GeasEffectType type = getGeasType(stack);
        if (type != null) {
            return type.getDisplayName();
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag flag) {
        GeasEffectType type = getGeasType(stack);
        if (type == null) {
            return;
        }
        tooltipComponents.add(Component.translatable(type.getLangKey() + ".description")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        tooltipComponents.add(Component.translatable("malum_backport.gui.geas.slot")
                .withStyle(ChatFormatting.GOLD)
                .append(Component.translatable("malum_backport.gui.geas.type").withStyle(ChatFormatting.YELLOW)));
        if (isCreativeStack(stack)) {
            tooltipComponents.add(Component.translatable("malum_backport.gui.geas.creative")
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
        tooltipComponents.add(Component.empty());
        tooltipComponents.add(Component.translatable("malum_backport.gui.geas.sworn").withStyle(ChatFormatting.GOLD));
        GeasEffect dummy = type.getDummyEffect();
        if (dummy != null) {
            dummy.addTooltipComponents(null, tooltipComponents::add);
        }
    }
}
