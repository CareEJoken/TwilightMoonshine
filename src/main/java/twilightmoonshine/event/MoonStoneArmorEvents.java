package twilightmoonshine.event;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.item.MoonStoneArmorItem;
import twilightmoonshine.moonlight.MoonlightState;

@EventBusSubscriber(modid = TwilightMoonshine.MODID)
public final class MoonStoneArmorEvents {

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        Level level = player.level();
        if (level.isClientSide() || player.isSpectator() || !player.isAlive()) return;
        if ((player.tickCount % 20) != 0) return;
        if (!hasFullMoonStoneArmor(player)) return;

        boolean underMoonlight = level.isNight() || MoonlightState.isActive(level);
        boolean needsVision = underMoonlight
            || MoonlightState.isTwilightForest(level)
            || level.getMaxLocalRawBrightness(player.blockPosition()) <= 7;

        if (needsVision) {
            MobEffectInstance currentVision = player.getEffect(MobEffects.NIGHT_VISION);
            if (currentVision == null || currentVision.getDuration() < 240) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, true, false, true));
            }
        }

        if (underMoonlight) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, false, true));
        }
    }

    private static boolean hasFullMoonStoneArmor(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof MoonStoneArmorItem
            && player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof MoonStoneArmorItem
            && player.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof MoonStoneArmorItem
            && player.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof MoonStoneArmorItem;
    }

    private MoonStoneArmorEvents() {}
}
