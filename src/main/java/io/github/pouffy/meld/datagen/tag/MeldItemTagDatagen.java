package io.github.pouffy.meld.datagen.tag;

import com.sammy.malum.MalumMod;
import io.github.pouffy.meld.Meld;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

import static com.sammy.malum.registry.common.MalumTags.ItemTags.SPIRITS;
import static io.github.pouffy.meld.registry.common.MeldTags.ItemTags.FUSED_SPIRITS;
import static io.github.pouffy.meld.registry.common.item.MeldItems.BOREAL_SPIRIT;
import static io.github.pouffy.meld.registry.common.item.MeldItems.ITEMS;


public class MeldItemTagDatagen extends ItemTagsProvider {

    public MeldItemTagDatagen(PackOutput pOutput, CompletableFuture<HolderLookup.Provider> pLookupProvider, CompletableFuture<TagLookup<Block>> pBlockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(pOutput, pLookupProvider, pBlockTags, Meld.MELD, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Meld Item Tags";
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {
        var items = ITEMS.getEntries();

        tag(FUSED_SPIRITS).add(BOREAL_SPIRIT.get());

        tag(SPIRITS).addTag(FUSED_SPIRITS);
    }
}
