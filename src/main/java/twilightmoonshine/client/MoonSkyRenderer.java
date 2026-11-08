package twilightmoonshine.client;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.world.level.MoonPhase;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import twilightmoonshine.mixin.LevelRendererAccessor;
import twilightmoonshine.mixin.SkyRendererAccessor;
public final class MoonSkyRenderer {
    private MoonSkyRenderer() {}
    public static void render(RenderLevelStageEvent.AfterSky event) {
        PoseStack pose = new PoseStack();
        pose.mulPose(event.getModelViewMatrix());
        pose.mulPose(Axis.YP.rotationDegrees(-90));
        pose.mulPose(Axis.XP.rotationDegrees(180));
        var renderer = ((LevelRendererAccessor) event.getLevelRenderer()).twilightmoonshine$getSkyRenderer();
        ((SkyRendererAccessor) renderer).twilightmoonshine$renderMoon(MoonPhase.FULL_MOON, 1.0F, pose);
    }
}