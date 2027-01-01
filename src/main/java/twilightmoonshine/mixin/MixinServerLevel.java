package twilightmoonshine.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import twilightmoonshine.moonlight.MoonlightEnvironmentAttributes;
import twilightmoonshine.moonlight.MoonlightState;

@Mixin(ServerLevel.class)
public abstract class MixinServerLevel {

    @Unique
    private EnvironmentAttributeSystem twilightmoonshine$overworldAttributes;

    @Inject(method = "environmentAttributes", at = @At("HEAD"), cancellable = true)
    private void twilightmoonshine$useOverworldAttributes(CallbackInfoReturnable<EnvironmentAttributeSystem> cir) {
        ServerLevel level = (ServerLevel) (Object) this;
        if (MoonlightState.isTwilightForest(level) && MoonlightState.isActive(level)) {
            if (this.twilightmoonshine$overworldAttributes == null) {
                this.twilightmoonshine$overworldAttributes = MoonlightEnvironmentAttributes.createBuilder(level).build();
            }
            cir.setReturnValue(this.twilightmoonshine$overworldAttributes);
        }
    }
}
