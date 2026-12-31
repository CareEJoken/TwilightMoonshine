package twilightmoonshine.client;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import twilightmoonshine.TwilightMoonshine;
public record MoonshinePotionTint() implements ItemTintSource {
    public static final MapCodec<MoonshinePotionTint> CODEC = MapCodec.unit(new MoonshinePotionTint());
    @Override public int calculate(ItemStack stack, ClientLevel level, LivingEntity entity) {
        var contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        var potion = contents.potion();
        if (potion.map(p -> p.is(TwilightMoonshine.GLOW_POTION.getKey()) || p.is(TwilightMoonshine.LONG_GLOW_POTION.getKey())).orElse(false)) {
            return 0xFFFFFF55;
        }
        if (potion.map(p -> p.is(TwilightMoonshine.FAINTLY_GLOWING_POTION.getKey())).orElse(false)) {
            return 0xFFE6F0B8;
        }
        return 0xFF000000 | contents.getColor();
    }
    @Override public MapCodec<MoonshinePotionTint> type() { return CODEC; }
}
