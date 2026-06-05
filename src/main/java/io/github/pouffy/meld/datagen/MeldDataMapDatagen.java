package io.github.pouffy.meld.datagen;

import com.sammy.malum.registry.common.block.MalumBlocks;
import io.github.pouffy.meld.registry.common.magic.MeldSpiritSources;
import io.github.pouffy.meld.registry.common.magic.MeldSpiritTargets;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.data.DataMapProvider;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static io.github.pouffy.meld.registry.common.MeldDataMaps.BLOCK_SPIRIT_SOURCES;
import static io.github.pouffy.meld.registry.common.MeldDataMaps.BLOCK_SPIRIT_TARGETS;

public class MeldDataMapDatagen extends DataMapProvider {

    protected MeldDataMapDatagen(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.@NotNull Provider provider) {
        builder(BLOCK_SPIRIT_SOURCES)
                .add(MalumBlocks.SPIRIT_JAR, MeldSpiritSources.SPIRIT_JAR, false);
        builder(BLOCK_SPIRIT_TARGETS)
                .add(MalumBlocks.SPIRIT_JAR, MeldSpiritTargets.SPIRIT_JAR, false)
                .add(loc("wheat"), MeldSpiritTargets.BONEMEALABLE, false)
                .add(loc("carrots"), MeldSpiritTargets.BONEMEALABLE, false)
                .add(loc("potatoes"), MeldSpiritTargets.BONEMEALABLE, false)
        ;
    }


    private ResourceLocation loc(String name) {
        return ResourceLocation.parse(name);
    }
}
