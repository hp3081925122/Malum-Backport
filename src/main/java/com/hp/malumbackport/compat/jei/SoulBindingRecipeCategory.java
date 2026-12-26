package com.hp.malumbackport.compat.jei;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.brazier.SoulBindingRecipe;
import com.hp.malumbackport.registry.ModItems;
import com.sammy.malum.MalumMod;
import com.sammy.malum.client.screen.codex.ArcanaCodexHelper;
import com.sammy.malum.compability.jei.JEIHandler;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

/**
 * JEI 魂缚火盆配方分类（展示主料、副料、精魂与结果誓约图标）。
 */
public class SoulBindingRecipeCategory implements IRecipeCategory<SoulBindingRecipe> {

    public static final ResourceLocation UID = MalumBackport.id("soul_binding");
    public static final RecipeType<SoulBindingRecipe> TYPE = new RecipeType<>(UID, SoulBindingRecipe.class);

    private final IDrawable background;
    private final IDrawable overlay;
    private final IDrawable icon;

    public SoulBindingRecipeCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(142, 185);
        this.overlay = guiHelper.createDrawable(
                ResourceLocation.fromNamespaceAndPath(MalumMod.MALUM, "textures/gui/spirit_infusion_jei.png"),
                0, 0, 142, 183);
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModItems.SOULBINDING_BRAZIER.get()));
    }

    @Override
    public RecipeType<SoulBindingRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("malum_backport.jei.soul_binding");
    }

    @Nonnull
    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Nonnull
    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void draw(SoulBindingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        overlay.draw(guiGraphics);
        int spiritOffset = recipe.spirits.size() > 5 ? (recipe.spirits.size() - 5) * 10 : 0;
        ArcanaCodexHelper.renderItemFrames(guiGraphics.pose(), recipe.spirits.size(), 19, 48 + spiritOffset, true);
        if (!recipe.extraItems.isEmpty()) {
            int itemOffset = recipe.extraItems.size() > 5 ? (recipe.extraItems.size() - 5) * 10 : 0;
            ArcanaCodexHelper.renderItemFrames(guiGraphics.pose(), recipe.extraItems.size(), 103, 48 + itemOffset, true);
        }
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SoulBindingRecipe recipe, IFocusGroup focuses) {
        int spiritOffset = recipe.spirits.size() > 5 ? (recipe.spirits.size() - 5) * 10 : 0;
        int itemOffset = recipe.extraItems.size() > 5 ? (recipe.extraItems.size() - 5) * 10 : 0;
        JEIHandler.addItemsToJei(builder, RecipeIngredientRole.INPUT, 20, 49 + spiritOffset, true, recipe.spirits);
        JEIHandler.addItemsToJei(builder, RecipeIngredientRole.INPUT, 104, 49 + itemOffset, true, recipe.extraItems);

        builder.addSlot(RecipeIngredientRole.INPUT, 63, 57)
                .addItemStacks(recipe.input.getStacks());

        if (recipe.result != null) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 63, 124)
                    .addItemStack(recipe.result.createDefaultStack());
        }
    }
}
