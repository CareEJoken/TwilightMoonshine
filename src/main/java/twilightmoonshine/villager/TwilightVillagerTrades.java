package twilightmoonshine.villager;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFItems;
import twilightforest.init.TFMapDecorations;
import twilightmoonshine.TwilightMoonshine;

import java.util.Optional;

public final class TwilightVillagerTrades {

    private static final TagKey<Structure> TAG_QUEST_ISLAND = TagKey.create(
        Registries.STRUCTURE,
        Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "on_quest_island_maps")
    );
    private static final TagKey<Structure> TAG_LARGE_HOLLOW_HILL = TagKey.create(
        Registries.STRUCTURE,
        Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "on_large_hollow_hill_maps")
    );
    private static final TagKey<Structure> TAG_MUSHROOM_TOWER = TagKey.create(
        Registries.STRUCTURE,
        Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "on_mushroom_tower_maps")
    );

    private TwilightVillagerTrades() {}

    private static boolean isTwilightVillager(Villager villager) {
        return villager.getVillagerData().type().is(TwilightMoonshine.TWILIGHT_VILLAGER_TYPE_KEY);
    }

    public static boolean tryReplaceLevelTrades(Villager villager, ServerLevel level) {
        if (!isTwilightVillager(villager)) {
            return false;
        }
        VillagerData data = villager.getVillagerData();
        ResourceKey<VillagerProfession> profKey = data.profession().unwrapKey().orElse(null);
        if (profKey == null) {
            return false;
        }
        int tradeLevel = data.level();
        MerchantOffers offers = villager.getOffers();
        RandomSource random = villager.getRandom();

        if (profKey.equals(VillagerProfession.CARTOGRAPHER)) {
            addCartographerTrades(level, villager, offers, tradeLevel, random);
            return true;
        }
        if (profKey.equals(VillagerProfession.BUTCHER)) {
            addButcherTrades(offers, tradeLevel, random);
            return true;
        }
        return false;
    }

    public static void appendLevelTrades(Villager villager, ServerLevel level) {
        if (!isTwilightVillager(villager)) {
            return;
        }
        VillagerData data = villager.getVillagerData();
        ResourceKey<VillagerProfession> profKey = data.profession().unwrapKey().orElse(null);
        if (profKey == null) {
            return;
        }
        int tradeLevel = data.level();
        MerchantOffers offers = villager.getOffers();
        RandomSource random = villager.getRandom();

        if (profKey.equals(VillagerProfession.FARMER)) {
            addFarmerTrades(offers, tradeLevel, random);
        } else if (profKey.equals(VillagerProfession.CLERIC)) {
            addClericTrades(offers, tradeLevel);
        } else if (profKey.equals(VillagerProfession.LIBRARIAN)) {
            addLibrarianTrades(offers, tradeLevel);
        } else if (profKey.equals(VillagerProfession.MASON)) {
            addMasonTrades(offers, tradeLevel, random);
        } else if (profKey.equals(VillagerProfession.ARMORER)) {
            addArmorerTrades(level, offers, tradeLevel, random);
        } else if (profKey.equals(VillagerProfession.WEAPONSMITH)) {
            addWeaponsmithTrades(level, offers, tradeLevel, random);
        } else if (profKey.equals(VillagerProfession.TOOLSMITH)) {
            addToolsmithTrades(level, offers, tradeLevel, random);
        } else if (profKey.equals(VillagerProfession.FLETCHER)) {
            addFletcherTrades(offers, tradeLevel);
        } else if (profKey.equals(VillagerProfession.SHEPHERD)) {
            addShepherdTrades(offers, tradeLevel);
        } else if (profKey.equals(VillagerProfession.LEATHERWORKER)) {
            addLeatherworkerTrades(offers, tradeLevel, random);
        } else if (profKey.equals(VillagerProfession.FISHERMAN)) {
            addFishermanTrades(offers, tradeLevel, random);
        }
    }

    private static void addCartographerTrades(ServerLevel level, Villager villager, MerchantOffers offers, int tradeLevel, RandomSource random) {
        switch (tradeLevel) {
            case 1 -> {
                offers.add(buy(Items.PAPER, 24, 1, 16, 2));
                offers.add(buy(TFItems.RAVEN_FEATHER.get(), 2, 1, 12, 2));
                offers.add(sell(6, TFItems.MAGIC_MAP.get(), 1, 12, 2));
            }
            case 2 -> {
                offers.add(buy(Items.GLASS_PANE, 11, 1, 16, 10));
                offers.add(createExplorerMapOffer(
                    level,
                    villager.blockPosition(),
                    10,
                    TAG_LARGE_HOLLOW_HILL,
                    TFMapDecorations.LARGE_HOLLOW_HILL,
                    "item.twilightmoonshine.map.large_hollow_hill",
                    10
                ));
            }
            case 3 -> {
                offers.add(buy(Items.COMPASS, 1, 1, 12, 20));
                offers.add(createExplorerMapOffer(
                    level,
                    villager.blockPosition(),
                    12,
                    TAG_QUEST_ISLAND,
                    TwilightMoonshine.QUEST_ISLAND,
                    "item.twilightmoonshine.map.quest_island",
                    15
                ));
            }
            case 4 -> {
                offers.add(createExplorerMapOffer(
                    level,
                    villager.blockPosition(),
                    15,
                    TAG_MUSHROOM_TOWER,
                    TwilightMoonshine.MUSHROOM_TOWER,
                    "item.twilightmoonshine.map.mushroom_tower",
                    20
                ));
                offers.add(sell(3, TFItems.FIREFLY_JAR.get(), 1, 12, 15));
            }
            case 5 -> {
                if (random.nextBoolean()) {
                    offers.add(sell(18, TFItems.MAZE_MAP.get(), 1, 6, 30));
                } else {
                    offers.add(sell(24, TFItems.ORE_MAP.get(), 1, 4, 30));
                }
                offers.add(sell(8, TFItems.MAGIC_MAP_FOCUS.get(), 1, 8, 25));
            }
            default -> {}
        }
    }

    private static void addButcherTrades(MerchantOffers offers, int tradeLevel, RandomSource random) {
        switch (tradeLevel) {
            case 1 -> {
                offers.add(buy(TFItems.RAW_VENISON.get(), 10, 1, 16, 2));
                offers.add(buy(Items.PORKCHOP, 7, 1, 16, 2));
            }
            case 2 -> {
                offers.add(buy(Items.COAL, 15, 1, 16, 2));
                offers.add(sell(1, TFItems.COOKED_VENISON.get(), 5, 16, 5));
                offers.add(sell(2, TFItems.VENISON_JERKY.get(), 4, 12, 5));
            }
            case 3 -> {
                offers.add(buy(TFItems.RAW_MEEF.get(), 8, 1, 16, 20));
                offers.add(sell(3, TFItems.MEEF_JERKY.get(), 4, 12, 10));
            }
            case 4 -> {
                Item[] berries = {
                    TFItems.RASPBERRY.get(),
                    TFItems.BLUEBERRY.get(),
                    TFItems.BLACKBERRY.get(),
                    TFItems.DUSKBERRY.get()
                };
                offers.add(buy(berries[random.nextInt(berries.length)], 10, 1, 12, 30));
                offers.add(sell(2, TFItems.BERRY_MEDLEY.get(), 2, 12, 15));
            }
            case 5 -> offers.add(sell(5, TFItems.MEEF_STROGANOFF.get(), 1, 12, 30));
            default -> {}
        }
    }

    private static void addFarmerTrades(MerchantOffers offers, int tradeLevel, RandomSource random) {
        switch (tradeLevel) {
            case 1 -> {
                Item berry = random.nextBoolean() ? TFItems.RASPBERRY.get() : TFItems.BLUEBERRY.get();
                offers.add(buy(berry, 16, 1, 16, 2));
            }
            case 2 -> {
                Item berry = random.nextBoolean() ? TFItems.BLACKBERRY.get() : TFItems.DUSKBERRY.get();
                offers.add(buy(berry, 16, 1, 16, 5));
                offers.add(sell(2, TFItems.TORCHBERRIES.get(), 6, 12, 5));
            }
            case 3 -> offers.add(sell(2, TFBlocks.MUSHGLOOM.get(), 4, 12, 10));
            case 4 -> offers.add(sell(3, TFItems.MAZE_WAFER.get(), 6, 12, 15));
            case 5 -> offers.add(sell(10, TFItems.EXPERIMENT_115.get(), 1, 4, 30));
            default -> {}
        }
    }

    private static void addClericTrades(MerchantOffers offers, int tradeLevel) {
        switch (tradeLevel) {
            case 1 -> offers.add(buy(TFItems.LIVEROOT.get(), 10, 1, 16, 2));
            case 2 -> {
                offers.add(buy(TFBlocks.FIREFLY.get(), 6, 1, 12, 10));
                offers.add(sell(3, TFItems.FIREFLY_JAR.get(), 1, 12, 5));
            }
            case 3 -> offers.add(sell(7, TwilightMoonshine.MOON_STONE_SHARD.get(), 2, 8, 10));
            case 4 -> offers.add(sell(10, TFItems.TRANSFORMATION_POWDER.get(), 2, 6, 15));
            case 5 -> offers.add(sell(28, TFItems.CHARM_OF_LIFE_1.get(), 1, 3, 30));
            default -> {}
        }
    }

    private static void addLibrarianTrades(MerchantOffers offers, int tradeLevel) {
        switch (tradeLevel) {
            case 1 -> offers.add(sell(8, TFBlocks.CANOPY_BOOKSHELF.get(), 1, 12, 2));
            case 2 -> offers.add(sell(3, TFItems.FIREFLY_JAR.get(), 1, 12, 5));
            case 4 -> offers.add(sell(16, TwilightMoonshine.SECRET_PAGE.get(), 1, 3, 20));
            default -> {}
        }
    }

    private static void addMasonTrades(MerchantOffers offers, int tradeLevel, RandomSource random) {
        switch (tradeLevel) {
            case 1 -> offers.add(sell(1, TwilightMoonshine.MOON_ROCK_ITEM.get(), 4, 16, 2));
            case 2 -> offers.add(sell(1, TwilightMoonshine.MOON_STONE_ITEM.get(), 4, 16, 5));
            case 3 -> offers.add(sell(1, TFBlocks.UNDERBRICK.get(), 4, 16, 10));
            case 4 -> offers.add(sell(2, TFBlocks.ETCHED_NAGASTONE.get(), 4, 12, 15));
            case 5 -> {
                if (random.nextBoolean()) {
                    offers.add(sell(4, TFBlocks.AURORA_BLOCK.get(), 2, 12, 30));
                } else {
                    offers.add(sell(2, TFBlocks.CASTLE_BRICK.get(), 4, 12, 30));
                }
            }
            default -> {}
        }
    }

    private static void addArmorerTrades(ServerLevel level, MerchantOffers offers, int tradeLevel, RandomSource random) {
        switch (tradeLevel) {
            case 1 -> offers.add(buy(TFItems.RAW_IRONWOOD.get(), 4, 1, 12, 2));
            case 2 -> {
                offers.add(buy(TFItems.IRONWOOD_INGOT.get(), 3, 1, 12, 10));
                Item piece = random.nextBoolean() ? TFItems.IRONWOOD_HELMET.get() : TFItems.IRONWOOD_BOOTS.get();
                offers.add(sell(9, piece, 1, 6, 5));
            }
            case 3 -> {
                Item piece = random.nextBoolean() ? TFItems.IRONWOOD_CHESTPLATE.get() : TFItems.IRONWOOD_LEGGINGS.get();
                offers.add(sell(13, piece, 1, 6, 10));
            }
            case 4 -> {
                Item[] arctic = {
                    TFItems.ARCTIC_HELMET.get(),
                    TFItems.ARCTIC_CHESTPLATE.get(),
                    TFItems.ARCTIC_LEGGINGS.get(),
                    TFItems.ARCTIC_BOOTS.get()
                };
                offers.add(sell(12, arctic[random.nextInt(arctic.length)], 1, 4, 15));
            }
            case 5 -> {
                Item[] moonArmor = {
                    TwilightMoonshine.MOON_STONE_HELMET.get(),
                    TwilightMoonshine.MOON_STONE_CHESTPLATE.get(),
                    TwilightMoonshine.MOON_STONE_LEGGINGS.get(),
                    TwilightMoonshine.MOON_STONE_BOOTS.get()
                };
                ItemStack result = new ItemStack(moonArmor[random.nextInt(moonArmor.length)]);
                int enchantLevel = 8 + random.nextInt(9);
                ItemStack enchanted = EnchantmentHelper.enchantItem(random, result, enchantLevel, level.registryAccess(), Optional.empty());
                offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, 24), enchanted, 3, 30, 0.2F));
            }
            default -> {}
        }
    }

    private static void addWeaponsmithTrades(ServerLevel level, MerchantOffers offers, int tradeLevel, RandomSource random) {
        switch (tradeLevel) {
            case 1 -> offers.add(buy(TFItems.IRONWOOD_INGOT.get(), 3, 1, 12, 2));
            case 2 -> {
                Item weapon = random.nextBoolean() ? TFItems.IRONWOOD_SWORD.get() : TFItems.IRONWOOD_AXE.get();
                offers.add(sell(10, weapon, 1, 6, 5));
            }
            case 3 -> {
                offers.add(buy(TFItems.STEELEAF_INGOT.get(), 3, 1, 12, 20));
                Item weapon = random.nextBoolean() ? TFItems.STEELEAF_SWORD.get() : TFItems.STEELEAF_AXE.get();
                offers.add(sell(14, weapon, 1, 6, 10));
            }
            case 4 -> offers.add(buy(TwilightMoonshine.MOON_STONE_BRICK.get(), 4, 1, 12, 25));
            case 5 -> {
                Item weapon = random.nextBoolean()
                    ? TwilightMoonshine.MOON_STONE_SWORD.get()
                    : TwilightMoonshine.MOON_STONE_AXE.get();
                int enchantLevel = 8 + random.nextInt(11);
                ItemStack enchanted = EnchantmentHelper.enchantItem(random, new ItemStack(weapon), enchantLevel, level.registryAccess(), Optional.empty());
                offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, 24), enchanted, 3, 30, 0.2F));
            }
            default -> {}
        }
    }

    private static void addToolsmithTrades(ServerLevel level, MerchantOffers offers, int tradeLevel, RandomSource random) {
        switch (tradeLevel) {
            case 1 -> offers.add(buy(TFItems.LIVEROOT.get(), 10, 1, 16, 2));
            case 2 -> {
                offers.add(buy(TFItems.IRONWOOD_INGOT.get(), 3, 1, 12, 10));
                Item[] tools = {
                    TFItems.IRONWOOD_PICKAXE.get(),
                    TFItems.IRONWOOD_SHOVEL.get(),
                    TFItems.IRONWOOD_AXE.get(),
                    TFItems.IRONWOOD_HOE.get()
                };
                offers.add(sell(9, tools[random.nextInt(tools.length)], 1, 6, 5));
            }
            case 3 -> {
                Item[] tools = {
                    TFItems.STEELEAF_PICKAXE.get(),
                    TFItems.STEELEAF_SHOVEL.get(),
                    TFItems.STEELEAF_AXE.get()
                };
                offers.add(sell(13, tools[random.nextInt(tools.length)], 1, 6, 10));
            }
            case 4 -> {
                Item[] moonTools = {
                    TwilightMoonshine.MOON_STONE_PICKAXE.get(),
                    TwilightMoonshine.MOON_STONE_SHOVEL.get(),
                    TwilightMoonshine.MOON_STONE_AXE.get()
                };
                int enchantLevel = 8 + random.nextInt(9);
                ItemStack enchanted = EnchantmentHelper.enchantItem(
                    random,
                    new ItemStack(moonTools[random.nextInt(moonTools.length)]),
                    enchantLevel,
                    level.registryAccess(),
                    Optional.empty()
                );
                offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, 18), enchanted, 3, 20, 0.2F));
            }
            case 5 -> offers.add(sell(26, TFItems.ORE_MAGNET.get(), 1, 3, 30));
            default -> {}
        }
    }

    private static void addFletcherTrades(MerchantOffers offers, int tradeLevel) {
        switch (tradeLevel) {
            case 1 -> offers.add(buy(TFItems.RAVEN_FEATHER.get(), 2, 1, 12, 2));
            case 2 -> offers.add(sell(2, TFItems.TORCHBERRIES.get(), 6, 12, 5));
            case 3 -> offers.add(new MerchantOffer(
                new ItemCost(Items.EMERALD, 3),
                Optional.of(new ItemCost(Items.ARROW, 5)),
                new ItemStack(Items.SPECTRAL_ARROW, 5),
                12, 10, 0.05F
            ));
            case 4 -> {
                ItemStack tipped = PotionContents.createItemStack(Items.TIPPED_ARROW, TwilightMoonshine.TWILIGHT_POTION);
                tipped.setCount(5);
                offers.add(new MerchantOffer(
                    new ItemCost(Items.EMERALD, 4),
                    Optional.of(new ItemCost(Items.ARROW, 5)),
                    tipped,
                    12, 15, 0.05F
                ));
            }
            case 5 -> offers.add(sell(20, TFItems.PEACOCK_FEATHER_FAN.get(), 1, 3, 30));
            default -> {}
        }
    }

    private static void addShepherdTrades(MerchantOffers offers, int tradeLevel) {
        switch (tradeLevel) {
            case 4 -> offers.add(sell(6, TFItems.ARCTIC_FUR.get(), 2, 12, 15));
            case 5 -> offers.add(sell(10, TFBlocks.ARCTIC_FUR_BLOCK.get(), 1, 8, 30));
            default -> {}
        }
    }

    private static void addLeatherworkerTrades(MerchantOffers offers, int tradeLevel, RandomSource random) {
        switch (tradeLevel) {
            case 2 -> offers.add(buy(TFItems.ARCTIC_FUR.get(), 4, 1, 12, 10));
            case 3 -> {
                Item[] arctic = {
                    TFItems.ARCTIC_HELMET.get(),
                    TFItems.ARCTIC_CHESTPLATE.get(),
                    TFItems.ARCTIC_LEGGINGS.get(),
                    TFItems.ARCTIC_BOOTS.get()
                };
                offers.add(sell(11, arctic[random.nextInt(arctic.length)], 1, 6, 10));
            }
            case 5 -> offers.add(sell(28, TFItems.CHARM_OF_KEEPING_1.get(), 1, 3, 30));
            default -> {}
        }
    }

    private static void addFishermanTrades(MerchantOffers offers, int tradeLevel, RandomSource random) {
        switch (tradeLevel) {
            case 2 -> {
                Item[] boats = {
                    TFItems.TWILIGHT_OAK_BOAT.get(),
                    TFItems.CANOPY_BOAT.get(),
                    TFItems.MANGROVE_BOAT.get()
                };
                offers.add(sell(4, boats[random.nextInt(boats.length)], 1, 12, 5));
            }
            case 5 -> offers.add(sell(24, TFItems.MOONWORM_QUEEN.get(), 1, 3, 30));
            default -> {}
        }
    }

    private static MerchantOffer createExplorerMapOffer(ServerLevel level, BlockPos origin, int emeraldCost,
                                                        TagKey<Structure> targetTag,
                                                        Holder<MapDecorationType> decoration,
                                                        String translationKey, int xp) {
        BlockPos target = level.findNearestMapStructure(targetTag, origin, 100, true);
        if (target == null) {
            target = level.findNearestMapStructure(targetTag, origin, 100, false);
        }
        if (target == null) {
            return sell(emeraldCost, TFItems.MAGIC_MAP.get(), 1, 8, xp);
        }
        ItemStack map = MapItem.create(level, target.getX(), target.getZ(), (byte) 2, true, true);
        MapItem.renderBiomePreviewMap(level, map);
        MapItemSavedData.addTargetDecoration(map, target, "+", decoration);
        map.set(DataComponents.ITEM_NAME, Component.translatable(translationKey));
        return new MerchantOffer(
            new ItemCost(Items.EMERALD, emeraldCost),
            Optional.of(new ItemCost(Items.COMPASS, 1)),
            map,
            12,
            xp,
            0.2F
        );
    }

    private static MerchantOffer buy(ItemLike item, int count, int emeralds, int maxUses, int xp) {
        return new MerchantOffer(
            new ItemCost(item, count),
            new ItemStack(Items.EMERALD, emeralds),
            maxUses,
            xp,
            0.05F
        );
    }

    private static MerchantOffer sell(int emeralds, ItemLike item, int count, int maxUses, int xp) {
        return new MerchantOffer(
            new ItemCost(Items.EMERALD, emeralds),
            new ItemStack(item, count),
            maxUses,
            xp,
            0.05F
        );
    }
}
