package com.hp.malumbackport.registry;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.brazier.SoulBrazierBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 附属方块实体类型注册表。
 */
public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MalumBackport.MOD_ID);

    public static final RegistryObject<BlockEntityType<SoulBrazierBlockEntity>> SOULBINDING_BRAZIER =
            BLOCK_ENTITIES.register("soulbinding_brazier",
                    () -> BlockEntityType.Builder.of(SoulBrazierBlockEntity::new, ModBlocks.SOULBINDING_BRAZIER.get()).build(null));
}
