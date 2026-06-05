package io.github.pouffy.meld.core.systems.shapes;

import com.mojang.datafixers.util.Either;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class ShapeSource {
    private final Shape shape;
    @Nullable
    private Shape collision, blockSupport, visual, interaction;

    public ShapeSource(Shape shape) {
        this.shape = shape;
    }

    public VoxelShape get() {
        return get(Type.CORE);
    }

    public VoxelShape forDirection(Direction direction) {
        return forDirection(direction, Type.CORE);
    }

    public VoxelShape forAxis(Direction.Axis axis) {
        return forAxis(axis, Type.CORE);
    }

    public VoxelShape get(Type type) {
        return forDirection(Direction.UP, type);
    }

    public VoxelShape forDirection(Direction direction, Type type) {
        return switch (type) {
            case CORE -> shape.getShape(direction);
            case COLLISION -> Optional.ofNullable(collision).orElse(shape).getShape(direction);
            case BLOCK_SUPPORT -> Optional.ofNullable(blockSupport).orElse(shape).getShape(direction);
            case VISUAL -> Optional.ofNullable(visual).orElse(shape).getShape(direction);
            case INTERACTION -> Optional.ofNullable(interaction).orElse(shape).getShape(direction);
        };
    }

    public VoxelShape forAxis(Direction.Axis axis, Type type) {
        return switch (type) {
            case CORE -> shape.getShape(axis);
            case COLLISION -> Optional.ofNullable(collision).orElse(shape).getShape(axis);
            case BLOCK_SUPPORT -> Optional.ofNullable(blockSupport).orElse(shape).getShape(axis);
            case VISUAL -> Optional.ofNullable(visual).orElse(shape).getShape(axis);
            case INTERACTION -> Optional.ofNullable(interaction).orElse(shape).getShape(axis);
        };
    }

    public static ShapeSource of(Shape shape) {
        return new ShapeSource(shape);
    }

    public static ShapeSource of(VoxelShape shape) {
        return of(Shape.of(shape));
    }

    public static ShapeSource of(VoxelShaper shape) {
        return of(Shape.of(shape));
    }

    public ShapeSource with(Shape shape, Type type) {
        switch (type) {
            case COLLISION: collision = shape;break;
            case BLOCK_SUPPORT: blockSupport = shape;break;
            case VISUAL: visual = shape;break;
            case INTERACTION: interaction = shape;break;
        }
        return this;
    }

    public ShapeSource with(VoxelShape shape, Type type) {
        return with(Shape.of(shape), type);
    }

    public ShapeSource with(VoxelShaper shape, Type type) {
        return with(Shape.of(shape), type);
    }

    public enum Type {
        CORE,
        COLLISION,
        BLOCK_SUPPORT,
        VISUAL,
        INTERACTION
    }

    public record Shape(Either<VoxelShape, VoxelShaper> shape) {
        public VoxelShape getShape(Direction direction) {
            return shape.map(v -> v, v -> v.get(direction));
        }

        public VoxelShape getShape(Direction.Axis axis) {
            return shape.map(v -> v, v -> v.get(axis));
        }

        public static Shape of(VoxelShape shape) {
            return new Shape(Either.left(shape));
        }

        public static Shape of(VoxelShaper shaper) {
            return new Shape(Either.right(shaper));
        }
    }
}
