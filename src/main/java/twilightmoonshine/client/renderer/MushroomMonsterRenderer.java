package twilightmoonshine.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.entity.MushroomMonster;

public class MushroomMonsterRenderer extends MobRenderer<MushroomMonster, MushroomMonsterRenderState, MushroomMonsterModel> {

    private static final Identifier RED_TEXTURE = Identifier.fromNamespaceAndPath(
        TwilightMoonshine.MODID, "textures/entity/mushroom_monster/mushroom_monster.png");
    private static final Identifier MUSHGLOOM_TEXTURE = Identifier.fromNamespaceAndPath(
        TwilightMoonshine.MODID, "textures/entity/mushroom_monster/mushroom_monster_mushgloom.png");

    public MushroomMonsterRenderer(EntityRendererProvider.Context context) {
        super(context, new MushroomMonsterModel(context.bakeLayer(MushroomMonsterModel.LAYER_LOCATION)), 0.55F);
    }

    @Override
    public Identifier getTextureLocation(MushroomMonsterRenderState state) {
        return state.variant == MushroomMonster.VARIANT_MUSHGLOOM ? MUSHGLOOM_TEXTURE : RED_TEXTURE;
    }

    @Override
    public MushroomMonsterRenderState createRenderState() {
        return new MushroomMonsterRenderState();
    }

    @Override
    public void extractRenderState(MushroomMonster entity, MushroomMonsterRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.variant = entity.getVariant();
        state.sporeProgress = entity.getSporeProgress(partialTick);
        state.attackProgress = entity.getAttackProgress(partialTick);
    }
}
