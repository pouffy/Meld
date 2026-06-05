package io.github.pouffy.meld.datagen.block;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import team.lodestar.lodestone.systems.datagen.BlockStateSmithTypes;
import team.lodestar.lodestone.systems.datagen.providers.LodestoneBlockStateProvider;
import team.lodestar.lodestone.systems.datagen.providers.LodestoneItemModelProvider;
import team.lodestar.lodestone.systems.datagen.statesmith.AbstractBlockStateSmith;

import javax.annotation.Nonnull;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

import static io.github.pouffy.meld.Meld.MELD;
import static io.github.pouffy.meld.Meld.meldPath;
import static io.github.pouffy.meld.registry.common.block.MeldBlocks.*;


public class MeldBlockStateDatagen extends LodestoneBlockStateProvider {

    public MeldBlockStateDatagen(PackOutput output, ExistingFileHelper exFileHelper, LodestoneItemModelProvider itemModelProvider) {
        super(output, MELD, exFileHelper, itemModelProvider);
    }

    @Nonnull
    @Override
    public String getName() {
        return "Meld BlockStates";
    }

    @Override
    protected void registerStatesAndModels() {
        Set<Supplier<? extends Block>> blocks = new HashSet<>(BLOCKS.getEntries());

        AbstractBlockStateSmith.StateSmithData data = new AbstractBlockStateSmith.StateSmithData(this, blocks::remove);

        setTexturePath("spirit_manipulation/");
        MeldBlockStateSmithTypes.SPIRIT_FOCUS.act(data, SPIRIT_FOCUS);


    }
}
