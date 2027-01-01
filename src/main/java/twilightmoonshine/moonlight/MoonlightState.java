package twilightmoonshine.moonlight;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public final class MoonlightState {

    private static final ResourceKey<Level> TF_DIMENSION = ResourceKey.create(Registries.DIMENSION,
        Identifier.fromNamespaceAndPath("twilightforest", "twilight_forest"));

    private static boolean clientActive;

    private MoonlightState() {
    }

    public static boolean isTwilightForest(Level level) {
        return level.dimension() == TF_DIMENSION;
    }

    public static boolean isClientActive() {
        return clientActive;
    }

    public static void setClientActive(boolean active) {
        MoonlightState.clientActive = active;
    }

    /** 该世界是否处于"月光"状态（客户端读标志，服务端读存档数据） */
    public static boolean isActive(Level level) {
        if (level.isClientSide()) {
            return clientActive;
        }
        if (level instanceof ServerLevel serverLevel) {
            return MoonlightWorldData.get(serverLevel).isActive();
        }
        return false;
    }
}
