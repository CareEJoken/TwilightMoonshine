package twilightmoonshine.client;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.minecraft.resources.Identifier;
import twilightforest.client.model.entity.FireBeetleModel;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.client.renderer.*;
@EventBusSubscriber(modid = TwilightMoonshine.MODID, value = Dist.CLIENT)
public final class EntityClientSetup {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TwilightMoonshine.MOON_RABBIT.get(), MoonRabbitRenderer::new);
        event.registerBlockEntityRenderer(TwilightMoonshine.MOON_RABBIT_TROPHY_BLOCK_ENTITY.get(), MoonRabbitTrophyRenderer::new);
    }
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MoonRabbitModel.LAYER_LOCATION, MoonRabbitModel::createBodyLayer);
        event.registerLayerDefinition(MoonRabbitTrophyModel.LAYER_LOCATION, MoonRabbitTrophyModel::createBodyLayer);
        event.registerLayerDefinition(FireBeetleIconISTER.LAYER_LOCATION, FireBeetleModel::create);
    }
    @SubscribeEvent
    public static void registerSpecialRenderers(RegisterSpecialModelRendererEvent event) {
        event.register(Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "moon_rabbit_trophy"), MoonRabbitISTER.Unbaked.CODEC);
        event.register(Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "fire_beetle_icon"), FireBeetleIconISTER.Unbaked.CODEC);
    }
    @SubscribeEvent
    public static void registerTintSources(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "potion"), MoonshinePotionTint.CODEC);
    }
}