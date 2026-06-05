package io.github.pouffy.meld.core.systems.registry;

import io.github.pouffy.meld.common.magic.source.SpiritSource;
import io.github.pouffy.meld.registry.common.magic.MeldSpiritSources;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;
import java.util.function.Supplier;

public class DeferredSpiritSources extends DeferredRegister<SpiritSource<?>> {

    protected DeferredSpiritSources(String namespace) {
        super(MeldSpiritSources.SPIRIT_SOURCES_KEY, namespace);
    }

    public static DeferredSpiritSources create(String modid) {
        return new DeferredSpiritSources(modid);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <I extends SpiritSource<?>> @NotNull SpiritSourceHolder<I> register(@NotNull String name, @NotNull Function<ResourceLocation, ? extends I> func) {
        return (SpiritSourceHolder<I>) super.register(name, func);
    }

    @Override
    public <I extends SpiritSource<?>> @NotNull SpiritSourceHolder<I> register(@NotNull String name, @NotNull Supplier<? extends I> sup) {
        return this.register(name, key -> sup.get());
    }

    @Override
    protected <I extends SpiritSource<?>> @NotNull SpiritSourceHolder<I> createHolder(@NotNull ResourceKey<? extends Registry<SpiritSource<?>>> registryKey, @NotNull ResourceLocation key) {
        return new SpiritSourceHolder<>(ResourceKey.create(registryKey, key));
    }
}
