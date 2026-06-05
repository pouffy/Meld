package io.github.pouffy.meld.registry.common.magic;

import io.github.pouffy.meld.Meld;
import io.github.pouffy.meld.common.magic.target.BonemealableTarget;
import io.github.pouffy.meld.common.magic.target.SpiritJarTarget;
import io.github.pouffy.meld.common.magic.target.SpiritTarget;
import io.github.pouffy.meld.core.systems.registry.DeferredSpiritTargets;
import io.github.pouffy.meld.core.systems.registry.SpiritTargetHolder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public class MeldSpiritTargets {
    public static ResourceKey<Registry<SpiritTarget<?>>> SPIRIT_TARGETS_KEY = ResourceKey.createRegistryKey(Meld.meldPath("spirit_target"));
    public static final DeferredSpiritTargets SPIRIT_TARGETS = DeferredSpiritTargets.create(Meld.MELD);
    public static final Registry<SpiritTarget<?>> SPIRIT_TARGETS_REGISTRY = SPIRIT_TARGETS.makeRegistry(builder -> builder.sync(true)
            .defaultKey(Meld.meldPath("spirit_jar")));

    public static final SpiritTargetHolder<SpiritJarTarget> SPIRIT_JAR = SPIRIT_TARGETS.register("spirit_jar", SpiritJarTarget::new);
    public static final SpiritTargetHolder<BonemealableTarget> BONEMEALABLE = SPIRIT_TARGETS.register("bonemealable", BonemealableTarget::new);
}
