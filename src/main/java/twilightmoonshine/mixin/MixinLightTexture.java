package twilightmoonshine.mixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightmoonshine.moonlight.MoonlightState;
@Mixin(Lightmap.class)
public abstract class MixinLightTexture {
    @Inject(method = "render", at = @At("HEAD"))
    private void twilightmoonshine$brightenSky(LightmapRenderState state, CallbackInfo ci) {
        var level = Minecraft.getInstance().level;
        if (level != null && MoonlightState.isClientActive() && MoonlightState.isTwilightForest(level)) {
            state.skyFactor = Math.min(1.0F, state.skyFactor * 2.5F);
            state.needsUpdate = true;
        }
    }
}