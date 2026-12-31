package twilightmoonshine.verification;

import com.mojang.authlib.GameProfile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.Stats;
import net.minecraft.stats.Stat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import twilightforest.world.components.structures.mushroomtower.MushroomTowerMainComponent;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.data.RecipeKnowledge;
import twilightmoonshine.data.RecipeKnowledgeData;
import twilightmoonshine.entity.MushroomMonster;
import twilightmoonshine.item.SecretPageItem;
import twilightmoonshine.item.recipe.PotionArrowRecipe;
import twilightmoonshine.item.recipe.SecretRecipe;
import twilightmoonshine.item.recipe.SecretRecipeLogic;
import twilightmoonshine.moonlight.MoonlightWorldData;
import twilightmoonshine.structure.ProceduralQuestIslandPiece;

@Mod("twilightmoonshine_verification")
@EventBusSubscriber(modid = "twilightmoonshine_verification")
public final class IntegrationChecks {
    private static int ticks;

    @SubscribeEvent
    public static void prepare(ServerStartedEvent event) {
        event.getServer().overworld().setChunkForced(0, 0, true);
    }

    @SubscribeEvent
    public static void check(ServerTickEvent.Post event) throws Exception {
        if (++ticks != 40) return;
        try {
            var level = event.getServer().overworld();
            var player = new CountingPlayer(level);
            var rabbit = TwilightMoonshine.MOON_RABBIT.get().create(level, EntitySpawnReason.COMMAND);
            require(rabbit != null, "Moon rabbit creation failed");
            rabbit.snapTo(8, 80, 8);
            require(level.addFreshEntity(rabbit), "Moon rabbit spawn failed");

            var mushroomMonster = TwilightMoonshine.MUSHROOM_MONSTER.get().create(level, EntitySpawnReason.COMMAND);
            require(mushroomMonster != null, "Mushroom monster creation failed");
            mushroomMonster.setVariant(MushroomMonster.VARIANT_MUSHGLOOM);
            mushroomMonster.snapTo(10, 80, 10);
            require(level.addFreshEntity(mushroomMonster), "Mushroom monster spawn failed");
            var monsterProblems = new ProblemReporter.Collector();
            var monsterOut = TagValueOutput.createWithContext(monsterProblems, level.registryAccess());
            mushroomMonster.addAdditionalSaveData(monsterOut);
            var restoredMonster = TwilightMoonshine.MUSHROOM_MONSTER.get().create(level, EntitySpawnReason.LOAD);
            require(restoredMonster != null, "Mushroom monster reload creation failed");
            restoredMonster.readAdditionalSaveData(TagValueInput.create(monsterProblems, level.registryAccess(), monsterOut.buildResult()));
            require(monsterProblems.isEmpty() && restoredMonster.getVariant() == MushroomMonster.VARIANT_MUSHGLOOM,
                "Mushroom monster save/load failed");

            var lootRegistry = event.getServer().reloadableRegistries();
            for (String tablePath : List.of(
                "entities/mushroom_monster",
                "chests/mushroom_tower_common",
                "chests/mushroom_tower_library",
                "chests/mushroom_tower_treasure")) {
                var key = net.minecraft.resources.ResourceKey.create(
                    Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, tablePath));
                require(lootRegistry.getLootTable(key) != net.minecraft.world.level.storage.loot.LootTable.EMPTY,
                    "Missing or invalid loot table: " + tablePath);
            }

            var page = new ItemStack(TwilightMoonshine.SECRET_PAGE.get());
            SecretPageItem.bindRecipe(page, RecipeKnowledge.PLANT_EXTRACT);
            require(RecipeKnowledge.PLANT_EXTRACT.equals(SecretPageItem.getRecipe(page)), "Secret page binding failed");
            var knowledge = RecipeKnowledgeData.get(event.getServer());
            UUID playerId = UUID.randomUUID();
            require(knowledge.grant(playerId, RecipeKnowledge.PLANT_EXTRACT), "Recipe knowledge grant failed");
            require(knowledge.isKnown(playerId, RecipeKnowledge.PLANT_EXTRACT), "Recipe knowledge not retained");
            require(RecipeKnowledgeData.load(knowledge.save(new CompoundTag(), level.registryAccess()), level.registryAccess())
                .isKnown(playerId, RecipeKnowledge.PLANT_EXTRACT), "Recipe knowledge save/load failed");
            var moonlight = MoonlightWorldData.get(level);
            moonlight.setActive(true);
            require(moonlight.isActive(), "Moonlight saved data failed");
            require(MoonlightWorldData.load(moonlight.save(new CompoundTag(), level.registryAccess()), level.registryAccess())
                .isActive(), "Moonlight save/load failed");
            moonlight.setActive(false);

            for (var potion : List.of(TwilightMoonshine.TWILIGHT_POTION, TwilightMoonshine.GLOW_POTION, TwilightMoonshine.RESISTANCE_POTION)) {
                player.setItemInHand(InteractionHand.MAIN_HAND, PotionContents.createItemStack(Items.POTION, potion));
                rabbit.mobInteract(player, InteractionHand.MAIN_HAND);
            }
            require(player.getInventory().contains(new ItemStack(TwilightMoonshine.MOONSHINE.get())), "Potion trade did not grant moonshine");
            require(player.getInventory().contains(new ItemStack(TwilightMoonshine.MOON_RABBIT_TROPHY.get())), "First potion trade did not grant trophy");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BREAD, 10));
            float originalWidth = rabbit.getBbWidth();
            rabbit.mobInteract(player, InteractionHand.MAIN_HAND);
            require(rabbit.getInflateLevel() > 0 && rabbit.getAgeScale() > 1 && rabbit.getBbWidth() > originalWidth,
                "Feeding does not inflate rabbit");

            var problems = new ProblemReporter.Collector();
            var output = TagValueOutput.createWithContext(problems, level.registryAccess());
            rabbit.addAdditionalSaveData(output);
            var restored = TwilightMoonshine.MOON_RABBIT.get().create(level, EntitySpawnReason.LOAD);
            require(restored != null, "Moon rabbit reload creation failed");
            restored.readAdditionalSaveData(TagValueInput.create(problems, level.registryAccess(), output.buildResult()));
            require(problems.isEmpty() && restored.getInflateLevel() == rabbit.getInflateLevel(), "Moon rabbit save/load failed");

            int previousDrinks = player.drinks;
            var bottle = TwilightMoonshine.MOONSHINE.get().finishUsingItem(new ItemStack(TwilightMoonshine.MOONSHINE.get()), level, player);
            require(bottle.is(Items.GLASS_BOTTLE), "Drinking does not return empty bottle");
            require(player.drinks == previousDrinks + 1, "Drinking stats not counted exactly once");
            require(player.hasEffect(MobEffects.FIRE_RESISTANCE) && player.hasEffect(MobEffects.WATER_BREATHING)
                && player.hasEffect(MobEffects.NIGHT_VISION), "Moonshine effects missing");

            List<ItemStack> slots = new ArrayList<>();
            for (int i = 0; i < 9; i++) slots.add(i == 4 ? PotionContents.createItemStack(Items.POTION, TwilightMoonshine.GLOW_POTION) : new ItemStack(Items.ARROW));
            var recipe = new PotionArrowRecipe(TwilightMoonshine.GLOW_POTION.get(), Items.SPECTRAL_ARROW, false);
            var input = CraftingInput.of(3, 3, slots);
            require(recipe.matches(input, level), "Potion arrow recipe mismatch");
            require(recipe.assemble(input).is(Items.SPECTRAL_ARROW) && recipe.assemble(input).getCount() == 8, "Potion arrow output mismatch");
            require(!recipe.placementInfo().isImpossibleToPlace() && !recipe.display().isEmpty(), "Potion arrow recipe book entry missing");
            for (var candidates : List.of(SecretRecipeLogic.PLANT_EXTRACT_CANDIDATES,
                SecretRecipeLogic.GLOW_ESSENCE_CANDIDATES, SecretRecipeLogic.ALLOY_CANDIDATES)) {
                for (var id : candidates) require(BuiltInRegistries.ITEM.containsKey(id), "Missing secret recipe ingredient: " + id);
                var secretSlots = SecretRecipeLogic.secretItemsFor(level, candidates).stream().map(ItemStack::new).toList();
                var secretRecipe = new SecretRecipe(TwilightMoonshine.TWILIGHT_PLANT_EXTRACT.get(), candidates);
                require(secretRecipe.matches(CraftingInput.of(3, 1, secretSlots), level), "Secret recipe does not match its seeded ingredients");
            }
            require(event.getServer().getAdvancements().get(Identifier.parse("twilightforest:twilight_hunter")) != null,
                "Twilight hunter advancement override failed to load");

            var structures = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
            require(structures.getValue(Identifier.parse("twilightforest:mushroom_tower")) != null, "Mushroom tower datapack missing");
            require(structures.getValue(Identifier.parse("twilightforest:quest_island")) != null, "Quest island datapack missing");
            var pieces = new StructurePiecesBuilder();
            var random = RandomSource.create(1234);
            var tower = new MushroomTowerMainComponent(random, 0, 8, 80, 8);
            pieces.addPiece(tower);
            tower.addChildren(tower, pieces, random);
            require(pieces.build().pieces().size() > 1, "Mushroom tower child/bridge generation failed");

            var clip = new BoundingBox(0, 70, 0, 15, 150, 15);
            tower.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), random, clip,
                new ChunkPos(0, 0), BlockPos.ZERO);
            boolean ladderFound = false;
            for (var pos : BlockPos.betweenClosed(0, 80, 0, 15, 140, 15)) {
                if (level.getBlockState(pos).is(Blocks.LADDER)) ladderFound = true;
            }
            require(ladderFound, "Mushroom tower postProcess did not install ladders");

            var island = new ProceduralQuestIslandPiece(8, 180, 8);
            var context = StructurePieceSerializationContext.fromLevel(level);
            var reloadedIsland = new ProceduralQuestIslandPiece(context, island.createTag(context));
            require(reloadedIsland.getBoundingBox().equals(island.getBoundingBox()), "Quest island piece save/load failed");
            reloadedIsland.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), random,
                new BoundingBox(0, 150, 0, 15, 250, 15), new ChunkPos(0, 0), BlockPos.ZERO);
            boolean islandFound = false;
            for (var pos : BlockPos.betweenClosed(0, 160, 0, 15, 240, 15)) {
                if (!level.getBlockState(pos).isAir()) islandFound = true;
            }
            require(islandFound, "Quest island schematic placement failed");

            Files.writeString(Path.of("verification-passed.txt"), "Moonshine integration checks passed.\n");
            TwilightMoonshine.LOGGER.info("MOONSHINE_VERIFICATION_PASSED");
        } finally {
            event.getServer().halt(false);
        }
    }

    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    // NeoForge's default FakePlayer intentionally ignores stats.
    private static final class CountingPlayer extends FakePlayer {
        private int drinks;

        private CountingPlayer(ServerLevel level) {
            super(level, new GameProfile(UUID.randomUUID(), "MoonshineTest"));
        }

        @Override
        public void awardStat(Stat<?> stat, int amount) {
            if (stat.equals(Stats.ITEM_USED.get(TwilightMoonshine.MOONSHINE.get()))) drinks += amount;
        }
    }
}
