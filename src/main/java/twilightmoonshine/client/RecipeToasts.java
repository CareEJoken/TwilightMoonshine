package twilightmoonshine.client;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.RecipeToast;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;

public final class RecipeToasts {
    private RecipeToasts() {}

    public static void show(Identifier recipe) {
        var minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !BuiltInRegistries.ITEM.containsKey(recipe)) return;
        RecipeToast.addOrUpdate(minecraft.gui.toastManager(), new ShapelessCraftingRecipeDisplay(List.of(),
            new SlotDisplay.ItemSlotDisplay(BuiltInRegistries.ITEM.getValue(recipe)),
            new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)));
    }
}
