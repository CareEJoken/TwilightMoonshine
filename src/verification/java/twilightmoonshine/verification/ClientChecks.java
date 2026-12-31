package twilightmoonshine.verification;

import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.RabbitRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import twilightmoonshine.TwilightMoonshine;
import twilightforest.client.model.item.AnimatedItemModel;
import twilightmoonshine.client.renderer.MoonRabbitModel;
import twilightmoonshine.client.renderer.MushroomMonsterModel;
import twilightmoonshine.client.renderer.MushroomMonsterRenderState;

/** Startup/model-baking smoke test only; enabled with -Pverify and excluded from the jar. */
@EventBusSubscriber(modid = "twilightmoonshine_verification", value = Dist.CLIENT)
public final class ClientChecks {
    private static int ticks;

    @SubscribeEvent
    public static void check(ClientTickEvent.Post event) throws Exception {
        if (++ticks != 20) return;
        var minecraft = Minecraft.getInstance();
        try {
            var manager = minecraft.getModelManager();
            // This deliberately missing ID gives us the fallback model for identity checks.
            var missing = manager.getItemModel(Identifier.parse("twilightmoonshine_verification:missing"));
            int checked = 0;
            for (var item : BuiltInRegistries.ITEM) {
                var id = BuiltInRegistries.ITEM.getKey(item);
                if (!id.getNamespace().equals(TwilightMoonshine.MODID)) continue;
                require(manager.getItemModel(id) != missing, "Missing item model: " + id);
                if (item == TwilightMoonshine.MOON_RABBIT_TROPHY.get()) {
                    require(manager.getItemModel(id) instanceof AnimatedItemModel, "Trophy model does not animate");
                }
                checked++;
            }
            var rabbitModel = new MoonRabbitModel(MoonRabbitModel.createBodyLayer().bakeRoot());
            var rabbitState = new RabbitRenderState();
            rabbitState.jumpCompletion = 0.5F;
            rabbitModel.setupAnim(rabbitState);

            var mushroomModel = new MushroomMonsterModel(MushroomMonsterModel.createBodyLayer().bakeRoot());
            var mushroomState = new MushroomMonsterRenderState();
            mushroomState.walkAnimationSpeed = 0.8F;
            mushroomState.sporeProgress = 0.5F;
            mushroomState.attackProgress = 0.4F;
            mushroomModel.setupAnim(mushroomState);

            Files.writeString(Path.of("verification-client-passed.txt"), "Client startup and " + checked + " item models passed.\n");
            TwilightMoonshine.LOGGER.info("MOONSHINE_CLIENT_VERIFICATION_PASSED: {} item models", checked);
        } finally {
            minecraft.stop();
        }
    }

    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
