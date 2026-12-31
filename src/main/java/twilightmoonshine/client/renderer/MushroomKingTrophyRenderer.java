package twilightmoonshine.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import twilightmoonshine.block.MushroomKingTrophyBlock;
import twilightmoonshine.block.MushroomKingTrophyWallBlock;
import twilightmoonshine.block.entity.MushroomKingTrophyBlockEntity;

public class MushroomKingTrophyRenderer implements BlockEntityRenderer<MushroomKingTrophyBlockEntity, MushroomKingTrophyRenderer.State> {
    private static final int FULL_BRIGHT_LIGHT = 0x00F000F0;
    private final MushroomKingTrophyModel model;

    public MushroomKingTrophyRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new MushroomKingTrophyModel(context.entityModelSet().bakeLayer(MushroomKingTrophyModel.LAYER_LOCATION));
    }

    public static class State extends BlockEntityRenderState {
        @Nullable public Direction facing;
        public float yaw;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(MushroomKingTrophyBlockEntity entity, State state, float partialTicks, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTicks, camera, breaking);
        var block = entity.getBlockState();
        state.facing = block.getBlock() instanceof MushroomKingTrophyWallBlock
            ? block.getValue(MushroomKingTrophyWallBlock.FACING) : null;
        state.yaw = state.facing == null
            ? 22.5F * block.getValue(MushroomKingTrophyBlock.ROTATION)
            : state.facing.getOpposite().toYRot();
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        submit(state.facing, state.yaw, this.model, pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY,
            false, state.breakProgress, 0);
    }

    public static void submit(@Nullable Direction direction, float yaw, MushroomKingTrophyModel model, PoseStack pose,
                              SubmitNodeCollector collector, int light, int overlay, boolean hasFoil,
                              ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress, int outlineColor) {
        pose.pushPose();
        if (direction == null) {
            pose.translate(0.5F, 0.0F, 0.5F);
        } else {
            pose.translate(0.5F - direction.getStepX() * 0.17F, 0.12F, 0.5F - direction.getStepZ() * 0.17F);
        }
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.scale(0.52F, 0.52F, 0.52F);
        pose.rotate(Axis.YP.rotationDegrees(yaw));
        collector.submitModelPart(model.trophy(), pose, RenderTypes.entityCutout(MushroomKingRenderer.TEXTURE),
            light, overlay, null, -1, outlineColor);
        if (breakProgress != null) {
            collector.submitCrumblingOverlay(model.trophy(), pose, RenderTypes.entityCutout(MushroomKingRenderer.TEXTURE),
                light, overlay, -1, breakProgress);
        }
        collector.submitModelPart(model.trophy(), pose, RenderTypes.eyes(MushroomKingRenderer.GLOW_TEXTURE),
            FULL_BRIGHT_LIGHT, OverlayTexture.NO_OVERLAY, null, -1, 0);
        pose.popPose();
    }
}
