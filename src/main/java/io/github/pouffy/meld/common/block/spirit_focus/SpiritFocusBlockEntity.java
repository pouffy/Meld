package io.github.pouffy.meld.common.block.spirit_focus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.common.block.curiosities.redstone.OpenStateBlockEntity;
import io.github.pouffy.meld.common.helpers.NBTHelpers;
import io.github.pouffy.meld.common.magic.SpiritBeam;
import io.github.pouffy.meld.common.magic.source.SpiritSource;
import io.github.pouffy.meld.registry.common.MeldDataMaps;
import io.github.pouffy.meld.registry.common.block.MeldBlockEntities;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

public class SpiritFocusBlockEntity extends OpenStateBlockEntity {

    public record FocusGizmoInfo(Vec3 rotation) implements InboundInfo<SpiritFocusBlockEntity> {
        public static final Codec<FocusGizmoInfo> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Vec3.CODEC.fieldOf("rotation").forGetter(FocusGizmoInfo::rotation)
        ).apply(instance, FocusGizmoInfo::new));

        public static StreamCodec<ByteBuf, FocusGizmoInfo> STREAM_CODEC = ByteBufCodecs.fromCodec(FocusGizmoInfo.CODEC);

        @Override
        public void sync(SpiritFocusBlockEntity entity) {
            entity.setInfo(this);
        }
    }

    public Vec3 rotation = new Vec3(0, 0, 0);
    public Vec3 targetPos = Vec3.ZERO;
    public int beamRange = 8;
    public SpiritBeam spiritBeam;

    public SpiritFocusBlockEntity(BlockEntityType<? extends SpiritFocusBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public SpiritFocusBlockEntity(BlockPos pos, BlockState state) {
        super(MeldBlockEntities.SPIRIT_FOCUS.get(), pos, state);
    }

    @Override
    public void commonTick(Level level) {
        super.commonTick(level);
        if (this.spiritBeam == null) {
            this.spiritBeam = new SpiritBeam(worldPosition, level)
                    .setAngle(rotation)
                    .setLength(beamRange);
        } else {
            spiritBeam.setAngle(rotation);
            spiritBeam.setLength(beamRange);
            BlockPos below = worldPosition.below();
            Holder<SpiritSource<?>> spiritSource = level.getBlockState(below).getBlockHolder().getData(MeldDataMaps.BLOCK_SPIRIT_SOURCES);
            if (spiritSource != null && this.spiritBeam.getSpirit().isEmpty()) {
                if (level.getGameTime() % 40L == 0L) {
                    var spirit = spiritSource.value().getSpiritArcanaType(level, below.getCenter());
                    this.spiritBeam.setSpirit(spirit);
                    spiritSource.value().extract(level, below.getCenter(), spirit, 1);
                }
            }
            this.targetPos = this.spiritBeam.getLastReachedPosition();

            this.spiritBeam.tick(false);
        }


        SpiritFocusBlock.RotationLimit rotationLimit = SpiritFocusBlock.getLensRotationLimit(getBlockState());
        Map<Direction.Axis, Float> map = Map.of(Direction.Axis.X, (float)rotation.x, Direction.Axis.Y, (float)rotation.y, Direction.Axis.Z, (float)rotation.z);
        map.forEach((axis, angle) -> {
            if (!rotationLimit.isValid(axis, angle)) {
                rotationLimit.correctAngle(axis, angle, (i) -> setAngle(axis, i));
            }
        });
    }

    @Override
    public void clientTick(Level level) {
        super.clientTick(level);
        if (this.spiritBeam != null) {
            this.spiritBeam.tick(true);
        }
    }

    private void setAngle(Direction.Axis axis, int angle) {
        switch (axis) {
            case X: rotation = new Vec3(angle, rotation.y, rotation.z);
            case Y: rotation = new Vec3(rotation.x, angle, rotation.z);
            case Z: rotation = new Vec3(rotation.x, rotation.y, angle);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag pTag, HolderLookup.Provider pRegistries) {
        super.loadAdditional(pTag, pRegistries);
        this.rotation = NBTHelpers.safeReadUsingCodec(pTag, "rotation", Vec3.CODEC);
        this.targetPos = NBTHelpers.safeReadUsingCodec(pTag, "target", Vec3.CODEC);
        this.spiritBeam = SpiritBeam.read(pTag, worldPosition, level);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        NBTHelpers.safeWriteUsingCodec(tag, "rotation", this.rotation, Vec3.CODEC);
        NBTHelpers.safeWriteUsingCodec(tag, "target", this.targetPos, Vec3.CODEC);
        if (spiritBeam != null) {
            spiritBeam.write(tag);
        }
    }

    public void setInfo(FocusGizmoInfo info) {
        this.rotation = info.rotation;
    }

    public boolean isOpen() {
        return this.getBlockState().getValue(BlockStateProperties.OPEN);
    }

    @Override
    public InboundInfo<? extends OpenStateBlockEntity> resetState() {
        return new FocusGizmoInfo(this.rotation);
    }
}
