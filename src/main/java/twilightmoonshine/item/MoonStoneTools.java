package twilightmoonshine.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.Level;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.moonlight.MoonlightState;

public final class MoonStoneTools {

    public static final TagKey<Item> REPAIRS_MOON_STONE_TOOLS = TagKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "repairs_moon_stone_tools")
    );

    public static final ToolMaterial MATERIAL = new ToolMaterial(
        BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
        768,
        8.5F,
        3.0F,
        18,
        REPAIRS_MOON_STONE_TOOLS
    );

    public static float lunarBonusDamage(Entity victim, DamageSource damageSource, float bonus) {
        Level level = victim.level();
        boolean targetGlowing = victim instanceof LivingEntity living && living.hasEffect(MobEffects.GLOWING);
        boolean underMoonlight = level.isDarkOutside() || MoonlightState.isActive(level);
        return (targetGlowing || underMoonlight) ? bonus : 0.0F;
    }

    public static void applyLunarGleam(LivingEntity victim, int glowTicks) {
        if (victim.level().isClientSide()) return;
        victim.addEffect(new MobEffectInstance(MobEffects.GLOWING, glowTicks, 0, false, true, true));
        if (victim.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                ParticleTypes.END_ROD,
                victim.getX(),
                victim.getY() + victim.getBbHeight() * 0.55D,
                victim.getZ(),
                6,
                0.28D,
                0.30D,
                0.28D,
                0.03D
            );
        }
    }

    private MoonStoneTools() {}
}
