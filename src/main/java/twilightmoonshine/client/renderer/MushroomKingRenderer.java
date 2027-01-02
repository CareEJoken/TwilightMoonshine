package twilightmoonshine.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.entity.MushroomKing;

public class MushroomKingRenderer extends MobRenderer<MushroomKing, MushroomKingModel> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(TwilightMoonshine.MODID, "textures/entity/mushroom_king/mushroom_king.png");
    private static final RenderType GLOW_TYPE =
        RenderType.eyes(ResourceLocation.fromNamespaceAndPath(TwilightMoonshine.MODID, "textures/entity/mushroom_king/mushroom_king_glow.png"));

    public MushroomKingRenderer(EntityRendererProvider.Context context) {
        super(context, new MushroomKingModel(context.bakeLayer(MushroomKingModel.LAYER_LOCATION)), 1.05F);
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return GLOW_TYPE;
            }
        });
    }

    @Override
    protected void scale(MushroomKing entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.35F, 1.35F, 1.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(MushroomKing entity) {
        return TEXTURE;
    }
}
