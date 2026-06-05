package io.github.pouffy.meld.common.magic.target;

import com.sammy.malum.registry.common.magic.MalumSpiritTypes;
import io.github.pouffy.meld.common.magic.SpiritBeam;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;

public class BonemealableTarget extends SpiritTarget<BonemealableBlock> {
    @Override
    public BonemealableBlock getTarget(Level level, BlockPos position) {
        var state = level.getBlockState(position);
        if (state.getBlock() instanceof BonemealableBlock bonemealableBlock) {
            return bonemealableBlock;
        }
        return null;
    }

    @Override
    public void acceptInfo(SpiritBeam beam, Level level, BlockPos position) {
        var target = getTarget(level, position);
        if (target != null && level instanceof ServerLevel serverLevel) {
            var spirit = beam.getSpirit().orElse(null);
            if (spirit != null) {
                if (level.getGameTime() % 80L == 0L) {
                    if (level.random.nextFloat() < 0.17) {
                        target.performBonemeal(serverLevel, level.random, position, level.getBlockState(position));
                        beam.addCooldown(80);
                        if (level.random.nextFloat() < 0.25)
                            beam.setSpirit(null);
                    }
                }
            }
        }
    }

    @Override
    public boolean canAccept(SpiritBeam beam, Level level, BlockPos position) {
        var target = getTarget(level, position);
        if (target != null) {
            if (!getTarget(level, position).isValidBonemealTarget(level, position, level.getBlockState(position))) return false;
        }
        if (beam.getSpirit().isEmpty()) return false;
        return beam.getSpirit().get().matches(MalumSpiritTypes.AQUEOUS_SPIRIT);
    }
}
