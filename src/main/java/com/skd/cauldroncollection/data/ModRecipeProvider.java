package com.skd.cauldroncollection.data;

import com.skd.cauldroncollection.CauldronCollection;
import com.skd.cauldroncollection.init.CauldronMaterial;
import com.skd.cauldroncollection.init.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.MultiRegistryBootstrap;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;

import java.util.Set;

/**
 * Recipes (and their unlock advancements) are produced through a registry bootstrap in 26.3:
 * {@link #create()} is added to a {@code RegistryDataBuilder} reloadable layer in {@link DataGenerators}.
 */
public class ModRecipeProvider extends RecipeProvider
{
    private final HolderGetter<Item> items;

    private ModRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput)
    {
        super(recipeOutput, advancementOutput);
        this.items = recipeOutput.lookup(Registries.ITEM);
    }

    public static MultiRegistryBootstrap create()
    {
        return new MultiRegistryBootstrap()
        {
            @Override
            public Set<ResourceKey<? extends Registry<?>>> requestedRegistries()
            {
                return Set.of(Registries.RECIPE, Registries.ADVANCEMENT);
            }

            @Override
            public void run(BootstrapGetter registries)
            {
                new ModRecipeProvider(registries.get(Registries.RECIPE), registries.get(Registries.ADVANCEMENT)).buildRecipes();
            }
        };
    }

    @Override
    protected void buildRecipes()
    {
        for (CauldronMaterial material : CauldronMaterial.values())
        {
            DatagenHelper.RecipeIngredient ingredient = DatagenHelper.recipeIngredient(material, this.items);

            ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.cauldron(material).get())
                    .pattern("X X")
                    .pattern("X X")
                    .pattern("XXX")
                    .define('X', ingredient.ingredient())
                    .unlockedBy("has_ingredient", ingredient.criterion())
                    .save(this.output, ResourceKey.create(Registries.RECIPE,
                            Identifier.fromNamespaceAndPath(CauldronCollection.MOD_ID, material.getName() + "_cauldron")));
        }
    }
}
