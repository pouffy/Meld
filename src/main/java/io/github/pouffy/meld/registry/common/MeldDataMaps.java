package io.github.pouffy.meld.registry.common;

import io.github.pouffy.meld.Meld;
import io.github.pouffy.meld.common.magic.source.SpiritSource;
import io.github.pouffy.meld.common.magic.target.SpiritTarget;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

public class MeldDataMaps {

    public static final DataMapType<Block, Holder<SpiritSource<?>>> BLOCK_SPIRIT_SOURCES = DataMapType.builder(
            Meld.meldPath("block_spirit_source"), Registries.BLOCK, SpiritSource.CODEC.getHolderCodec()).build();

    public static final DataMapType<Block, Holder<SpiritTarget<?>>> BLOCK_SPIRIT_TARGETS = DataMapType.builder(
            Meld.meldPath("block_spirit_target"), Registries.BLOCK, SpiritTarget.CODEC.getHolderCodec()).build();

    public static void registerDataMapTypes(RegisterDataMapTypesEvent event) {
        event.register(BLOCK_SPIRIT_SOURCES);
        event.register(BLOCK_SPIRIT_TARGETS);
    }
}
