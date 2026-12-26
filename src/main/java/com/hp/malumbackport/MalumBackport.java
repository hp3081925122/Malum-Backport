package com.hp.malumbackport;

import com.hp.malumbackport.capability.ModCapabilities;
import com.hp.malumbackport.content.augment.CoreAugmentHandler;
import com.hp.malumbackport.content.effect.LiftedEffect;
import com.hp.malumbackport.content.enchantment.CapacitorEnchantment;
import com.hp.malumbackport.content.item.RavenousPouchItem;
import com.hp.malumbackport.content.item.SoulwovenPouchItem;
import com.hp.malumbackport.content.item.SpellweavingEqualityReloadListener;
import com.hp.malumbackport.content.item.SpellweavingPickaxeItem;
import com.hp.malumbackport.content.item.UnwindingChaosStaffItem;
import com.hp.malumbackport.content.waveform.WindTunnelHandler;
import com.hp.malumbackport.content.world.SoulwovenBannerBlockEntity;
import com.hp.malumbackport.core.system.AvariceHandler;
import com.hp.malumbackport.core.system.DelayedDamageHandler;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.core.system.MalignantAegisHandler;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModBlockEntities;
import com.hp.malumbackport.registry.ModBlocks;
import com.hp.malumbackport.registry.ModCreativeTabs;
import com.hp.malumbackport.registry.ModEnchantments;
import com.hp.malumbackport.registry.ModEntities;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModItems;
import com.hp.malumbackport.registry.ModMobEffects;
import com.hp.malumbackport.registry.ModRecipes;
import com.hp.malumbackport.registry.ModSounds;
import com.mojang.logging.LogUtils;
import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * 灵灾 1.20.1 反向移植附属主入口（一期 Geas/虚空装备 + 二期波形红石/核心增幅/世界装饰）。
 */
@Mod(MalumBackport.MOD_ID)
public class MalumBackport {

    public static final String MOD_ID = "malum_backport";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MalumBackport() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        // 注册全部 DeferredRegister
        ModAttributes.ATTRIBUTES.register(modBus);
        ModMobEffects.EFFECTS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITY_TYPES.register(modBus);
        ModEnchantments.ENCHANTMENTS.register(modBus);
        ModRecipes.RECIPE_TYPES.register(modBus);
        ModRecipes.RECIPE_SERIALIZERS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modBus);

        // 初始化全部 37 项誓约元数据与旗帜方块实体绑定
        ModGeasEffectTypes.init();
        SoulwovenBannerBlockEntity.setBlockEntityType(ModBlockEntities.SOULWOVEN_BANNER);

        // 模组总线生命周期监听
        modBus.addListener(ModAttributes::onEntityAttributeModification);
        modBus.addListener(ModCapabilities::onRegisterCapabilities);
        modBus.addListener(this::onCommonSetup);

        // 主事件总线：能力附加/同步/克隆
        IEventBus forgeBus = MinecraftForge.EVENT_BUS;
        forgeBus.addGenericListener(Entity.class, ModCapabilities::onAttachEntityCapabilities);
        forgeBus.addListener(ModCapabilities::onPlayerClone);
        forgeBus.addListener(ModCapabilities::onPlayerLoggedIn);
        forgeBus.addListener(ModCapabilities::onPlayerRespawn);
        forgeBus.addListener(ModCapabilities::onPlayerChangedDimension);
        forgeBus.addListener(ModCapabilities::onStartTracking);

        // 一期核心运行时处理器
        GeasEffectHandler.registerEvents();
        MalignantAegisHandler.registerEvents();
        DelayedDamageHandler.registerEvents();
        AvariceHandler.registerEvents();

        // 一期装备、附魔、数据监听器与状态效果事件
        CapacitorEnchantment.registerEvents();
        UnwindingChaosStaffItem.registerEvents();
        RavenousPouchItem.registerEvents();
        SoulwovenPouchItem.registerEvents();
        SpellweavingPickaxeItem.registerEvents();
        SpellweavingEqualityReloadListener.registerEvents();
        forgeBus.addListener(LiftedEffect::onEntityFall);

        // 二期风洞与坩埚核心增幅处理器
        WindTunnelHandler.registerEvents();
        CoreAugmentHandler.register();
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModNetwork.register();
            registerFlowerPots();
        });
    }

    /**
     * 向原版花盆注册二期全部 6 项盆栽植物映射（注意 1.20.1 魂木树苗为 malum:soulwood_growth）。
     */
    private static void registerFlowerPots() {
        FlowerPotBlock pot = (FlowerPotBlock) Blocks.FLOWER_POT;
        pot.addPlant(BlockRegistry.RUNEWOOD_SAPLING.getId(), ModBlocks.POTTED_RUNEWOOD_SAPLING);
        pot.addPlant(BlockRegistry.AZURE_RUNEWOOD_SAPLING.getId(), ModBlocks.POTTED_AZURE_RUNEWOOD_SAPLING);
        pot.addPlant(BlockRegistry.SOULWOOD_GROWTH.getId(), ModBlocks.POTTED_SOULWOOD_SAPLING);
        pot.addPlant(ModBlocks.BLIGHTROOT.getId(), ModBlocks.POTTED_BLIGHTROOT);
        pot.addPlant(ModBlocks.BLIGHTPEARL.getId(), ModBlocks.POTTED_BLIGHTPEARL);
        pot.addPlant(ModBlocks.STRANGEROOT.getId(), ModBlocks.POTTED_STRANGEROOT);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
