package com.hp.malumbackport.registry;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.item.GeasItem;
import com.hp.malumbackport.content.world.SoulwovenBannerBlockItem;
import com.hp.malumbackport.core.system.GeasEffectType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 附属创造模式物品栏注册表：收录一二期全部新增物品、14 种灵魂织锦旗帜与全部 37 种誓约堆栈。
 */
public class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MalumBackport.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN_TAB = CREATIVE_MODE_TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MalumBackport.MOD_ID + ".main"))
                    .icon(() -> new ItemStack(ModItems.SOULBINDING_BRAZIER.get()))
                    .displayItems((params, output) -> {
                        // 一期核心装备与道具
                        output.accept(ModItems.SOULBINDING_BRAZIER.get());
                        output.accept(ModItems.PARACAUSAL_FLAME.get());
                        output.accept(ModItems.SUNDERING_ANCHOR.get());
                        output.accept(ModItems.UNWINDING_CHAOS.get());
                        output.accept(ModItems.RAVENOUS_POUCH.get());
                        output.accept(ModItems.RING_OF_THE_HOWLING_MAELSTROM.get());
                        output.accept(ModItems.RING_OF_THE_RISING_EDGE.get());
                        output.accept(ModItems.SPELLWEAVING_PICKAXE.get());
                        output.accept(ModItems.SPELLWEAVING_AXE.get());
                        output.accept(ModItems.WIND_NUCLEUS.get());
                        output.accept(ModItems.ZEPHYR_IMPETUS.get());
                        output.accept(ModItems.FRACTURED_ZEPHYR_IMPETUS.get());

                        // 二期波形红石与风道机械
                        output.accept(ModItems.ARTIFICERS_CLAW.get());
                        output.accept(ModItems.WAVECHARGER.get());
                        output.accept(ModItems.WAVEBANKER.get());
                        output.accept(ModItems.WAVEMAKER.get());
                        output.accept(ModItems.WAVEBREAKER.get());
                        output.accept(ModItems.GUST_IGNITER.get());
                        output.accept(ModItems.WIND_TUNNEL.get());
                        output.accept(ModItems.WAVEFORM_RUNEWOOD_TOTEM_BASE.get());
                        output.accept(ModItems.WAVEFORM_SOULWOOD_TOTEM_BASE.get());

                        // 二期 4 项坩埚核心增幅
                        output.accept(ModItems.SYMPATHY_DRIVE.get());
                        output.accept(ModItems.SUSPICIOUS_DEVICE.get());
                        output.accept(ModItems.CAUSTIC_CATALYST.get());
                        output.accept(ModItems.RESONANCE_TUNER.get());

                        // 二期瘢石、奇异水晶与腐化植物
                        output.accept(ModItems.SCARSTONE.get());
                        output.accept(ModItems.STRANGE_CRYSTAL.get());
                        output.accept(ModItems.LARGE_STRANGE_CRYSTAL.get());
                        output.accept(ModItems.STRANGEROOT.get());
                        output.accept(ModItems.BLIGHT.get());
                        output.accept(ModItems.BLIGHTPEARL.get());
                        output.accept(ModItems.BLIGHTROOT.get());

                        // 二期 8 色精魂彩釉陶瓦
                        output.accept(ModItems.SACRED_VARNISHED_TERRACOTTA.get());
                        output.accept(ModItems.WICKED_VARNISHED_TERRACOTTA.get());
                        output.accept(ModItems.ARCANE_VARNISHED_TERRACOTTA.get());
                        output.accept(ModItems.ELDRITCH_VARNISHED_TERRACOTTA.get());
                        output.accept(ModItems.AERIAL_VARNISHED_TERRACOTTA.get());
                        output.accept(ModItems.AQUEOUS_VARNISHED_TERRACOTTA.get());
                        output.accept(ModItems.EARTHEN_VARNISHED_TERRACOTTA.get());
                        output.accept(ModItems.INFERNAL_VARNISHED_TERRACOTTA.get());

                        // 二期灵魂织锦丝绸与全部 14 种旗帜纹样
                        output.accept(ModItems.SOULWOVEN_SILK.get());
                        output.accept(ModItems.SOULWOVEN_POUCH.get());
                        output.accept(ModItems.ARCANA_PYLON.get());
                        output.accept(ModItems.RUNEWOOD_CHEST_BOAT.get());
                        output.accept(ModItems.SOULWOOD_CHEST_BOAT.get());
                        output.accept(ModItems.GILDED_RUNEWOOD_ITEM_PEDESTAL.get());
                        output.accept(ModItems.GILDED_RUNEWOOD_ITEM_STAND.get());
                        output.accept(ModItems.ORNATE_SOULWOOD_ITEM_PEDESTAL.get());
                        output.accept(ModItems.ORNATE_SOULWOOD_ITEM_STAND.get());
                        output.accept(ModItems.RUNEWOOD_BOARDS_DOOR.get());
                        output.accept(ModItems.RUNEWOOD_BOARDS_TRAPDOOR.get());
                        output.accept(ModItems.BOLTED_RUNEWOOD_DOOR.get());
                        output.accept(ModItems.BOLTED_RUNEWOOD_TRAPDOOR.get());
                        output.accept(ModItems.BOLTED_RUNEWOOD_BOARDS_DOOR.get());
                        output.accept(ModItems.BOLTED_RUNEWOOD_BOARDS_TRAPDOOR.get());
                        output.accept(ModItems.SOULWOOD_BOARDS_DOOR.get());
                        output.accept(ModItems.SOULWOOD_BOARDS_TRAPDOOR.get());
                        output.accept(ModItems.BOLTED_SOULWOOD_DOOR.get());
                        output.accept(ModItems.BOLTED_SOULWOOD_TRAPDOOR.get());
                        output.accept(ModItems.BOLTED_SOULWOOD_BOARDS_DOOR.get());
                        output.accept(ModItems.BOLTED_SOULWOOD_BOARDS_TRAPDOOR.get());
                        for (ItemStack banner : SoulwovenBannerBlockItem.getAllPatternStacks(ModItems.SOULWOVEN_BANNER.get())) {
                            output.accept(banner);
                        }

                        // 一期全部 37 种誓约堆栈
                        for (GeasEffectType geasType : ModGeasEffectTypes.values()) {
                            ItemStack geasStack = geasType.createDefaultStack();
                            geasStack.getOrCreateTag().putBoolean(GeasItem.NBT_CREATIVE, true);
                            output.accept(geasStack);
                        }
                    })
                    .build());
}
