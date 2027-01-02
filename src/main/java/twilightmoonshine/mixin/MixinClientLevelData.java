package twilightmoonshine.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.LevelHeightAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import twilightmoonshine.moonlight.MoonlightState;

@Mixin(ClientLevel.ClientLevelData.class)
public abstract class MixinClientLevelData {

    @Inject(method = "getHorizonHeight", at = @At("HEAD"), cancellable = true)
    private void twilightmoonshine$adjustTwilightHorizonHeight(LevelHeightAccessor level, CallbackInfoReturnable<Double> cir) {
        if (level instanceof ClientLevel clientLevel
            && MoonlightState.isTwilightForest(clientLevel)
            && MoonlightState.isClientActive()) {
            cir.setReturnValue((double) level.getMinBuildHeight());
        }
    }
}
