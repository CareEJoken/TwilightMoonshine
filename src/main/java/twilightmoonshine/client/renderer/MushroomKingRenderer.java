package twilightmoonshine.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.entity.MushroomKing;

public class MushroomKingRenderer extends MobRenderer<MushroomKing, MushroomKingRenderState, MushroomKingModel> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
        TwilightMoonshine.MODID, "textures/entity/mushroom_king/mushroom_king.png");
    public static final Identifier GLOW_TEXTURE = Identifier.fromNamespaceAndPath(
        TwilightMoonshine.MODID, "textures/entity/mushroom_king/mushroom_king_glow.png");
    private static final RenderType GLOW_RENDER_TYPE = RenderTypes.eyes(GLOW_TEXTURE);

    public MushroomKingRenderer(EntityRendererProvider.Context context) {
        super(context, new MushroomKingModel(context.bakeLayer(MushroomKingModel.LAYER_LOCATION)), 1.2F);
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return GLOW_RENDER_TYPE;
            }
        });
    }

    @Override
    protected void scale(MushroomKingRenderState state, PoseStack poseStack) {
        poseStack.scale(1.25F, 1.25F, 1.25F);
    }

    @Override
    public Identifier getTextureLocation(MushroomKingRenderState state) {
        return TEXTURE;
    }

    @Override
    public MushroomKingRenderState createRenderState() {
        return new MushroomKingRenderState();
    }

    @Override
    public void extractRenderState(MushroomKing entity, MushroomKingRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.sporeProgress = entity.getSporeProgress(partialTick);
        state.attackProgress = entity.getAttackProgress(partialTick);
        state.enraged = entity.isEnraged();
    }
}
