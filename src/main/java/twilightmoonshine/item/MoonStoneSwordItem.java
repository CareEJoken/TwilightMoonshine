package twilightmoonshine.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;

public class MoonStoneSwordItem extends SwordItem {

    public MoonStoneSwordItem(Properties properties) {
        super(MoonStoneTools.TIER, properties.attributes(SwordItem.createAttributes(MoonStoneTools.TIER, 3, -2.4F)));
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
    public void appendHoverText(ItemStack itemStack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("tooltip.twilightmoonshine.moon_stone_sword.line1").withStyle(ChatFormatting.AQUA));
        tooltipComponents.add(Component.translatable("tooltip.twilightmoonshine.moon_stone_sword.line2").withStyle(ChatFormatting.AQUA));
    }
}
