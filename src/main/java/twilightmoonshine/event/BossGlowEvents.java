package twilightmoonshine.event;

import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import twilightmoonshine.TwilightMoonshine;

/**
 * 暮色岗哨守卫：暮色八位 Boss 中的任意一只获得发光效果时，
 * 向 16 格内最近的玩家触发 boss_glowing 判据（分段进度，每只 Boss 一段）。
 */
@EventBusSubscriber(modid = TwilightMoonshine.MODID)
public class BossGlowEvents {

    /** 岗哨守卫要覆盖的八位暮色 Boss 实体注册名 */
    private static final Set<Identifier> TWILIGHT_BOSSES = Set.of(
        Identifier.fromNamespaceAndPath("twilightforest", "naga"),
        Identifier.fromNamespaceAndPath("twilightforest", "lich"),
        Identifier.fromNamespaceAndPath("twilightforest", "minoshroom"),
        Identifier.fromNamespaceAndPath("twilightforest", "hydra"),
        Identifier.fromNamespaceAndPath("twilightforest", "alpha_yeti"),
        Identifier.fromNamespaceAndPath("twilightforest", "snow_queen"),
        Identifier.fromNamespaceAndPath("twilightforest", "knight_phantom"),
        Identifier.fromNamespaceAndPath("twilightforest", "ur_ghast"));

    /** 判据授予的检索半径（方块） */
    private static final double GIVE_RANGE = 48.0;

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        if (event.getEntity().level().isClientSide()) return;
        if (!(event.getEntity() instanceof Mob mob)) return;
        if (!event.getEffectInstance().getEffect().is(MobEffects.GLOWING)) return;
        Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if (key == null || !TWILIGHT_BOSSES.contains(key)) return;

        Entity source = event.getEffectSource();
        if (source instanceof Projectile projectile) {
            source = projectile.getOwner();
        }
        if (source instanceof ServerPlayer sourcePlayer && sourcePlayer.isAlive() && !sourcePlayer.isSpectator()) {
            TwilightMoonshine.BOSS_GLOWING_TRIGGER.get().trigger(sourcePlayer, key);
            return;
        }

        Player best = null;
        double bestSqr = GIVE_RANGE * GIVE_RANGE;
        for (Player player : mob.level().players()) {
            if (player.isSpectator() || !player.isAlive()) continue;
            double distSqr = player.distanceToSqr(mob);
            if (distSqr < bestSqr) {
                bestSqr = distSqr;
                best = player;
            }
        }
        if (best instanceof ServerPlayer serverPlayer) {
            TwilightMoonshine.BOSS_GLOWING_TRIGGER.get().trigger(serverPlayer, key);
        }
    }
}
