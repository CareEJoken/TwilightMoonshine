package twilightmoonshine.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.RabbitRenderState;
import net.minecraft.resources.Identifier;
import twilightmoonshine.entity.MoonRabbit;

public class MoonRabbitRenderer extends MobRenderer<MoonRabbit, RabbitRenderState, MoonRabbitModel> {

    public static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("twilightmoonshine", "textures/entity/moon_rabbit/moon_rabbit.png");

    public MoonRabbitRenderer(EntityRendererProvider.Context context) {
        super(context, new MoonRabbitModel(context.bakeLayer(MoonRabbitModel.LAYER_LOCATION)), 0.6F);
    }

    @Override
    public Identifier getTextureLocation(RabbitRenderState state) {
        return TEXTURE;
    }

    @Override
    protected void scale(RabbitRenderState state, PoseStack poseStack) {
        // Inflation is already included in the render state's scale.
        poseStack.scale(2.0F, 2.0F, 2.0F);
    }

    @Override
    public RabbitRenderState createRenderState() { return new RabbitRenderState(); }

    @Override
    public void extractRenderState(MoonRabbit entity, RabbitRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.scale *= entity.getInflationScale(partialTick);
        state.ageScale = 1.0F;
        state.jumpCompletion = entity.getJumpCompletion(partialTick);
    }
}
