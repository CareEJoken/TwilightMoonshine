package twilightmoonshine.data;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.item.SecretPageItem;
import twilightmoonshine.item.recipe.SecretRecipeLogic;

/**
 * 秘密配方的"知识"授予接口（背后是 RecipeKnowledgeData 存档）：
 * 获取渠道只发"神秘书页"实物（grantPage，不发聊天消息）；
 * 玩家右键开启神秘书页后才真正解锁（grant：发出配方材料提示 + 触发 recipe_learned 判据）。
 * 已掌握的配方不会重复授予。获取渠道见 RecipeLearningEvents 与 MoonRabbit。
 */
public final class RecipeKnowledge {

    /** 三张秘密配方的配方 ID，也就是对应产物物品的注册名（RecipeKnowledgeData 中以此存取） */
    public static final Identifier PLANT_EXTRACT =
        Identifier.fromNamespaceAndPath("twilightmoonshine", "twilight_plant_extract");
    public static final Identifier GLOW_ESSENCE =
        Identifier.fromNamespaceAndPath("twilightmoonshine", "twilight_glow_essence");
    public static final Identifier ALLOY =
        Identifier.fromNamespaceAndPath("twilightmoonshine", "twilight_alloy");

    private RecipeKnowledge() {
    }

    /** 玩家是否已掌握该配方 */
    public static boolean knows(ServerPlayer player, Identifier recipe) {
        return RecipeKnowledgeData.get(player.level().getServer()).isKnown(player.getUUID(), recipe);
    }

    /** 解锁配方（开启神秘书页时调用）：未掌握 → 材料提示（actionbar 小字幕）+ 触发判据，返回 true；已掌握 → 无操作，返回 false */
    public static boolean grant(ServerPlayer player, Identifier recipe) {
        if (!RecipeKnowledgeData.get(player.level().getServer()).grant(player.getUUID(), recipe)) {
            return false;
        }
        showRecipeMessage(player, recipe);
        TwilightMoonshine.RECIPE_LEARNED_TRIGGER.get().trigger(player, recipe);
        PacketDistributor.sendToPlayer(player, new RecipeLearnedPayload(recipe));
        return true;
    }

    /**
     * 展示配方学习提示（actionbar 小字幕，不占用聊天窗）。
     * 首次解锁（grant 里调用）与重复翻阅已掌握的神秘书页（SecretPageItem.use）用同一条同样内容。
     */
    public static void showRecipeMessage(ServerPlayer player, Identifier recipe) {
        Component separator = Component.translatable("message.twilightmoonshine.material_separator");
        Component materials = SecretRecipeLogic.secretFor(player.level(), candidatesFor(recipe)).stream()
            .map(RecipeKnowledge::itemDisplayName)
            .reduce((a, b) -> a.copy().append(separator).append(b))
            .orElse(Component.literal("?"));
        player.sendOverlayMessage(
            Component.translatable("message.twilightmoonshine.recipe_learned", itemDisplayName(recipe), materials));
    }

    /** 给予神秘书页（实物奖励，不发聊天消息）：未掌握才给；返回是否给出 */
    public static boolean grantPage(ServerPlayer player, Identifier recipe) {
        if (knows(player, recipe)) {
            return false;
        }
        ItemStack page = new ItemStack(TwilightMoonshine.SECRET_PAGE.get());
        SecretPageItem.bindRecipe(page, recipe);
        // 背包放不下时掉在玩家脚边，保证给到
        if (!player.getInventory().add(page)) {
            player.drop(page, false, Prediction.SERVER_ONLY);
        }
        return true;
    }

    /** 概率给予神秘书页（未掌握时按 chance 摇奖，摇中才给），用于喂月兔 / 吸引动物渠道 */
    public static boolean grantPageIfChance(ServerPlayer player, Identifier recipe, float chance) {
        if (knows(player, recipe) || player.getRandom().nextFloat() >= chance) {
            return false;
        }
        return grantPage(player, recipe);
    }

    /** 玩家背包（主槽位）里是否持有绑定了该配方的神秘书页 */
    public static boolean hasPage(ServerPlayer player, Identifier recipe) {
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.is(TwilightMoonshine.SECRET_PAGE.get())
                && recipe.equals(SecretPageItem.getRecipe(stack))) {
                return true;
            }
        }
        return false;
    }

    /**
     * 由生物向玩家"丢"出一张神秘书页：书页实体从 from 位置抛向玩家头顶，
     * 落地前即可拾取（拾取延迟 0）。用于拥抱日 / 荧光引路的顺承给予。
     */
    public static void tossPage(ServerLevel level, Vec3 from, ServerPlayer player, Identifier recipe) {
        ItemStack page = new ItemStack(TwilightMoonshine.SECRET_PAGE.get());
        SecretPageItem.bindRecipe(page, recipe);
        ItemEntity item = new ItemEntity(level, from.x, from.y, from.z, page);
        Vec3 dir = player.position().add(0.0, player.getEyeHeight(), 0.0).subtract(from);
        double len = dir.length();
        item.setDeltaMovement(len < 0.01 ? new Vec3(0.0, 0.35, 0.0)
            : dir.scale(0.35 / len).add(0.0, 0.35, 0.0));
        item.setPickUpDelay(0);
        level.addFreshEntity(item);
    }

    /** 该配方对应的候选材料清单（SecretRecipe 里世界种子抽签的池子），用于通知消息 */
    private static List<Identifier> candidatesFor(Identifier recipe) {
        if (recipe.equals(PLANT_EXTRACT)) {
            return SecretRecipeLogic.PLANT_EXTRACT_CANDIDATES;
        }
        if (recipe.equals(GLOW_ESSENCE)) {
            return SecretRecipeLogic.GLOW_ESSENCE_CANDIDATES;
        }
        if (recipe.equals(ALLOY)) {
            return SecretRecipeLogic.ALLOY_CANDIDATES;
        }
        return List.of();
    }

    /** 用注册表名字查询物品，取它的悬停名（未查询到则显示原始 key） */
    private static Component itemDisplayName(Identifier key) {
        Item item = BuiltInRegistries.ITEM.getValue(key);
        return item == null ? Component.literal(key.toString()) : new ItemStack(item).getHoverName();
    }
}
