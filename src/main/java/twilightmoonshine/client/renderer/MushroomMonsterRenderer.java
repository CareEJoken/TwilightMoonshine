package twilightmoonshine.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.entity.MushroomMonster;

public class MushroomMonsterRenderer extends MobRenderer<MushroomMonster, MushroomMonsterModel> {
    private static final ResourceLocation RED_TEXTURE =
        ResourceLocation.fromNamespaceAndPath(TwilightMoonshine.MODID, "textures/entity/mushroom_monster/mushroom_monster.png");
    private static final ResourceLocation MUSHGLOOM_TEXTURE =
        ResourceLocation.fromNamespaceAndPath(TwilightMoonshine.MODID, "textures/entity/mushroom_monster/mushroom_monster_mushgloom.png");

    public MushroomMonsterRenderer(EntityRendererProvider.Context context) {
        super(context, new MushroomMonsterModel(context.bakeLayer(MushroomMonsterModel.LAYER_LOCATION)), 0.55F);
    }

    @Override
    public ResourceLocation getTextureLocation(MushroomMonster entity) {
        return entity.getVariant() == MushroomMonster.VARIANT_MUSHGLOOM ? MUSHGLOOM_TEXTURE : RED_TEXTURE;
    }
}
