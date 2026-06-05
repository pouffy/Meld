package io.github.pouffy.meld.datagen.recipe;

import io.github.pouffy.meld.datagen.recipe.infusion.ManipulationSpiritInfusionRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.packs.VanillaRecipeProvider;

import java.util.concurrent.CompletableFuture;

public class MeldRecipes extends VanillaRecipeProvider {

    public PackOutput pOutput;

    public MeldRecipes(PackOutput pOutput, CompletableFuture<HolderLookup.Provider> registries) {
        super(pOutput, registries);
        this.pOutput = pOutput;
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput, HolderLookup.Provider holderlookup) {

        ManipulationSpiritInfusionRecipes.buildRecipes(recipeOutput);
    }
}
