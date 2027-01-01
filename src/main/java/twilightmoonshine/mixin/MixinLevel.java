package twilightmoonshine.mixin;

import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import twilightmoonshine.moonlight.MoonlightState;

@Mixin(Level.class)
public abstract class MixinLevel {

    @Shadow
    private int skyDarken;

    @Shadow
    public abstract long getOverworldClockTime();

    @Inject(method = "isBrightOutside", at = @At("HEAD"), cancellable = true)
    private void twilightmoonshine$isBrightOutside(CallbackInfoReturnable<Boolean> cir) {
        Level level = (Level) (Object) this;
        if (MoonlightState.isTwilightForest(level) && MoonlightState.isActive(level)) {
            cir.setReturnValue(this.skyDarken < 4);
        }
    }

    @Inject(method = "isDarkOutside", at = @At("HEAD"), cancellable = true)
    private void twilightmoonshine$isDarkOutside(CallbackInfoReturnable<Boolean> cir) {
        Level level = (Level) (Object) this;
        if (MoonlightState.isTwilightForest(level) && MoonlightState.isActive(level)) {
            cir.setReturnValue(this.skyDarken >= 4);
        }
    }

    @Inject(method = "getDefaultClockTime", at = @At("HEAD"), cancellable = true)
    private void twilightmoonshine$getDefaultClockTime(CallbackInfoReturnable<Long> cir) {
        Level level = (Level) (Object) this;
        if (MoonlightState.isTwilightForest(level) && MoonlightState.isActive(level)) {
            cir.setReturnValue(this.getOverworldClockTime());
        }
    }
}
