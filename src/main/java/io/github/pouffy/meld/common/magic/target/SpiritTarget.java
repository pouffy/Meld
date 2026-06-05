package io.github.pouffy.meld.common.magic.target;

import com.sammy.malum.core.systems.registry.RegistryCodecBuddy;
import io.github.pouffy.meld.common.magic.SpiritBeam;
import io.github.pouffy.meld.common.magic.source.SpiritSource;
import io.github.pouffy.meld.registry.common.magic.MeldSpiritSources;
import io.github.pouffy.meld.registry.common.magic.MeldSpiritTargets;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract class SpiritTarget<T> implements RegistryCodecBuddy.RegistryCodecBuddyHelper<SpiritTarget<?>> {

    public static final RegistryCodecBuddy<SpiritTarget<?>> CODEC = new RegistryCodecBuddy<>(MeldSpiritTargets.SPIRIT_TARGETS_REGISTRY, "spirit_target");

    @Override
    public RegistryCodecBuddy<SpiritTarget<?>> getCodec() {
        return CODEC;
    }

    public abstract T getTarget(Level level, BlockPos position);

    public abstract void acceptInfo(SpiritBeam beam, Level level, BlockPos position);

    public abstract boolean canAccept(SpiritBeam beam, Level level, BlockPos position);
}
