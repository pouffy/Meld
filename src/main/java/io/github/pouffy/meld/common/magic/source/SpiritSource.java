package io.github.pouffy.meld.common.magic.source;

import com.sammy.malum.core.systems.registry.RegistryCodecBuddy;
import com.sammy.malum.core.systems.spirit.type.SpiritArcanaType;
import io.github.pouffy.meld.registry.common.magic.MeldSpiritSources;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract class SpiritSource<T> implements RegistryCodecBuddy.RegistryCodecBuddyHelper<SpiritSource<?>> {

    public static final RegistryCodecBuddy<SpiritSource<?>> CODEC = new RegistryCodecBuddy<>(MeldSpiritSources.SPIRIT_SOURCES_REGISTRY, "spirit_source");

    @Override
    public RegistryCodecBuddy<SpiritSource<?>> getCodec() {
        return CODEC;
    }

    public abstract T getContainer(Level level, Vec3 position);

    public abstract SpiritArcanaType getSpiritArcanaType(Level level, Vec3 position);

    public abstract int getAmount(Level level, Vec3 position);

    public abstract ItemStack extract(Level level, Vec3 position, SpiritArcanaType spirit, int amount);

    public abstract boolean insert(Level level, Vec3 position, SpiritArcanaType spirit, int amount);
}
