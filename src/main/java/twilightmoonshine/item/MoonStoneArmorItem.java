package twilightmoonshine.item;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import twilightmoonshine.TwilightMoonshine;

public class MoonStoneArmorItem extends Item {

    public static final ResourceKey<EquipmentAsset> EQUIPMENT_ASSET = ResourceKey.create(
        EquipmentAssets.ROOT_ID,
        Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "moon_stone")
    );

    public static final ArmorMaterial MATERIAL = new ArmorMaterial(
        26,
        Maps.newEnumMap(Map.of(
            ArmorType.BOOTS, 3,
            ArmorType.LEGGINGS, 6,
            ArmorType.CHESTPLATE, 7,
            ArmorType.HELMET, 3,
            ArmorType.BODY, 9
        )),
        18,
        SoundEvents.ARMOR_EQUIP_DIAMOND,
        1.5F,
        0.0F,
        MoonStoneTools.REPAIRS_MOON_STONE_TOOLS,
        EQUIPMENT_ASSET
    );

    public MoonStoneArmorItem(ArmorType armorType, Properties properties) {
        super(properties.humanoidArmor(MATERIAL, armorType));
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
        builder.accept(Component.translatable("tooltip.twilightmoonshine.moon_stone_armor.line1").withStyle(ChatFormatting.AQUA));
        builder.accept(Component.translatable("tooltip.twilightmoonshine.moon_stone_armor.line2").withStyle(ChatFormatting.AQUA));
    }
}
