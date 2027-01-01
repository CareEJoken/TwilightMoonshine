package twilightmoonshine.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public class MoonStoneSwordItem extends Item {

    public MoonStoneSwordItem(Properties properties) {
        super(properties.sword(MoonStoneTools.MATERIAL, 3.0F, -2.4F));
    }

    @Override
    public float getAttackDamageBonus(Entity victim, float damage, DamageSource damageSource) {
        return MoonStoneTools.lunarBonusDamage(victim, damageSource, 2.0F);
    }

    @Override
    public void postHurtEnemy(ItemStack itemStack, LivingEntity mob, LivingEntity attacker) {
        super.postHurtEnemy(itemStack, mob, attacker);
        MoonStoneTools.applyLunarGleam(mob, 100);
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
        builder.accept(Component.translatable("tooltip.twilightmoonshine.moon_stone_sword.line1").withStyle(ChatFormatting.AQUA));
        builder.accept(Component.translatable("tooltip.twilightmoonshine.moon_stone_sword.line2").withStyle(ChatFormatting.AQUA));
    }
}
