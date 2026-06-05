package io.github.pouffy.meld.datagen.recipe.infusion;

import com.sammy.malum.datagen.recipe.builder.SpiritInfusionRecipeBuilder;
import com.sammy.malum.registry.common.MalumTags;
import com.sammy.malum.registry.common.item.MalumItems;
import io.github.pouffy.meld.registry.common.item.MeldItems;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;

import static com.sammy.malum.registry.common.magic.MalumSpiritTypes.*;

public class ManipulationSpiritInfusionRecipes {

    public static void buildRecipes(RecipeOutput recipeOutput) {
        new SpiritInfusionRecipeBuilder(MalumItems.CONVOLUTED_LENS.get(), 4, MeldItems.SPIRIT_FOCUS.get(), 4)
                .addSpirit(AERIAL_SPIRIT, 32)
                .addSpirit(ARCANE_SPIRIT, 16)
                .addSpirit(INFERNAL_SPIRIT, 8)
                .addExtraItem(Items.REDSTONE, 2)
                .addExtraItem(MalumItems.LARGE_STRANGE_CRYSTAL.get(), 4)
                .addExtraItem(Tags.Items.INGOTS_COPPER, 6)
                .save(recipeOutput);
    }
}
