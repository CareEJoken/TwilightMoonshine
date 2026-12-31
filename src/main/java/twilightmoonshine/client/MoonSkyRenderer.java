package twilightmoonshine.client;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.world.level.MoonPhase;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import twilightmoonshine.mixin.LevelRendererAccessor;
import twilightmoonshine.mixin.SkyRendererAccessor;
import java.util.Optional;
import java.util.OptionalDouble;
public final class MoonSkyRenderer {
    private MoonSkyRenderer() {}
    public static void render(RenderLevelStageEvent.AfterSky event) {
        PoseStack pose = new PoseStack();
        pose.mulPose(event.getModelViewMatrix());
        pose.rotate(Axis.YP.rotationDegrees(-90));
        pose.rotate(Axis.XP.rotationDegrees(180));
        var renderer = ((LevelRendererAccessor) event.getLevelRenderer()).twilightmoonshine$getSkyRenderer();
        var accessor = (SkyRendererAccessor) renderer;
        RenderTarget renderTarget = accessor.twilightmoonshine$getRenderTarget();
        GpuTextureView colorView = renderTarget.getColorTextureView();
        GpuTextureView depthView = renderTarget.getDepthTextureView();
        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                () -> "TwilightMoonshine Moon", colorView, Optional.empty(), depthView, OptionalDouble.empty())) {
            RenderSystem.bindDefaultUniforms(renderPass);
            accessor.twilightmoonshine$renderMoon(renderPass, MoonPhase.FULL_MOON, 1.0F, pose);
        }
    }
}
