package io.github.pouffy.meld.core.systems.registry;

import io.github.pouffy.meld.common.magic.source.SpiritSource;
import io.github.pouffy.meld.common.magic.target.SpiritTarget;
import io.github.pouffy.meld.registry.common.magic.MeldSpiritSources;
import io.github.pouffy.meld.registry.common.magic.MeldSpiritTargets;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;
import java.util.function.Supplier;

public class DeferredSpiritTargets extends DeferredRegister<SpiritTarget<?>> {

    protected DeferredSpiritTargets(String namespace) {
        super(MeldSpiritTargets.SPIRIT_TARGETS_KEY, namespace);
    }

    public static DeferredSpiritTargets create(String modid) {
        return new DeferredSpiritTargets(modid);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <I extends SpiritTarget<?>> @NotNull SpiritTargetHolder<I> register(@NotNull String name, @NotNull Function<ResourceLocation, ? extends I> func) {
        return (SpiritTargetHolder<I>) super.register(name, func);
    }

    @Override
    public <I extends SpiritTarget<?>> @NotNull SpiritTargetHolder<I> register(@NotNull String name, @NotNull Supplier<? extends I> sup) {
        return this.register(name, key -> sup.get());
    }

    @Override
    protected <I extends SpiritTarget<?>> @NotNull SpiritTargetHolder<I> createHolder(@NotNull ResourceKey<? extends Registry<SpiritTarget<?>>> registryKey, @NotNull ResourceLocation key) {
        return new SpiritTargetHolder<>(ResourceKey.create(registryKey, key));
    }
}
