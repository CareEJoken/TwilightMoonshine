package twilightmoonshine.data;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.core.UUIDUtil;

/**
 * 玩家"已掌握的秘密配方"知识存档（存在主世界维度，随存档保存）：
 * 每个玩家是一组配方 ID（twilightmoonshine:twilight_plant_extract 等）。
 * 授予入口见 RecipeKnowledge.grant；授予时会触发 recipe_learned 进度判据。
 */
public final class RecipeKnowledgeData extends SavedData {

    private static final SavedDataType<RecipeKnowledgeData> TYPE = new SavedDataType<>(
        Identifier.fromNamespaceAndPath("twilightmoonshine", "recipe_knowledge"), RecipeKnowledgeData::new,
        CompoundTag.CODEC.xmap(tag -> load(tag, null), data -> data.save(new CompoundTag(), null)));

    /** 已掌握配方的玩家（键 = 玩家 UUID → 已掌握配方 ID 集合） */
    private final Map<UUID, Set<Identifier>> known = new HashMap<>();

    private RecipeKnowledgeData() {
    }

    public static RecipeKnowledgeData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public static RecipeKnowledgeData load(CompoundTag tag, HolderLookup.Provider provider) {
        RecipeKnowledgeData data = new RecipeKnowledgeData();
        for (Tag entry : tag.getListOrEmpty("players")) {
            CompoundTag playerTag = (CompoundTag) entry;
            Set<Identifier> recipes = new HashSet<>();
            for (Tag recipe : playerTag.getListOrEmpty("recipes")) {
                recipe.asString().map(Identifier::tryParse).ifPresent(recipes::add);
            }
            playerTag.read("uuid", UUIDUtil.CODEC).ifPresent(uuid -> data.known.put(uuid, recipes));
        }
        return data;
    }

    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        ListTag players = new ListTag();
        this.known.forEach((uuid, recipes) -> {
            CompoundTag playerTag = new CompoundTag();
            playerTag.store("uuid", UUIDUtil.CODEC, uuid);
            ListTag list = new ListTag();
            for (Identifier recipe : recipes) {
                list.add(StringTag.valueOf(recipe.toString()));
            }
            playerTag.put("recipes", list);
            players.add(playerTag);
        });
        tag.put("players", players);
        return tag;
    }

    public boolean isKnown(UUID playerId, Identifier recipe) {
        return this.known.getOrDefault(playerId, Set.of()).contains(recipe);
    }

    /** 登记玩家掌握某配方；已掌握则返回 false（调用方就不会重复给予） */
    public boolean grant(UUID playerId, Identifier recipe) {
        Set<Identifier> recipes = this.known.computeIfAbsent(playerId, k -> new HashSet<>());
        if (!recipes.add(recipe)) {
            return false;
        }
        this.setDirty();
        return true;
    }
}
