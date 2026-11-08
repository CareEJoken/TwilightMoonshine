package twilightmoonshine.mixin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.world.level.MoonPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(SkyRenderer.class)
public interface SkyRendererAccessor {
    @Invoker("renderMoon")
    void twilightmoonshine$renderMoon(MoonPhase phase, float brightness, PoseStack pose);
}