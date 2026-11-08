package twilightmoonshine.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import twilightmoonshine.client.renderer.MoonRabbitTrophyModel;
import twilightmoonshine.client.renderer.MoonRabbitTrophyRenderer;

public record MoonRabbitISTER(MoonRabbitTrophyModel model, boolean gui) implements NoDataSpecialModelRenderer {
    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
        pose.pushPose();
        if (gui) {
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.mulPose(Axis.XP.rotationDegrees(30));
            pose.mulPose(Axis.YN.rotationDegrees(Minecraft.getInstance().isPaused() ? -45 : ClientGameEvents.time % 360));
            pose.translate(-0.5F, -0.25F, -0.5F);
        }
        MoonRabbitTrophyRenderer.submit(null, 180, model, pose, collector, light, overlay);
        pose.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        for (int corner = 0; corner < 8; corner++) {
            output.accept(new Vector3f(
                (corner & 1) == 0 ? -0.5F : 1.5F,
                (corner & 2) == 0 ? -0.5F : 1.5F,
                (corner & 4) == 0 ? -0.5F : 1.5F));
        }
    }

    public record Unbaked(boolean gui) implements NoDataSpecialModelRenderer.Unbaked {
        public static final MapCodec<Unbaked> CODEC = Codec.BOOL.optionalFieldOf("gui", false).xmap(Unbaked::new, Unbaked::gui);
        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }

        @Override
        public SpecialModelRenderer<Void> bake(BakingContext context) {
            var layer = context.entityModelSet().bakeLayer(MoonRabbitTrophyModel.LAYER_LOCATION);
            return new MoonRabbitISTER(new MoonRabbitTrophyModel(layer), gui);
        }
    }
}
