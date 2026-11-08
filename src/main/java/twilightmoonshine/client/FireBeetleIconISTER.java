package twilightmoonshine.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import twilightforest.client.model.entity.FireBeetleModel;

public record FireBeetleIconISTER(FireBeetleModel model) implements NoDataSpecialModelRenderer {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.parse("twilightmoonshine:fire_beetle_icon"), "main");
    private static final Identifier TEXTURE = Identifier.parse("twilightforest:textures/entity/firebeetle.png");

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
        pose.pushPose();
        pose.translate(0.05F, 17.5F / 16.0F, 0);
        pose.mulPose(Axis.XP.rotationDegrees(30));
        pose.mulPose(Axis.YN.rotationDegrees(-45));
        pose.scale(0.6F, 0.6F, 0.6F);
        pose.translate(0.5F, 0, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.scale(-1, -1, 1);
        collector.submitModel(model, new LivingEntityRenderState(), pose, RenderTypes.entityCutout(TEXTURE), light, overlay, -1, null, outline, null);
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

    public record Unbaked() implements NoDataSpecialModelRenderer.Unbaked {
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());
        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }

        @Override
        public SpecialModelRenderer<Void> bake(BakingContext context) {
            return new FireBeetleIconISTER(new FireBeetleModel(context.entityModelSet().bakeLayer(LAYER_LOCATION)));
        }
    }
}
