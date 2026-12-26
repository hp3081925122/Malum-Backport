package com.hp.malumbackport.content.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.sammy.malum.common.item.ISpiritAffiliatedItem;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeMod;
import team.lodestar.lodestone.systems.item.tools.magic.MagicAxeItem;

/**
 * 织咒斧（Spellweaving Axe）：
 * 共享织咒工具状态与精魂体采集逻辑，面向斧类/原木方块，优先从最远端（树冠）向下伐木。
 */
public class SpellweavingAxeItem extends MagicAxeItem implements ISpiritAffiliatedItem, ISpellweavingTool {

    private Multimap<Attribute, AttributeModifier> reachModifiers;

    public SpellweavingAxeItem(Tier tier, float attackDamage, float attackSpeed, float magicDamage, Properties properties) {
        super(tier, attackDamage, attackSpeed, magicDamage, properties);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        if (slot == EquipmentSlot.MAINHAND) {
            if (reachModifiers == null) {
                ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
                builder.putAll(super.getDefaultAttributeModifiers(slot));
                builder.put(ForgeMod.BLOCK_REACH.get(),
                        new AttributeModifier(SpellweavingPickaxeItem.BASE_BLOCK_REACH_UUID, "Spellweaving tool block reach",
                                1.5D, AttributeModifier.Operation.ADDITION));
                reachModifiers = builder.build();
            }
            return reachModifiers;
        }
        return super.getDefaultAttributeModifiers(slot);
    }

    @Override
    public MalumSpiritType getDefiningSpiritType() {
        return SpiritTypeRegistry.AQUEOUS_SPIRIT;
    }

    @Override
    public SearchMode getSearchMode() {
        return SearchMode.FURTHEST;
    }

    @Override
    public boolean isValidSpellweavingBlock(BlockState state, ItemStack stack) {
        return state.is(BlockTags.MINEABLE_WITH_AXE) || state.is(BlockTags.LOGS) || stack.isCorrectToolForDrops(state);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        if (ISpellweavingTool.toggleState(player, usedHand)) {
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(usedHand), level.isClientSide);
        }
        return super.use(level, player, usedHand);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide) {
            ISpellweavingTool.tickSpellweavingState(stack, entity, isSelected);
        }
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }
}
