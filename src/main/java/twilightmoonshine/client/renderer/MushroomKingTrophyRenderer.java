package twilightmoonshine.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import twilightmoonshine.block.MushroomKingTrophyBlock;
import twilightmoonshine.block.MushroomKingTrophyWallBlock;
import twilightmoonshine.block.entity.MushroomKingTrophyBlockEntity;

public class MushroomKingTrophyRenderer implements BlockEntityRenderer<MushroomKingTrophyBlockEntity> {

    private final MushroomKingTrophyModel model;

    public MushroomKingTrophyRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new MushroomKingTrophyModel(context.getModelSet().bakeLayer(MushroomKingTrophyModel.LAYER_LOCATION));
    }

    @Override
    public void render(MushroomKingTrophyBlockEntity entity, float partialTicks, PoseStack stack, MultiBufferSource buffer, int light, int overlay) {
        BlockState blockstate = entity.getBlockState();
        boolean wall = blockstate.getBlock() instanceof MushroomKingTrophyWallBlock;
        Direction direction = wall ? blockstate.getValue(MushroomKingTrophyWallBlock.FACING) : null;
        float rotation = 22.5F * (wall ? (2 + direction.get2DDataValue()) * 4 : blockstate.getValue(MushroomKingTrophyBlock.ROTATION));
        render(direction, rotation, this.model, stack, buffer, light, ItemDisplayContext.NONE);
    }

    public static void render(@Nullable Direction direction, float y, MushroomKingTrophyModel model, PoseStack stack, MultiBufferSource buffer, int light, ItemDisplayContext context) {
        stack.pushPose();
        if (direction == null) {
            stack.translate(0.5D, 0.0D, 0.5D);
        } else {
            stack.translate(0.5F - direction.getStepX() * 0.249F, 0.25D, 0.5F - direction.getStepZ() * 0.249F);
        }
        stack.scale(-1.0F, -1.0F, 1.0F);
        model.setupRotationsForTrophy(0.0F, y, 0.0F, 0.0F);
        model.renderTrophy(stack, buffer, light, OverlayTexture.NO_OVERLAY, -1, context);
        stack.popPose();
    }
}
