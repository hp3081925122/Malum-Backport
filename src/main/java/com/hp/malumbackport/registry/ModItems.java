package com.hp.malumbackport.registry;

import com.google.common.base.Suppliers;
import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.item.CurioHowlingMaelstromRing;
import com.hp.malumbackport.content.item.CurioRisingEdgeRing;
import com.hp.malumbackport.content.item.GeasItem;
import com.hp.malumbackport.content.item.ParacausalFlameItem;
import com.hp.malumbackport.content.item.RavenousPouchItem;
import com.hp.malumbackport.content.item.SpellweavingAxeItem;
import com.hp.malumbackport.content.item.SpellweavingPickaxeItem;
import com.hp.malumbackport.content.item.SunderingAnchorItem;
import com.hp.malumbackport.content.item.TemporarilyDisabledItem;
import com.hp.malumbackport.content.item.UnwindingChaosStaffItem;
import com.hp.malumbackport.content.item.WindNucleusItem;
import com.hp.malumbackport.content.item.ZephyrImpetusItem;
import com.sammy.malum.common.item.impetus.CrackedImpetusItem;
import com.sammy.malum.registry.common.item.ItemRegistry;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * 一期反向移植全部 14 项物品及新增工具材质等级注册表。
 */
public class ModItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MalumBackport.MOD_ID);

    /** 织咒工具材质等级（对应 1.8.2 SPELLWEAVING_TOOLS）。 */
    public static final Tier SPELLWEAVING_TOOLS = new BackportTier(1500, 5.0f, 3.0f, 4, 24, ItemRegistry.CTHONIC_GOLD);

    /** 驭乱材质等级（对应 1.8.2 HARNESSED_CHAOS，用于裂界锚与解缚混沌）。 */
    public static final Tier HARNESSED_CHAOS = new BackportTier(2500, 8.0f, 2.5f, 3, 24, ItemRegistry.FUSED_CONSCIOUSNESS);

    // 魂缚火盆与誓约系统
    public static final RegistryObject<Item> SOULBINDING_BRAZIER = ITEMS.register("soulbinding_brazier",
            () -> new BlockItem(ModBlocks.SOULBINDING_BRAZIER.get(), new Item.Properties()));

    public static final RegistryObject<GeasItem> GEAS = ITEMS.register("geas",
            () -> new GeasItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<ParacausalFlameItem> PARACAUSAL_FLAME = ITEMS.register("paracausal_flame",
            () -> new ParacausalFlameItem(new Item.Properties()));

    // 虚空武器与占位符
    public static final RegistryObject<SunderingAnchorItem> SUNDERING_ANCHOR = ITEMS.register("sundering_anchor",
            () -> new SunderingAnchorItem(HARNESSED_CHAOS, 4.0f, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<TemporarilyDisabledItem> SOUL_OF_THE_ANCHOR = ITEMS.register("soul_of_the_anchor",
            () -> new TemporarilyDisabledItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<UnwindingChaosStaffItem> UNWINDING_CHAOS = ITEMS.register("unwinding_chaos",
            () -> new UnwindingChaosStaffItem(HARNESSED_CHAOS, 5.0f, 30, 3, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    // 贪婪之袋与镰刀饰品
    public static final RegistryObject<RavenousPouchItem> RAVENOUS_POUCH = ITEMS.register("ravenous_pouch",
            () -> new RavenousPouchItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<CurioHowlingMaelstromRing> RING_OF_THE_HOWLING_MAELSTROM = ITEMS.register("ring_of_the_howling_maelstrom",
            () -> new CurioHowlingMaelstromRing(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<CurioRisingEdgeRing> RING_OF_THE_RISING_EDGE = ITEMS.register("ring_of_the_rising_edge",
            () -> new CurioRisingEdgeRing(new Item.Properties().stacksTo(1)));

    // 织咒工具
    public static final RegistryObject<SpellweavingPickaxeItem> SPELLWEAVING_PICKAXE = ITEMS.register("spellweaving_pickaxe",
            () -> new SpellweavingPickaxeItem(SPELLWEAVING_TOOLS, -3, 0.0f, 4.0f, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<SpellweavingAxeItem> SPELLWEAVING_AXE = ITEMS.register("spellweaving_axe",
            () -> new SpellweavingAxeItem(SPELLWEAVING_TOOLS, -4.0f, 0.0f, 6.0f, new Item.Properties().stacksTo(1)));

    // 风核与疾风动源（破损形态先注册，确保 setCrackedVariant 关联时对象已存在）
    public static final RegistryObject<WindNucleusItem> WIND_NUCLEUS = ITEMS.register("wind_nucleus",
            () -> new WindNucleusItem(new Item.Properties()));

    public static final RegistryObject<CrackedImpetusItem> FRACTURED_ZEPHYR_IMPETUS = ITEMS.register("fractured_zephyr_impetus",
            () -> new CrackedImpetusItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<ZephyrImpetusItem> ZEPHYR_IMPETUS = ITEMS.register("zephyr_impetus",
            () -> (ZephyrImpetusItem) new ZephyrImpetusItem(new Item.Properties().stacksTo(1).durability(800))
                    .setCrackedVariant(FRACTURED_ZEPHYR_IMPETUS));

    private static final class BackportTier implements Tier {
        private final int uses;
        private final float speed;
        private final float attackDamageBonus;
        private final int level;
        private final int enchantmentValue;
        private final Supplier<Ingredient> repairIngredient;

        private BackportTier(int uses, float speed, float attackDamageBonus, int level, int enchantmentValue, Supplier<? extends Item> repairItem) {
            this.uses = uses;
            this.speed = speed;
            this.attackDamageBonus = attackDamageBonus;
            this.level = level;
            this.enchantmentValue = enchantmentValue;
            this.repairIngredient = Suppliers.memoize(() -> Ingredient.of(repairItem.get()));
        }

        @Override
        public int getUses() {
            return uses;
        }

        @Override
        public float getSpeed() {
            return speed;
        }

        @Override
        public float getAttackDamageBonus() {
            return attackDamageBonus;
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public int getEnchantmentValue() {
            return enchantmentValue;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return repairIngredient.get();
        }
    }
}
