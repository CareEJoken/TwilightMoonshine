package twilightmoonshine.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import twilightmoonshine.moonlight.MoonlightEnvironmentAttributes;
import twilightmoonshine.moonlight.MoonlightState;

@Mixin(ClientLevel.class)
public abstract class MixinClientLevel {

    @Shadow
    private int skyFlashTime;

    @Shadow
    private Minecraft minecraft;

    @Unique
    private EnvironmentAttributeSystem twilightmoonshine$overworldAttributes;

    @Inject(method = "environmentAttributes", at = @At("HEAD"), cancellable = true)
    private void twilightmoonshine$useOverworldAttributes(CallbackInfoReturnable<EnvironmentAttributeSystem> cir) {
        ClientLevel level = (ClientLevel) (Object) this;
        if (MoonlightState.isTwilightForest(level) && MoonlightState.isClientActive()) {
            if (this.twilightmoonshine$overworldAttributes == null) {
                Vector3fc flashColor = new Vector3f(0.8F, 0.8F, 1.0F);
                EnvironmentAttributeSystem.Builder builder = MoonlightEnvironmentAttributes.createBuilder(level);
                builder.addTimeBasedLayer(
                    EnvironmentAttributes.SKY_COLOR,
                    (skyColor, cacheTickId) -> this.twilightmoonshine$effectiveSkyFlashTime() > 0 ? ARGB.srgbLerp(0.22F, skyColor, flashColor) : skyColor
                );
                builder.addTimeBasedLayer(
                    EnvironmentAttributes.SKY_LIGHT_FACTOR,
                    (skyFactor, cacheTickId) -> this.twilightmoonshine$effectiveSkyFlashTime() > 0 ? 1.0F : skyFactor
                );
                this.twilightmoonshine$overworldAttributes = builder.build();
            }
            cir.setReturnValue(this.twilightmoonshine$overworldAttributes);
        }
    }

    @Unique
    private int twilightmoonshine$effectiveSkyFlashTime() {
        return this.minecraft.options.hideLightningFlash().get() ? 0 : this.skyFlashTime;
    }
}
