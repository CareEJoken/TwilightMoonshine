package twilightmoonshine.structure;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BeetrootBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.BlastFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LoomBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StonecutterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.loot.LootTable;
import twilightforest.block.BanisterBlock;
import twilightforest.init.TFBlocks;
import twilightmoonshine.TwilightMoonshine;

import java.util.EnumMap;
import java.util.Map;

public final class TwilightVillageBlueprints {

    public static final ResourceKey<LootTable> LOOT_HOUSE = ResourceKey.create(
        Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "chests/twilight_village_house"));
    public static final ResourceKey<LootTable> LOOT_SMITHY = ResourceKey.create(
        Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "chests/twilight_village_smithy"));
    public static final ResourceKey<LootTable> LOOT_LIBRARY = ResourceKey.create(
        Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "chests/twilight_village_library"));

    public enum BuildingType {
        WELL_PLAZA(11, 10, 11),
        SMALL_HOUSE(9, 10, 8),
        MEDIUM_HOUSE(10, 10, 9),
        BIG_HOUSE(13, 14, 11),
        FARM_PLOT(11, 7, 9),
        LIBRARY(11, 12, 9),
        CARTOGRAPHER_HOUSE(9, 13, 9),
        TEMPLE(9, 14, 9),
        WEAPONSMITH_FORGE(11, 11, 9),
        ARMORER_HOUSE(10, 11, 9),
        TOOLSMITH_HOUSE(9, 9, 8),
        BUTCHER_SHOP(11, 10, 9),
        TANNERY(10, 10, 9),
        MASON_HOUSE(10, 10, 9),
        FLETCHER_HOUSE(10, 10, 9),
        SHEPHERD_HOUSE(11, 10, 9),
        FISHERMAN_COTTAGE(11, 10, 9),
        ANIMAL_PEN(11, 7, 8),
        TWILIGHT_PORTAL(9, 8, 9);

        public final int width;
        public final int height;
        public final int depth;

        BuildingType(int width, int height, int depth) {
            this.width = width;
            this.height = height;
            this.depth = depth;
        }

        public static BuildingType byName(String name) {
            for (BuildingType value : values()) {
                if (value.name().equals(name)) {
                    return value;
                }
            }
            return switch (name) {
                case "TWILIGHT_INN" -> BIG_HOUSE;
                case "CANOPY_LIBRARY" -> LIBRARY;
                case "MOSSY_SMITHY" -> WEAPONSMITH_FORGE;
                case "COZY_COTTAGE_MASON" -> MASON_HOUSE;
                case "COZY_COTTAGE_FLETCHER" -> FLETCHER_HOUSE;
                case "COZY_COTTAGE_LEATHER" -> TANNERY;
                case "PORCH_HOUSE" -> MEDIUM_HOUSE;
                case "WOODLAND_FARM" -> FARM_PLOT;
                case "MARKET_STALL" -> TOOLSMITH_HOUSE;
                case "SHEPHERD_PEN" -> SHEPHERD_HOUSE;
                default -> SMALL_HOUSE;
            };
        }
    }

    public static final int VARIANTS_PER_TYPE = 3;

    private static final Map<BuildingType, VoxelBlueprint[]> CACHE = new EnumMap<>(BuildingType.class);

    private TwilightVillageBlueprints() {}

    public static int variantCount(BuildingType type) {
        return VARIANTS_PER_TYPE;
    }

    public static synchronized VoxelBlueprint get(BuildingType type) {
        return get(type, 0);
    }

    public static synchronized VoxelBlueprint get(BuildingType type, int variant) {
        int count = variantCount(type);
        int normalized = Math.floorMod(variant, count);
        VoxelBlueprint[] slots = CACHE.computeIfAbsent(type, k -> new VoxelBlueprint[count]);
        if (slots[normalized] == null) {
            slots[normalized] = build(type, normalized);
        }
        return slots[normalized];
    }

    private static VoxelBlueprint build(BuildingType type, int variant) {
        if (variant != 0) {
            VoxelBlueprint alt = switch (type) {
                case WELL_PLAZA, SMALL_HOUSE, MEDIUM_HOUSE, BIG_HOUSE, ANIMAL_PEN, FARM_PLOT, TWILIGHT_PORTAL ->
                    TwilightVillageResidentialVariants.build(type, variant);
                case LIBRARY, CARTOGRAPHER_HOUSE, TEMPLE, WEAPONSMITH_FORGE, ARMORER_HOUSE, TOOLSMITH_HOUSE ->
                    TwilightVillageCivicForgeVariants.build(type, variant);
                case BUTCHER_SHOP, TANNERY, MASON_HOUSE, FLETCHER_HOUSE, SHEPHERD_HOUSE, FISHERMAN_COTTAGE ->
                    TwilightVillageCraftRuralVariants.build(type, variant);
            };
            return alt.resolveConnections();
        }
        VoxelBlueprint bp = switch (type) {
            case WELL_PLAZA -> buildWellPlaza();
            case SMALL_HOUSE -> buildSmallHouse();
            case MEDIUM_HOUSE -> buildMediumHouse();
            case BIG_HOUSE -> buildBigHouse();
            case FARM_PLOT -> buildFarmPlot();
            case LIBRARY -> buildLibrary();
            case CARTOGRAPHER_HOUSE -> buildCartographerHouse();
            case TEMPLE -> buildTemple();
            case WEAPONSMITH_FORGE -> buildWeaponsmithForge();
            case ARMORER_HOUSE -> buildArmorerHouse();
            case TOOLSMITH_HOUSE -> buildToolsmithHouse();
            case BUTCHER_SHOP -> buildButcherShop();
            case TANNERY -> buildTannery();
            case MASON_HOUSE -> buildMasonHouse();
            case FLETCHER_HOUSE -> buildFletcherHouse();
            case SHEPHERD_HOUSE -> buildShepherdHouse();
            case FISHERMAN_COTTAGE -> buildFishermanCottage();
            case ANIMAL_PEN -> buildAnimalPen();
            case TWILIGHT_PORTAL -> buildTwilightPortal();
        };
        return bp.resolveConnections();
    }

    static BlockState oakPlanks() {
        return TFBlocks.TWILIGHT_OAK_PLANKS.get().defaultBlockState();
    }

    static BlockState canopyPlanks() {
        return TFBlocks.CANOPY_PLANKS.get().defaultBlockState();
    }

    static BlockState canopyPane() {
        return TFBlocks.CANOPY_WINDOW_PANE.get().defaultBlockState();
    }

    static BlockState fireflyJar() {
        return TFBlocks.FIREFLY_JAR.get().defaultBlockState();
    }

    static BlockState hangingLantern() {
        return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
    }

    static BlockState standingLantern() {
        return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false);
    }

    static BlockState waterCauldron() {
        return Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3);
    }

    static BlockState furnace(Direction facing) {
        return Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING, facing);
    }

    static BlockState litCampfire(Direction facing) {
        return Blocks.CAMPFIRE.defaultBlockState()
            .setValue(CampfireBlock.LIT, true)
            .setValue(CampfireBlock.FACING, facing);
    }

    static BlockState smoothStoneSlab(SlabType type) {
        return Blocks.SMOOTH_STONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, type);
    }

    static BlockState oakBanister(Direction facing) {
        return TFBlocks.TWILIGHT_OAK_BANISTER.get().defaultBlockState()
            .setValue(BanisterBlock.FACING, facing);
    }

    static void placeRooftopGlobe(VoxelBlueprint bp, int gx, int baseY, int gz) {
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                bp.set(gx + dx, baseY, gz + dz, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
                bp.set(gx + dx, baseY + 1, gz + dz, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            }
        }
        BlockState ocean = Blocks.WOOL.blue().defaultBlockState();
        BlockState shallow = Blocks.WOOL.lightBlue().defaultBlockState();
        BlockState land = Blocks.MOSS_BLOCK.defaultBlockState();
        bp.set(gx, baseY + 2, gz, ocean);
        bp.set(gx + 1, baseY + 2, gz, land);
        bp.set(gx, baseY + 2, gz + 1, land);
        bp.set(gx + 1, baseY + 2, gz + 1, ocean);
        bp.set(gx, baseY + 3, gz, land);
        bp.set(gx + 1, baseY + 3, gz, shallow);
        bp.set(gx, baseY + 3, gz + 1, ocean);
        bp.set(gx + 1, baseY + 3, gz + 1, land);
    }

    static void placeRooftopTelescope(VoxelBlueprint bp, int cx, int baseY, int cz, Direction facing) {
        int dx = facing.getStepX();
        int dz = facing.getStepZ();
        Direction back = facing.getOpposite();
        bp.set(cx, baseY, cz, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(cx - dx, baseY + 1, cz - dz, Blocks.LIGHTNING_ROD.waxed().unaffected().defaultBlockState()
            .setValue(BlockStateProperties.FACING, back));
        bp.set(cx, baseY + 1, cz, Blocks.COPPER_BLOCK.waxed().unaffected().defaultBlockState());
        bp.set(cx + dx, baseY + 1, cz + dz, Blocks.CUT_COPPER_STAIRS.waxed().unaffected().defaultBlockState()
            .setValue(StairBlock.FACING, back)
            .setValue(StairBlock.HALF, Half.TOP));
        bp.set(cx + dx, baseY + 2, cz + dz, Blocks.COPPER_BLOCK.waxed().unaffected().defaultBlockState());
        bp.set(cx + 2 * dx, baseY + 2, cz + 2 * dz, Blocks.LIGHTNING_ROD.waxed().unaffected().defaultBlockState()
            .setValue(BlockStateProperties.FACING, facing));
    }

    static BlockState flower(int idx) {
        return switch (Math.floorMod(idx, 5)) {
            case 0 -> Blocks.POPPY.defaultBlockState();
            case 1 -> Blocks.DANDELION.defaultBlockState();
            case 2 -> Blocks.AZURE_BLUET.defaultBlockState();
            case 3 -> TFBlocks.MAYAPPLE.get().defaultBlockState();
            default -> TFBlocks.FIDDLEHEAD.get().defaultBlockState();
        };
    }

    static void fillLawn(VoxelBlueprint bp) {
        bp.fill(0, 0, 0, bp.width - 1, 0, bp.depth - 1, Blocks.GRASS_BLOCK.defaultBlockState());
        bp.fillAir(0, 1, 0, bp.width - 1, bp.height - 1, bp.depth - 1);
    }

    static void buildTimberShell(VoxelBlueprint bp, int x0, int x1, int z0, int z1, int topWallY) {
        for (int x = x0; x <= x1; x++) {
            bp.setCobble(x, 1, z0);
            bp.setCobble(x, 1, z1);
            for (int y = 2; y <= topWallY; y++) {
                bp.set(x, y, z0, oakPlanks());
                bp.set(x, y, z1, oakPlanks());
            }
        }
        for (int z = z0; z <= z1; z++) {
            bp.setCobble(x0, 1, z);
            bp.setCobble(x1, 1, z);
            for (int y = 2; y <= topWallY; y++) {
                bp.set(x0, y, z, oakPlanks());
                bp.set(x1, y, z, oakPlanks());
            }
        }
        int[][] corners = {{x0, z0}, {x1, z0}, {x0, z1}, {x1, z1}};
        for (int[] corner : corners) {
            for (int y = 1; y <= topWallY; y++) {
                bp.set(corner[0], y, corner[1], VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            }
        }
    }

    static void buildStoneTimberShell(VoxelBlueprint bp, int x0, int x1, int z0, int z1, int stoneTopY, int topWallY) {
        for (int x = x0; x <= x1; x++) {
            for (int y = 1; y <= stoneTopY; y++) {
                bp.setStoneBrick(x, y, z0);
                bp.setStoneBrick(x, y, z1);
            }
            for (int y = stoneTopY + 1; y <= topWallY; y++) {
                bp.set(x, y, z0, oakPlanks());
                bp.set(x, y, z1, oakPlanks());
            }
        }
        for (int z = z0; z <= z1; z++) {
            for (int y = 1; y <= stoneTopY; y++) {
                bp.setStoneBrick(x0, y, z);
                bp.setStoneBrick(x1, y, z);
            }
            for (int y = stoneTopY + 1; y <= topWallY; y++) {
                bp.set(x0, y, z, oakPlanks());
                bp.set(x1, y, z, oakPlanks());
            }
        }
        int[][] corners = {{x0, z0}, {x1, z0}, {x0, z1}, {x1, z1}};
        for (int[] corner : corners) {
            for (int y = 1; y <= topWallY; y++) {
                bp.set(corner[0], y, corner[1], VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            }
        }
    }

    private static VoxelBlueprint buildWellPlaza() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 10, 11, 5, false, true);
        fillLawn(bp);
        bp.markFoundation(0, 0, 10, 10);

        for (int x = 1; x <= 9; x++) {
            for (int z = 1; z <= 9; z++) {
                int dx = Math.abs(x - 5);
                int dz = Math.abs(z - 5);
                if (dx + dz <= 6) {
                    bp.set(x, 0, z, ((x + z) % 3 == 0) ? VoxelBlueprint.stoneBrickState(x, 0, z) : VoxelBlueprint.cobbleState(x, 0, z));
                } else if (dx + dz == 7) {
                    bp.set(x, 0, z, Blocks.DIRT_PATH.defaultBlockState());
                }
            }
        }
        for (int i = 0; i <= 10; i++) {
            bp.set(5, 0, i, Blocks.DIRT_PATH.defaultBlockState());
            bp.set(i, 0, 5, Blocks.DIRT_PATH.defaultBlockState());
        }

        for (int x = 3; x <= 7; x++) {
            for (int z = 3; z <= 7; z++) {
                bp.setStoneBrick(x, 0, z);
                if (x == 3 || x == 7 || z == 3 || z == 7) {
                    bp.setStoneBrick(x, 1, z);
                } else {
                    bp.set(x, 0, z, Blocks.WATER.defaultBlockState());
                }
            }
        }
        for (int x = 4; x <= 6; x++) {
            bp.setStoneBrickSlab(x, 2, 3, SlabType.BOTTOM);
            bp.setStoneBrickSlab(x, 2, 7, SlabType.BOTTOM);
        }
        for (int z = 4; z <= 6; z++) {
            bp.setStoneBrickSlab(3, 2, z, SlabType.BOTTOM);
            bp.setStoneBrickSlab(7, 2, z, SlabType.BOTTOM);
        }

        int[][] posts = {{3, 3}, {7, 3}, {3, 7}, {7, 7}};
        for (int[] post : posts) {
            for (int y = 1; y <= 4; y++) {
                bp.set(post[0], y, post[1], VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            }
        }
        bp.buildShallowSlabRoofX(3, 7, 3, 7, 5, VoxelBlueprint.RoofStyle.CANOPY);
        for (int z = 4; z <= 6; z++) {
            bp.set(3, 5, z, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Z));
            bp.set(7, 5, z, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Z));
        }
        for (int x = 4; x <= 6; x++) {
            bp.set(x, 5, 5, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
        }
        bp.set(3, 2, 2, Blocks.BELL.defaultBlockState()
            .setValue(BellBlock.FACING, Direction.SOUTH)
            .setValue(BellBlock.ATTACHMENT, BellAttachType.SINGLE_WALL));
        bp.set(4, 4, 7, hangingLantern());
        bp.set(6, 4, 3, hangingLantern());

        int[][] lamps = {{1, 1}, {9, 1}, {1, 9}, {9, 9}};
        for (int idx = 0; idx < lamps.length; idx++) {
            int lx = lamps[idx][0];
            int lz = lamps[idx][1];
            bp.set(lx, 1, lz, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(lx, 2, lz, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            bp.set(lx, 3, lz, fireflyJar());
        }
        bp.placeBush(2, 1, 1, true);
        bp.placeBush(8, 1, 1, false);
        bp.placeBush(1, 1, 8, false);
        bp.placeBush(9, 1, 8, true);
        bp.set(2, 0, 9, Blocks.GRASS_BLOCK.defaultBlockState());
        bp.set(8, 0, 9, Blocks.GRASS_BLOCK.defaultBlockState());
        bp.set(1, 0, 2, Blocks.GRASS_BLOCK.defaultBlockState());
        bp.set(9, 0, 2, Blocks.GRASS_BLOCK.defaultBlockState());
        bp.set(2, 1, 9, flower(0));
        bp.set(8, 1, 9, flower(1));
        bp.set(1, 1, 2, flower(2));
        bp.set(9, 1, 2, flower(3));

        bp.addIronGolem(5, 1, 9);
        bp.addVillager(2, 1, 5, VillagerProfession.NONE);
        return bp;
    }

    private static VoxelBlueprint buildSmallHouse() {
        VoxelBlueprint bp = new VoxelBlueprint(9, 10, 8, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 6, 0, 5);
        bp.fill(3, 0, 2, 5, 0, 4, oakPlanks());
        bp.markFoundation(2, 1, 6, 5);
        bp.placePathToDoor(4, 6, 7);

        buildTimberShell(bp, 2, 6, 1, 5, 3);
        bp.buildGableRoofZ(2, 6, 1, 5, 4, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);

        bp.setDoor(4, 1, 5, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(4, 3, 6, true, false);

        bp.set(2, 2, 3, canopyPane());
        bp.set(6, 2, 3, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.placeFlowerBox(2, 1, 6, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(0));
        bp.placeBrickChimney(7, 1, 8, 2, false);
        bp.placeFirewoodPile(7, 1, 4, 2, Direction.Axis.Z);
        bp.placeBush(1, 1, 5, true);
        bp.set(1, 1, 6, flower(1));
        bp.set(6, 1, 6, flower(2));

        bp.setBed(3, 1, 3, Blocks.BED.green(), Direction.NORTH);
        bp.setChest(5, 1, 2, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(5, 1, 4, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.set(3, 1, 4, TFBlocks.POTTED_MAYAPPLE.get().defaultBlockState());
        bp.set(4, 5, 3, hangingLantern());

        bp.addVillager(4, 1, 3, VillagerProfession.NONE);
        return bp;
    }

    private static VoxelBlueprint buildMediumHouse() {
        VoxelBlueprint bp = new VoxelBlueprint(10, 10, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 7, 0, 7);
        bp.fill(3, 0, 2, 6, 0, 4, oakPlanks());
        bp.fill(3, 0, 6, 6, 0, 6, oakPlanks());
        bp.markFoundation(2, 1, 7, 7);
        bp.placePathToDoor(4, 7, 8);

        buildTimberShell(bp, 2, 7, 1, 5, 3);
        bp.buildFrontPorchGableX(2, 7, 1, 5, 1, 4, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);
        for (int y = 1; y <= 3; y++) {
            bp.set(2, y, 7, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(7, y, 7, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        }
        bp.set(3, 1, 7, oakBanister(Direction.SOUTH));
        bp.set(5, 1, 7, oakBanister(Direction.SOUTH));
        bp.set(6, 1, 7, oakBanister(Direction.SOUTH));
        bp.set(3, 3, 6, hangingLantern());
        bp.set(6, 3, 6, fireflyJar());

        bp.setDoor(4, 1, 5, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(6, 2, 5, canopyPane());
        bp.set(2, 2, 3, canopyPane());
        bp.set(7, 2, 3, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.set(5, 2, 1, canopyPane());
        bp.setShutter(6, 1, 6, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), Direction.SOUTH);
        bp.placeBrickChimney(8, 1, 8, 2, true);
        bp.placeBush(1, 1, 6, true);
        bp.placeBush(1, 1, 5, false);
        bp.placeFirewoodPile(8, 1, 4, 2, Direction.Axis.Z);
        bp.set(8, 1, 7, flower(0));
        bp.set(1, 1, 7, flower(2));

        bp.setBed(3, 1, 3, Blocks.BED.lime(), Direction.NORTH);
        bp.setBed(6, 1, 3, Blocks.BED.green(), Direction.NORTH);
        bp.setChest(4, 1, 2, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(5, 1, 2, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.set(5, 2, 2, TFBlocks.POTTED_FIDDLEHEAD.get().defaultBlockState());
        bp.set(5, 5, 3, hangingLantern());

        bp.addVillager(4, 1, 4, VillagerProfession.NONE);
        bp.addVillager(5, 1, 4, VillagerProfession.NONE);
        return bp;
    }

    private static VoxelBlueprint buildBigHouse() {
        VoxelBlueprint bp = new VoxelBlueprint(13, 14, 11, 6, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 2, 10, 0, 8);
        bp.fill(3, 0, 3, 9, 0, 7, oakPlanks());
        bp.markFoundation(2, 2, 10, 8);
        bp.placePathToDoor(6, 9, 10);

        buildStoneTimberShell(bp, 2, 10, 2, 8, 4, 7);
        for (int x = 2; x <= 10; x++) {
            bp.set(x, 4, 2, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
            bp.set(x, 4, 8, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
        }
        for (int z = 2; z <= 8; z++) {
            bp.set(2, 4, z, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Z));
            bp.set(10, 4, z, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Z));
        }
        bp.fill(3, 4, 3, 9, 4, 7, oakPlanks());

        bp.buildGableRoofX(2, 10, 2, 8, 8, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);
        bp.placeFrontDormer(6, 9, 8, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);

        bp.setDoor(6, 1, 8, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(6, 4, 9, true, true);
        bp.set(5, 1, 9, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(7, 1, 9, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(5, 2, 9, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(7, 2, 9, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());

        int[] frontWinX = {3, 4, 8, 9};
        for (int wx : frontWinX) {
            bp.set(wx, 2, 8, canopyPane());
            bp.set(wx, 6, 8, canopyPane());
        }
        bp.set(6, 6, 8, canopyPane());
        bp.set(2, 2, 5, canopyPane());
        bp.set(2, 6, 5, canopyPane());
        bp.set(10, 2, 5, canopyPane());
        bp.set(10, 6, 5, canopyPane());
        bp.set(5, 2, 2, canopyPane());
        bp.set(7, 2, 2, canopyPane());
        bp.set(5, 6, 2, canopyPane());
        bp.set(7, 6, 2, canopyPane());

        bp.placeFlowerBox(3, 1, 9, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(0));
        bp.placeFlowerBox(9, 1, 9, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(1));
        bp.placeBrickChimney(11, 1, 13, 4, true);
        bp.placeBush(1, 1, 8, true);
        bp.placeBush(1, 1, 7, false);
        bp.placeBush(11, 1, 8, true);
        bp.placeFirewoodPile(11, 1, 6, 2, Direction.Axis.Z);
        bp.set(2, 1, 9, flower(2));
        bp.set(10, 1, 9, flower(3));

        bp.setBed(3, 1, 4, Blocks.BED.green(), Direction.NORTH);
        bp.setBed(7, 1, 4, Blocks.BED.lime(), Direction.NORTH);
        bp.setBed(4, 5, 4, Blocks.BED.white(), Direction.NORTH);
        bp.setChest(6, 1, 3, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.setChest(7, 5, 3, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(4, 1, 6, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.setAir(9, 4, 5);
        bp.setAir(9, 4, 6);
        bp.setAir(9, 4, 7);
        bp.set(9, 1, 7, VoxelBlueprint.twilightOakStairs(Direction.NORTH, Half.BOTTOM));
        bp.set(9, 2, 6, VoxelBlueprint.twilightOakStairs(Direction.NORTH, Half.BOTTOM));
        bp.set(9, 3, 5, VoxelBlueprint.twilightOakStairs(Direction.NORTH, Half.BOTTOM));
        bp.set(9, 4, 4, VoxelBlueprint.twilightOakStairs(Direction.NORTH, Half.BOTTOM));
        bp.set(8, 5, 5, oakBanister(Direction.EAST));
        bp.set(8, 5, 6, oakBanister(Direction.EAST));
        bp.set(8, 5, 7, oakBanister(Direction.EAST));
        bp.set(6, 3, 5, hangingLantern());
        bp.placeCeilingLantern(6, 7, 5);

        bp.addVillager(5, 1, 6, VillagerProfession.NONE);
        bp.addBabyVillager(6, 1, 5);
        return bp;
    }

    private static VoxelBlueprint buildFarmPlot() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 7, 9, 5, false, true);
        fillLawn(bp);
        bp.markFoundation(0, 0, 10, 8);

        for (int x = 0; x <= 10; x++) {
            bp.set(x, 0, 0, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
            bp.set(x, 0, 8, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
        }
        for (int z = 0; z <= 8; z++) {
            bp.set(0, 0, z, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Z));
            bp.set(10, 0, z, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Z));
        }
        bp.set(5, 0, 8, Blocks.DIRT_PATH.defaultBlockState());

        BlockState wetFarm = Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7);
        BlockState wheat = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7);
        BlockState carrots = Blocks.CARROTS.defaultBlockState().setValue(CropBlock.AGE, 7);
        BlockState potatoes = Blocks.POTATOES.defaultBlockState().setValue(CropBlock.AGE, 7);
        BlockState beets = Blocks.BEETROOTS.defaultBlockState().setValue(BeetrootBlock.AGE, 3);

        for (int z = 1; z <= 7; z++) {
            bp.set(5, 0, z, (z >= 2 && z <= 6) ? Blocks.WATER.defaultBlockState() : VoxelBlueprint.cobbleState(5, 0, z));
            for (int x = 1; x <= 4; x++) {
                bp.set(x, 0, z, wetFarm);
                bp.set(x, 1, z, z <= 4 ? wheat : carrots);
            }
            for (int x = 6; x <= 9; x++) {
                bp.set(x, 0, z, wetFarm);
                bp.set(x, 1, z, z <= 4 ? potatoes : beets);
            }
        }
        bp.set(5, 1, 1, Blocks.COMPOSTER.defaultBlockState());
        bp.set(5, 0, 7, VoxelBlueprint.cobbleState(5, 0, 7));

        int[][] posts = {{0, 0}, {10, 0}, {0, 8}, {10, 8}};
        for (int[] post : posts) {
            bp.set(post[0], 1, post[1], VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(post[0], 2, post[1], TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            bp.set(post[0], 3, post[1], fireflyJar());
        }
        for (int x = 1; x <= 9; x++) {
            bp.set(x, 1, 0, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            if (x != 5) {
                bp.set(x, 1, 8, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            }
        }
        bp.set(1, 1, 1, Blocks.HAY_BLOCK.defaultBlockState());
        bp.set(2, 1, 1, Blocks.HAY_BLOCK.defaultBlockState());
        bp.set(1, 2, 1, Blocks.HAY_BLOCK.defaultBlockState());

        bp.addVillager(5, 1, 7, VillagerProfession.FARMER);
        return bp;
    }

    private static VoxelBlueprint buildLibrary() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 12, 9, 5, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 8, 0, 6);
        bp.fill(3, 0, 2, 7, 0, 5, oakPlanks());
        bp.markFoundation(2, 1, 8, 6);
        bp.placePathToDoor(5, 7, 8);

        buildStoneTimberShell(bp, 2, 8, 1, 6, 1, 4);
        bp.buildGableRoofZ(2, 8, 1, 6, 5, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);

        bp.setDoor(5, 1, 6, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(5, 4, 7, true, false);

        bp.set(3, 2, 6, canopyPane());
        bp.set(3, 3, 6, canopyPane());
        bp.set(7, 2, 6, canopyPane());
        bp.set(7, 3, 6, canopyPane());
        bp.set(2, 2, 3, canopyPane());
        bp.set(2, 2, 4, canopyPane());
        bp.set(8, 2, 3, canopyPane());
        bp.set(8, 2, 4, canopyPane());
        bp.set(5, 2, 1, canopyPane());
        bp.set(5, 3, 1, canopyPane());

        bp.placeFlowerBox(3, 1, 7, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(2));
        bp.placeFlowerBox(7, 1, 7, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(3));
        bp.placeBush(1, 1, 6, true);
        bp.placeBush(9, 1, 6, true);
        bp.set(1, 1, 7, flower(0));
        bp.set(9, 1, 7, flower(1));

        for (int z = 2; z <= 5; z++) {
            bp.set(3, 1, z, TFBlocks.CANOPY_BOOKSHELF.get().defaultBlockState());
            bp.set(7, 1, z, TFBlocks.CANOPY_BOOKSHELF.get().defaultBlockState());
        }
        bp.set(3, 2, 2, TFBlocks.CHISELED_CANOPY_BOOKSHELF.get().defaultBlockState());
        bp.set(7, 2, 2, TFBlocks.CHISELED_CANOPY_BOOKSHELF.get().defaultBlockState());
        bp.set(5, 1, 3, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.SOUTH));
        bp.setChest(4, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_LIBRARY);
        bp.set(6, 1, 2, TFBlocks.POTTED_CANOPY_SAPLING.get().defaultBlockState());
        bp.placeCeilingLantern(5, 4, 4);

        bp.addVillager(5, 1, 4, VillagerProfession.LIBRARIAN);
        return bp;
    }

    private static VoxelBlueprint buildCartographerHouse() {
        VoxelBlueprint bp = new VoxelBlueprint(9, 13, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(1, 0, 1, 6, 0, 6);
        bp.fill(2, 0, 2, 5, 0, 5, oakPlanks());
        bp.markFoundation(1, 1, 6, 6);
        bp.placePathToDoor(4, 7, 8);

        buildTimberShell(bp, 1, 6, 1, 6, 3);
        bp.buildGableRoofZ(1, 6, 1, 6, 4, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);
        placeRooftopGlobe(bp, 3, 7, 3);

        bp.setDoor(4, 1, 6, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(4, 3, 7, false, true);

        bp.set(2, 2, 6, canopyPane());
        bp.set(1, 2, 3, canopyPane());
        bp.set(1, 2, 4, canopyPane());
        bp.set(6, 2, 3, canopyPane());
        bp.set(6, 2, 4, canopyPane());
        bp.set(3, 2, 1, canopyPane());
        bp.set(4, 2, 1, canopyPane());

        bp.placeFlowerBox(2, 1, 7, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(1));
        bp.placeBush(7, 1, 6, true);
        bp.set(7, 1, 7, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(7, 2, 7, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(7, 3, 7, fireflyJar());
        bp.set(1, 1, 7, flower(2));

        bp.set(2, 1, 2, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        bp.setChest(5, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_LIBRARY);
        bp.set(2, 1, 4, TFBlocks.CANOPY_BOOKSHELF.get().defaultBlockState());
        bp.set(5, 1, 4, Blocks.CARPET.white().defaultBlockState());
        bp.set(3, 5, 4, hangingLantern());

        bp.addVillager(4, 1, 4, VillagerProfession.CARTOGRAPHER);
        return bp;
    }

    private static VoxelBlueprint buildTemple() {
        VoxelBlueprint bp = new VoxelBlueprint(9, 14, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 6, 0, 7);
        bp.fill(3, 0, 2, 5, 0, 6, VoxelBlueprint.stoneBrickState(3, 0, 2));
        bp.markFoundation(2, 1, 6, 7);
        bp.placePathToDoor(4, 8, 8);

        buildStoneTimberShell(bp, 2, 6, 1, 7, 4, 4);
        bp.buildGableRoofZ(2, 6, 3, 7, 5, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);

        for (int y = 5; y <= 9; y++) {
            for (int x = 3; x <= 5; x++) {
                for (int z = 1; z <= 3; z++) {
                    boolean edge = (x == 3 || x == 5 || z == 1 || z == 3);
                    if (!edge) {
                        bp.setAir(x, y, z);
                    } else if ((x == 3 || x == 5) && (z == 1 || z == 3)) {
                        bp.set(x, y, z, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
                    } else if (y == 8) {
                        bp.setAir(x, y, z);
                    } else {
                        bp.setStoneBrick(x, y, z);
                    }
                }
            }
        }
        bp.set(4, 9, 2, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
        bp.set(4, 8, 2, Blocks.BELL.defaultBlockState()
            .setValue(BellBlock.FACING, Direction.SOUTH)
            .setValue(BellBlock.ATTACHMENT, BellAttachType.CEILING));
        bp.setStoneBrick(4, 5, 2);
        bp.setStoneBrickSlab(2, 5, 1, SlabType.BOTTOM);
        bp.setStoneBrickSlab(6, 5, 1, SlabType.BOTTOM);

        for (int x = 2; x <= 6; x++) {
            bp.set(x, 9, 0, VoxelBlueprint.stoneBrickStairState(x, 9, 0, Direction.SOUTH, Half.TOP));
            bp.set(x, 9, 4, VoxelBlueprint.stoneBrickStairState(x, 9, 4, Direction.NORTH, Half.TOP));
        }
        for (int z = 0; z <= 4; z++) {
            bp.set(2, 9, z, VoxelBlueprint.stoneBrickStairState(2, 9, z, Direction.EAST, Half.TOP));
            bp.set(6, 9, z, VoxelBlueprint.stoneBrickStairState(6, 9, z, Direction.WEST, Half.TOP));
        }
        for (int x = 3; x <= 5; x++) {
            bp.set(x, 10, 1, VoxelBlueprint.canopyStairs(Direction.SOUTH, Half.BOTTOM));
            bp.set(x, 10, 3, VoxelBlueprint.canopyStairs(Direction.NORTH, Half.BOTTOM));
        }
        bp.set(3, 10, 2, VoxelBlueprint.canopyStairs(Direction.EAST, Half.BOTTOM));
        bp.set(5, 10, 2, VoxelBlueprint.canopyStairs(Direction.WEST, Half.BOTTOM));
        bp.set(4, 10, 2, canopyPlanks());
        bp.set(4, 11, 2, canopyPlanks());
        bp.set(4, 12, 2, TFBlocks.CANOPY_FENCE.get().defaultBlockState());
        bp.set(4, 13, 2, standingLantern());

        bp.setDoor(4, 1, 7, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(4, 4, 8, true, true);
        bp.set(2, 2, 4, canopyPane());
        bp.set(2, 3, 4, canopyPane());
        bp.set(6, 2, 4, canopyPane());
        bp.set(6, 3, 4, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.set(4, 3, 1, canopyPane());

        bp.placeBush(1, 1, 7, true);
        bp.placeBush(7, 1, 7, true);
        bp.set(1, 1, 5, flower(2));
        bp.set(7, 1, 5, flower(3));

        bp.set(4, 1, 2, VoxelBlueprint.stoneBrickState(4, 1, 2));
        bp.set(4, 2, 2, Blocks.BREWING_STAND.defaultBlockState());
        bp.setChest(3, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_LIBRARY);
        bp.set(5, 1, 2, TFBlocks.POTTED_MUSHGLOOM.get().defaultBlockState());
        bp.placeCeilingLantern(4, 4, 5);

        bp.addVillager(4, 1, 5, VillagerProfession.CLERIC);
        return bp;
    }

    private static VoxelBlueprint buildWeaponsmithForge() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 11, 9, 3, true, true);
        fillLawn(bp);
        bp.fillCobble(1, 0, 2, 9, 0, 6);
        bp.fill(2, 0, 3, 4, 0, 5, oakPlanks());
        bp.markFoundation(1, 2, 9, 6);
        bp.placePathToDoor(3, 7, 8);

        buildStoneTimberShell(bp, 1, 5, 2, 6, 2, 4);
        for (int y = 1; y <= 4; y++) {
            bp.set(9, y, 2, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(9, y, 6, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        }
        for (int x = 6; x <= 8; x++) {
            bp.setStoneBrick(x, 1, 2);
            bp.setStoneBrick(x, 2, 2);
            bp.set(x, 3, 2, Blocks.IRON_BARS.defaultBlockState());
            bp.set(x, 4, 2, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
            bp.set(x, 4, 6, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
        }
        bp.setStoneBrick(5, 1, 2);
        bp.setStoneBrick(5, 2, 2);
        bp.set(5, 3, 2, oakPlanks());
        bp.set(5, 4, 2, oakPlanks());
        for (int z = 3; z <= 5; z++) {
            bp.set(9, 1, z, Blocks.STONE_BRICK_WALL.defaultBlockState());
            bp.set(9, 4, z, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Z));
        }
        bp.buildGableRoofX(1, 9, 2, 6, 5, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);
        bp.placeStoneChimney(8, 6, 10, 2, true);

        bp.setDoor(3, 1, 6, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(1, 2, 4, canopyPane());

        bp.set(8, 1, 3, litCampfire(Direction.SOUTH));
        bp.set(7, 1, 3, furnace(Direction.SOUTH));
        bp.set(8, 2, 3, VoxelBlueprint.stoneBrickStairState(8, 2, 3, Direction.SOUTH, Half.TOP));
        bp.set(6, 1, 5, Blocks.GRINDSTONE.defaultBlockState()
            .setValue(GrindstoneBlock.FACE, AttachFace.FLOOR)
            .setValue(GrindstoneBlock.FACING, Direction.SOUTH));
        bp.set(8, 1, 5, Blocks.ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, Direction.EAST));
        bp.placeCeilingLantern(7, 4, 5);
        bp.set(4, 4, 7, hangingLantern());

        bp.placeFirewoodPile(1, 1, 7, 2, Direction.Axis.X);
        bp.placeBush(9, 1, 7, false);
        bp.set(6, 1, 7, flower(0));

        bp.setChest(2, 1, 3, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_SMITHY);
        bp.set(4, 1, 3, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.placeCeilingLantern(3, 4, 4);

        bp.addVillager(7, 1, 4, VillagerProfession.WEAPONSMITH);
        return bp;
    }

    private static VoxelBlueprint buildArmorerHouse() {
        VoxelBlueprint bp = new VoxelBlueprint(10, 11, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 7, 0, 6);
        bp.fill(3, 0, 2, 6, 0, 5, VoxelBlueprint.stoneBrickState(3, 0, 2));
        bp.markFoundation(2, 1, 7, 6);
        bp.placePathToDoor(4, 7, 8);

        buildStoneTimberShell(bp, 2, 7, 1, 6, 2, 4);
        bp.buildGableRoofZ(2, 7, 1, 6, 5, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);
        bp.placeBrickChimney(8, 1, 10, 3, true);

        bp.setDoor(4, 1, 6, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(4, 4, 7, true, false);

        bp.set(6, 2, 6, Blocks.IRON_BARS.defaultBlockState());
        bp.set(2, 2, 3, canopyPane());
        bp.set(2, 2, 4, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.set(5, 2, 1, canopyPane());
        bp.placeFlowerBox(6, 1, 7, Direction.SOUTH, TFBlocks.CANOPY_TRAPDOOR.get(), flower(0));
        bp.placeFirewoodPile(8, 1, 5, 2, Direction.Axis.Z);
        bp.placeBush(1, 1, 6, true);
        bp.set(1, 1, 7, flower(1));

        bp.set(6, 1, 3, Blocks.BLAST_FURNACE.defaultBlockState().setValue(BlastFurnaceBlock.FACING, Direction.WEST));
        bp.set(6, 1, 2, furnace(Direction.WEST));
        bp.set(3, 1, 2, Blocks.ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, Direction.SOUTH));
        bp.setChest(4, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_SMITHY);
        bp.placeCeilingLantern(4, 4, 4);

        bp.addVillager(4, 1, 4, VillagerProfession.ARMORER);
        return bp;
    }

    private static VoxelBlueprint buildToolsmithHouse() {
        VoxelBlueprint bp = new VoxelBlueprint(9, 9, 8, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 6, 0, 5);
        bp.fill(3, 0, 2, 5, 0, 4, oakPlanks());
        bp.markFoundation(2, 1, 6, 5);
        bp.placePathToDoor(4, 6, 7);

        buildTimberShell(bp, 2, 6, 1, 5, 3);
        bp.buildGableRoofZ(2, 6, 1, 5, 4, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);

        bp.setDoor(4, 1, 5, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(4, 3, 6, true, true);

        bp.set(2, 2, 3, canopyPane());
        bp.set(6, 2, 3, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.set(5, 1, 6, smoothStoneSlab(SlabType.TOP));
        bp.placeFlowerBox(2, 1, 6, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(1));
        bp.placeFirewoodPile(7, 1, 3, 2, Direction.Axis.Z);
        bp.placeBush(1, 1, 5, false);
        bp.set(7, 1, 6, flower(2));

        bp.set(3, 1, 2, Blocks.SMITHING_TABLE.defaultBlockState());
        bp.setChest(5, 1, 2, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_SMITHY);
        bp.set(5, 1, 4, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.set(4, 5, 3, hangingLantern());

        bp.addVillager(4, 1, 3, VillagerProfession.TOOLSMITH);
        return bp;
    }

    private static VoxelBlueprint buildButcherShop() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 10, 9, 3, true, true);
        fillLawn(bp);
        bp.fillCobble(1, 0, 1, 6, 0, 6);
        bp.fill(2, 0, 2, 5, 0, 5, oakPlanks());
        bp.markFoundation(1, 1, 9, 6);
        bp.placePathToDoor(3, 7, 8);

        buildTimberShell(bp, 1, 6, 1, 6, 3);
        bp.buildGableRoofZ(1, 6, 1, 6, 4, VoxelBlueprint.RoofStyle.OAK_CANOPY_TRIM);
        bp.placeStoneChimney(2, 6, 9, 3, true);

        bp.setDoor(3, 1, 6, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(3, 3, 7, true, false);
        bp.set(5, 2, 6, canopyPane());
        bp.set(3, 2, 1, canopyPane());
        bp.set(6, 2, 3, canopyPane());
        bp.placeFlowerBox(5, 1, 7, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(0));

        for (int x = 7; x <= 9; x++) {
            bp.set(x, 1, 2, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            bp.set(x, 1, 6, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        }
        for (int z = 2; z <= 6; z++) {
            bp.set(9, 1, z, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        }
        bp.set(8, 1, 6, Blocks.AIR.defaultBlockState());
        bp.set(8, 1, 3, Blocks.HAY_BLOCK.defaultBlockState());
        bp.placeBush(9, 1, 7, true);
        bp.set(1, 1, 7, flower(3));

        bp.set(2, 1, 3, Blocks.SMOKER.defaultBlockState().setValue(SmokerBlock.FACING, Direction.EAST));
        bp.setChest(4, 1, 2, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(5, 1, 4, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.placeCeilingLantern(4, 4, 4);

        bp.addVillager(4, 1, 4, VillagerProfession.BUTCHER);
        bp.addBoar(7, 1, 4);
        return bp;
    }

    private static VoxelBlueprint buildTannery() {
        VoxelBlueprint bp = new VoxelBlueprint(10, 10, 9, 3, true, true);
        fillLawn(bp);
        bp.fillCobble(1, 0, 1, 8, 0, 6);
        bp.fill(2, 0, 2, 4, 0, 5, oakPlanks());
        bp.markFoundation(1, 1, 8, 6);
        bp.placePathToDoor(3, 7, 8);

        buildTimberShell(bp, 1, 5, 1, 6, 3);
        bp.buildGableRoofZ(1, 5, 1, 6, 4, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);

        for (int y = 1; y <= 3; y++) {
            bp.set(8, y, 2, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(8, y, 5, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        }
        for (int z = 2; z <= 5; z++) {
            bp.set(6, 4, z, VoxelBlueprint.canopySlab(SlabType.BOTTOM));
            bp.set(7, 3, z, VoxelBlueprint.canopyStairs(Direction.WEST, Half.BOTTOM));
            bp.set(8, 3, z, VoxelBlueprint.canopySlab(SlabType.BOTTOM));
        }
        bp.set(7, 1, 3, waterCauldron());
        bp.set(7, 1, 4, waterCauldron());
        bp.set(8, 1, 3, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(8, 1, 4, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(7, 2, 5, hangingLantern());

        bp.setDoor(3, 1, 6, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(1, 2, 3, canopyPane());
        bp.set(3, 2, 1, canopyPane());
        bp.placeFlowerBox(1, 1, 7, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(2));
        bp.placeBush(8, 1, 6, true);
        bp.set(6, 1, 7, flower(1));

        bp.setBed(2, 1, 3, Blocks.BED.brown(), Direction.NORTH);
        bp.setChest(4, 1, 2, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(4, 1, 5, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.set(3, 5, 4, hangingLantern());

        bp.addVillager(6, 1, 4, VillagerProfession.LEATHERWORKER);
        return bp;
    }

    private static VoxelBlueprint buildMasonHouse() {
        VoxelBlueprint bp = new VoxelBlueprint(10, 10, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 7, 0, 7);
        bp.fill(3, 0, 2, 6, 0, 5, VoxelBlueprint.stoneBrickState(3, 0, 2));
        bp.markFoundation(2, 1, 7, 7);
        bp.placePathToDoor(4, 7, 8);

        buildStoneTimberShell(bp, 2, 7, 1, 6, 3, 3);
        bp.buildGableRoofZ(2, 7, 1, 6, 4, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);

        bp.setDoor(4, 1, 6, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(4, 3, 7, true, false);
        bp.set(6, 2, 6, canopyPane());
        bp.set(2, 2, 3, canopyPane());
        bp.set(7, 2, 3, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.set(5, 2, 1, canopyPane());

        bp.set(6, 1, 7, Blocks.STONECUTTER.defaultBlockState().setValue(StonecutterBlock.FACING, Direction.SOUTH));
        bp.set(7, 1, 7, smoothStoneSlab(SlabType.BOTTOM));
        bp.set(8, 1, 3, Blocks.CLAY.defaultBlockState());
        bp.set(8, 1, 4, VoxelBlueprint.stoneBrickState(8, 1, 4));
        bp.placeFlowerBox(2, 1, 7, Direction.SOUTH, TFBlocks.CANOPY_TRAPDOOR.get(), flower(3));
        bp.placeBush(1, 1, 5, true);
        bp.set(8, 1, 6, flower(0));

        bp.setChest(3, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_SMITHY);
        bp.set(6, 1, 2, Blocks.CLAY.defaultBlockState());
        bp.set(5, 1, 2, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.placeCeilingLantern(4, 4, 4);

        bp.addVillager(4, 1, 4, VillagerProfession.MASON);
        return bp;
    }

    private static VoxelBlueprint buildFletcherHouse() {
        VoxelBlueprint bp = new VoxelBlueprint(10, 10, 9, 3, true, true);
        fillLawn(bp);
        bp.fillCobble(1, 0, 1, 6, 0, 6);
        bp.fill(2, 0, 2, 5, 0, 5, oakPlanks());
        bp.markFoundation(1, 1, 6, 6);
        bp.placePathToDoor(3, 7, 8);

        buildTimberShell(bp, 1, 6, 1, 6, 3);
        bp.buildGableRoofZ(1, 6, 1, 6, 4, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);

        bp.setDoor(3, 1, 6, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(3, 3, 7, false, true);
        bp.set(5, 2, 6, canopyPane());
        bp.set(1, 2, 3, canopyPane());
        bp.set(6, 2, 3, canopyPane());
        bp.set(3, 2, 1, canopyPane());

        bp.set(8, 1, 3, Blocks.HAY_BLOCK.defaultBlockState());
        bp.set(8, 2, 3, Blocks.TARGET.defaultBlockState());
        bp.set(8, 1, 5, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(8, 2, 5, fireflyJar());
        bp.placeFlowerBox(5, 1, 7, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(1));
        bp.placeFirewoodPile(7, 1, 1, 2, Direction.Axis.X);
        bp.placeBush(8, 1, 7, true);
        bp.set(1, 1, 7, flower(2));

        bp.set(2, 1, 2, Blocks.FLETCHING_TABLE.defaultBlockState());
        bp.setChest(5, 1, 2, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(5, 1, 4, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.placeCeilingLantern(4, 4, 4);

        bp.addVillager(4, 1, 4, VillagerProfession.FLETCHER);
        return bp;
    }

    private static VoxelBlueprint buildShepherdHouse() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 10, 9, 3, true, true);
        fillLawn(bp);
        bp.fillCobble(1, 0, 1, 6, 0, 6);
        bp.fill(2, 0, 2, 5, 0, 5, oakPlanks());
        bp.markFoundation(1, 1, 9, 6);
        bp.placePathToDoor(3, 7, 8);

        buildTimberShell(bp, 1, 6, 1, 6, 3);
        bp.buildGableRoofZ(1, 6, 1, 6, 4, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);

        bp.setDoor(3, 1, 6, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(5, 2, 6, canopyPane());
        bp.set(1, 2, 3, canopyPane());
        bp.set(3, 2, 1, canopyPane());
        bp.placeFlowerBox(5, 1, 7, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(0));

        for (int x = 7; x <= 9; x++) {
            bp.set(x, 1, 2, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            bp.set(x, 1, 6, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            BlockState wool = (x % 2 == 0) ? Blocks.WOOL.lime().defaultBlockState() : Blocks.WOOL.white().defaultBlockState();
            for (int z = 2; z <= 5; z++) {
                bp.set(x, 4, z, wool);
            }
        }
        for (int z = 2; z <= 6; z++) {
            bp.set(9, 1, z, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        }
        bp.set(9, 2, 2, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(9, 3, 2, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(9, 2, 5, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(9, 3, 5, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(8, 1, 6, Blocks.AIR.defaultBlockState());
        bp.set(7, 3, 5, hangingLantern());
        bp.placeBush(1, 1, 7, true);
        bp.set(9, 1, 7, flower(1));

        bp.set(2, 1, 2, Blocks.LOOM.defaultBlockState().setValue(LoomBlock.FACING, Direction.SOUTH));
        bp.setChest(5, 1, 2, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(2, 1, 4, Blocks.WOOL.white().defaultBlockState());
        bp.set(2, 2, 4, Blocks.WOOL.lime().defaultBlockState());
        bp.placeCeilingLantern(4, 4, 4);

        bp.addVillager(4, 1, 4, VillagerProfession.SHEPHERD);
        bp.addSheep(7, 1, 4, DyeColor.WHITE);
        bp.addSheep(8, 1, 3, DyeColor.BROWN);
        return bp;
    }

    private static VoxelBlueprint buildFishermanCottage() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 10, 9, 3, true, true);
        fillLawn(bp);
        bp.fillCobble(1, 0, 1, 9, 0, 6);
        bp.fill(2, 0, 2, 4, 0, 5, oakPlanks());
        bp.markFoundation(1, 1, 9, 6);
        bp.placePathToDoor(3, 7, 8);

        buildTimberShell(bp, 1, 5, 1, 6, 3);
        bp.buildGableRoofZ(1, 5, 1, 6, 4, VoxelBlueprint.RoofStyle.OAK_CANOPY_TRIM);

        bp.setDoor(3, 1, 6, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(3, 3, 7, true, true);
        bp.set(1, 2, 3, canopyPane());
        bp.set(5, 2, 3, canopyPane());
        bp.set(3, 2, 1, canopyPane());

        for (int x = 6; x <= 8; x++) {
            for (int z = 2; z <= 4; z++) {
                bp.set(x, 0, z, Blocks.WATER.defaultBlockState());
            }
            bp.set(x, 0, 5, oakPlanks());
            bp.set(x, 1, 5, VoxelBlueprint.twilightOakSlab(SlabType.BOTTOM));
        }
        bp.set(9, 1, 2, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(9, 2, 2, fireflyJar());
        bp.set(9, 1, 5, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(9, 2, 5, standingLantern());
        bp.set(6, 1, 1, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        bp.set(7, 1, 1, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.SOUTH));
        bp.set(6, 2, 1, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        bp.placeFlowerBox(1, 1, 7, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(4));
        bp.placeBush(9, 1, 6, false);
        bp.set(8, 1, 7, Blocks.FERN.defaultBlockState());

        bp.setBed(2, 1, 3, Blocks.BED.green(), Direction.NORTH);
        bp.setChest(4, 1, 2, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(4, 1, 5, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.set(3, 5, 4, hangingLantern());

        bp.addVillager(4, 1, 4, VillagerProfession.FISHERMAN);
        return bp;
    }

    private static VoxelBlueprint buildAnimalPen() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 7, 8, 5, false, true);
        fillLawn(bp);
        bp.markFoundation(0, 0, 10, 7);

        for (int x = 0; x <= 10; x++) {
            bp.setCobble(x, 0, 0);
            bp.setCobble(x, 0, 7);
            bp.set(x, 1, 0, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            bp.set(x, 1, 7, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        }
        for (int z = 0; z <= 7; z++) {
            bp.setCobble(0, 0, z);
            bp.setCobble(10, 0, z);
            bp.set(0, 1, z, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            bp.set(10, 1, z, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        }
        int[][] corners = {{0, 0}, {10, 0}, {0, 7}, {10, 7}};
        for (int[] corner : corners) {
            bp.set(corner[0], 1, corner[1], VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(corner[0], 2, corner[1], VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        }
        bp.set(0, 3, 7, fireflyJar());
        bp.set(10, 3, 7, fireflyJar());

        bp.fillCobble(1, 0, 1, 5, 0, 3);
        for (int y = 1; y <= 3; y++) {
            bp.set(1, y, 1, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(5, y, 1, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        }
        for (int y = 1; y <= 2; y++) {
            bp.set(1, y, 3, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(5, y, 3, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        }
        for (int x = 1; x <= 5; x++) {
            boolean trim = (x == 1 || x == 5);
            bp.set(x, 4, 1, trim ? VoxelBlueprint.twilightOakSlab(SlabType.BOTTOM) : VoxelBlueprint.canopySlab(SlabType.BOTTOM));
            bp.set(x, 3, 2, trim ? VoxelBlueprint.twilightOakSlab(SlabType.TOP) : VoxelBlueprint.canopySlab(SlabType.TOP));
            bp.set(x, 3, 3, trim ? VoxelBlueprint.twilightOakSlab(SlabType.BOTTOM) : VoxelBlueprint.canopySlab(SlabType.BOTTOM));
        }
        bp.set(2, 1, 1, Blocks.HAY_BLOCK.defaultBlockState());
        bp.set(2, 2, 1, Blocks.HAY_BLOCK.defaultBlockState());
        bp.set(3, 1, 1, Blocks.HAY_BLOCK.defaultBlockState());
        bp.set(4, 1, 1, Blocks.HAY_BLOCK.defaultBlockState());
        bp.set(3, 2, 1, standingLantern());

        bp.fillCobble(6, 0, 1, 9, 0, 2);
        bp.set(7, 0, 1, Blocks.WATER.defaultBlockState());
        bp.set(8, 0, 1, Blocks.WATER.defaultBlockState());

        bp.set(8, 1, 4, flower(3));
        bp.set(2, 1, 5, flower(1));
        bp.set(9, 1, 5, Blocks.SHORT_GRASS.defaultBlockState());

        bp.addSheep(3, 1, 5, DyeColor.WHITE);
        bp.addDeer(7, 1, 4);
        bp.addBoar(5, 1, 4);
        return bp;
    }

    static void buildPortalPoolBase(VoxelBlueprint bp) {
        fillLawn(bp);
        bp.fillCobble(2, 0, 2, 6, 0, 6);
        bp.markFoundation(2, 2, 6, 6);
        bp.placePathToDoor(4, 7, 8);

        // Raised 4x4 grass rim at y=1 around the 2x2 Twilight Portal pool (x=3..4, z=3..4)
        for (int x = 2; x <= 5; x++) {
            for (int z = 2; z <= 5; z++) {
                if (x >= 3 && x <= 4 && z >= 3 && z <= 4) {
                    bp.set(x, 1, z, TFBlocks.TWILIGHT_PORTAL.get().defaultBlockState());
                } else {
                    bp.set(x, 1, z, Blocks.GRASS_BLOCK.defaultBlockState());
                }
            }
        }
    }

    // Variant 0: Mossy Stone Arch Portal (林间花环石门传送门)
    private static VoxelBlueprint buildTwilightPortal() {
        VoxelBlueprint bp = new VoxelBlueprint(9, 8, 9, 4, false, true);
        buildPortalPoolBase(bp);

        // Stone stairs leading up from the front dirt path
        bp.set(3, 1, 6, VoxelBlueprint.cobbleStairState(3, 1, 6, Direction.NORTH, Half.BOTTOM));
        bp.set(4, 1, 6, VoxelBlueprint.cobbleStairState(4, 1, 6, Direction.NORTH, Half.BOTTOM));

        // 4 corner mossy-cobble & stone-brick arch pillars
        int[][] corners = {{1, 1}, {6, 1}, {1, 6}, {6, 6}};
        for (int[] corner : corners) {
            bp.setCobble(corner[0], 1, corner[1]);
            bp.setStoneBrick(corner[0], 2, corner[1]);
            bp.set(corner[0], 3, corner[1], VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(corner[0], 4, corner[1], VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(corner[0], 5, corner[1], VoxelBlueprint.twilightOakSlab(SlabType.BOTTOM));
        }

        // Timber arch beams spanning left/right & front/back
        for (int x = 2; x <= 5; x++) {
            bp.set(x, 4, 1, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
            bp.set(x, 4, 6, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
        }
        for (int z = 2; z <= 5; z++) {
            bp.set(1, 4, z, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Z));
            bp.set(6, 4, z, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Z));
        }
        bp.set(3, 3, 6, hangingLantern());
        bp.set(4, 3, 1, hangingLantern());

        // Flowers & firefly jars around the grass rim
        bp.set(2, 2, 2, fireflyJar());
        bp.set(5, 2, 2, flower(0));
        bp.set(3, 2, 2, flower(1));
        bp.set(4, 2, 2, flower(2));
        bp.set(2, 2, 3, flower(3));
        bp.set(2, 2, 4, flower(4));
        bp.set(5, 2, 3, flower(1));
        bp.set(5, 2, 4, flower(2));
        bp.set(2, 2, 5, flower(0));
        bp.set(5, 2, 5, fireflyJar());

        bp.set(1, 1, 3, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState());
        bp.set(1, 1, 4, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState());
        bp.set(6, 1, 3, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState());
        bp.set(6, 1, 4, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState());
        bp.set(3, 1, 1, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState());
        bp.set(4, 1, 1, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState());
        return bp;
    }
}
