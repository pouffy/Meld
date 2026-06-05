package io.github.pouffy.meld.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.pouffy.meld.client.helpers.ClientHelpers;
import io.github.pouffy.meld.common.block.spirit_focus.SpiritFocusBlockEntity;
import io.github.pouffy.meld.common.helpers.PositionHelpers;
import io.github.pouffy.meld.common.magic.SpiritBeam;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import java.util.Objects;

import static io.github.pouffy.meld.Meld.meldPath;
import static io.github.pouffy.meld.client.helpers.ClientHelpers.*;

public class SpiritFocusRenderer implements BlockEntityRenderer<SpiritFocusBlockEntity> {

    private final BlockRenderDispatcher blockRenderDispatcher;

    public SpiritFocusRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderDispatcher = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(SpiritFocusBlockEntity blockEntityIn, float partialTicks, PoseStack poseStack, MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn) {
        if (Minecraft.getInstance().getEntityRenderDispatcher().shouldRenderHitBoxes()) {
            renderDebug(blockEntityIn, partialTicks, poseStack, bufferIn, combinedLightIn, combinedOverlayIn);
        }
        BakedModel lens = getLensModel(blockEntityIn);

        VertexConsumer buffer = bufferIn.getBuffer(ItemBlockRenderTypes.getRenderType(blockEntityIn.getBlockState(), false));

        BlockPos pos = blockEntityIn.getBlockPos();

        poseStack.pushPose();
        Quaternionf transform = rotateY((float) blockEntityIn.rotation.y);
        transform.mul(rotateX((float) blockEntityIn.rotation.x));
        transform.mul(rotateZ((float) blockEntityIn.rotation.z));

        poseStack.rotateAround(transform, 0.5f, 0.5f, 0.5f);
        blockRenderDispatcher.getModelRenderer()
                .renderModel(poseStack.last(), buffer, blockEntityIn.getBlockState(),
                        lens, 1, 1, 1, combinedLightIn, combinedOverlayIn);

        poseStack.popPose();
    }

    private void renderDebug(SpiritFocusBlockEntity blockEntityIn, float partialTicks, PoseStack poseStack, MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn) {
        VertexConsumer vertexconsumer = bufferIn.getBuffer(RenderType.lines());
        SpiritBeam spiritBeam = blockEntityIn.spiritBeam;
        BlockPos worldPos = blockEntityIn.getBlockPos();
        if (spiritBeam != null) {
            if (spiritBeam.getAvailablePositions() != null) {
                for (BlockPos pos : spiritBeam.getAvailablePositions()) {
                    Vec3i relative = new Vec3i(pos.getX(), pos.getY(), pos.getZ());
                    AABB blockBox = new AABB(new BlockPos(relative));
                    poseStack.pushPose();
                    LevelRenderer.renderLineBox(poseStack, vertexconsumer, blockBox, 1.0F, 1.0F, 0.0F, 1.0F);
                    poseStack.popPose();
                }
            }
        }

        Vec3 pos = Vec3.ZERO.add(0.5, 0.5, 0.5);
        double range = blockEntityIn.beamRange;
        Vec3 endPoint = PositionHelpers.locate3DPos(blockEntityIn.rotation, pos, blockEntityIn.beamRange);
        AABB focus = new AABB(-range, -range, -range, range, range, range);
        poseStack.pushPose();
        LevelRenderer.renderLineBox(poseStack, vertexconsumer, focus, 1.0F, 0.5F, 0.5F, 0.5F);
        poseStack.popPose();
        PoseStack.Pose posestack$pose = poseStack.last();
        vertexconsumer.addVertex(posestack$pose,
                        (float)(pos.x),
                        (float)(pos.y),
                        (float)(pos.z))
                .setColor(-16776961)
                .setNormal(posestack$pose, (float)endPoint.x, (float)endPoint.y, (float)endPoint.z);
        vertexconsumer.addVertex(
                        posestack$pose,
                        (float)(endPoint.x),
                        (float)(endPoint.y),
                        (float)(endPoint.z)
                )
                .setColor(-16776961)
                .setNormal(posestack$pose, (float)endPoint.x, (float)endPoint.y, (float)endPoint.z);
    }


    private BakedModel getLensModel(SpiritFocusBlockEntity blockEntityIn) {
        ResourceLocation lensModelId = meldPath("block/spirit_focus/lens");
        if (blockEntityIn.isOpen()) {
            lensModelId = lensModelId.withSuffix("_open");
        }
        return Objects.requireNonNull(ClientHelpers.getResourceModel(lensModelId));
    }

    public boolean shouldRenderOffScreen(SpiritFocusBlockEntity blockEntityIn) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public AABB getRenderBoundingBox(SpiritFocusBlockEntity blockEntityIn) {
        return AABB.INFINITE;
    }
}
