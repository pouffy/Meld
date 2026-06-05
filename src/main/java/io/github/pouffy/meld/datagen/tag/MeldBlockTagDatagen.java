package io.github.pouffy.meld.datagen.tag;

import com.sammy.malum.MalumMod;
import io.github.pouffy.meld.Meld;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.systems.datagen.providers.LodestoneBlockTagsProvider;

import java.util.concurrent.CompletableFuture;

public class MeldBlockTagDatagen extends LodestoneBlockTagsProvider {

    public MeldBlockTagDatagen(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, Meld.MELD, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Meld Block Tags";
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {

    }
}
