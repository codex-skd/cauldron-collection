package com.skd.cauldroncollection.data;

import com.skd.cauldroncollection.CauldronCollection;
import com.skd.cauldroncollection.init.CauldronMaterial;
import com.skd.cauldroncollection.init.ModItems;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider
{
    public ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output)
    {
        super(registries, output);
    }

    @Override
    protected void buildRecipes()
    {
        HolderGetter<Item> items = this.registries.lookupOrThrow(Registries.ITEM);

        for (CauldronMaterial material : CauldronMaterial.values())
        {
            DatagenHelper.RecipeIngredient ingredient = DatagenHelper.recipeIngredient(material, items);

            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.cauldron(material).get())
                    .pattern("X X")
                    .pattern("X X")
                    .pattern("XXX")
                    .define('X', ingredient.ingredient())
                    .unlockedBy("has_ingredient", ingredient.criterion())
                    .save(this.output, ResourceKey.create(Registries.RECIPE,
                            Identifier.fromNamespaceAndPath(CauldronCollection.MOD_ID, material.getName() + "_cauldron")));
        }
    }

    public static final class Runner extends RecipeProvider.Runner
    {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
        {
            super(output, registries);
        }

        @Override
        public String getName()
        {
            return "Cauldron Collection Recipes";
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output)
        {
            return new ModRecipeProvider(registries, output);
        }
    }
}
