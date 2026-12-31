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
import twilightmoonshine.block.MoonRabbitTrophyBlock;
import twilightmoonshine.block.MoonRabbitTrophyWallBlock;
import twilightmoonshine.block.entity.MoonRabbitTrophyBlockEntity;
public class MoonRabbitTrophyRenderer implements BlockEntityRenderer<MoonRabbitTrophyBlockEntity, MoonRabbitTrophyRenderer.State> {
    private final MoonRabbitTrophyModel model;
    public MoonRabbitTrophyRenderer(BlockEntityRendererProvider.Context context) {
        model = new MoonRabbitTrophyModel(context.entityModelSet().bakeLayer(MoonRabbitTrophyModel.LAYER_LOCATION));
    }
    public static class State extends BlockEntityRenderState {
        @Nullable public Direction facing; public float yaw;
    }
    @Override public State createRenderState() { return new State(); }
    @Override
    public void extractRenderState(MoonRabbitTrophyBlockEntity entity, State state, float partialTicks, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTicks, camera, breaking);
        var block = entity.getBlockState();
        state.facing = block.getBlock() instanceof MoonRabbitTrophyWallBlock ? block.getValue(MoonRabbitTrophyWallBlock.FACING) : null;
        state.yaw = state.facing == null ? 22.5F * block.getValue(MoonRabbitTrophyBlock.ROTATION) : state.facing.getOpposite().toYRot();
    }
    @Override public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        submit(state.facing, state.yaw, model, pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY,
            false, state.breakProgress, 0);
    }
    public static void submit(@Nullable Direction direction, float yaw, MoonRabbitTrophyModel model, PoseStack pose,
                              SubmitNodeCollector collector, int light, int overlay) {
        submit(direction, yaw, model, pose, collector, light, overlay, false, null, 0);
    }
    public static void submit(@Nullable Direction direction, float yaw, MoonRabbitTrophyModel model, PoseStack pose,
                              SubmitNodeCollector collector, int light, int overlay, boolean hasFoil,
                              ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress, int outlineColor) {
        pose.pushPose();
        if (direction == null) pose.translate(0.5F, 0.0F, 0.5F);
        else pose.translate(0.5F - direction.getStepX() * 0.304F, 0.25F, 0.5F - direction.getStepZ() * 0.304F);
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.scale(1.25F, 1.25F, 1.25F);
        pose.rotate(Axis.YP.rotationDegrees(yaw));
        collector.submitModelPart(model.head(), pose, RenderTypes.entityCutout(MoonRabbitRenderer.TEXTURE),
            light, overlay, null, -1, outlineColor);
        if (breakProgress != null) {
            collector.submitCrumblingOverlay(model.head(), pose, RenderTypes.entityCutout(MoonRabbitRenderer.TEXTURE),
                light, overlay, -1, breakProgress);
        }
        pose.popPose();
    }
}
