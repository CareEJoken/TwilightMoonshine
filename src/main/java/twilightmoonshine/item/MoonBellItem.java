package twilightmoonshine.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.moonlight.MoonlightState;
import twilightmoonshine.moonlight.MoonlightSyncPayload;
import twilightmoonshine.moonlight.MoonlightWorldData;

public class MoonBellItem extends Item {

    public MoonBellItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        ServerLevel serverLevel = (ServerLevel) level;

        if (!MoonlightState.isTwilightForest(serverLevel)) {
            player.sendOverlayMessage(
                Component.translatable("item.twilightmoonshine.moon_bell.wrong_dimension"));
            return InteractionResult.FAIL;
        }

        MoonlightWorldData data = MoonlightWorldData.get(serverLevel);
        boolean nowActive = !data.isActive();
        data.setActive(nowActive);
        serverLevel.environmentAttributes().invalidateTickCache();
        serverLevel.updateSkyBrightness();

        player.getCooldowns().addCooldown(stack, 20);
        player.sendOverlayMessage(Component.translatable(
            nowActive ? "item.twilightmoonshine.moon_bell.on" : "item.twilightmoonshine.moon_bell.off"));
        MoonlightSyncPayload.broadcast(serverLevel, nowActive);
        serverLevel.playSound(null, player.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 2.0F, 1.0F);
        if (player instanceof ServerPlayer serverPlayer) {
            TwilightMoonshine.MOON_BELL_USED_TRIGGER.get().trigger(serverPlayer);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
        builder.accept(Component.translatable("tooltip.twilightmoonshine.moon_bell.line1").withStyle(ChatFormatting.AQUA));
        builder.accept(Component.translatable("tooltip.twilightmoonshine.moon_bell.line2").withStyle(ChatFormatting.GRAY));
    }
}
