package twilightmoonshine.client;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.minecraft.resources.Identifier;
import twilightforest.client.model.entity.FireBeetleModel;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.client.particle.BluePortalParticle;
import twilightmoonshine.client.renderer.*;
@EventBusSubscriber(modid = TwilightMoonshine.MODID, value = Dist.CLIENT)
public final class EntityClientSetup {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TwilightMoonshine.MOON_RABBIT.get(), MoonRabbitRenderer::new);
        event.registerEntityRenderer(TwilightMoonshine.MUSHROOM_MONSTER.get(), MushroomMonsterRenderer::new);
        event.registerEntityRenderer(TwilightMoonshine.MUSHROOM_KING.get(), MushroomKingRenderer::new);
        event.registerBlockEntityRenderer(TwilightMoonshine.MOON_RABBIT_TROPHY_BLOCK_ENTITY.get(), MoonRabbitTrophyRenderer::new);
        event.registerBlockEntityRenderer(TwilightMoonshine.MUSHROOM_KING_TROPHY_BLOCK_ENTITY.get(), MushroomKingTrophyRenderer::new);
    }
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MoonRabbitModel.LAYER_LOCATION, MoonRabbitModel::createBodyLayer);
        event.registerLayerDefinition(MushroomMonsterModel.LAYER_LOCATION, MushroomMonsterModel::createBodyLayer);
        event.registerLayerDefinition(MushroomKingModel.LAYER_LOCATION, MushroomKingModel::createBodyLayer);
        event.registerLayerDefinition(MoonRabbitTrophyModel.LAYER_LOCATION, MoonRabbitTrophyModel::createBodyLayer);
        event.registerLayerDefinition(MushroomKingTrophyModel.LAYER_LOCATION, MushroomKingTrophyModel::createBodyLayer);
        event.registerLayerDefinition(FireBeetleIconISTER.LAYER_LOCATION, FireBeetleModel::create);
    }
    @SubscribeEvent
    public static void registerSpecialRenderers(RegisterSpecialModelRendererEvent event) {
        event.register(Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "moon_rabbit_trophy"), MoonRabbitISTER.Unbaked.CODEC);
        event.register(Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "mushroom_king_trophy"), MushroomKingTrophyISTER.Unbaked.CODEC);
        event.register(Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "fire_beetle_icon"), FireBeetleIconISTER.Unbaked.CODEC);
    }
    @SubscribeEvent
    public static void registerTintSources(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "potion"), MoonshinePotionTint.CODEC);
    }
    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(TwilightMoonshine.BLUE_PORTAL.get(), BluePortalParticle.Provider::new);
    }
}
