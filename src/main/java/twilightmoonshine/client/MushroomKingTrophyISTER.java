package twilightmoonshine.client;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.block.MushroomKingTrophyBlock;
import twilightmoonshine.client.renderer.MushroomKingTrophyModel;
import twilightmoonshine.client.renderer.MushroomKingTrophyRenderer;

public class MushroomKingTrophyISTER extends BlockEntityWithoutLevelRenderer {
    public static final Supplier<MushroomKingTrophyISTER> INSTANCE = Suppliers.memoize(MushroomKingTrophyISTER::new);

    public static final IClientItemExtensions CLIENT_ITEM_EXTENSION = Util.make(() -> new IClientItemExtensions() {
        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return INSTANCE.get();
        }
    });

    private final ItemStack backdropStack = new ItemStack(TwilightMoonshine.MUSHROOM_KING_TROPHY.get());
    private MushroomKingTrophyModel trophy;

    private MushroomKingTrophyISTER() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        this.trophy = new MushroomKingTrophyModel(Minecraft.getInstance().getEntityModels().bakeLayer(MushroomKingTrophyModel.LAYER_LOCATION));
    }

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        this.trophy = new MushroomKingTrophyModel(Minecraft.getInstance().getEntityModels().bakeLayer(MushroomKingTrophyModel.LAYER_LOCATION));
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext camera, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof MushroomKingTrophyBlock) {
            Minecraft minecraft = Minecraft.getInstance();
            if (camera == ItemDisplayContext.GUI) {
                ModelResourceLocation back = ModelResourceLocation.standalone(
                    ResourceLocation.fromNamespaceAndPath(TwilightMoonshine.MODID, "item/moon_rabbit_trophy_back"));
                BakedModel modelBack = minecraft.getItemRenderer().getItemModelShaper().getModelManager().getModel(back);

                Lighting.setupForFlatItems();
                MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
                pose.pushPose();
                pose.translate(0.5F, 0.5F, -1.5F);
                minecraft.getItemRenderer().render(this.backdropStack, ItemDisplayContext.GUI, false, pose, bufferSource,
                    15728880, OverlayTexture.NO_OVERLAY, modelBack.applyTransform(camera, pose, false));
                pose.popPose();
                bufferSource.endBatch();
                Lighting.setupFor3DItems();

                pose.pushPose();
                pose.translate(0.5F, 0.5F, 0.5F);
                pose.mulPose(Axis.XP.rotationDegrees(30));
                pose.mulPose(Axis.YN.rotationDegrees(!minecraft.isPaused() ? ClientGameEvents.time % 360 : -45));
                pose.translate(-0.5F, -0.5F, -0.5F);
                pose.translate(0.0F, 0.14F, 0.0F);
                MushroomKingTrophyRenderer.render(null, 180.0F, this.trophy, pose, buffers, light, camera);
                pose.popPose();
            } else {
                MushroomKingTrophyRenderer.render(null, 180.0F, this.trophy, pose, buffers, light, camera);
            }
        }
    }
}
