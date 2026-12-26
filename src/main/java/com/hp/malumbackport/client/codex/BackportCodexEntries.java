package com.hp.malumbackport.client.codex;

import com.hp.malumbackport.content.world.SoulwovenBannerBlockItem;
import com.hp.malumbackport.core.system.GeasEffectType;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModItems;
import com.sammy.malum.client.screen.codex.BookEntry;
import com.sammy.malum.client.screen.codex.BookWidgetStyle;
import com.sammy.malum.client.screen.codex.PlacedBookEntry;
import com.sammy.malum.client.screen.codex.PlacedBookEntryBuilder;
import com.sammy.malum.client.screen.codex.pages.CyclingPage;
import com.sammy.malum.client.screen.codex.pages.EntryReference;
import com.sammy.malum.client.screen.codex.pages.EntrySelectorPage;
import com.sammy.malum.client.screen.codex.pages.recipe.SpiritInfusionPage;
import com.sammy.malum.client.screen.codex.pages.recipe.vanilla.CraftingPage;
import com.sammy.malum.client.screen.codex.pages.text.HeadlineTextPage;
import com.sammy.malum.client.screen.codex.pages.text.TextPage;
import com.sammy.malum.client.screen.codex.screens.ArcanaProgressionScreen;
import com.sammy.malum.client.screen.codex.screens.VoidProgressionScreen;
import com.sammy.malum.common.events.SetupMalumCodexEntriesEvent;
import com.sammy.malum.registry.common.item.ItemRegistry;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Consumer;

/**
 * 通过 1.20.1 原生 SetupMalumCodexEntriesEvent 无侵入向魔典注入一期全部条目与誓约知识。
 */
public class BackportCodexEntries {

    private static boolean arcanaInjected = false;
    private static boolean voidInjected = false;

    public static void onSetupCodexEntries(SetupMalumCodexEntriesEvent event) {
        if (!arcanaInjected && !ArcanaProgressionScreen.ENTRIES.isEmpty()) {
            arcanaInjected = true;
            setupArcanaEntries(ArcanaProgressionScreen.ENTRIES);
        }
        if (!voidInjected && !VoidProgressionScreen.VOID_ENTRIES.isEmpty()) {
            voidInjected = true;
            setupVoidEntries(VoidProgressionScreen.VOID_ENTRIES);
        }
    }

    private static void setupArcanaEntries(List<PlacedBookEntry> entries) {
        // 魂缚火盆与誓约总纲
        add(entries, "malum_backport.soulbinding_brazier", -11, 8, b -> b
                .configureWidget(w -> w.setIcon(ModItems.SOULBINDING_BRAZIER).setStyle(BookWidgetStyle.GILDED_RUNEWOOD))
                .addPage(new HeadlineTextPage("malum_backport.soulbinding_brazier", "malum_backport.soulbinding_brazier.1"))
                .addPage(new TextPage("malum_backport.soulbinding_brazier.2"))
                .addPage(new CraftingPage(
                        ModItems.SOULBINDING_BRAZIER.get(),
                        ItemRegistry.HALLOWED_GOLD_INGOT.get(), ItemRegistry.CTHONIC_GOLD.get(), ItemRegistry.HALLOWED_GOLD_INGOT.get(),
                        ItemRegistry.RUNEWOOD_PLANKS.get(), ItemRegistry.RUNEWOOD_PLANKS.get(), ItemRegistry.RUNEWOOD_PLANKS.get(),
                        ItemRegistry.TAINTED_ROCK.get(), ItemRegistry.RUNEWOOD_PLANKS.get(), ItemRegistry.TAINTED_ROCK.get()
                ))
                .addPage(new HeadlineTextPage("malum_backport.paracausal_flame", "malum_backport.paracausal_flame.1"))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.PARACAUSAL_FLAME.get()))
        );

        // 八大精魂契约群组（共 28 项 Pact，按精魂分类汇总，避免魔典网格拥挤）
        addGeasGroup(entries, "malum_backport.geas.sacred", -13, 6, BookWidgetStyle.RUNEWOOD,
                ModGeasEffectTypes.PACT_OF_DEFIANCE, ModGeasEffectTypes.PACT_OF_THE_PARASITE, ModGeasEffectTypes.PACT_OF_THE_LIFEWEAVER);
        addGeasGroup(entries, "malum_backport.geas.wicked", -13, 8, BookWidgetStyle.RUNEWOOD,
                ModGeasEffectTypes.PACT_OF_THE_WARLOCK, ModGeasEffectTypes.PACT_OF_THE_REAPER, ModGeasEffectTypes.PACT_OF_THE_BERSERKER);
        addGeasGroup(entries, "malum_backport.geas.arcane", -13, 10, BookWidgetStyle.RUNEWOOD,
                ModGeasEffectTypes.PACT_OF_THE_FORTRESS, ModGeasEffectTypes.PACT_OF_THE_SHIELD, ModGeasEffectTypes.PACT_OF_RECIPROCATION);
        addGeasGroup(entries, "malum_backport.geas.eldritch", -15, 7, BookWidgetStyle.RUNEWOOD,
                ModGeasEffectTypes.PACT_OF_THE_SHATTERING_ADDICT, ModGeasEffectTypes.PACT_OF_THE_ARCANAPHAGE, ModGeasEffectTypes.PACT_OF_RUNE_EXPLOITATION);
        addGeasGroup(entries, "malum_backport.geas.aqueous", -15, 9, BookWidgetStyle.RUNEWOOD,
                ModGeasEffectTypes.PACT_OF_SELF_CARE, ModGeasEffectTypes.PACT_OF_THE_HIGH_PRIEST,
                ModGeasEffectTypes.PACT_OF_TIDAL_AFFINITY, ModGeasEffectTypes.PACT_OF_PATIENCE_REPAID);
        addGeasGroup(entries, "malum_backport.geas.aerial", -11, 11, BookWidgetStyle.RUNEWOOD,
                ModGeasEffectTypes.PACT_OF_THE_WINDSWEPT, ModGeasEffectTypes.PACT_OF_THE_CONTINUING_SHOT,
                ModGeasEffectTypes.PACT_OF_THE_CLOUDSKIPPER, ModGeasEffectTypes.PACT_OF_THE_SKYBREAKER);
        addGeasGroup(entries, "malum_backport.geas.earthen", -13, 12, BookWidgetStyle.RUNEWOOD,
                ModGeasEffectTypes.PACT_OF_CONTENTEDNESS, ModGeasEffectTypes.PACT_OF_THE_LONE_DRUID,
                ModGeasEffectTypes.PACT_OF_THE_PROFANE_ASCETIC, ModGeasEffectTypes.PACT_OF_THE_PROFANE_GLUTTON);
        addGeasGroup(entries, "malum_backport.geas.infernal", -15, 11, BookWidgetStyle.RUNEWOOD,
                ModGeasEffectTypes.PACT_OF_COMBUSTION, ModGeasEffectTypes.PACT_OF_THE_PROSPECTOR,
                ModGeasEffectTypes.PACT_OF_THE_BLASTWEAVER, ModGeasEffectTypes.PACT_OF_WYRD_RECONSTRUCTION);

        // 贪婪之袋、织咒工具、风系镰刀戒与微风动力
        add(entries, "malum_backport.ravenous_pouch", 11, 6, b -> b
                .configureWidget(w -> w.setIcon(ModItems.RAVENOUS_POUCH).setStyle(BookWidgetStyle.RUNEWOOD))
                .addPage(new HeadlineTextPage("malum_backport.ravenous_pouch", "malum_backport.ravenous_pouch.1"))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.RAVENOUS_POUCH.get()))
        );
        add(entries, "malum_backport.spellweaving_tools", 11, 8, b -> b
                .configureWidget(w -> w.setIcon(ModItems.SPELLWEAVING_PICKAXE).setStyle(BookWidgetStyle.GILDED_RUNEWOOD))
                .addPage(new HeadlineTextPage("malum_backport.spellweaving_tools", "malum_backport.spellweaving_tools.1"))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.SPELLWEAVING_PICKAXE.get()))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.SPELLWEAVING_AXE.get()))
        );
        add(entries, "malum_backport.zephyr_impetus", 11, 10, b -> b
                .configureWidget(w -> w.setIcon(ModItems.ZEPHYR_IMPETUS).setStyle(BookWidgetStyle.RUNEWOOD))
                .addPage(new HeadlineTextPage("malum_backport.zephyr_impetus", "malum_backport.zephyr_impetus.1"))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.WIND_NUCLEUS.get()))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.ZEPHYR_IMPETUS.get()))
        );
        add(entries, "malum_backport.scythe_wind_rings", 13, 9, b -> b
                .configureWidget(w -> w.setIcon(ModItems.RING_OF_THE_HOWLING_MAELSTROM).setStyle(BookWidgetStyle.RUNEWOOD))
                .addPage(new HeadlineTextPage("malum_backport.ring_of_the_howling_maelstrom", "malum_backport.ring_of_the_howling_maelstrom.1"))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.RING_OF_THE_HOWLING_MAELSTROM.get()))
                .addPage(new HeadlineTextPage("malum_backport.ring_of_the_rising_edge", "malum_backport.ring_of_the_rising_edge.1"))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.RING_OF_THE_RISING_EDGE.get()))
        );

        // ======================== 二期魔典章节 ========================
        // 波形红石与工匠之爪
        add(entries, "basic_artifice", 11, 12, b -> b
                .configureWidget(w -> w.setIcon(ModItems.WAVECHARGER).setStyle(BookWidgetStyle.GILDED_RUNEWOOD))
                .addPage(new HeadlineTextPage("basic_artifice", "basic_artifice.1"))
                .addPage(new CyclingPage(
                        SpiritInfusionPage.fromOutput(ModItems.WAVECHARGER.get()),
                        SpiritInfusionPage.fromOutput(ModItems.WAVEBANKER.get()),
                        SpiritInfusionPage.fromOutput(ModItems.WAVEMAKER.get()),
                        SpiritInfusionPage.fromOutput(ModItems.WAVEBREAKER.get())
                ))
                .addPage(new CyclingPage(
                        SpiritInfusionPage.fromOutput(ModItems.WAVEFORM_RUNEWOOD_TOTEM_BASE.get()),
                        SpiritInfusionPage.fromOutput(ModItems.WAVEFORM_SOULWOOD_TOTEM_BASE.get())
                ))
                .addReference(new EntryReference(ModItems.ARTIFICERS_CLAW.get(),
                        BookEntry.build("basic_artifice.artificers_claw")
                                .addPage(new HeadlineTextPage("basic_artifice.artificers_claw", "basic_artifice.artificers_claw.1"))
                                .addPage(SpiritInfusionPage.fromOutput(ModItems.ARTIFICERS_CLAW.get()))))
        );

        // 阵风点火器与风洞
        add(entries, "windweaving", 13, 12, b -> b
                .configureWidget(w -> w.setIcon(ModItems.GUST_IGNITER).setStyle(BookWidgetStyle.RUNEWOOD))
                .addPage(new HeadlineTextPage("windweaving", "windweaving.1"))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.GUST_IGNITER.get()))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.WIND_TUNNEL.get()))
        );

        // 灵魂织锦丝绸与灵魂织锦旗帜
        add(entries, "soulwoven_silk", 11, 14, b -> b
                .configureWidget(w -> w.setIcon(ModItems.SOULWOVEN_BANNER).setStyle(BookWidgetStyle.RUNEWOOD))
                .addPage(new HeadlineTextPage("soulwoven_silk", "soulwoven_silk.1"))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.SOULWOVEN_SILK.get()))
                .addPage(new CraftingPage(
                        ModItems.SOULWOVEN_BANNER.get(),
                        net.minecraft.world.item.Items.AIR, ItemRegistry.RUNEWOOD_PLANKS.get(), net.minecraft.world.item.Items.AIR,
                        net.minecraft.world.item.Items.AIR, ModItems.SOULWOVEN_SILK.get(), net.minecraft.world.item.Items.AIR,
                        net.minecraft.world.item.Items.AIR, ModItems.SOULWOVEN_SILK.get(), net.minecraft.world.item.Items.AIR
                ))
        );

        // 4 项新坩埚核心增幅
        add(entries, "sympathy_drive", 13, 14, b -> b
                .configureWidget(w -> w.setIcon(ModItems.SYMPATHY_DRIVE).setStyle(BookWidgetStyle.GILDED_RUNEWOOD))
                .addPage(new HeadlineTextPage("sympathy_drive", "sympathy_drive.1"))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.SYMPATHY_DRIVE.get()))
                .addPage(new HeadlineTextPage("caustic_catalyst", "caustic_catalyst.1"))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.CAUSTIC_CATALYST.get()))
                .addPage(new HeadlineTextPage("resonance_tuner", "resonance_tuner.1"))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.RESONANCE_TUNER.get()))
                .addPage(new HeadlineTextPage("suspicious_device", "suspicious_device.1"))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.SUSPICIOUS_DEVICE.get()))
        );

        // 8 色精魂彩釉陶瓦
        add(entries, "varnished_terracotta", 15, 11, b -> b
                .configureWidget(w -> w.setIcon(ModItems.ARCANE_VARNISHED_TERRACOTTA).setStyle(BookWidgetStyle.RUNEWOOD))
                .addPage(new HeadlineTextPage("varnished_terracotta", "varnished_terracotta.1"))
                .addPage(new CyclingPage(
                        SpiritInfusionPage.fromOutput(ModItems.SACRED_VARNISHED_TERRACOTTA.get()),
                        SpiritInfusionPage.fromOutput(ModItems.WICKED_VARNISHED_TERRACOTTA.get()),
                        SpiritInfusionPage.fromOutput(ModItems.ARCANE_VARNISHED_TERRACOTTA.get()),
                        SpiritInfusionPage.fromOutput(ModItems.ELDRITCH_VARNISHED_TERRACOTTA.get()),
                        SpiritInfusionPage.fromOutput(ModItems.AERIAL_VARNISHED_TERRACOTTA.get()),
                        SpiritInfusionPage.fromOutput(ModItems.AQUEOUS_VARNISHED_TERRACOTTA.get()),
                        SpiritInfusionPage.fromOutput(ModItems.EARTHEN_VARNISHED_TERRACOTTA.get()),
                        SpiritInfusionPage.fromOutput(ModItems.INFERNAL_VARNISHED_TERRACOTTA.get())
                ))
        );

        // 瘢石、奇异水晶与腐化植物
        add(entries, "scarstone", 15, 13, b -> b
                .configureWidget(w -> w.setIcon(ModItems.SCARSTONE).setStyle(BookWidgetStyle.SOULWOOD))
                .addPage(new HeadlineTextPage("scarstone", "scarstone.1"))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.SCARSTONE.get()))
                .addPage(new CyclingPage(
                        SpiritInfusionPage.fromOutput(ModItems.STRANGE_CRYSTAL.get()),
                        SpiritInfusionPage.fromOutput(ModItems.LARGE_STRANGE_CRYSTAL.get()),
                        SpiritInfusionPage.fromOutput(ModItems.STRANGEROOT.get()),
                        SpiritInfusionPage.fromOutput(ModItems.BLIGHT.get()),
                        SpiritInfusionPage.fromOutput(ModItems.BLIGHTPEARL.get()),
                        SpiritInfusionPage.fromOutput(ModItems.BLIGHTROOT.get())
                ))
        );

        // 方案 B 补全：奥术塔尖与灵魂织锦袋
        add(entries, "arcana_pylon", 15, 9, b -> b
                .configureWidget(w -> w.setIcon(ModItems.ARCANA_PYLON).setStyle(BookWidgetStyle.GILDED_RUNEWOOD))
                .addPage(new HeadlineTextPage("arcana_pylon", "arcana_pylon.1"))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.ARCANA_PYLON.get()))
        );
        add(entries, "soulwoven_pouch", 13, 6, b -> b
                .configureWidget(w -> w.setIcon(ModItems.SOULWOVEN_POUCH).setStyle(BookWidgetStyle.RUNEWOOD))
                .addPage(new HeadlineTextPage("soulwoven_pouch", "soulwoven_pouch.1"))
                .addPage(new CraftingPage(
                        ModItems.SOULWOVEN_POUCH.get(),
                        net.minecraft.world.item.Items.AIR, net.minecraft.world.item.Items.STRING, net.minecraft.world.item.Items.AIR,
                        net.minecraft.world.item.Items.AIR, ModItems.SOULWOVEN_SILK.get(), net.minecraft.world.item.Items.AIR,
                        net.minecraft.world.item.Items.AIR, net.minecraft.world.item.Items.AIR, net.minecraft.world.item.Items.AIR
                ))
        );
    }

    private static void setupVoidEntries(List<PlacedBookEntry> entries) {
        // 裂界锚与解缚混沌
        add(entries, "malum_backport.void.sundering_anchor", 6, 11, b -> b
                .configureWidget(w -> w.setIcon(ModItems.SUNDERING_ANCHOR).setStyle(BookWidgetStyle.GILDED_SOULWOOD))
                .addPage(new HeadlineTextPage("malum_backport.void.sundering_anchor", "malum_backport.void.sundering_anchor.1"))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.SUNDERING_ANCHOR.get()))
                .afterUmbralCrystal()
        );
        add(entries, "malum_backport.void.unwinding_chaos", -6, 11, b -> b
                .configureWidget(w -> w.setIcon(ModItems.UNWINDING_CHAOS).setStyle(BookWidgetStyle.GILDED_SOULWOOD))
                .addPage(new HeadlineTextPage("malum_backport.void.unwinding_chaos", "malum_backport.void.unwinding_chaos.1"))
                .addPage(SpiritInfusionPage.fromOutput(ModItems.UNWINDING_CHAOS.get()))
                .afterUmbralCrystal()
        );

        // 虚空誓言与权柄（6 项 Oath + 2 项 Authority + 1 项 Creed）
        addGeasGroup(entries, "malum_backport.void.oaths.staff", -2, 13, BookWidgetStyle.SOULWOOD,
                ModGeasEffectTypes.OATH_OF_THE_OVERKEEN_EYE,
                ModGeasEffectTypes.OATH_OF_THE_OVERBURDENED_MIND,
                ModGeasEffectTypes.OATH_OF_THE_OVEREAGER_FIST);
        addGeasGroup(entries, "malum_backport.void.oaths.deliverance", 2, 13, BookWidgetStyle.SOULWOOD,
                ModGeasEffectTypes.OATH_OF_UNMAKERS_DISDAIN,
                ModGeasEffectTypes.OATH_OF_UNSIGHTED_RESISTANCE,
                ModGeasEffectTypes.OATH_OF_THE_UNDISCERNED_MAW);
        addGeasGroup(entries, "malum_backport.void.authorities", 0, 14, BookWidgetStyle.GILDED_SOULWOOD,
                ModGeasEffectTypes.AUTHORITY_OF_THE_INVERTED_HEART,
                ModGeasEffectTypes.AUTHORITY_OF_THE_GLEEFUL_TARGET,
                ModGeasEffectTypes.CREED_OF_THE_BLIGHT_EATER);
    }

    private static void addGeasGroup(List<PlacedBookEntry> entries, String id, int x, int y,
                                     BookWidgetStyle style, GeasEffectType... types) {
        if (types.length == 0) {
            return;
        }
        ItemStack iconStack = types[0].createDefaultStack();
        add(entries, id, x, y, b -> {
            b.configureWidget(w -> w.setIcon(iconStack).setStyle(style));
            b.addPage(new HeadlineTextPage(id, id + ".1"));
            EntryReference[] refs = new EntryReference[types.length];
            for (int i = 0; i < types.length; i++) {
                GeasEffectType type = types[i];
                var entryBuilder = BookEntry.build("malum_backport.geas." + type.getId().getPath())
                        .addPage(new GeasInfoPage(type));
                if (!type.isCreed()) {
                    entryBuilder.addPage(SoulBindingPage.fromGeas(type));
                }
                refs[i] = new EntryReference(type.createDefaultStack(), entryBuilder);
            }
            b.addPage(new EntrySelectorPage(refs));
        });
    }

    private static void add(List<PlacedBookEntry> list, String id, int x, int y, Consumer<PlacedBookEntryBuilder> consumer) {
        PlacedBookEntryBuilder builder = PlacedBookEntry.build(id, x, y);
        consumer.accept(builder);
        if (builder.hasFragment()) {
            list.add(builder.buildFragment());
        }
        list.add(builder.build());
    }
}
