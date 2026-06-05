package io.github.pouffy.meld.core.systems.registry;

import io.github.pouffy.meld.common.magic.source.SpiritSource;
import io.github.pouffy.meld.common.magic.target.SpiritTarget;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DeferredHolder;

public class SpiritTargetHolder<T extends SpiritTarget<?>> extends DeferredHolder<SpiritTarget<?>, T> {

    protected SpiritTargetHolder(ResourceKey<SpiritTarget<?>> key) {
        super(key);
    }
}
