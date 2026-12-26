package com.hp.malumbackport.content.brazier;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.hp.malumbackport.core.system.GeasEffectType;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModRecipes;
import com.sammy.malum.common.recipe.AbstractSpiritListMalumRecipe;
import com.sammy.malum.core.handlers.SpiritHarvestHandler;
import com.sammy.malum.core.systems.recipe.SpiritWithCount;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.systems.recipe.IngredientWithCount;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

/**
 * 魂缚仪式配方：将主材料、附加材料与精魂列表映射为目标誓约（GeasEffectType）。
 */
public class SoulBindingRecipe extends AbstractSpiritListMalumRecipe {

    public static final String NAME = "soul_binding";

    public final IngredientWithCount input;
    public final GeasEffectType result;
    public final List<IngredientWithCount> extraInputs;
    public final List<IngredientWithCount> extraItems;

    public SoulBindingRecipe(ResourceLocation id, IngredientWithCount input, GeasEffectType result,
                             List<IngredientWithCount> extraInputs, List<SpiritWithCount> spirits) {
        super(id, ModRecipes.SOUL_BINDING_SERIALIZER.get(), ModRecipes.SOUL_BINDING_TYPE.get(), spirits);
        this.input = input;
        this.result = result;
        List<IngredientWithCount> safeExtras = Collections.unmodifiableList(new ArrayList<>(extraInputs));
        this.extraInputs = safeExtras;
        this.extraItems = safeExtras;
    }

    public boolean doesInputMatch(ItemStack stack) {
        return !stack.isEmpty() && this.input.matches(stack);
    }

    /**
     * 校验附加材料槽位（不含 0 号主槽）是否与配方的 extraInputs 精确匹配（一一对应且数量满足）。
     */
    public boolean doExtraItemsMatch(List<ItemStack> extraStacks) {
        if (extraInputs.size() != extraStacks.size()) {
            return false;
        }
        if (extraInputs.isEmpty()) {
            return true;
        }
        boolean[] used = new boolean[extraStacks.size()];
        for (IngredientWithCount required : extraInputs) {
            boolean matched = false;
            for (int i = 0; i < extraStacks.size(); i++) {
                if (!used[i] && required.matches(extraStacks.get(i))) {
                    used[i] = true;
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                return false;
            }
        }
        return true;
    }

    /**
     * 校验完整火盆物品列表（首项为主输入，其余为附加材料）与精魂列表是否匹配本配方。
     */
    public boolean matches(List<ItemStack> inventoryStacks, List<ItemStack> spiritStacks) {
        if (inventoryStacks.isEmpty()) {
            return false;
        }
        if (!doesInputMatch(inventoryStacks.get(0))) {
            return false;
        }
        List<ItemStack> extras = inventoryStacks.size() > 1
                ? inventoryStacks.subList(1, inventoryStacks.size())
                : Collections.emptyList();
        return doExtraItemsMatch(extras) && doSpiritsMatch(spiritStacks);
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return result != null ? result.createDefaultStack() : ItemStack.EMPTY;
    }

    @Nullable
    public static SoulBindingRecipe getRecipe(Level level, List<ItemStack> inventoryStacks, List<ItemStack> spiritStacks) {
        if (level == null || inventoryStacks.isEmpty()) {
            return null;
        }
        return getRecipe(level, recipe -> recipe.matches(inventoryStacks, spiritStacks));
    }

    @Nullable
    public static SoulBindingRecipe getRecipe(Level level, Predicate<SoulBindingRecipe> predicate) {
        if (level == null) {
            return null;
        }
        return getRecipe(level, ModRecipes.SOUL_BINDING_TYPE.get(), predicate);
    }

    public static List<SoulBindingRecipe> getRecipes(Level level) {
        if (level == null) {
            return Collections.emptyList();
        }
        return getRecipes(level, ModRecipes.SOUL_BINDING_TYPE.get());
    }

    public static class Serializer implements RecipeSerializer<SoulBindingRecipe> {

        @Override
        public SoulBindingRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            IngredientWithCount input = deserializeIngredientWithCount(json.getAsJsonObject("input"));

            String resultString = json.get("result").getAsString();
            ResourceLocation geasId = ResourceLocation.tryParse(resultString);
            GeasEffectType result = ModGeasEffectTypes.get(geasId);
            if (result == null) {
                throw new JsonSyntaxException("Unknown GeasEffectType '" + resultString + "' in soul_binding recipe " + recipeId);
            }

            List<IngredientWithCount> extraItems = new ArrayList<>();
            JsonArray extraArray = null;
            if (json.has("extra_items")) {
                extraArray = json.getAsJsonArray("extra_items");
            } else if (json.has("extraInputs")) {
                extraArray = json.getAsJsonArray("extraInputs");
            }
            if (extraArray != null) {
                for (JsonElement element : extraArray) {
                    extraItems.add(deserializeIngredientWithCount(element.getAsJsonObject()));
                }
            }

            List<SpiritWithCount> spirits = new ArrayList<>();
            JsonArray spiritsArray = json.getAsJsonArray("spirits");
            for (JsonElement element : spiritsArray) {
                spirits.add(deserializeSpiritWithCount(element.getAsJsonObject()));
            }
            if (spirits.isEmpty()) {
                throw new JsonSyntaxException("Soul binding recipe " + recipeId + " requires at least one spirit");
            }

            return new SoulBindingRecipe(recipeId, input, result, extraItems, spirits);
        }

        @Nullable
        @Override
        public SoulBindingRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
            IngredientWithCount input = IngredientWithCount.read(buffer);
            ResourceLocation geasId = buffer.readResourceLocation();
            GeasEffectType result = ModGeasEffectTypes.get(geasId);
            int extraCount = buffer.readVarInt();
            List<IngredientWithCount> extraItems = new ArrayList<>(extraCount);
            for (int i = 0; i < extraCount; i++) {
                extraItems.add(IngredientWithCount.read(buffer));
            }
            int spiritCount = buffer.readVarInt();
            List<SpiritWithCount> spirits = new ArrayList<>(spiritCount);
            for (int i = 0; i < spiritCount; i++) {
                spirits.add(new SpiritWithCount(buffer.readItem()));
            }
            return new SoulBindingRecipe(recipeId, input, result, extraItems, spirits);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, SoulBindingRecipe recipe) {
            recipe.input.write(buffer);
            buffer.writeResourceLocation(recipe.result.getId());
            buffer.writeVarInt(recipe.extraInputs.size());
            for (IngredientWithCount extra : recipe.extraInputs) {
                extra.write(buffer);
            }
            buffer.writeVarInt(recipe.spirits.size());
            for (SpiritWithCount spirit : recipe.spirits) {
                buffer.writeItem(spirit.getStack());
            }
        }

        /**
         * 兼容 1.20.1 Lodestone 标准格式与 1.21 SizedIngredient 嵌套格式的材料反序列化。
         */
        private static IngredientWithCount deserializeIngredientWithCount(JsonObject obj) {
            if (obj.has("ingredient")) {
                Ingredient ingredient = Ingredient.fromJson(obj.get("ingredient"));
                int count = obj.has("count") ? obj.get("count").getAsInt() : 1;
                return new IngredientWithCount(ingredient, count);
            }
            return IngredientWithCount.deserialize(obj);
        }

        /**
         * 兼容 1.20.1 的 "type" 字段与 1.8.2 的 "spirit" 字段。
         */
        private static SpiritWithCount deserializeSpiritWithCount(JsonObject obj) {
            if (obj.has("type")) {
                return SpiritWithCount.deserialize(obj);
            }
            String spiritName = obj.get("spirit").getAsString();
            MalumSpiritType type = SpiritHarvestHandler.getSpiritType(spiritName);
            int count = obj.has("count") ? obj.get("count").getAsInt() : 1;
            return new SpiritWithCount(type, count);
        }
    }
}
