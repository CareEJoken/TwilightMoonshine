package twilightmoonshine;

import com.mojang.logging.LogUtils;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;
import twilightmoonshine.advancement.BossGlowingTrigger;
import twilightmoonshine.advancement.EmbraceProximityTrigger;
import twilightmoonshine.advancement.RecipeLearnedTrigger;
import twilightmoonshine.block.MoonRabbitTrophyBlock;
import twilightmoonshine.block.MoonRabbitTrophyWallBlock;
import twilightmoonshine.block.entity.MoonRabbitTrophyBlockEntity;
import twilightmoonshine.block.MushroomKingBossSpawnerBlock;
import twilightmoonshine.block.MushroomKingTrophyBlock;
import twilightmoonshine.block.MushroomKingTrophyWallBlock;
import twilightmoonshine.block.entity.MushroomKingBossSpawnerBlockEntity;
import twilightmoonshine.block.entity.MushroomKingTrophyBlockEntity;
import twilightmoonshine.config.Config;
import twilightmoonshine.effect.TwilightEmbraceEffect;
import twilightmoonshine.entity.MoonRabbit;
import twilightmoonshine.entity.MushroomKing;
import twilightmoonshine.entity.MushroomMonster;
import twilightmoonshine.item.MoonStoneArmorItem;
import twilightmoonshine.item.MoonStoneAxeItem;
import twilightmoonshine.item.MoonStoneSwordItem;
import twilightmoonshine.item.MoonStoneTools;
import twilightmoonshine.item.MoonshineItem;
import twilightmoonshine.item.MoonBellItem;
import twilightmoonshine.item.SecretPageItem;
import twilightmoonshine.item.recipe.PotionArrowRecipe;
import twilightmoonshine.item.recipe.SecretRecipe;
import twilightmoonshine.structure.ProceduralQuestIslandPiece;
import twilightmoonshine.structure.QuestIslandPiece;
import twilightmoonshine.structure.QuestIslandStructure;
import twilightmoonshine.structure.TwilightVillageDecorPiece;
import twilightmoonshine.structure.TwilightVillagePiece;
import twilightmoonshine.structure.TwilightVillageRoadPiece;
import twilightmoonshine.structure.TwilightVillageStructure;

@Mod(TwilightMoonshine.MODID)
public class TwilightMoonshine {

    public static final String MODID = "twilightmoonshine";
    public static final Logger LOGGER = LogUtils.getLogger();

    // --- Map decorations ---
    public static final DeferredRegister<MapDecorationType> MAP_DECORATIONS =
        DeferredRegister.create(BuiltInRegistries.MAP_DECORATION_TYPE, MODID);

    public static final DeferredHolder<MapDecorationType, MapDecorationType> MUSHROOM_TOWER =
        MAP_DECORATIONS.register("mushroom_tower", () -> new MapDecorationType(
            Identifier.fromNamespaceAndPath(MODID, "mushroom_tower"),
            true, -1, false, true
        ));

    public static final DeferredHolder<MapDecorationType, MapDecorationType> TWILIGHT_VILLAGE =
        MAP_DECORATIONS.register("twilight_village", () -> new MapDecorationType(
            Identifier.fromNamespaceAndPath(MODID, "twilight_village"),
            true, -1, false, true
        ));

    public static final DeferredHolder<MapDecorationType, MapDecorationType> QUEST_ISLAND =
        MAP_DECORATIONS.register("quest_island", () -> new MapDecorationType(
            Identifier.fromNamespaceAndPath(MODID, "quest_island"),
            true, -1, false, true
        ));

    // --- Structure types ---
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
        DeferredRegister.create(Registries.STRUCTURE_TYPE, MODID);

    public static final DeferredHolder<StructureType<?>, StructureType<QuestIslandStructure>> QUEST_ISLAND_TYPE =
        STRUCTURE_TYPES.register("quest_island", () -> () -> QuestIslandStructure.CODEC);

    public static final DeferredHolder<StructureType<?>, StructureType<TwilightVillageStructure>> TWILIGHT_VILLAGE_TYPE =
        STRUCTURE_TYPES.register("twilight_village", () -> () -> TwilightVillageStructure.CODEC);

    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECE_TYPES =
        DeferredRegister.create(Registries.STRUCTURE_PIECE, MODID);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> QUEST_ISLAND_PIECE =
        STRUCTURE_PIECE_TYPES.register("quest_island_piece", () -> ProceduralQuestIslandPiece::new);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> TWILIGHT_VILLAGE_PIECE =
        STRUCTURE_PIECE_TYPES.register("twilight_village_piece", () -> TwilightVillagePiece::new);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> TWILIGHT_VILLAGE_ROAD_PIECE =
        STRUCTURE_PIECE_TYPES.register("twilight_village_road_piece", () -> TwilightVillageRoadPiece::new);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> TWILIGHT_VILLAGE_DECOR_PIECE =
        STRUCTURE_PIECE_TYPES.register("twilight_village_decor_piece", () -> TwilightVillageDecorPiece::new);

    // --- Villager types ---
    public static final DeferredRegister<VillagerType> VILLAGER_TYPES =
        DeferredRegister.create(Registries.VILLAGER_TYPE, MODID);

    public static final ResourceKey<VillagerType> TWILIGHT_VILLAGER_TYPE_KEY =
        ResourceKey.create(Registries.VILLAGER_TYPE, Identifier.fromNamespaceAndPath(MODID, "twilight"));

    public static final DeferredHolder<VillagerType, VillagerType> TWILIGHT_VILLAGER_TYPE =
        VILLAGER_TYPES.register("twilight", VillagerType::new);

    // --- Entity types ---
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
        DeferredRegister.create(Registries.ENTITY_TYPE, MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<MoonRabbit>> MOON_RABBIT =
        ENTITY_TYPES.register("moon_rabbit", () -> EntityType.Builder
            .of(MoonRabbit::new, MobCategory.CREATURE)
            .sized(0.8F, 1.0F)
            .clientTrackingRange(8)
            .build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "moon_rabbit"))));

    public static final DeferredHolder<EntityType<?>, EntityType<MushroomMonster>> MUSHROOM_MONSTER =
        ENTITY_TYPES.register("mushroom_monster", () -> EntityType.Builder
            .of(MushroomMonster::new, MobCategory.MONSTER)
            .sized(0.95F, 1.35F)
            .clientTrackingRange(8)
            .build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "mushroom_monster"))));

    public static final DeferredHolder<EntityType<?>, EntityType<MushroomKing>> MUSHROOM_KING =
        ENTITY_TYPES.register("mushroom_king", () -> EntityType.Builder
            .of(MushroomKing::new, MobCategory.MONSTER)
            .sized(1.85F, 2.85F)
            .clientTrackingRange(10)
            .build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "mushroom_king"))));

    // --- Blocks ---
    public static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(Registries.BLOCK, MODID);

    public static final DeferredHolder<Block, MoonRabbitTrophyBlock> MOON_RABBIT_TROPHY_BLOCK =
        BLOCKS.register("moon_rabbit_trophy", () -> new MoonRabbitTrophyBlock(blockProperties("moon_rabbit_trophy").instabreak().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    public static final DeferredHolder<Block, MoonRabbitTrophyWallBlock> MOON_RABBIT_WALL_TROPHY_BLOCK =
        BLOCKS.register("moon_rabbit_wall_trophy", () -> new MoonRabbitTrophyWallBlock(blockProperties("moon_rabbit_wall_trophy").instabreak().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    public static final DeferredHolder<Block, MushroomKingTrophyBlock> MUSHROOM_KING_TROPHY_BLOCK =
        BLOCKS.register("mushroom_king_trophy", () -> new MushroomKingTrophyBlock(blockProperties("mushroom_king_trophy").instabreak().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    public static final DeferredHolder<Block, MushroomKingTrophyWallBlock> MUSHROOM_KING_WALL_TROPHY_BLOCK =
        BLOCKS.register("mushroom_king_wall_trophy", () -> new MushroomKingTrophyWallBlock(blockProperties("mushroom_king_wall_trophy").instabreak().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    public static final DeferredHolder<Block, MushroomKingBossSpawnerBlock> MUSHROOM_KING_BOSS_SPAWNER =
        BLOCKS.register("mushroom_king_boss_spawner", () -> new MushroomKingBossSpawnerBlock(blockProperties("mushroom_king_boss_spawner")
            .strength(-1.0F, 3600000.0F)
            .noOcclusion()
            .noLootTable()));

    // --- Moon stone brick family（4 个月石砖合成一格的建筑方块，材质为暖白色版本）---
    public static final DeferredHolder<Block, Block> MOON_STONE =
        BLOCKS.register("moon_stone", () -> new Block(blockProperties("moon_stone")
            .strength(1.5F, 6.0F)
            .requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, StairBlock> MOON_STONE_STAIRS =
        BLOCKS.register("moon_stone_stairs", () -> new StairBlock(MOON_STONE.get().defaultBlockState(),
            blockProperties("moon_stone_stairs")
                .strength(1.5F, 6.0F).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, SlabBlock> MOON_STONE_SLAB =
        BLOCKS.register("moon_stone_slab", () -> new SlabBlock(blockProperties("moon_stone_slab")
            .strength(1.5F, 6.0F).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, WallBlock> MOON_STONE_WALL =
        BLOCKS.register("moon_stone_wall", () -> new WallBlock(blockProperties("moon_stone_wall")
            .strength(1.5F, 6.0F).requiresCorrectToolForDrops()));

    // --- Natural Moon Stone family（天然月石原石系列，与月石砖块配套）---
    public static final DeferredHolder<Block, Block> MOON_ROCK =
        BLOCKS.register("moon_rock", () -> new Block(blockProperties("moon_rock")
            .strength(1.5F, 6.0F)
            .requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, StairBlock> MOON_ROCK_STAIRS =
        BLOCKS.register("moon_rock_stairs", () -> new StairBlock(MOON_ROCK.get().defaultBlockState(),
            blockProperties("moon_rock_stairs")
                .strength(1.5F, 6.0F).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, SlabBlock> MOON_ROCK_SLAB =
        BLOCKS.register("moon_rock_slab", () -> new SlabBlock(blockProperties("moon_rock_slab")
            .strength(1.5F, 6.0F).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, WallBlock> MOON_ROCK_WALL =
        BLOCKS.register("moon_rock_wall", () -> new WallBlock(blockProperties("moon_rock_wall")
            .strength(1.5F, 6.0F).requiresCorrectToolForDrops()));

    // --- Block entities ---
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MoonRabbitTrophyBlockEntity>> MOON_RABBIT_TROPHY_BLOCK_ENTITY =
        BLOCK_ENTITIES.register("moon_rabbit_trophy", () -> new BlockEntityType<>(MoonRabbitTrophyBlockEntity::new, java.util.Set.of(MOON_RABBIT_TROPHY_BLOCK.get(), MOON_RABBIT_WALL_TROPHY_BLOCK.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MushroomKingTrophyBlockEntity>> MUSHROOM_KING_TROPHY_BLOCK_ENTITY =
        BLOCK_ENTITIES.register("mushroom_king_trophy", () -> new BlockEntityType<>(MushroomKingTrophyBlockEntity::new, java.util.Set.of(MUSHROOM_KING_TROPHY_BLOCK.get(), MUSHROOM_KING_WALL_TROPHY_BLOCK.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MushroomKingBossSpawnerBlockEntity>> MUSHROOM_KING_BOSS_SPAWNER_BLOCK_ENTITY =
        BLOCK_ENTITIES.register("mushroom_king_boss_spawner", () -> new BlockEntityType<>(MushroomKingBossSpawnerBlockEntity::new, java.util.Set.of(MUSHROOM_KING_BOSS_SPAWNER.get())));

    // --- Items ---
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(Registries.ITEM, MODID);

    public static final DeferredHolder<Item, Item> MOON_STONE_SHARD =
        ITEMS.register("moon_stone_shard", () -> new Item(itemProperties("moon_stone_shard")));

    public static final DeferredHolder<Item, Item> GLOW_ESSENCE =
        ITEMS.register("twilight_glow_essence", () -> new Item(itemProperties("twilight_glow_essence")));

    public static final DeferredHolder<Item, Item> TWILIGHT_PLANT_EXTRACT =
        ITEMS.register("twilight_plant_extract", () -> new Item(itemProperties("twilight_plant_extract")));

    public static final DeferredHolder<Item, Item> MOON_BELL =
        ITEMS.register("moon_bell", () -> new MoonBellItem(itemProperties("moon_bell").stacksTo(1).rarity(Rarity.RARE)));

    // 月光私酿：饮后 8 分钟抗火+水肺+夜视；由月兔用三种药水交换获得
    public static final DeferredHolder<Item, MoonshineItem> MOONSHINE =
        ITEMS.register("moonshine", () -> new MoonshineItem(itemProperties("moonshine").stacksTo(16).rarity(Rarity.UNCOMMON).component(net.minecraft.core.component.DataComponents.CONSUMABLE, net.minecraft.world.item.component.Consumables.DEFAULT_DRINK)));

    // 暮色合金粉末：经秘密配方系统合成（配方通过神秘书页/诱怪等渠道解锁；材质为占位图，后续替换）
    public static final DeferredHolder<Item, Item> TWILIGHT_ALLOY =
        ITEMS.register("twilight_alloy", () -> new Item(itemProperties("twilight_alloy")));

    // 神秘书页：秘密配方渠道的实物奖励（月兔喷嚏 / 吸引动物 / 荧光引路），
    // 右键翻开后不消耗并解锁一张配方，之后成为对应配方的"配方卡"（绑定配方存在 custom_data，见 SecretPageItem）
    public static final DeferredHolder<Item, SecretPageItem> SECRET_PAGE =
        ITEMS.register("secret_page", () -> new SecretPageItem(itemProperties("secret_page").stacksTo(16)));

    // 喷火甲虫图标物品：仅用作"夕阳甲虫乐队"进度图标，ISTER 渲染 TF 喷火甲虫 3D 模型
    public static final DeferredHolder<Item, Item> FIRE_BEETLE_ICON =
        ITEMS.register("fire_beetle_icon", () -> new Item(itemProperties("fire_beetle_icon")));

    public static final DeferredHolder<Item, StandingAndWallBlockItem> MOON_RABBIT_TROPHY =
        ITEMS.register("moon_rabbit_trophy", () -> new StandingAndWallBlockItem(
            MOON_RABBIT_TROPHY_BLOCK.get(), MOON_RABBIT_WALL_TROPHY_BLOCK.get(),
            Direction.DOWN, blockItemProperties("moon_rabbit_trophy").rarity(Rarity.UNCOMMON).component(net.minecraft.core.component.DataComponents.EQUIPPABLE, net.minecraft.world.item.equipment.Equippable.builder(net.minecraft.world.entity.EquipmentSlot.HEAD).build())));

    public static final DeferredHolder<Item, StandingAndWallBlockItem> MUSHROOM_KING_TROPHY =
        ITEMS.register("mushroom_king_trophy", () -> new StandingAndWallBlockItem(
            MUSHROOM_KING_TROPHY_BLOCK.get(), MUSHROOM_KING_WALL_TROPHY_BLOCK.get(),
            Direction.DOWN, blockItemProperties("mushroom_king_trophy").rarity(Rarity.RARE).component(net.minecraft.core.component.DataComponents.EQUIPPABLE, net.minecraft.world.item.equipment.Equippable.builder(net.minecraft.world.entity.EquipmentSlot.HEAD).build())));

    public static final DeferredHolder<Item, BlockItem> MUSHROOM_KING_BOSS_SPAWNER_ITEM =
        ITEMS.register("mushroom_king_boss_spawner", () -> new BlockItem(
            MUSHROOM_KING_BOSS_SPAWNER.get(), blockItemProperties("mushroom_king_boss_spawner").rarity(Rarity.EPIC)));

    // --- Moon stone family items ---
    public static final DeferredHolder<Item, BlockItem> MOON_STONE_ITEM =
        ITEMS.register("moon_stone", () -> new BlockItem(MOON_STONE.get(), blockItemProperties("moon_stone")));

    public static final DeferredHolder<Item, BlockItem> MOON_STONE_STAIRS_ITEM =
        ITEMS.register("moon_stone_stairs", () -> new BlockItem(MOON_STONE_STAIRS.get(), blockItemProperties("moon_stone_stairs")));

    public static final DeferredHolder<Item, BlockItem> MOON_STONE_SLAB_ITEM =
        ITEMS.register("moon_stone_slab", () -> new BlockItem(MOON_STONE_SLAB.get(), blockItemProperties("moon_stone_slab")));

    public static final DeferredHolder<Item, BlockItem> MOON_STONE_WALL_ITEM =
        ITEMS.register("moon_stone_wall", () -> new BlockItem(MOON_STONE_WALL.get(), blockItemProperties("moon_stone_wall")));

    public static final DeferredHolder<Item, BlockItem> MOON_ROCK_ITEM =
        ITEMS.register("moon_rock", () -> new BlockItem(MOON_ROCK.get(), blockItemProperties("moon_rock")));

    public static final DeferredHolder<Item, BlockItem> MOON_ROCK_STAIRS_ITEM =
        ITEMS.register("moon_rock_stairs", () -> new BlockItem(MOON_ROCK_STAIRS.get(), blockItemProperties("moon_rock_stairs")));

    public static final DeferredHolder<Item, BlockItem> MOON_ROCK_SLAB_ITEM =
        ITEMS.register("moon_rock_slab", () -> new BlockItem(MOON_ROCK_SLAB.get(), blockItemProperties("moon_rock_slab")));

    public static final DeferredHolder<Item, BlockItem> MOON_ROCK_WALL_ITEM =
        ITEMS.register("moon_rock_wall", () -> new BlockItem(MOON_ROCK_WALL.get(), blockItemProperties("moon_rock_wall")));

    // 月石碎片堆：9 个碎片压缩合成（参考 TF 装甲碎片堆），烧炼成月石砖
    public static final DeferredHolder<Item, Item> MOON_STONE_SHARD_PILE =
        ITEMS.register("moon_stone_shard_pile", () -> new Item(itemProperties("moon_stone_shard_pile")));

    // 月石砖：月石碎片堆烧炼而成（参考 TF 骑士锭），4 个合成一格月石砖块
    public static final DeferredHolder<Item, Item> MOON_STONE_BRICK =
        ITEMS.register("moon_stone_brick", () -> new Item(itemProperties("moon_stone_brick")));

    // --- Moon stone weapons & tools（月石武器与工具，使用月石砖/月石锭合成）---
    public static final DeferredHolder<Item, MoonStoneSwordItem> MOON_STONE_SWORD =
        ITEMS.register("moon_stone_sword", () -> new MoonStoneSwordItem(itemProperties("moon_stone_sword").rarity(Rarity.UNCOMMON)));

    public static final DeferredHolder<Item, Item> MOON_STONE_PICKAXE =
        ITEMS.register("moon_stone_pickaxe", () -> new Item(itemProperties("moon_stone_pickaxe").rarity(Rarity.UNCOMMON).pickaxe(MoonStoneTools.MATERIAL, 1.0F, -2.8F)));

    public static final DeferredHolder<Item, MoonStoneAxeItem> MOON_STONE_AXE =
        ITEMS.register("moon_stone_axe", () -> new MoonStoneAxeItem(itemProperties("moon_stone_axe").rarity(Rarity.UNCOMMON)));

    public static final DeferredHolder<Item, ShovelItem> MOON_STONE_SHOVEL =
        ITEMS.register("moon_stone_shovel", () -> new ShovelItem(MoonStoneTools.MATERIAL, 1.5F, -3.0F, itemProperties("moon_stone_shovel").rarity(Rarity.UNCOMMON)));

    public static final DeferredHolder<Item, HoeItem> MOON_STONE_HOE =
        ITEMS.register("moon_stone_hoe", () -> new HoeItem(MoonStoneTools.MATERIAL, -3.0F, 0.0F, itemProperties("moon_stone_hoe").rarity(Rarity.UNCOMMON)));

    // --- Moon stone armor（月石盔甲四件套，使用月石砖/月石锭合成）---
    public static final DeferredHolder<Item, MoonStoneArmorItem> MOON_STONE_HELMET =
        ITEMS.register("moon_stone_helmet", () -> new MoonStoneArmorItem(ArmorType.HELMET, itemProperties("moon_stone_helmet").rarity(Rarity.UNCOMMON)));

    public static final DeferredHolder<Item, MoonStoneArmorItem> MOON_STONE_CHESTPLATE =
        ITEMS.register("moon_stone_chestplate", () -> new MoonStoneArmorItem(ArmorType.CHESTPLATE, itemProperties("moon_stone_chestplate").rarity(Rarity.UNCOMMON)));

    public static final DeferredHolder<Item, MoonStoneArmorItem> MOON_STONE_LEGGINGS =
        ITEMS.register("moon_stone_leggings", () -> new MoonStoneArmorItem(ArmorType.LEGGINGS, itemProperties("moon_stone_leggings").rarity(Rarity.UNCOMMON)));

    public static final DeferredHolder<Item, MoonStoneArmorItem> MOON_STONE_BOOTS =
        ITEMS.register("moon_stone_boots", () -> new MoonStoneArmorItem(ArmorType.BOOTS, itemProperties("moon_stone_boots").rarity(Rarity.UNCOMMON)));

    // --- Spawn eggs ---
    public static final DeferredRegister<Item> SPAWN_EGGS =
        DeferredRegister.create(Registries.ITEM, MODID);

    public static final DeferredHolder<Item, SpawnEggItem> MOON_RABBIT_SPAWN_EGG =
        SPAWN_EGGS.register("moon_rabbit_spawn_egg", () -> new SpawnEggItem(
            itemProperties("moon_rabbit_spawn_egg").spawnEgg(MOON_RABBIT.value())));

    public static final DeferredHolder<Item, SpawnEggItem> MUSHROOM_MONSTER_SPAWN_EGG =
        SPAWN_EGGS.register("mushroom_monster_spawn_egg", () -> new SpawnEggItem(
            itemProperties("mushroom_monster_spawn_egg").spawnEgg(MUSHROOM_MONSTER.value())));

    public static final DeferredHolder<Item, SpawnEggItem> MUSHROOM_KING_SPAWN_EGG =
        SPAWN_EGGS.register("mushroom_king_spawn_egg", () -> new SpawnEggItem(
            itemProperties("mushroom_king_spawn_egg").spawnEgg(MUSHROOM_KING.value())));

    // --- Mob effects ---
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
        DeferredRegister.create(Registries.MOB_EFFECT, MODID);

    // 暮色之拥：期间暮色森林友好生物跟随、敌对生物友好（行为见 TwilightEmbraceEvents）
    public static final DeferredHolder<MobEffect, MobEffect> TWILIGHT_EMBRACE =
        MOB_EFFECTS.register("twilight_embrace", () -> new TwilightEmbraceEffect(MobEffectCategory.BENEFICIAL, 0x7BBF4C));

    // --- Potions ---
    public static final DeferredRegister<Potion> POTIONS =
        DeferredRegister.create(Registries.POTION, MODID);

    // 抗性药水：粗制的药水或微微发亮的药水 + 暮色合金粉末酿造
    public static final DeferredHolder<Potion, Potion> RESISTANCE_POTION =
        POTIONS.register("resistance", () -> new Potion("resistance",
            new MobEffectInstance(MobEffects.RESISTANCE, 3600)));

    public static final DeferredHolder<Potion, Potion> LONG_RESISTANCE_POTION =
        POTIONS.register("long_resistance", () -> new Potion("long_resistance",
            new MobEffectInstance(MobEffects.RESISTANCE, 9600)));

    public static final DeferredHolder<Potion, Potion> STRONG_RESISTANCE_POTION =
        POTIONS.register("strong_resistance", () -> new Potion("strong_resistance",
            new MobEffectInstance(MobEffects.RESISTANCE, 1800, 1)));

    // 微微发亮的药水 — 无效果基底，类似平凡的药水
    public static final DeferredHolder<Potion, Potion> FAINTLY_GLOWING_POTION =
        POTIONS.register("faintly_glowing", () -> new Potion("faintly_glowing"));

    // 荧光药水 — 发光效果（无加强版）
    public static final DeferredHolder<Potion, Potion> GLOW_POTION =
        POTIONS.register("glow", () -> new Potion("glow",
            new MobEffectInstance(MobEffects.GLOWING, 3600)));

    public static final DeferredHolder<Potion, Potion> LONG_GLOW_POTION =
        POTIONS.register("long_glow", () -> new Potion("long_glow",
            new MobEffectInstance(MobEffects.GLOWING, 9600)));

    // 暮色药水 — 暮色之拥效果，只有一个等级（无加强版）
    public static final DeferredHolder<Potion, Potion> TWILIGHT_POTION =
        POTIONS.register("twilight", () -> new Potion("twilight",
            new MobEffectInstance(TWILIGHT_EMBRACE, 3600)));

    public static final DeferredHolder<Potion, Potion> LONG_TWILIGHT_POTION =
        POTIONS.register("long_twilight", () -> new Potion("long_twilight",
            new MobEffectInstance(TWILIGHT_EMBRACE, 9600)));

    // --- Recipe serializers ---
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, MODID);

    // 药水 + 8 箭 → 8 特殊箭（光灵箭 / 暮色之箭）
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PotionArrowRecipe>> POTION_ARROW_SERIALIZER =
        RECIPE_SERIALIZERS.register("potion_arrow", () -> new RecipeSerializer<>(PotionArrowRecipe.Serializer.CODEC, PotionArrowRecipe.Serializer.STREAM_CODEC));

    // 秘密材料配方：JSON 给 5 个候选材料，按世界种子抽 3 个（详见 SecretRecipe），
    // 用于暮色植物萃取液 / 暮色荧光精华 / 暮色合金粉末的工作台合成
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SecretRecipe>> SECRET_RECIPE_SERIALIZER =
        RECIPE_SERIALIZERS.register("secret", () -> new RecipeSerializer<>(SecretRecipe.Serializer.CODEC, SecretRecipe.Serializer.STREAM_CODEC));

    // --- Creative tab ---
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MOONSHINE_TAB =
        CREATIVE_TABS.register("moonshine", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.twilightmoonshine"))
            .icon(() -> new ItemStack(MOON_RABBIT_TROPHY.get()))
            .build());

    // --- Advancement triggers（进度判据触发器，条件检测见 EmbraceAdvancementEvents）---
    public static final DeferredRegister<CriterionTrigger<?>> CRITERION_TRIGGERS =
        DeferredRegister.create(Registries.TRIGGER_TYPE, MODID);

    // 拥抱日：暮色之拥效果下，周围 1 格内聚集 10 只暮色森林被动生物
    public static final DeferredHolder<CriterionTrigger<?>, EmbraceProximityTrigger> EMBRACE_HUG_TRIGGER =
        CRITERION_TRIGGERS.register("embrace_hug", EmbraceProximityTrigger::new);

    // 夕阳甲虫乐队：周围 4 格内同时存在黏液甲虫、喷火甲虫、巨钳甲虫 + 6 格内唱机（无需暮色之拥）
    public static final DeferredHolder<CriterionTrigger<?>, EmbraceProximityTrigger> EMBRACE_BEETLES_TRIGGER =
        CRITERION_TRIGGERS.register("embrace_beetles", EmbraceProximityTrigger::new);

    // 学会秘密配方：玩家获得某张配方时触发（判据 conditions.recipes 列出配方 ID = 产物物品注册名），
    // 由 RecipeKnowledge.grant 触发，用于引诱式获取渠道的进度（手手相传 / 荧光引路）
    public static final DeferredHolder<CriterionTrigger<?>, RecipeLearnedTrigger> RECIPE_LEARNED_TRIGGER =
        CRITERION_TRIGGERS.register("recipe_learned", RecipeLearnedTrigger::new);

    // 跺跺脚！：喂食月兔把它变大（MoonRabbit.mobInteract 喂到任意新等级时触发）
    public static final DeferredHolder<CriterionTrigger<?>, EmbraceProximityTrigger> MOON_RABBIT_INFLATE_TRIGGER =
        CRITERION_TRIGGERS.register("moon_rabbit_inflate", EmbraceProximityTrigger::new);

    public static final DeferredHolder<CriterionTrigger<?>, EmbraceProximityTrigger> MOON_BELL_USED_TRIGGER =
        CRITERION_TRIGGERS.register("moon_bell_used", EmbraceProximityTrigger::new);

    // 光之川：发光状态下靠近迷雾狼/游魂 4 格内（RecipeLearningEvents.checkAlloyFromLuredMobs 纯靠近判据）
    public static final DeferredHolder<CriterionTrigger<?>, EmbraceProximityTrigger> LURE_APPROACH_TRIGGER =
        CRITERION_TRIGGERS.register("lure_approach", EmbraceProximityTrigger::new);

    // 暮色岗哨守卫：某只暮色 Boss 获得发光效果（BossGlowEvents；判据 conditions.boss = Boss 实体注册名）
    public static final DeferredHolder<CriterionTrigger<?>, BossGlowingTrigger> BOSS_GLOWING_TRIGGER =
        CRITERION_TRIGGERS.register("boss_glowing", BossGlowingTrigger::new);

    // 手手相传：向月兔交付暮色/荧光/抗性三种独特药水完成兑换（MoonRabbit.acceptTradePotion）
    public static final DeferredHolder<CriterionTrigger<?>, EmbraceProximityTrigger> POTION_TRADE_COMPLETE_TRIGGER =
        CRITERION_TRIGGERS.register("potion_trade_complete", EmbraceProximityTrigger::new);

    // --- Sounds（字幕显示"月兔：XXX"）---
    public static final DeferredRegister<SoundEvent> SOUNDS =
        DeferredRegister.create(Registries.SOUND_EVENT, MODID);

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
        DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BLUE_PORTAL =
        PARTICLE_TYPES.register("blue_portal", () -> new SimpleParticleType(false));

    public static final DeferredHolder<SoundEvent, SoundEvent> MOON_RABBIT_AMBIENT =
        SOUNDS.register("moon_rabbit.ambient", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "moon_rabbit.ambient")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MOON_RABBIT_HURT =
        SOUNDS.register("moon_rabbit.hurt", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "moon_rabbit.hurt")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MOON_RABBIT_DEATH =
        SOUNDS.register("moon_rabbit.death", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "moon_rabbit.death")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MOON_RABBIT_JUMP =
        SOUNDS.register("moon_rabbit.jump", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "moon_rabbit.jump")));

    // 喷嚏前兆：复用原版熊猫吸气音频（准备打喷嚏阶段播放）
    public static final DeferredHolder<SoundEvent, SoundEvent> MOON_RABBIT_PRE_SNEEZE =
        SOUNDS.register("moon_rabbit.pre_sneeze", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "moon_rabbit.pre_sneeze")));

    // 打喷嚏：复用原版熊猫打喷嚏音频，仅在喷出物品时播放，字幕显示"月兔：打喷嚏"
    public static final DeferredHolder<SoundEvent, SoundEvent> MOON_RABBIT_SNEEZE =
        SOUNDS.register("moon_rabbit.sneeze", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "moon_rabbit.sneeze")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSHROOM_KING_AMBIENT =
        SOUNDS.register("mushroom_king.ambient", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "mushroom_king.ambient")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSHROOM_KING_HURT =
        SOUNDS.register("mushroom_king.hurt", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "mushroom_king.hurt")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSHROOM_KING_DEATH =
        SOUNDS.register("mushroom_king.death", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "mushroom_king.death")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSHROOM_KING_SPORE_NOVA =
        SOUNDS.register("mushroom_king.spore_nova", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "mushroom_king.spore_nova")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSHROOM_KING_SUMMON =
        SOUNDS.register("mushroom_king.summon", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "mushroom_king.summon")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSHROOM_KING_ATTACK =
        SOUNDS.register("mushroom_king.attack", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "mushroom_king.attack")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSHROOM_MONSTER_AMBIENT =
        SOUNDS.register("mushroom_monster.ambient", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "mushroom_monster.ambient")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSHROOM_MONSTER_HURT =
        SOUNDS.register("mushroom_monster.hurt", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "mushroom_monster.hurt")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSHROOM_MONSTER_DEATH =
        SOUNDS.register("mushroom_monster.death", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "mushroom_monster.death")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSHROOM_MONSTER_STEP =
        SOUNDS.register("mushroom_monster.step", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "mushroom_monster.step")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSHROOM_MONSTER_SPORE =
        SOUNDS.register("mushroom_monster.spore", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "mushroom_monster.spore")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSHROOM_MONSTER_ATTACK =
        SOUNDS.register("mushroom_monster.attack", () -> SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath(MODID, "mushroom_monster.attack")));

    private static Item.Properties itemProperties(String id) {
        return new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath(MODID, id)));
    }

    private static Item.Properties blockItemProperties(String id) {
        return itemProperties(id).useBlockDescriptionPrefix();
    }

    private static BlockBehaviour.Properties blockProperties(String id) {
        return BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath(MODID, id)));
    }
    public TwilightMoonshine(IEventBus modEventBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        MAP_DECORATIONS.register(modEventBus);
        STRUCTURE_TYPES.register(modEventBus);
        STRUCTURE_PIECE_TYPES.register(modEventBus);
        VILLAGER_TYPES.register(modEventBus);
        ENTITY_TYPES.register(modEventBus);
        BLOCKS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        ITEMS.register(modEventBus);
        SPAWN_EGGS.register(modEventBus);
        POTIONS.register(modEventBus);
        MOB_EFFECTS.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        CRITERION_TRIGGERS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        SOUNDS.register(modEventBus);
        PARTICLE_TYPES.register(modEventBus);
    }
}
