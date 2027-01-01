package twilightmoonshine.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import twilightmoonshine.moonlight.MoonlightState;

public final class MoonlightClientSync {

    private MoonlightClientSync() {
    }

    public static void apply(boolean active) {
        MoonlightState.setClientActive(active);
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level != null && MoonlightState.isTwilightForest(level)) {
            level.environmentAttributes().invalidateTickCache();
            level.updateSkyBrightness();
            if (minecraft.gameRenderer != null) {
                var camera = minecraft.gameRenderer.getMainCamera();
                camera.attributeProbe().reset();
                camera.attributeProbe().tick(level, camera.position());
            }
        }
    }
}
