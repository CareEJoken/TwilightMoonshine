package twilightmoonshine.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class MoonStoneAxeItem extends AxeItem {

    public MoonStoneAxeItem(Properties properties) {
        super(MoonStoneTools.TIER, properties.attributes(AxeItem.createAttributes(MoonStoneTools.TIER, 5.5F, -3.0F)));
    }

    @Override
    public float getAttackDamageBonus(Entity victim, float damage, DamageSource damageSource) {
        return MoonStoneTools.lunarBonusDamage(victim, damageSource, 1.5F);
    }

    @Override
    public void postHurtEnemy(ItemStack itemStack, LivingEntity mob, LivingEntity attacker) {
        super.postHurtEnemy(itemStack, mob, attacker);
        MoonStoneTools.applyLunarGleam(mob, 60);
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("tooltip.twilightmoonshine.moon_stone_axe.line1").withStyle(ChatFormatting.AQUA));
        tooltipComponents.add(Component.translatable("tooltip.twilightmoonshine.moon_stone_axe.line2").withStyle(ChatFormatting.AQUA));
    }
}
