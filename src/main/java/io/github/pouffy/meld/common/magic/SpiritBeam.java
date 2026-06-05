package io.github.pouffy.meld.common.magic;

import com.sammy.malum.client.SpiritBasedParticleBuilder;
import com.sammy.malum.common.block.storage.jar.SpiritJarBlock;
import com.sammy.malum.core.systems.spirit.type.SpiritArcanaType;
import com.sammy.malum.registry.common.MalumParticles;
import com.sammy.malum.visual_effects.SpiritLightSpecs;
import com.sammy.malum.visual_effects.WeepingWellParticleEffects;
import io.github.pouffy.meld.client.collision.OrientedBoundingBox;
import io.github.pouffy.meld.common.helpers.NBTHelpers;
import io.github.pouffy.meld.common.helpers.PositionHelpers;
import io.github.pouffy.meld.common.magic.target.SpiritTarget;
import io.github.pouffy.meld.registry.common.MeldDataMaps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import team.lodestar.lodestone.handlers.LodestoneRenderHandler;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.world.LodestoneWorldParticle;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static com.sammy.malum.visual_effects.SpiritLightSpecs.rotatingLightSpecs;
import static net.minecraft.util.Mth.nextFloat;

public class SpiritBeam {
    private final BlockPos sourcePos;
    private final Level world;

    private SpiritArcanaType spirit = null;
    private Vec3 angle = Vec3.ZERO;
    private float length = 0;

    private int cooldownTicks = 0;

    public List<BlockPos> availablePositionCache = new ArrayList<>();
    public boolean forceUpdate = false;

    public SpiritBeam(BlockPos sourcePos, Level world, SpiritArcanaType spirit, Vec3 angle, float length, int cooldownTicks, List<BlockPos> posCache) {
        this.sourcePos = sourcePos;
        this.world = world;
        this.spirit = spirit;
        this.angle = angle;
        this.length = length;
        this.cooldownTicks = cooldownTicks;
        this.availablePositionCache = posCache;
    }

    public SpiritBeam(BlockPos sourcePos, Level world) {
        this.sourcePos = sourcePos;
        this.world = world;
    }

    public Vec3 getLastPossiblePosition() {
        return PositionHelpers.locate3DPos(angle, sourcePos.getCenter(), length);
    }

    public Vec3 getLastReachedPosition() {
        return PositionHelpers.getActualEndpoint(this, world, sourcePos.getCenter(), getLastPossiblePosition());
    }

    public OrientedBoundingBox getBoundingBox() {
        Vec3 size = new Vec3(0, length, 0);
        if (angle == null)
            return new OrientedBoundingBox(sourcePos.getCenter(), size, PositionHelpers.yaw(Vec3.ZERO), PositionHelpers.pitch(Vec3.ZERO));
        return new OrientedBoundingBox(sourcePos.getCenter(), size, PositionHelpers.yaw(angle), PositionHelpers.pitch(angle));
    }

    public void gatherPositions() {
        if ((availablePositionCache == null || availablePositionCache.isEmpty()) || forceUpdate) {
            OrientedBoundingBox boundingBox = getBoundingBox().updateVertex();
            int bound = 8;
            BlockPos origin = BlockPos.ZERO;
            Vec3i lower = origin.offset(-bound,-bound,-bound);
            Vec3i upper = origin.offset(bound,bound,bound);
            List<BlockPos> posList = new ArrayList<>();
            for (int x = lower.getX(); x <= upper.getX(); x++) {
                for (int y = lower.getY(); y <= upper.getY(); y++) {
                    for (int z = lower.getZ(); z <= upper.getZ(); z++) {
                        posList.add(origin.offset(x, y, z));
                    }
                }
            }
            posList.removeIf(pos -> !boundingBox.intersects(new AABB(pos)));
            availablePositionCache = posList;
            forceUpdate = false;
        }
    }

    public List<BlockPos> getAvailablePositions() {
        return availablePositionCache;
    }

    public void tick(boolean client) {
        gatherPositions();
        if (!canExist()) {
            if (cooldownTicks > 0) cooldownTicks--;
            return;
        }
        if (client) {
            render();
        } else {
            if (hasSpiritTarget()) {
                BlockPos targetPos = PositionHelpers.posFromVec(getLastReachedPosition());
                if (getSpiritTarget().canAccept(this, world, targetPos))
                    getSpiritTarget().acceptInfo(this, world, targetPos);
            }
        }
    }

    public Vec3 getTarget() {
        if (this.world == null) return null;
        var targetedBlock = world.getBlockState(PositionHelpers.posFromVec(getLastReachedPosition()));
        var targetData = targetedBlock.getBlockHolder().getData(MeldDataMaps.BLOCK_SPIRIT_TARGETS);
        if (targetData != null) {
            return getLastReachedPosition();
        }
        return null;
    }

    public SpiritTarget<?> getSpiritTarget() {
        if (this.world == null) return null;
        var targetedBlock = world.getBlockState(PositionHelpers.posFromVec(getLastReachedPosition()));
        var targetData = targetedBlock.getBlockHolder().getData(MeldDataMaps.BLOCK_SPIRIT_TARGETS);
        if (targetData != null) {
            return targetData.value();
        }
        return null;
    }

    public boolean hasSpiritTarget() {
        return getTarget() != null && getSpiritTarget() != null;
    }

    public void render() {
        beamTrail();
        //if (hasSpiritTarget())
            spiritOutlineTarget();
        //else beamEnd();
    }

    private void beamTrail() {
        RandomSource rand = world.random;
        var positionsBetween = PositionHelpers.positionsBetween(sourcePos.getCenter(), getLastReachedPosition());
        for (Vec3 pos : positionsBetween) {
            float distanceFromSource = (float) (getLastReachedPosition().distanceToSqr(sourcePos.getCenter()) - pos.distanceToSqr(sourcePos.getCenter()));
            float maxBaseScale = getLastReachedPosition().distanceTo(sourcePos.getCenter()) > 6 ? 0.02f : 0.05f;
            if (rand.nextInt(5) == 0) {
                int lifeTime = (int) RandomHelper.randomBetween(rand, 1 * distanceFromSource, 4 * (distanceFromSource/2));
                float scale = RandomHelper.randomBetween(rand, maxBaseScale * distanceFromSource, maxBaseScale * (distanceFromSource/2));
                SpiritBasedParticleBuilder.createSpirit(MalumParticles.LIGHT_SPEC)
                        .setSpirit(this.spirit)
                        .setTransparencyData(GenericParticleData.create(0.1f, 0.5f, 0).setEasing(Easing.EXPO_OUT, Easing.SINE_IN_OUT).build())
                        .setScaleData(GenericParticleData.create(scale, scale*0.2f).setEasing(Easing.SINE_IN_OUT).build())
                        .setRenderTarget(LodestoneRenderHandler.LATE_DEFERRED_RENDER)
                        .setRandomOffset(0.1f)
                        .setLifetime(lifeTime)
                        .enableNoClip()
                        .spawn(world, pos.x, pos.y, pos.z);
            }
        }
    }

    private void beamEnd() {
        RandomSource rand = world.random;
        var target = getLastReachedPosition();
        final SpinParticleData spinData = SpinParticleData.createRandomDirection(rand, 0, nextFloat(rand, 0.5f, 0.75f), 0).setCoefficient(0.6f).randomSpinOffset(rand).build();
        final Consumer<LodestoneWorldParticle> slowDown = p -> p.setParticleSpeed(p.getParticleSpeed().scale(0.925f));
        int lifetime = RandomHelper.randomBetween(rand, 30, 40);
        float scale = RandomHelper.randomBetween(rand, 0.01f * length, 0.02f * length);
        var bloom = SpiritLightSpecs.spiritBloom(world, this.spirit, lifetime)
                .setScaleData(GenericParticleData.create(scale, scale*0.2f))
                .setSpinData(spinData)
                .addTickActor(slowDown);
        // Orbit
        rotatingLightSpecs(world, target, this.spirit, 0.4f, 4);
        bloom.spawn(world, target);
    }

    private void spiritOutlineTarget() {
        RandomSource rand = world.random;
        BlockPos pos = PositionHelpers.posFromVec(getLastReachedPosition());
        var targetedBlock = world.getBlockState(pos);
        VoxelShape outlineShape = targetedBlock.getShape(world, pos);
        List<Vec3> points = PositionHelpers.outlineVoxelShape(pos, outlineShape, 5);
        int lifeTime = (int) RandomHelper.randomBetween(rand, length, length*2);
        float scale = RandomHelper.randomBetween(rand, 0.03f, 0.06f);
        for (Vec3 vec3 : points) {
            SpiritBasedParticleBuilder.createSpirit(MalumParticles.LIGHT_SPEC)
                    .setSpirit(this.spirit)
                    .setTransparencyData(GenericParticleData.create(0.1f, 0.5f, 0).setEasing(Easing.EXPO_OUT, Easing.SINE_IN_OUT).build())
                    .setScaleData(GenericParticleData.create(scale, scale).setEasing(Easing.SINE_IN_OUT).build())
                    .setRenderTarget(LodestoneRenderHandler.LATE_DEFERRED_RENDER)
                    .setRandomOffset(0.08f)
                    .setLifetime(lifeTime)
                    .enableNoClip()
                    .spawn(world, vec3.x, vec3.y, vec3.z);
        }
    }

    public boolean canExist() {
        return spirit != null && cooldownTicks <= 0;
    }

    public void setSpirit(SpiritArcanaType spirit) {
        this.spirit = spirit;
    }

    public SpiritBeam setAngle(Vec3 angle) {
        this.angle = angle;
        update();
        return this;
    }

    public SpiritBeam setLength(float length) {
        this.length = length;
        return this;
    }

    public void addCooldown(int ticks) {
        this.cooldownTicks += ticks;
    }

    public Optional<SpiritArcanaType> getSpirit() {
        return Optional.ofNullable(spirit);
    }

    public Vec3 getAngle() {
        return angle;
    }

    public float getLength() {
        return length;
    }

    public void update() {
        this.forceUpdate = true;
    }

    public int getCooldownTicks() {
        return cooldownTicks;
    }

    public void write(CompoundTag tag) {
        CompoundTag spiritTag = tag.getCompound("spirit_beam");
        getSpirit().ifPresent(s->s.save(spiritTag));
        NBTHelpers.safeWriteUsingCodec(spiritTag, "angle", getAngle(), Vec3.CODEC);
        NBTHelpers.safeWriteUsingCodec(spiritTag, "cached_positions", availablePositionCache, BlockPos.CODEC.listOf());
        spiritTag.putFloat("length", getLength());
        spiritTag.putFloat("cooldownTicks", getCooldownTicks());
    }

    public static SpiritBeam read(CompoundTag tag, BlockPos sourcePos, Level world) {
        CompoundTag spiritTag = tag.getCompound("spirit_beam");
        SpiritArcanaType spirit = SpiritArcanaType.load(spiritTag).orElse(null);
        Vec3 angle = NBTHelpers.safeReadUsingCodec(spiritTag, "angle", Vec3.CODEC);
        List<BlockPos> posCache = NBTHelpers.safeReadUsingCodec(spiritTag, "cached_positions", BlockPos.CODEC.listOf(), List.of());
        float length = spiritTag.getFloat("length");
        int cooldownTicks = spiritTag.getInt("cooldownTicks");
        return new SpiritBeam(sourcePos, world, spirit, angle, length, cooldownTicks, posCache);
    }
}
