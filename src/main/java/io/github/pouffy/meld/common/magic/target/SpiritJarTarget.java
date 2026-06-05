package io.github.pouffy.meld.common.magic.target;

import com.sammy.malum.common.block.storage.jar.SpiritJarBlockEntity;
import com.sammy.malum.common.data.component.SpiritJarContentsComponent;
import io.github.pouffy.meld.common.magic.SpiritBeam;
import io.github.pouffy.meld.mixin.accessor.SpiritJarBlockEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SpiritJarTarget extends SpiritTarget<SpiritJarBlockEntity> {

    public SpiritJarTarget() {}

    @Override
    public SpiritJarBlockEntity getTarget(Level level, BlockPos position) {
        var blockEntity = level.getBlockEntity(position);
        if (blockEntity instanceof SpiritJarBlockEntity spiritJarBlockEntity) {
            return spiritJarBlockEntity;
        }
        return null;
    }

    @Override
    public void acceptInfo(SpiritBeam beam, Level level, BlockPos position) {
        var target = getTarget(level, position);
        if (target != null) {
            var accessible = ((SpiritJarBlockEntityAccessor) target);
            SpiritJarContentsComponent contents = target.contents;
            var spirit = beam.getSpirit().orElse(null);
            if (spirit != null) {
                if (level.getGameTime() % 80L == 0L) {
                    if (contents == null) {
                        accessible.setContents(new SpiritJarContentsComponent(spirit, 1));
                    } else if (contents.matches(spirit)) {
                        accessible.setContents(contents.add(1));
                    }
                    beam.setSpirit(null);
                    beam.addCooldown(80);
                }
            }
        }
    }

    @Override
    public boolean canAccept(SpiritBeam beam, Level level, BlockPos position) {
        var target = getTarget(level, position);
        if (target != null) {
            if (beam.getSpirit().isPresent()) {
                if (target.contents != null) {
                    return target.contents.matches(beam.getSpirit().get());
                } else return true;
            }
        }
        return false;
    }
}
