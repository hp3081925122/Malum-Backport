package com.hp.malumbackport.registry;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.item.GeasItem;
import com.hp.malumbackport.core.system.GeasEffectType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 附属创造模式物品栏注册表：收录一期全部新增物品与全部 37 种誓约（Geas）物品堆栈。
 */
public class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MalumBackport.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN_TAB = CREATIVE_MODE_TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MalumBackport.MOD_ID + ".main"))
                    .icon(() -> new ItemStack(ModItems.SOULBINDING_BRAZIER.get()))
                    .displayItems((params, output) -> {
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
                        for (GeasEffectType geasType : ModGeasEffectTypes.values()) {
                            ItemStack geasStack = geasType.createDefaultStack();
                            geasStack.getOrCreateTag().putBoolean(GeasItem.NBT_CREATIVE, true);
                            output.accept(geasStack);
                        }
                    })
                    .build());
}
