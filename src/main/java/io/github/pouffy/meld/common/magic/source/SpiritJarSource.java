package io.github.pouffy.meld.common.magic.source;

import com.sammy.malum.common.block.storage.jar.SpiritJarBlockEntity;
import com.sammy.malum.common.data.component.SpiritJarContentsComponent;
import com.sammy.malum.core.systems.spirit.type.SpiritArcanaType;
import com.sammy.malum.registry.common.MalumSoundEvents;
import io.github.pouffy.meld.common.helpers.PositionHelpers;
import io.github.pouffy.meld.mixin.accessor.SpiritJarBlockEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.helpers.block.BlockStateHelper;

public class SpiritJarSource extends SpiritSource<SpiritJarBlockEntity> {


    public SpiritJarSource() {}
    @Override
    public SpiritJarBlockEntity getContainer(Level level, Vec3 position) {
        BlockPos blockPos = new BlockPos.MutableBlockPos(position.x, position.y, position.z).immutable();
        var blockEntity = level.getBlockEntity(blockPos);
        if (blockEntity instanceof SpiritJarBlockEntity spiritJarBlockEntity) {
            return spiritJarBlockEntity;
        }
        return null;
    }

    @Override
    public SpiritArcanaType getSpiritArcanaType(Level level, Vec3 position) {
        if (getContainer(level, position) != null) {
            SpiritJarContentsComponent contents = getContainer(level, position).contents;
            return contents != null ? contents.getSpirit() : null;
        }
        return null;
    }

    @Override
    public int getAmount(Level level, Vec3 position) {
        if (getContainer(level, position) != null) {
            SpiritJarContentsComponent contents = getContainer(level, position).contents;
            return contents != null ? contents.count() : 0;
        }
        return 0;
    }

    @Override
    public ItemStack extract(Level level, Vec3 position, SpiritArcanaType spirit, int amount) {
        if (getContainer(level, position) != null) {
            SpiritJarContentsComponent contents = getContainer(level, position).contents;
            if (contents != null && contents.matches(spirit)) {
                if (contents.count() >= amount) {
                    ItemStack extracted = getContainer(level, position).getInventory(Direction.DOWN).extractItem(0, amount, false);
                    BlockStateHelper.updateAndNotifyState(level, PositionHelpers.posFromVec(position));
                    level.playSound(null, position.x(), position.y(), position.z(), MalumSoundEvents.PEDESTAL_SPIRIT_PICKUP.get(), SoundSource.BLOCKS, 0.7f, RandomHelper.randomBetween(level.getRandom(), 0.8f, 1.2f));
                    return extracted;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean insert(Level level, Vec3 position, SpiritArcanaType spirit, int amount) {
        if (getContainer(level, position) != null) {
            var accessible = ((SpiritJarBlockEntityAccessor) getContainer(level, position));
            SpiritJarContentsComponent contents = getContainer(level, position).contents;
            if (contents == null) {
                accessible.setContents(new SpiritJarContentsComponent(spirit, amount));
            } else if (contents.matches(spirit)) {
                accessible.setContents(contents.add(amount));
            }
        }
        return false;
    }
}
