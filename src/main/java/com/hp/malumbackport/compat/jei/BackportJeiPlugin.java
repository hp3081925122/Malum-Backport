package com.hp.malumbackport.compat.jei;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.brazier.SoulBindingRecipe;
import com.hp.malumbackport.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;
import java.util.List;

/**
 * JEI 联动插件：注册魂缚火盆配方分类、催化剂与全部 36 份誓约配方。
 */
@JeiPlugin
public class BackportJeiPlugin implements IModPlugin {

    private static final ResourceLocation PLUGIN_ID = MalumBackport.id("jei_plugin");

    @Nonnull
    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new SoulBindingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        List<SoulBindingRecipe> recipes = SoulBindingRecipe.getRecipes(level);
        registration.addRecipes(SoulBindingRecipeCategory.TYPE, recipes);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModItems.SOULBINDING_BRAZIER.get()), SoulBindingRecipeCategory.TYPE);
    }
}
