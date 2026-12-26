package com.hp.malumbackport.registry;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.brazier.SoulBrazierBlock;
import com.hp.malumbackport.content.brazier.SoulBrazierBlockEntity;
import com.sammy.malum.registry.common.SoundRegistry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import team.lodestar.lodestone.systems.block.LodestoneBlockProperties;

/**
 * 附属方块注册表。
 */
public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MalumBackport.MOD_ID);

    public static final RegistryObject<Block> SOULBINDING_BRAZIER = BLOCKS.register("soulbinding_brazier",
            () -> new SoulBrazierBlock<SoulBrazierBlockEntity>(soulBrazierProperties())
                    .setBlockEntity(ModBlockEntities.SOULBINDING_BRAZIER));

    private static LodestoneBlockProperties soulBrazierProperties() {
        return new LodestoneBlockProperties()
                .lightLevel(state -> state.getValue(SoulBrazierBlock.LIT) ? 8 : 0)
                .strength(2.0F, 30.0F)
                .instrument(NoteBlockInstrument.XYLOPHONE)
                .mapColor(MapColor.TERRACOTTA_BROWN)
                .sound(SoundRegistry.RUNEWOOD)
                .setCutoutRenderType()
                .noOcclusion()
                .needsAxe();
    }
}
