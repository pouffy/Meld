package io.github.pouffy.meld.core.systems.registry;

import io.github.pouffy.meld.common.magic.source.SpiritSource;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DeferredHolder;

public class SpiritSourceHolder<T extends SpiritSource<?>> extends DeferredHolder<SpiritSource<?>, T> {

    protected SpiritSourceHolder(ResourceKey<SpiritSource<?>> key) {
        super(key);
    }
}
