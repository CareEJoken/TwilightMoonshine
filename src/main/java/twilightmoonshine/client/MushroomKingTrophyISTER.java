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
import twilightmoonshine.client.renderer.MushroomKingTrophyModel;
import twilightmoonshine.client.renderer.MushroomKingTrophyRenderer;

public record MushroomKingTrophyISTER(MushroomKingTrophyModel model, boolean gui) implements NoDataSpecialModelRenderer {
    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
        pose.pushPose();
        if (gui) {
            pose.translate(0.5F, 0.5F, 0.5F);
            float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
            pose.mulPose(Axis.YN.rotationDegrees((ClientGameEvents.time + partialTick) % 360.0F));
            pose.translate(-0.5F, -0.43F, -0.5F);
        }
        MushroomKingTrophyRenderer.submit(null, 180.0F, model, pose, collector, light, overlay, foil, null, outline);
        pose.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        for (int corner = 0; corner < 8; corner++) {
            output.accept(new Vector3f(
                (corner & 1) == 0 ? -0.25F : 1.25F,
                (corner & 2) == 0 ? -0.25F : 1.25F,
                (corner & 4) == 0 ? -0.25F : 1.25F));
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
            var layer = context.entityModelSet().bakeLayer(MushroomKingTrophyModel.LAYER_LOCATION);
            return new MushroomKingTrophyISTER(new MushroomKingTrophyModel(layer), gui);
        }
    }
}
