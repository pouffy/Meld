package io.github.pouffy.meld.common.block.spirit_focus;

import com.mojang.datafixers.util.Pair;
import com.sammy.malum.common.block.curiosities.gust_igniter.GustIgniterBlock;
import com.sammy.malum.registry.common.MalumParticleEffectTypes;
import com.sammy.malum.visual_effects.networked.MalumNetworkedParticleEffectColorData;
import io.github.pouffy.meld.common.block.MeldShapes;
import io.github.pouffy.meld.core.systems.shapes.ShapeSource;
import io.github.pouffy.meld.registry.common.magic.MeldSpiritTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import team.lodestar.lodestone.systems.block.WaterLoggedEntityBlock;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class SpiritFocusBlock<T extends SpiritFocusBlockEntity> extends WaterLoggedEntityBlock<T> {

    public static final VoxelShape UP = Block.box(4, 0, 4, 12, 2, 12);
    public static final VoxelShape DOWN = Block.box(4, 14, 4, 12, 16, 12);
    public static final VoxelShape SOUTH = Block.box(4, 4, 0, 12, 12, 2);
    public static final VoxelShape NORTH = Block.box(4, 4, 14, 12, 12, 16);
    public static final VoxelShape WEST = Block.box(14, 4, 4, 16, 12, 12);
    public static final VoxelShape EAST = Block.box(0, 4, 4, 2, 12, 12);

    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public SpiritFocusBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext p_152803_) {
        return super.getStateForPlacement(p_152803_).setValue(FACING, p_152803_.getClickedFace());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return MeldShapes.spiritFocus.forDirection(state.getValue(FACING));
    }

    @Override
    public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return MeldShapes.spiritFocus.forDirection(state.getValue(FACING), ShapeSource.Type.VISUAL);
    }


    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN, FACING);
        super.createBlockStateDefinition(builder);
    }

    // Just direction-based limits for the lens to follow during rotation configuration
    public static final Map<Direction, RotationLimit> lensRotationLimits = new HashMap<>();

    static {
        lensRotationLimits.put(Direction.UP, RotationLimit.b().betweenX(-45, 45).maxY(360).build());
        lensRotationLimits.put(Direction.DOWN, RotationLimit.b().betweenX(-45, 45).maxY(360).build());
        lensRotationLimits.put(Direction.NORTH, RotationLimit.b().betweenY(-45, 45).maxZ(360).build());
        lensRotationLimits.put(Direction.EAST, RotationLimit.b().betweenY(-45, 45).maxX(360).build());
        lensRotationLimits.put(Direction.SOUTH, RotationLimit.b().betweenY(-45, 45).maxZ(360).build());
        lensRotationLimits.put(Direction.WEST, RotationLimit.b().betweenY(-45, 45).maxX(360).build());
    }

    public static RotationLimit getLensRotationLimit(BlockState state) {
        return lensRotationLimits.get(state.getValue(FACING));
    }

    public record RotationLimit(int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {

        public static Builder b() {
            return new Builder();
        }

        public boolean canRotateAlong(Direction.Axis axis) {
            return switch (axis) {
                case X -> !(minX == 0 && maxX == 0);
                case Y -> !(minY == 0 && maxY == 0);
                case Z -> !(minZ == 0 && maxZ == 0);
            };
        }

        public int getMinAngle(Direction.Axis axis) {
            return switch (axis) {
                case X -> minX;
                case Y -> minY;
                case Z -> minZ;
            };
        }

        public int getMaxAngle(Direction.Axis axis) {
            return switch (axis) {
                case X -> maxX;
                case Y -> maxY;
                case Z -> maxZ;
            };
        }

        public boolean isValid(Direction.Axis axis, float angle) {
            if (canRotateAlong(axis)) {
                return getMaxAngle(axis) >= angle || getMinAngle(axis) <= angle;
            }
            return false;
        }

        public void correctAngle(Direction.Axis axis, float angle, Consumer<Integer> callback) {
            if (!canRotateAlong(axis) && angle != 0) {
                callback.accept(0);
            } else {
                if (angle > getMaxAngle(axis)) {
                    callback.accept(getMaxAngle(axis));
                }
                if (angle < getMinAngle(axis)) {
                    callback.accept(getMinAngle(axis));
                }
            }
        }

        public static class Builder {
            private final Map<Direction.Axis, Pair<Integer, Integer>> limitMap = new HashMap<>();

            public Builder() {
                limitMap.put(Direction.Axis.X, Pair.of(0, 0));
                limitMap.put(Direction.Axis.Y, Pair.of(0, 0));
                limitMap.put(Direction.Axis.Z, Pair.of(0, 0));
            }

            public Builder maxX(int val) {
                return upTo(Direction.Axis.X, val);
            }

            public Builder minX(int val) {
                return downTo(Direction.Axis.X, val);
            }

            public Builder betweenX(int minVal, int maxVal) {
                return between(Direction.Axis.X, minVal, maxVal);
            }

            public Builder maxY(int val) {
                return upTo(Direction.Axis.Y, val);
            }

            public Builder minY(int val) {
                return downTo(Direction.Axis.Y, val);
            }

            public Builder betweenY(int minVal, int maxVal) {
                return between(Direction.Axis.Y, minVal, maxVal);
            }

            public Builder maxZ(int val) {
                return upTo(Direction.Axis.Z, val);
            }

            public Builder minZ(int val) {
                return downTo(Direction.Axis.Z, val);
            }

            public Builder betweenZ(int minVal, int maxVal) {
                return between(Direction.Axis.Z, minVal, maxVal);
            }

            private Builder upTo(Direction.Axis axis, int max) {
                int minimum = limitMap.get(axis).getFirst();
                limitMap.put(axis, Pair.of(minimum, max));
                return this;
            }

            private Builder downTo(Direction.Axis axis, int min) {
                int maximum = limitMap.get(axis).getSecond();
                limitMap.put(axis, Pair.of(min, maximum));
                return this;
            }

            private Builder between(Direction.Axis axis, int min, int max) {
                limitMap.put(axis, Pair.of(min, max));
                return this;
            }

            public RotationLimit build() {
                var x = limitMap.get(Direction.Axis.X);
                var y = limitMap.get(Direction.Axis.Y);
                var z = limitMap.get(Direction.Axis.Z);
                return new RotationLimit(x.getFirst(), x.getSecond(), y.getFirst(), y.getSecond(), z.getFirst(), z.getSecond());
            }
        }
    }
}
