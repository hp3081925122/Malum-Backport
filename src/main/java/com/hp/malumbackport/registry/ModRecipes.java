package com.hp.malumbackport.registry;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.brazier.SoulBindingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 附属自定义配方类型与序列化器注册表（魂缚仪式配方）。
 */
public class ModRecipes {

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, MalumBackport.MOD_ID);

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MalumBackport.MOD_ID);

    public static final RegistryObject<RecipeType<SoulBindingRecipe>> SOUL_BINDING_TYPE =
            RECIPE_TYPES.register(SoulBindingRecipe.NAME, () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return MalumBackport.MOD_ID + ":" + SoulBindingRecipe.NAME;
                }
            });

    public static final RegistryObject<RecipeSerializer<SoulBindingRecipe>> SOUL_BINDING_SERIALIZER =
            RECIPE_SERIALIZERS.register(SoulBindingRecipe.NAME, SoulBindingRecipe.Serializer::new);
}
