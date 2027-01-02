package twilightmoonshine.client;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import twilightforest.client.model.entity.FireBeetleModel;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.client.particle.BluePortalParticle;
import twilightmoonshine.client.renderer.MoonRabbitModel;
import twilightmoonshine.client.renderer.MoonRabbitRenderer;
import twilightmoonshine.client.renderer.MoonRabbitTrophyModel;
import twilightmoonshine.client.renderer.MoonRabbitTrophyRenderer;
import twilightmoonshine.client.renderer.MushroomKingModel;
import twilightmoonshine.client.renderer.MushroomKingRenderer;
import twilightmoonshine.client.renderer.MushroomKingTrophyModel;
import twilightmoonshine.client.renderer.MushroomKingTrophyRenderer;
import twilightmoonshine.client.renderer.MushroomMonsterModel;
import twilightmoonshine.client.renderer.MushroomMonsterRenderer;

@EventBusSubscriber(modid = TwilightMoonshine.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class EntityClientSetup {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TwilightMoonshine.MOON_RABBIT.value(), MoonRabbitRenderer::new);
        event.registerEntityRenderer(TwilightMoonshine.MUSHROOM_MONSTER.value(), MushroomMonsterRenderer::new);
        event.registerEntityRenderer(TwilightMoonshine.MUSHROOM_KING.value(), MushroomKingRenderer::new);
        event.registerBlockEntityRenderer(TwilightMoonshine.MOON_RABBIT_TROPHY_BLOCK_ENTITY.get(), MoonRabbitTrophyRenderer::new);
        event.registerBlockEntityRenderer(TwilightMoonshine.MUSHROOM_KING_TROPHY_BLOCK_ENTITY.get(), MushroomKingTrophyRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MoonRabbitModel.LAYER_LOCATION, MoonRabbitModel::createBodyLayer);
        event.registerLayerDefinition(MoonRabbitTrophyModel.LAYER_LOCATION, MoonRabbitTrophyModel::createBodyLayer);
        event.registerLayerDefinition(MushroomMonsterModel.LAYER_LOCATION, MushroomMonsterModel::createBodyLayer);
        event.registerLayerDefinition(MushroomKingModel.LAYER_LOCATION, MushroomKingModel::createBodyLayer);
        event.registerLayerDefinition(MushroomKingTrophyModel.LAYER_LOCATION, MushroomKingTrophyModel::createBodyLayer);
        // 喷火甲虫图标：复用 TF 模型定义（含 Jappa 资源包切换）
        event.registerLayerDefinition(FireBeetleIconISTER.LAYER_LOCATION, FireBeetleModel::checkForPack);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(MoonRabbitISTER.CLIENT_ITEM_EXTENSION, TwilightMoonshine.MOON_RABBIT_TROPHY.get());
        event.registerItem(MushroomKingTrophyISTER.CLIENT_ITEM_EXTENSION, TwilightMoonshine.MUSHROOM_KING_TROPHY.get());
        event.registerItem(FireBeetleIconISTER.CLIENT_ITEM_EXTENSION, TwilightMoonshine.FIRE_BEETLE_ICON.get());
    }

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        // 战利品物品图标的月亮蓝底板（ISTER 以 standalone 变体获取，
        // 不注册会回退到 missing 模型 → 黑紫色方块错误）
        event.register(ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(TwilightMoonshine.MODID, "item/moon_rabbit_trophy_back")));
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        // 药水液体颜色来自效果颜色：发光(0x94A061 黄绿)与暮色之拥(0x7BBF4C 绿)太接近，
        // 看起来像同一张贴图。这里把荧光药水覆盖成亮黄色，其余药水保持原版着色。
        event.register((stack, tintIndex) -> {
            if (tintIndex == 0) {
                PotionContents contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
                if (contents.potion()
                    .map(holder -> holder.is(TwilightMoonshine.GLOW_POTION) || holder.is(TwilightMoonshine.LONG_GLOW_POTION))
                    .orElse(false)) {
                    return FastColor.ARGB32.color(255, 255, 255, 85);
                }
                return contents.getColor();
            }
            return -1;
        }, Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION, Items.TIPPED_ARROW);
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(TwilightMoonshine.BLUE_PORTAL.get(), BluePortalParticle.Provider::new);
    }
}
