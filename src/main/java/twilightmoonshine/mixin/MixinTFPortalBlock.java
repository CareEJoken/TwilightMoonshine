package twilightmoonshine.mixin;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import twilightforest.block.TFPortalBlock;
import twilightmoonshine.TwilightMoonshine;

@Mixin(TFPortalBlock.class)
public class MixinTFPortalBlock {
    @ModifyArg(
        method = "animateTick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
        ),
        index = 0
    )
    private ParticleOptions twilightmoonshine$useBluePortalParticle(ParticleOptions original) {
        if (original == ParticleTypes.PORTAL) {
            return TwilightMoonshine.BLUE_PORTAL.get();
        }
        return original;
    }
}
