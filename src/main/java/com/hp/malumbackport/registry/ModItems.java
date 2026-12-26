package com.hp.malumbackport.registry;

import com.google.common.base.Suppliers;
import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.augment.CausticCatalystItem;
import com.hp.malumbackport.content.augment.ResonanceTunerItem;
import com.hp.malumbackport.content.augment.SuspiciousDeviceItem;
import com.hp.malumbackport.content.augment.SympathyDriveItem;
import com.hp.malumbackport.content.item.BackportChestBoatItem;
import com.hp.malumbackport.content.item.CurioHowlingMaelstromRing;
import com.hp.malumbackport.content.item.CurioRisingEdgeRing;
import com.hp.malumbackport.content.item.GeasItem;
import com.hp.malumbackport.content.item.ParacausalFlameItem;
import com.hp.malumbackport.content.item.RavenousPouchItem;
import com.hp.malumbackport.content.item.SoulwovenPouchItem;
import com.hp.malumbackport.content.item.SpellweavingAxeItem;
import com.hp.malumbackport.content.item.SpellweavingPickaxeItem;
import com.hp.malumbackport.content.item.SunderingAnchorItem;
import com.hp.malumbackport.content.item.TemporarilyDisabledItem;
import com.hp.malumbackport.content.item.UnwindingChaosStaffItem;
import com.hp.malumbackport.content.item.WindNucleusItem;
import com.hp.malumbackport.content.item.ZephyrImpetusItem;
import com.hp.malumbackport.content.waveform.TinkeringToolItem;
import com.hp.malumbackport.content.world.SoulwovenBannerBlockItem;
import com.sammy.malum.common.item.impetus.CrackedImpetusItem;
import com.sammy.malum.registry.common.item.ItemRegistry;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * 一二期反向移植全部物品及新增工具材质等级注册表。
 */
public class ModItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MalumBackport.MOD_ID);

    /** 织咒工具材质等级（对应 1.8.2 SPELLWEAVING_TOOLS）。 */
    public static final Tier SPELLWEAVING_TOOLS = new BackportTier(1500, 5.0f, 3.0f, 4, 24, ItemRegistry.CTHONIC_GOLD);

    /** 驭乱材质等级（对应 1.8.2 HARNESSED_CHAOS，用于裂界锚与解缚混沌）。 */
    public static final Tier HARNESSED_CHAOS = new BackportTier(2500, 8.0f, 2.5f, 3, 24, ItemRegistry.FUSED_CONSCIOUSNESS);

    // ======================== 一期物品（14 项） ========================
    public static final RegistryObject<Item> SOULBINDING_BRAZIER = blockItem("soulbinding_brazier", ModBlocks.SOULBINDING_BRAZIER);

    public static final RegistryObject<GeasItem> GEAS = ITEMS.register("geas",
            () -> new GeasItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<ParacausalFlameItem> PARACAUSAL_FLAME = ITEMS.register("paracausal_flame",
            () -> new ParacausalFlameItem(new Item.Properties()));

    public static final RegistryObject<SunderingAnchorItem> SUNDERING_ANCHOR = ITEMS.register("sundering_anchor",
            () -> new SunderingAnchorItem(HARNESSED_CHAOS, 4.0f, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<TemporarilyDisabledItem> SOUL_OF_THE_ANCHOR = ITEMS.register("soul_of_the_anchor",
            () -> new TemporarilyDisabledItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<UnwindingChaosStaffItem> UNWINDING_CHAOS = ITEMS.register("unwinding_chaos",
            () -> new UnwindingChaosStaffItem(HARNESSED_CHAOS, 5.0f, 30, 3, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<RavenousPouchItem> RAVENOUS_POUCH = ITEMS.register("ravenous_pouch",
            () -> new RavenousPouchItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<CurioHowlingMaelstromRing> RING_OF_THE_HOWLING_MAELSTROM = ITEMS.register("ring_of_the_howling_maelstrom",
            () -> new CurioHowlingMaelstromRing(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<CurioRisingEdgeRing> RING_OF_THE_RISING_EDGE = ITEMS.register("ring_of_the_rising_edge",
            () -> new CurioRisingEdgeRing(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<SpellweavingPickaxeItem> SPELLWEAVING_PICKAXE = ITEMS.register("spellweaving_pickaxe",
            () -> new SpellweavingPickaxeItem(SPELLWEAVING_TOOLS, -3, 0.0f, 4.0f, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<SpellweavingAxeItem> SPELLWEAVING_AXE = ITEMS.register("spellweaving_axe",
            () -> new SpellweavingAxeItem(SPELLWEAVING_TOOLS, -4.0f, 0.0f, 6.0f, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<WindNucleusItem> WIND_NUCLEUS = ITEMS.register("wind_nucleus",
            () -> new WindNucleusItem(new Item.Properties()));

    public static final RegistryObject<CrackedImpetusItem> FRACTURED_ZEPHYR_IMPETUS = ITEMS.register("fractured_zephyr_impetus",
            () -> new CrackedImpetusItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<ZephyrImpetusItem> ZEPHYR_IMPETUS = ITEMS.register("zephyr_impetus",
            () -> (ZephyrImpetusItem) new ZephyrImpetusItem(new Item.Properties().stacksTo(1).durability(800))
                    .setCrackedVariant(FRACTURED_ZEPHYR_IMPETUS));

    // ======================== 二期物品：波形红石与工具（9 项） ========================
    public static final RegistryObject<Item> WAVECHARGER = blockItem("wavecharger", ModBlocks.WAVECHARGER);
    public static final RegistryObject<Item> WAVEBANKER = blockItem("wavebanker", ModBlocks.WAVEBANKER);
    public static final RegistryObject<Item> WAVEMAKER = blockItem("wavemaker", ModBlocks.WAVEMAKER);
    public static final RegistryObject<Item> WAVEBREAKER = blockItem("wavebreaker", ModBlocks.WAVEBREAKER);
    public static final RegistryObject<Item> GUST_IGNITER = blockItem("gust_igniter", ModBlocks.GUST_IGNITER);
    public static final RegistryObject<Item> WIND_TUNNEL = blockItem("wind_tunnel", ModBlocks.WIND_TUNNEL);
    public static final RegistryObject<Item> WAVEFORM_RUNEWOOD_TOTEM_BASE = blockItem("waveform_runewood_totem_base", ModBlocks.WAVEFORM_RUNEWOOD_TOTEM_BASE);
    public static final RegistryObject<Item> WAVEFORM_SOULWOOD_TOTEM_BASE = blockItem("waveform_soulwood_totem_base", ModBlocks.WAVEFORM_SOULWOOD_TOTEM_BASE);
    public static final RegistryObject<TinkeringToolItem> ARTIFICERS_CLAW = ITEMS.register("artificers_claw",
            () -> new TinkeringToolItem(new Item.Properties().stacksTo(1)));

    // ======================== 二期物品：4 项坩埚核心增幅 ========================
    public static final RegistryObject<SympathyDriveItem> SYMPATHY_DRIVE = ITEMS.register("sympathy_drive",
            () -> new SympathyDriveItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<SuspiciousDeviceItem> SUSPICIOUS_DEVICE = ITEMS.register("suspicious_device",
            () -> new SuspiciousDeviceItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<CausticCatalystItem> CAUSTIC_CATALYST = ITEMS.register("caustic_catalyst",
            () -> new CausticCatalystItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<ResonanceTunerItem> RESONANCE_TUNER = ITEMS.register("resonance_tuner",
            () -> new ResonanceTunerItem(new Item.Properties().stacksTo(1)));

    // ======================== 二期物品：瘢石、奇异水晶与腐化植物（7 项） ========================
    public static final RegistryObject<Item> SCARSTONE = blockItem("scarstone", ModBlocks.SCARSTONE);
    public static final RegistryObject<Item> STRANGE_CRYSTAL = blockItem("strange_crystal", ModBlocks.STRANGE_CRYSTAL);
    public static final RegistryObject<Item> LARGE_STRANGE_CRYSTAL = blockItem("large_strange_crystal", ModBlocks.LARGE_STRANGE_CRYSTAL);
    public static final RegistryObject<Item> STRANGEROOT = blockItem("strangeroot", ModBlocks.STRANGEROOT);
    public static final RegistryObject<Item> BLIGHT = blockItem("blight", ModBlocks.BLIGHT);
    public static final RegistryObject<Item> BLIGHTPEARL = blockItem("blightpearl", ModBlocks.BLIGHTPEARL);
    public static final RegistryObject<Item> BLIGHTROOT = blockItem("blightroot", ModBlocks.BLIGHTROOT);

    // ======================== 二期物品：8 色精魂彩釉陶瓦 ========================
    public static final RegistryObject<Item> SACRED_VARNISHED_TERRACOTTA = blockItem("sacred_varnished_terracotta", ModBlocks.SACRED_VARNISHED_TERRACOTTA);
    public static final RegistryObject<Item> WICKED_VARNISHED_TERRACOTTA = blockItem("wicked_varnished_terracotta", ModBlocks.WICKED_VARNISHED_TERRACOTTA);
    public static final RegistryObject<Item> ARCANE_VARNISHED_TERRACOTTA = blockItem("arcane_varnished_terracotta", ModBlocks.ARCANE_VARNISHED_TERRACOTTA);
    public static final RegistryObject<Item> ELDRITCH_VARNISHED_TERRACOTTA = blockItem("eldritch_varnished_terracotta", ModBlocks.ELDRITCH_VARNISHED_TERRACOTTA);
    public static final RegistryObject<Item> AERIAL_VARNISHED_TERRACOTTA = blockItem("aerial_varnished_terracotta", ModBlocks.AERIAL_VARNISHED_TERRACOTTA);
    public static final RegistryObject<Item> AQUEOUS_VARNISHED_TERRACOTTA = blockItem("aqueous_varnished_terracotta", ModBlocks.AQUEOUS_VARNISHED_TERRACOTTA);
    public static final RegistryObject<Item> EARTHEN_VARNISHED_TERRACOTTA = blockItem("earthen_varnished_terracotta", ModBlocks.EARTHEN_VARNISHED_TERRACOTTA);
    public static final RegistryObject<Item> INFERNAL_VARNISHED_TERRACOTTA = blockItem("infernal_varnished_terracotta", ModBlocks.INFERNAL_VARNISHED_TERRACOTTA);

    // ======================== 二期物品：灵魂织锦丝绸与灵魂织锦旗帜 ========================
    public static final RegistryObject<Item> SOULWOVEN_SILK = ITEMS.register("soulwoven_silk",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<SoulwovenBannerBlockItem> SOULWOVEN_BANNER = ITEMS.register("soulwoven_banner",
            () -> new SoulwovenBannerBlockItem(ModBlocks.SOULWOVEN_BANNER.get(), new Item.Properties()));

    // ======================== 方案 B 补全：奥术塔尖、灵魂织锦袋、带箱船、展示底座/架、木门与活板门（20 项） ========================
    public static final RegistryObject<Item> ARCANA_PYLON = blockItem("arcana_pylon", ModBlocks.ARCANA_PYLON);
    public static final RegistryObject<SoulwovenPouchItem> SOULWOVEN_POUCH = ITEMS.register("soulwoven_pouch",
            () -> new SoulwovenPouchItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<BackportChestBoatItem> RUNEWOOD_CHEST_BOAT = ITEMS.register("runewood_chest_boat",
            () -> new BackportChestBoatItem(false, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<BackportChestBoatItem> SOULWOOD_CHEST_BOAT = ITEMS.register("soulwood_chest_boat",
            () -> new BackportChestBoatItem(true, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> GILDED_RUNEWOOD_ITEM_PEDESTAL = blockItem("gilded_runewood_item_pedestal", ModBlocks.GILDED_RUNEWOOD_ITEM_PEDESTAL);
    public static final RegistryObject<Item> GILDED_RUNEWOOD_ITEM_STAND = blockItem("gilded_runewood_item_stand", ModBlocks.GILDED_RUNEWOOD_ITEM_STAND);
    public static final RegistryObject<Item> ORNATE_SOULWOOD_ITEM_PEDESTAL = blockItem("ornate_soulwood_item_pedestal", ModBlocks.ORNATE_SOULWOOD_ITEM_PEDESTAL);
    public static final RegistryObject<Item> ORNATE_SOULWOOD_ITEM_STAND = blockItem("ornate_soulwood_item_stand", ModBlocks.ORNATE_SOULWOOD_ITEM_STAND);

    public static final RegistryObject<Item> RUNEWOOD_BOARDS_DOOR = blockItem("runewood_boards_door", ModBlocks.RUNEWOOD_BOARDS_DOOR);
    public static final RegistryObject<Item> RUNEWOOD_BOARDS_TRAPDOOR = blockItem("runewood_boards_trapdoor", ModBlocks.RUNEWOOD_BOARDS_TRAPDOOR);
    public static final RegistryObject<Item> BOLTED_RUNEWOOD_DOOR = blockItem("bolted_runewood_door", ModBlocks.BOLTED_RUNEWOOD_DOOR);
    public static final RegistryObject<Item> BOLTED_RUNEWOOD_TRAPDOOR = blockItem("bolted_runewood_trapdoor", ModBlocks.BOLTED_RUNEWOOD_TRAPDOOR);
    public static final RegistryObject<Item> BOLTED_RUNEWOOD_BOARDS_DOOR = blockItem("bolted_runewood_boards_door", ModBlocks.BOLTED_RUNEWOOD_BOARDS_DOOR);
    public static final RegistryObject<Item> BOLTED_RUNEWOOD_BOARDS_TRAPDOOR = blockItem("bolted_runewood_boards_trapdoor", ModBlocks.BOLTED_RUNEWOOD_BOARDS_TRAPDOOR);

    public static final RegistryObject<Item> SOULWOOD_BOARDS_DOOR = blockItem("soulwood_boards_door", ModBlocks.SOULWOOD_BOARDS_DOOR);
    public static final RegistryObject<Item> SOULWOOD_BOARDS_TRAPDOOR = blockItem("soulwood_boards_trapdoor", ModBlocks.SOULWOOD_BOARDS_TRAPDOOR);
    public static final RegistryObject<Item> BOLTED_SOULWOOD_DOOR = blockItem("bolted_soulwood_door", ModBlocks.BOLTED_SOULWOOD_DOOR);
    public static final RegistryObject<Item> BOLTED_SOULWOOD_TRAPDOOR = blockItem("bolted_soulwood_trapdoor", ModBlocks.BOLTED_SOULWOOD_TRAPDOOR);
    public static final RegistryObject<Item> BOLTED_SOULWOOD_BOARDS_DOOR = blockItem("bolted_soulwood_boards_door", ModBlocks.BOLTED_SOULWOOD_BOARDS_DOOR);
    public static final RegistryObject<Item> BOLTED_SOULWOOD_BOARDS_TRAPDOOR = blockItem("bolted_soulwood_boards_trapdoor", ModBlocks.BOLTED_SOULWOOD_BOARDS_TRAPDOOR);

    private static RegistryObject<Item> blockItem(String name, RegistryObject<Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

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
