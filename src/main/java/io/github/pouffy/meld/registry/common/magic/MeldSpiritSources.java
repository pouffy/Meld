package io.github.pouffy.meld.registry.common.magic;

import io.github.pouffy.meld.Meld;
import io.github.pouffy.meld.common.magic.source.SpiritSource;
import io.github.pouffy.meld.common.magic.source.SpiritJarSource;
import io.github.pouffy.meld.core.systems.registry.DeferredSpiritSources;
import io.github.pouffy.meld.core.systems.registry.SpiritSourceHolder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public class MeldSpiritSources {
    public static ResourceKey<Registry<SpiritSource<?>>> SPIRIT_SOURCES_KEY = ResourceKey.createRegistryKey(Meld.meldPath("spirit_source"));
    public static final DeferredSpiritSources SPIRIT_SOURCES = DeferredSpiritSources.create(Meld.MELD);
    public static final Registry<SpiritSource<?>> SPIRIT_SOURCES_REGISTRY = SPIRIT_SOURCES.makeRegistry(builder -> builder.sync(true)
            .defaultKey(Meld.meldPath("spirit_jar")));

    public static final SpiritSourceHolder<SpiritJarSource> SPIRIT_JAR = SPIRIT_SOURCES.register("spirit_jar", SpiritJarSource::new);
}
