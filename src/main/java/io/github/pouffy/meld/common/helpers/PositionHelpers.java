package io.github.pouffy.meld.common.helpers;

import dev.kosmx.playerAnim.core.util.MathHelper;
import dev.kosmx.playerAnim.core.util.Vec3d;
import io.github.pouffy.meld.common.magic.SpiritBeam;
import io.github.pouffy.meld.registry.common.MeldDataMaps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

public class PositionHelpers {
    public static float toRadians(float degrees) {
        return (float) (degrees / 180F * Math.PI);
    }

    public static float locateX(float degrees, float origin) {
        return (float) (origin*Math.cos(toRadians(degrees)));
    }

    public static float locateY(float degrees, float origin) {
        return (float) (origin*Math.sin(toRadians(degrees)));
    }

    public static Vec2 locate2DPos(float degrees, Vec2 origin) {
        float x = locateX(degrees, origin.x);
        float y = locateY(degrees, origin.y);
        return new Vec2(x, y);
    }


    public static float yaw(Vec3 angle) {
        return (float) Math.toDegrees(Math.atan2(angle.z, angle.x));
    }

    public static float pitch(Vec3 angle) {
        return (float) (Math.toDegrees(Math.atan2(Math.sqrt(angle.z * angle.z + angle.x * angle.x), angle.y)) + 180);
    }

    public static Vec3 locate3DPos(Vec3 rotation, Vec3 origin, float distance) {
        double radX = Math.toRadians(rotation.x);
        double radY = Math.toRadians(rotation.y);
        double radZ = Math.toRadians(rotation.z);

        double cx = Math.cos(radX), sx = Math.sin(radX);
        double cy = Math.cos(radY), sy = Math.sin(radY);
        double cz = Math.cos(radZ), sz = Math.sin(radZ);

        double dirX = cy * sz + sy * sx * cz;
        double dirY = cx * cz;
        double dirZ = -sy * sz + cy * sx * cz;

        return new Vec3(
                origin.x + (dirX * distance),
                origin.y + (dirY * distance),
                origin.z + (dirZ * distance)
        );
    }

    public static Vec3 getActualEndpoint(SpiritBeam beam, Level level, Vec3 start, Vec3 end) {
        ClipContext targetContext = new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, CollisionContext.empty());
        ClipContext context = new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty());
        if (level == null) {
            return end;
        }
        boolean foundTarget = false;
        BlockHitResult target = level.clip(targetContext);
        if (target.getType() != HitResult.Type.MISS) {
            var targetedBlock = level.getBlockState(target.getBlockPos());
            var targetData = targetedBlock.getBlockHolder().getData(MeldDataMaps.BLOCK_SPIRIT_TARGETS);
            if (targetData != null) {
                foundTarget = targetData.value().canAccept(beam, level, target.getBlockPos());
            }
        }
        if (foundTarget) {
            return target.getBlockPos().getCenter();
        } else {
            BlockHitResult result = level.clip(context);
            if (result.getType() != HitResult.Type.MISS) {
                return result.getLocation();
            }
        }
        return end;
    }

    public static List<Vec3> pointsOnLine(double x1, double y1, double z1, double x2, double y2, double z2, double step) {
        List<Vec3> points = new ArrayList<>();
        double dist = Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2) + Math.pow(z2 - z1, 2));

        for (double d = 0; d <= dist; d += step) {
            double pct = d / dist;
            points.add(new Vec3(
                    x1 + (x2 - x1) * pct,
                    y1 + (y2 - y1) * pct,
                    z1 + (z2 - z1) * pct
            ));
        }
        return points;
    }
    public static BlockPos posFromVec(Vec3 vec3) {
        return new BlockPos.MutableBlockPos(vec3.x, vec3.y, vec3.z);
    }

    public static List<Vec3> positionsBetween(Vec3 start, Vec3 end) {
        List<Vec3> points = new ArrayList<>();

        double dx = end.x - start.x;
        double dy = end.y - start.y;
        double dz = end.z - start.z;
        double totalDistance = Math.sqrt(dx * dx + dy * dy + dz * dz);

        int numSteps = (int) Math.ceil(totalDistance * 4);

        for (int i = 0; i <= numSteps; i++) {
            // 't' is the interpolation factor (clamped 0.0 to 1.0)
            double t = (double) i / numSteps;

            // Formula: P = Start + (End - Start) * t
            double x = start.x + (dx * t);
            double y = start.y + (dy * t);
            double z = start.z + (dz * t);

            points.add(new Vec3(x, y, z));
        }

        return points;
    }

    public static List<Vec3> outlineVoxelShape(BlockPos pos, VoxelShape shape, int pointsPerEdge) {
        List<Vec3> points = new ArrayList<>();
        List<AABB> boxes = shape.toAabbs();
        double pointsPerBlock = 16.0;
        for (AABB aabb : boxes) {
            AABB alignedAabb = aabb.move(pos).inflate(0.001);
            Vec3[] corners = getAABBCorners(alignedAabb);
            int[][] edges = {
                    {0, 1}, {1, 2}, {2, 3}, {3, 0}, // Bottom face
                    {4, 5}, {5, 6}, {6, 7}, {7, 4}, // Top face
                    {0, 4}, {1, 5}, {2, 6}, {3, 7}  // Vertical edges
            };
            for (int[] edge : edges) {
                Vec3 start = corners[edge[0]];
                Vec3 end = corners[edge[1]];
                double edgeLength = start.distanceTo(end);
                int pointsLimit = (int) Math.max(1, edgeLength * pointsPerBlock);
                for (int i = 0; i <= pointsLimit; i++) {
                    double t = (double) i / pointsLimit;
                    Vec3 point = start.lerp(end, t);
                    points.add(point);
                }
            }
        }
        for (AABB aabb : boxes) {
            AABB alignedAabb = aabb.move(pos);
            points.removeIf(alignedAabb::contains);
        }
        return points;
    }

    private static Vec3[] getAABBCorners(AABB box) {
        return new Vec3[] {
                new Vec3(box.minX, box.minY, box.minZ),
                new Vec3(box.maxX, box.minY, box.minZ),
                new Vec3(box.maxX, box.minY, box.maxZ),
                new Vec3(box.minX, box.minY, box.maxZ),
                new Vec3(box.minX, box.maxY, box.minZ),
                new Vec3(box.maxX, box.maxY, box.minZ),
                new Vec3(box.maxX, box.maxY, box.maxZ),
                new Vec3(box.minX, box.maxY, box.maxZ)
        };
    }
}
