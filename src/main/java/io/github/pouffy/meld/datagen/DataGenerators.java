package io.github.pouffy.meld.datagen;

import com.sammy.malum.datagen.MalumDataMapDatagen;
import com.sammy.malum.datagen.recipe.MalumRecipes;
import com.sammy.malum.datagen.tag.MalumBlockTagDatagen;
import com.sammy.malum.datagen.tag.MalumItemTagDatagen;
import io.github.pouffy.meld.Meld;
import io.github.pouffy.meld.datagen.block.MeldBlockStateDatagen;
import io.github.pouffy.meld.datagen.item.MeldItemModelDatagen;
import io.github.pouffy.meld.datagen.lang.MeldLangDatagen;
import io.github.pouffy.meld.datagen.recipe.MeldRecipes;
import io.github.pouffy.meld.datagen.tag.MeldBlockTagDatagen;
import io.github.pouffy.meld.datagen.tag.MeldItemTagDatagen;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = Meld.MELD)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> provider = event.getLookupProvider();
        ExistingFileHelper helper = event.getExistingFileHelper();

        final boolean includeClient = event.includeClient();
        final boolean includeServer = event.includeServer();

        var registryDataDatagen = new RegistryDataGenerator(output, provider);
        var registryProvider = registryDataDatagen.getRegistryProvider();

        generator.addProvider(includeServer, registryDataDatagen);

        var itemModelsDatagen = new MeldItemModelDatagen(output, helper);
        var blockStateDatagen = new MeldBlockStateDatagen(output, helper, itemModelsDatagen);
        var langDatagen = new MeldLangDatagen(output);

        var dataMapDatagen = new MeldDataMapDatagen(output, registryProvider);
        var blockTagsDatagen = new MeldBlockTagDatagen(output, registryProvider, helper);
        var itemTagDatagen = new MeldItemTagDatagen(output, provider, blockTagsDatagen.contentsGetter(), helper);
        var recipeDatagen = new MeldRecipes(output, registryProvider);


        generator.addProvider(includeClient, itemModelsDatagen);
        generator.addProvider(includeClient, blockStateDatagen);
        generator.addProvider(includeClient, langDatagen);
        //generator.addProvider(includeClient, soundDatagen);

        generator.addProvider(includeClient, dataMapDatagen);
        generator.addProvider(includeServer, blockTagsDatagen);
        generator.addProvider(includeServer, itemTagDatagen);

        generator.addProvider(includeServer, recipeDatagen);
    }
}
