package twilightmoonshine.structure;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BeetrootBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import twilightforest.init.TFBlocks;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.structure.TwilightVillageBlueprints.BuildingType;

import static twilightmoonshine.structure.TwilightVillageBlueprints.*;

final class TwilightVillageResidentialVariants {

    private TwilightVillageResidentialVariants() {}

    static VoxelBlueprint build(BuildingType type, int variant) {
        return switch (type) {
            case WELL_PLAZA -> variant == 1 ? buildWellPlazaB() : buildWellPlazaC();
            case SMALL_HOUSE -> variant == 1 ? buildSmallHouseB() : buildSmallHouseC();
            case MEDIUM_HOUSE -> variant == 1 ? buildMediumHouseB() : buildMediumHouseC();
            case BIG_HOUSE -> variant == 1 ? buildBigHouseB() : buildBigHouseC();
            case ANIMAL_PEN -> variant == 1 ? buildAnimalPenB() : buildAnimalPenC();
            case FARM_PLOT -> variant == 1 ? buildFarmPlotB() : buildFarmPlotC();
            case TWILIGHT_PORTAL -> variant == 1 ? buildTwilightPortalB() : buildTwilightPortalC();
            default -> throw new IllegalArgumentException("Not a residential type: " + type);
        };
    }

    private static VoxelBlueprint buildWellPlazaB() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 10, 11, 5, false, true);
        fillLawn(bp);
        bp.markFoundation(0, 0, 10, 10);

        for (int x = 1; x <= 9; x++) {
            for (int z = 1; z <= 9; z++) {
                if (Math.abs(x - 5) <= 4 && Math.abs(z - 5) <= 4 && Math.abs(x - 5) + Math.abs(z - 5) <= 6) {
                    bp.set(x, 0, z, Blocks.DIRT_PATH.defaultBlockState());
                }
            }
        }
        for (int x = 3; x <= 7; x++) {
            for (int z = 3; z <= 7; z++) {
                bp.setCobble(x, 0, z);
                if (x == 3 || x == 7 || z == 3 || z == 7) {
                    bp.setCobble(x, 1, z);
                } else {
                    bp.set(x, 0, z, Blocks.WATER.defaultBlockState());
                }
            }
        }
        int[][] posts = {{3, 3}, {7, 3}, {3, 7}, {7, 7}};
        for (int[] post : posts) {
            for (int y = 1; y <= 4; y++) {
                bp.set(post[0], y, post[1], VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            }
        }
        bp.buildGableRoofZ(3, 7, 3, 7, 5, VoxelBlueprint.RoofStyle.OAK_CANOPY_TRIM);
        bp.set(5, 5, 5, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Z));
        bp.set(3, 2, 2, Blocks.BELL.defaultBlockState()
            .setValue(BellBlock.FACING, Direction.SOUTH)
            .setValue(BellBlock.ATTACHMENT, BellAttachType.SINGLE_WALL));
        bp.set(2, 4, 5, hangingLantern());
        bp.set(8, 4, 5, hangingLantern());

        bp.set(1, 1, 5, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(1, 2, 5, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(1, 3, 5, fireflyJar());
        bp.set(9, 1, 5, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(9, 2, 5, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(9, 3, 5, fireflyJar());

        bp.placeBush(1, 1, 1, true);
        bp.placeBush(9, 1, 1, true);
        bp.placeBush(1, 1, 9, false);
        bp.placeBush(9, 1, 9, false);
        bp.set(2, 1, 1, flower(0));
        bp.set(8, 1, 1, flower(1));
        bp.set(2, 1, 9, flower(2));
        bp.set(8, 1, 9, flower(3));

        bp.addIronGolem(5, 1, 8);
        bp.addVillager(2, 1, 4, VillagerProfession.NONE);
        return bp;
    }

    private static VoxelBlueprint buildWellPlazaC() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 10, 11, 5, false, true);
        fillLawn(bp);
        bp.markFoundation(0, 0, 10, 10);

        for (int i = 0; i <= 10; i++) {
            for (int w = 4; w <= 6; w++) {
                bp.set(w, 0, i, (w == 5) ? VoxelBlueprint.stoneBrickState(w, 0, i) : VoxelBlueprint.cobbleState(w, 0, i));
                bp.set(i, 0, w, (w == 5) ? VoxelBlueprint.stoneBrickState(i, 0, w) : VoxelBlueprint.cobbleState(i, 0, w));
            }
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
        for (int y = 1; y <= 4; y++) {
            bp.set(3, y, 5, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(7, y, 5, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        }
        bp.set(3, 2, 3, Blocks.STONE_BRICK_WALL.defaultBlockState());
        bp.set(7, 2, 3, Blocks.STONE_BRICK_WALL.defaultBlockState());
        bp.set(3, 2, 7, Blocks.STONE_BRICK_WALL.defaultBlockState());
        bp.set(7, 2, 7, Blocks.STONE_BRICK_WALL.defaultBlockState());
        bp.set(3, 3, 7, fireflyJar());
        bp.set(7, 3, 7, fireflyJar());
        bp.set(3, 3, 3, standingLantern());
        bp.set(7, 3, 3, standingLantern());

        bp.buildGableRoofX(3, 7, 3, 7, 5, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);
        bp.set(5, 5, 5, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
        bp.set(2, 2, 5, Blocks.BELL.defaultBlockState()
            .setValue(BellBlock.FACING, Direction.EAST)
            .setValue(BellBlock.ATTACHMENT, BellAttachType.SINGLE_WALL));

        int[][] shrubs = {{2, 2}, {8, 2}, {2, 8}, {8, 8}};
        for (int idx = 0; idx < shrubs.length; idx++) {
            bp.placeBush(shrubs[idx][0], 1, shrubs[idx][1], idx % 2 == 0);
        }
        bp.set(1, 1, 2, flower(0));
        bp.set(9, 1, 2, flower(1));
        bp.set(1, 1, 8, flower(2));
        bp.set(9, 1, 8, flower(3));

        bp.addIronGolem(5, 1, 9);
        bp.addVillager(2, 1, 5, VillagerProfession.NONE);
        bp.addBabyVillager(8, 1, 5);
        return bp;
    }

    private static VoxelBlueprint buildSmallHouseB() {
        VoxelBlueprint bp = new VoxelBlueprint(9, 10, 8, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 6, 0, 6);
        bp.fill(3, 0, 2, 5, 0, 4, oakPlanks());
        bp.markFoundation(2, 1, 6, 6);
        bp.placePathToDoor(4, 6, 7);

        buildTimberShell(bp, 2, 6, 1, 5, 3);
        bp.buildGableRoofX(2, 6, 1, 5, 4, VoxelBlueprint.RoofStyle.OAK_CANOPY_TRIM);

        bp.setDoor(4, 1, 5, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.RIGHT);
        bp.set(2, 1, 6, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(6, 1, 6, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(2, 2, 6, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(6, 2, 6, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(2, 3, 6, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(6, 3, 6, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(3, 3, 6, hangingLantern());
        bp.set(2, 2, 3, canopyPane());
        bp.set(6, 2, 3, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.placeFlowerBox(5, 1, 6, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(1));
        bp.placeFirewoodPile(1, 1, 2, 2, Direction.Axis.Z);
        bp.placeBush(7, 1, 5, true);
        bp.set(7, 1, 6, flower(0));
        bp.set(1, 1, 6, flower(2));

        bp.setBed(3, 1, 3, Blocks.BED.lime(), Direction.NORTH);
        bp.setChest(5, 1, 2, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(5, 1, 4, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.set(4, 5, 3, hangingLantern());

        bp.addVillager(4, 1, 3, VillagerProfession.NONE);
        return bp;
    }

    private static VoxelBlueprint buildSmallHouseC() {
        VoxelBlueprint bp = new VoxelBlueprint(9, 10, 8, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 6, 0, 5);
        bp.fill(3, 0, 2, 5, 0, 4, oakPlanks());
        bp.markFoundation(2, 1, 6, 5);
        bp.placePathToDoor(4, 6, 7);

        buildStoneTimberShell(bp, 2, 6, 1, 5, 1, 3);
        bp.buildSteepGableRoofZ(2, 6, 1, 5, 4, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);

        bp.setDoor(4, 1, 5, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(4, 3, 6, true, true);
        bp.set(2, 2, 3, canopyPane());
        bp.set(6, 2, 3, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.placeBrickChimney(1, 1, 9, 2, false);
        bp.placeFlowerBox(6, 1, 6, Direction.SOUTH, TFBlocks.CANOPY_TRAPDOOR.get(), flower(3));
        bp.placeBush(7, 1, 4, true);
        bp.placeBush(1, 1, 5, false);
        bp.set(2, 1, 6, flower(0));

        bp.setBed(5, 1, 3, Blocks.BED.brown(), Direction.NORTH);
        bp.setChest(3, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(3, 1, 4, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.placeCeilingLantern(4, 4, 3);

        bp.addVillager(4, 1, 3, VillagerProfession.NONE);
        return bp;
    }

    private static VoxelBlueprint buildMediumHouseB() {
        VoxelBlueprint bp = new VoxelBlueprint(10, 10, 9, 5, true, true);
        fillLawn(bp);
        bp.fillCobble(1, 0, 1, 8, 0, 7);
        bp.fill(2, 0, 2, 7, 0, 4, oakPlanks());
        bp.fill(2, 0, 5, 4, 0, 6, oakPlanks());
        bp.markFoundation(1, 1, 8, 7);
        bp.placePathToDoor(6, 6, 8);

        buildTimberShell(bp, 1, 8, 1, 5, 3);
        buildTimberShell(bp, 1, 5, 3, 7, 3);
        bp.fillAir(2, 1, 3, 5, 3, 4);
        bp.fillAir(2, 1, 5, 4, 3, 5);
        bp.setCobble(1, 1, 3);
        bp.set(1, 2, 3, oakPlanks());
        bp.set(1, 3, 3, oakPlanks());
        bp.buildLGableRoof(1, 8, 1, 5, 1, 5, 3, 7, 4, VoxelBlueprint.RoofStyle.OAK_CANOPY_TRIM);

        bp.setDoor(6, 1, 5, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.setCobble(6, 0, 6);
        bp.set(7, 3, 6, hangingLantern());
        bp.set(3, 2, 7, canopyPane());
        bp.set(1, 2, 5, canopyPane());
        bp.set(8, 2, 3, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.set(6, 2, 1, canopyPane());
        bp.placeFlowerBox(3, 1, 8, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(0));
        bp.placeBush(8, 1, 6, true);
        bp.set(8, 1, 7, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(8, 2, 7, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(8, 3, 7, fireflyJar());
        bp.placeFirewoodPile(9, 1, 2, 2, Direction.Axis.Z);

        bp.setBed(2, 1, 6, Blocks.BED.green(), Direction.NORTH);
        bp.setBed(7, 1, 3, Blocks.BED.white(), Direction.NORTH);
        bp.setChest(4, 1, 2, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(5, 1, 2, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.set(4, 5, 3, hangingLantern());

        bp.addVillager(5, 1, 4, VillagerProfession.NONE);
        bp.addVillager(3, 1, 4, VillagerProfession.NONE);
        return bp;
    }

    private static VoxelBlueprint buildMediumHouseC() {
        VoxelBlueprint bp = new VoxelBlueprint(10, 10, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 7, 0, 6);
        bp.fill(3, 0, 2, 6, 0, 5, oakPlanks());
        bp.markFoundation(2, 1, 7, 6);
        bp.placePathToDoor(4, 7, 8);

        buildStoneTimberShell(bp, 2, 7, 1, 6, 1, 3);
        bp.buildGableRoofZ(2, 7, 1, 6, 4, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);

        bp.setDoor(4, 1, 6, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(4, 3, 7, true, false);
        bp.set(6, 2, 6, canopyPane());
        bp.set(2, 2, 3, canopyPane());
        bp.set(2, 2, 4, canopyPane());
        bp.set(7, 2, 3, canopyPane());
        bp.set(7, 2, 4, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.set(5, 2, 1, canopyPane());
        bp.placeFlowerBox(6, 1, 7, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(2));
        bp.placeBrickChimney(8, 1, 8, 2, false);
        bp.placeBush(1, 1, 6, true);
        bp.placeBush(8, 1, 6, false);
        bp.set(2, 1, 7, flower(1));

        bp.setBed(3, 1, 3, Blocks.BED.lime(), Direction.NORTH);
        bp.setBed(6, 1, 3, Blocks.BED.brown(), Direction.NORTH);
        bp.setChest(4, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(5, 1, 2, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.placeCeilingLantern(4, 4, 4);

        bp.addVillager(4, 1, 4, VillagerProfession.NONE);
        bp.addVillager(5, 1, 4, VillagerProfession.NONE);
        return bp;
    }

    private static VoxelBlueprint buildBigHouseB() {
        VoxelBlueprint bp = new VoxelBlueprint(13, 14, 11, 7, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 2, 10, 0, 9);
        bp.fill(3, 0, 3, 9, 0, 6, oakPlanks());
        bp.fill(3, 0, 7, 5, 0, 8, oakPlanks());
        bp.markFoundation(2, 2, 10, 9);
        bp.placePathToDoor(7, 8, 10);

        buildStoneTimberShell(bp, 2, 10, 2, 7, 3, 6);
        buildStoneTimberShell(bp, 2, 6, 4, 9, 3, 6);
        bp.fillAir(3, 1, 4, 6, 6, 6);
        bp.fillAir(3, 1, 7, 5, 6, 7);
        for (int y = 1; y <= 3; y++) {
            bp.setStoneBrick(2, y, 4);
        }
        for (int y = 4; y <= 6; y++) {
            bp.set(2, y, 4, oakPlanks());
        }
        bp.fill(3, 4, 3, 9, 4, 6, oakPlanks());
        bp.fill(3, 4, 7, 5, 4, 8, oakPlanks());
        bp.buildLGableRoof(2, 10, 2, 7, 2, 6, 4, 9, 7, VoxelBlueprint.RoofStyle.OAK_CANOPY_TRIM);
        bp.setAir(4, 9, 6);
        bp.setAir(4, 9, 7);
        bp.setAir(4, 9, 8);
        bp.set(4, 9, 5, hangingLantern());
        bp.set(4, 10, 5, VoxelBlueprint.twilightOakStairs(Direction.NORTH, Half.BOTTOM));

        bp.setDoor(8, 1, 7, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.setStoneBrick(8, 0, 8);
        bp.placeDoorAwning(8, 4, 8, true, true);
        bp.set(4, 2, 9, canopyPane());
        bp.set(4, 6, 9, canopyPane());
        bp.set(8, 6, 7, canopyPane());
        bp.set(2, 2, 5, canopyPane());
        bp.set(2, 6, 5, canopyPane());
        bp.set(10, 2, 4, canopyPane());
        bp.set(10, 6, 4, canopyPane());
        bp.set(6, 2, 2, canopyPane());
        bp.set(6, 6, 2, canopyPane());

        bp.placeFlowerBox(4, 1, 10, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(0));
        bp.placeBrickChimney(11, 1, 12, 3, true);
        bp.placeBush(1, 1, 9, true);
        bp.placeBush(10, 1, 9, true);
        bp.placeFirewoodPile(11, 1, 6, 2, Direction.Axis.Z);
        bp.set(9, 0, 9, Blocks.GRASS_BLOCK.defaultBlockState());
        bp.set(9, 1, 9, flower(2));

        bp.setBed(3, 1, 8, Blocks.BED.green(), Direction.NORTH);
        bp.setBed(9, 1, 5, Blocks.BED.lime(), Direction.NORTH);
        bp.setBed(4, 5, 7, Blocks.BED.white(), Direction.NORTH);
        bp.setChest(3, 1, 5, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.EAST, LOOT_HOUSE);
        bp.setChest(9, 5, 4, TFBlocks.CANOPY_CHEST.get(), Direction.WEST, LOOT_HOUSE);
        bp.set(3, 1, 6, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.setAir(6, 4, 3);
        bp.setAir(7, 4, 3);
        bp.setAir(8, 4, 3);
        bp.set(8, 1, 3, VoxelBlueprint.twilightOakStairs(Direction.WEST, Half.BOTTOM));
        bp.set(7, 2, 3, VoxelBlueprint.twilightOakStairs(Direction.WEST, Half.BOTTOM));
        bp.set(6, 3, 3, VoxelBlueprint.twilightOakStairs(Direction.WEST, Half.BOTTOM));
        bp.set(5, 4, 3, VoxelBlueprint.twilightOakStairs(Direction.WEST, Half.BOTTOM));
        bp.set(6, 5, 4, oakBanister(Direction.NORTH));
        bp.set(7, 5, 4, oakBanister(Direction.NORTH));
        bp.set(8, 5, 4, oakBanister(Direction.NORTH));
        bp.set(6, 3, 5, hangingLantern());

        bp.addVillager(6, 1, 5, VillagerProfession.NONE);
        bp.addVillager(7, 1, 5, VillagerProfession.NONE);
        bp.addBabyVillager(4, 1, 7);
        return bp;
    }

    private static VoxelBlueprint buildBigHouseC() {
        VoxelBlueprint bp = new VoxelBlueprint(13, 14, 11, 5, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 2, 10, 0, 8);
        bp.fill(3, 0, 3, 9, 0, 7, oakPlanks());
        bp.markFoundation(2, 2, 10, 8);
        bp.placePathToDoor(5, 9, 10);

        buildStoneTimberShell(bp, 2, 9, 2, 7, 4, 7);
        bp.fill(3, 4, 3, 8, 4, 6, oakPlanks());
        for (int x = 2; x <= 9; x++) {
            bp.set(x, 4, 8, oakPlanks());
            bp.set(x, 5, 8, oakBanister(Direction.SOUTH));
        }
        bp.set(2, 1, 8, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(2, 2, 8, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(2, 3, 8, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(9, 1, 8, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(9, 2, 8, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(9, 3, 8, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(10, 1, 4, VoxelBlueprint.twilightOakStairs(Direction.SOUTH, Half.BOTTOM));
        bp.set(10, 2, 5, VoxelBlueprint.twilightOakStairs(Direction.SOUTH, Half.BOTTOM));
        bp.set(10, 3, 6, VoxelBlueprint.twilightOakStairs(Direction.SOUTH, Half.BOTTOM));
        bp.set(10, 4, 7, VoxelBlueprint.twilightOakStairs(Direction.SOUTH, Half.BOTTOM));
        bp.set(10, 4, 8, oakPlanks());
        bp.set(10, 1, 5, oakPlanks());
        bp.set(10, 1, 6, oakPlanks());
        bp.set(10, 2, 6, oakPlanks());
        bp.set(10, 1, 7, oakPlanks());
        bp.set(10, 2, 7, oakPlanks());
        bp.set(10, 3, 7, oakPlanks());
        bp.set(10, 1, 8, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(10, 2, 8, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(10, 3, 8, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(9, 5, 8, Blocks.AIR.defaultBlockState());

        bp.buildGableRoofX(2, 9, 2, 7, 8, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);
        bp.set(3, 3, 8, hangingLantern());
        bp.set(8, 3, 8, hangingLantern());

        bp.setDoor(5, 1, 7, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.setDoor(6, 5, 7, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.RIGHT);
        bp.set(3, 2, 7, canopyPane());
        bp.set(7, 2, 7, canopyPane());
        bp.set(4, 6, 7, canopyPane());
        bp.set(8, 6, 7, canopyPane());
        bp.set(2, 2, 4, canopyPane());
        bp.set(2, 6, 4, canopyPane());
        bp.set(5, 2, 2, canopyPane());
        bp.set(6, 6, 2, canopyPane());

        bp.placeBrickChimney(1, 1, 12, 3, true);
        bp.placeFlowerBox(3, 1, 9, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(1));
        bp.placeFlowerBox(8, 1, 9, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(0));
        bp.placeBush(1, 1, 8, true);
        bp.placeBush(11, 1, 8, true);
        bp.set(11, 1, 6, flower(3));

        bp.setBed(3, 1, 4, Blocks.BED.green(), Direction.NORTH);
        bp.setBed(7, 1, 4, Blocks.BED.brown(), Direction.NORTH);
        bp.setBed(3, 5, 4, Blocks.BED.lime(), Direction.NORTH);
        bp.setChest(5, 1, 3, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.setChest(7, 5, 3, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(5, 3, 5, hangingLantern());
        bp.placeCeilingLantern(5, 7, 5);

        bp.addVillager(5, 1, 5, VillagerProfession.NONE);
        bp.addVillager(6, 1, 5, VillagerProfession.NONE);
        bp.addBabyVillager(4, 1, 5);
        return bp;
    }

    private static VoxelBlueprint buildAnimalPenB() {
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
        bp.set(0, 1, 7, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(0, 2, 7, fireflyJar());
        bp.set(10, 1, 7, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(10, 2, 7, fireflyJar());

        bp.fillCobble(6, 0, 1, 9, 0, 4);
        for (int y = 1; y <= 3; y++) {
            bp.set(6, y, 1, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(9, y, 1, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(6, y, 4, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(9, y, 4, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        }
        for (int z = 2; z <= 3; z++) {
            bp.set(9, 1, z, oakPlanks());
            bp.set(9, 2, z, oakPlanks());
            bp.set(9, 3, z, oakPlanks());
        }
        for (int x = 7; x <= 8; x++) {
            bp.set(x, 1, 1, oakPlanks());
            bp.set(x, 2, 1, oakPlanks());
            bp.set(x, 3, 1, oakPlanks());
        }
        bp.buildGableRoofX(6, 9, 1, 4, 4, VoxelBlueprint.RoofStyle.OAK_CANOPY_TRIM);
        bp.set(7, 1, 2, Blocks.HAY_BLOCK.defaultBlockState());
        bp.set(8, 1, 2, Blocks.HAY_BLOCK.defaultBlockState());
        bp.set(8, 2, 2, Blocks.HAY_BLOCK.defaultBlockState());

        bp.fillCobble(1, 0, 1, 4, 0, 2);
        bp.set(2, 0, 1, Blocks.WATER.defaultBlockState());
        bp.set(3, 0, 1, Blocks.WATER.defaultBlockState());
        bp.set(2, 1, 5, flower(0));
        bp.set(4, 1, 4, flower(1));

        bp.addBoar(3, 1, 5);
        bp.addBoar(6, 1, 5);
        bp.addSheep(8, 1, 5, DyeColor.LIGHT_GRAY);
        return bp;
    }

    private static VoxelBlueprint buildAnimalPenC() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 7, 8, 5, false, true);
        fillLawn(bp);
        bp.markFoundation(0, 0, 10, 7);

        for (int x = 0; x <= 10; x++) {
            bp.setCobble(x, 0, 0);
            bp.setCobble(x, 0, 7);
            bp.setCobbleWall(x, 1, 0);
            if (x != 5) {
                bp.set(x, 1, 7, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            }
        }
        for (int z = 0; z <= 7; z++) {
            bp.setCobble(0, 0, z);
            bp.setCobble(10, 0, z);
            bp.setCobbleWall(0, 1, z);
            bp.setCobbleWall(10, 1, z);
        }
        bp.set(0, 2, 7, standingLantern());
        bp.set(10, 2, 7, standingLantern());

        bp.fillCobble(3, 0, 1, 7, 0, 3);
        for (int y = 1; y <= 3; y++) {
            bp.set(3, y, 1, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(7, y, 1, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(3, y, 3, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(7, y, 3, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        }
        bp.buildGableRoofX(3, 7, 1, 3, 4, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);
        bp.set(4, 1, 1, Blocks.HAY_BLOCK.defaultBlockState());
        bp.set(5, 1, 1, Blocks.HAY_BLOCK.defaultBlockState());
        bp.set(6, 1, 1, Blocks.HAY_BLOCK.defaultBlockState());
        bp.set(5, 2, 1, Blocks.HAY_BLOCK.defaultBlockState());
        bp.placeCeilingLantern(5, 3, 3);
        bp.placeBush(1, 1, 1, true);
        bp.placeBush(9, 1, 1, false);
        bp.set(2, 1, 5, flower(2));
        bp.set(8, 1, 5, flower(3));

        bp.addDeer(2, 1, 4);
        bp.addDeer(5, 1, 5);
        bp.addSheep(8, 1, 4, DyeColor.WHITE);
        return bp;
    }

    private static VoxelBlueprint buildFarmPlotB() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 7, 9, 5, false, true);
        fillLawn(bp);
        bp.markFoundation(0, 0, 10, 8);
        for (int x = 0; x <= 10; x++) {
            bp.setStoneBrick(x, 0, 0);
            bp.setStoneBrick(x, 0, 8);
        }
        for (int z = 0; z <= 8; z++) {
            bp.setStoneBrick(0, 0, z);
            bp.setStoneBrick(10, 0, z);
        }
        BlockState wetFarm = Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7);
        BlockState wheat = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7);
        BlockState carrots = Blocks.CARROTS.defaultBlockState().setValue(CropBlock.AGE, 7);
        BlockState potatoes = Blocks.POTATOES.defaultBlockState().setValue(CropBlock.AGE, 7);

        for (int x = 1; x <= 9; x++) {
            bp.set(x, 0, 4, (x >= 2 && x <= 8) ? Blocks.WATER.defaultBlockState() : VoxelBlueprint.cobbleState(x, 0, 4));
            for (int z = 1; z <= 3; z++) {
                bp.set(x, 0, z, wetFarm);
                bp.set(x, 1, z, x <= 5 ? wheat : carrots);
            }
            for (int z = 5; z <= 7; z++) {
                bp.set(x, 0, z, wetFarm);
                bp.set(x, 1, z, x <= 5 ? potatoes : wheat);
            }
        }
        bp.set(5, 0, 8, Blocks.DIRT_PATH.defaultBlockState());
        bp.set(5, 0, 4, VoxelBlueprint.cobbleState(5, 0, 4));
        bp.set(5, 1, 4, VoxelBlueprint.twilightOakSlab(SlabType.BOTTOM));
        bp.set(1, 1, 4, Blocks.COMPOSTER.defaultBlockState());
        bp.set(9, 1, 4, Blocks.HAY_BLOCK.defaultBlockState());
        bp.set(9, 2, 4, fireflyJar());

        for (int x = 0; x <= 10; x++) {
            bp.set(x, 3, 0, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
            if (x >= 1 && x <= 9) {
                bp.set(x, 4, 0, VoxelBlueprint.twilightOakSlab(SlabType.BOTTOM));
            }
        }
        for (int y = 1; y <= 3; y++) {
            bp.set(0, y, 0, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(5, y, 0, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(10, y, 0, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        }
        bp.set(3, 2, 0, hangingLantern());
        bp.set(7, 2, 0, hangingLantern());
        bp.set(0, 1, 8, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(0, 2, 8, fireflyJar());
        bp.set(10, 1, 8, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(10, 2, 8, fireflyJar());

        bp.addVillager(5, 1, 8, VillagerProfession.FARMER);
        return bp;
    }

    private static VoxelBlueprint buildFarmPlotC() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 7, 9, 5, false, true);
        fillLawn(bp);
        bp.markFoundation(0, 0, 10, 8);
        for (int x = 0; x <= 10; x++) {
            bp.set(x, 0, 0, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
            bp.set(x, 0, 8, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
            if (x != 5) {
                bp.set(x, 1, 8, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            }
            bp.set(x, 1, 0, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        }
        for (int z = 0; z <= 8; z++) {
            bp.set(0, 0, z, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Z));
            bp.set(10, 0, z, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Z));
            bp.set(0, 1, z, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            bp.set(10, 1, z, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        }
        bp.set(5, 0, 8, Blocks.DIRT_PATH.defaultBlockState());

        BlockState wetFarm = Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7);
        BlockState wheat = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7);
        BlockState beets = Blocks.BEETROOTS.defaultBlockState().setValue(BeetrootBlock.AGE, 3);
        BlockState carrots = Blocks.CARROTS.defaultBlockState().setValue(CropBlock.AGE, 7);
        BlockState potatoes = Blocks.POTATOES.defaultBlockState().setValue(CropBlock.AGE, 7);

        for (int x = 1; x <= 9; x++) {
            for (int z = 1; z <= 7; z++) {
                if (x == 5 && z == 4) {
                    bp.set(x, 0, z, Blocks.WATER.defaultBlockState());
                } else if (x == 5 || z == 4) {
                    bp.set(x, 0, z, Blocks.DIRT_PATH.defaultBlockState());
                } else {
                    bp.set(x, 0, z, wetFarm);
                    bp.set(x, 1, z, (x < 5 && z < 4) ? wheat : (x > 5 && z < 4) ? carrots : (x < 5) ? potatoes : beets);
                }
            }
        }
        bp.set(5, 1, 1, Blocks.COMPOSTER.defaultBlockState());
        bp.set(4, 1, 4, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(4, 2, 4, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(4, 3, 4, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
        bp.set(5, 3, 4, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
        bp.set(6, 3, 4, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
        bp.set(6, 1, 4, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(6, 2, 4, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(5, 2, 4, hangingLantern());
        bp.set(5, 4, 4, VoxelBlueprint.canopySlab(SlabType.BOTTOM));

        bp.addVillager(5, 1, 6, VillagerProfession.FARMER);
        return bp;
    }

    // Variant 1: Twilight Oak Pergola Portal (暮色凉亭传送门)
    private static VoxelBlueprint buildTwilightPortalB() {
        VoxelBlueprint bp = new VoxelBlueprint(9, 8, 9, 4, false, true);
        buildPortalPoolBase(bp);

        // Wide welcoming oak stairs at front
        bp.set(3, 1, 6, VoxelBlueprint.twilightOakStairs(Direction.NORTH, Half.BOTTOM));
        bp.set(4, 1, 6, VoxelBlueprint.twilightOakStairs(Direction.NORTH, Half.BOTTOM));

        // 4 stripped canopy posts + open slatted pergola roof (flat timber slats, no hip roof)
        int[][] posts = {{1, 1}, {6, 1}, {1, 6}, {6, 6}};
        for (int[] post : posts) {
            bp.setCobble(post[0], 1, post[1]);
            for (int y = 2; y <= 4; y++) {
                bp.set(post[0], y, post[1], VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            }
            bp.set(post[0], 5, post[1], VoxelBlueprint.twilightOakSlab(SlabType.BOTTOM));
        }
        // Open pergola slats across Z at y=5
        for (int x = 1; x <= 6; x++) {
            bp.set(x, 5, 1, VoxelBlueprint.twilightOakSlab(SlabType.BOTTOM));
            bp.set(x, 5, 3, VoxelBlueprint.twilightOakSlab(SlabType.BOTTOM));
            bp.set(x, 5, 4, VoxelBlueprint.twilightOakSlab(SlabType.BOTTOM));
            bp.set(x, 5, 6, VoxelBlueprint.twilightOakSlab(SlabType.BOTTOM));
        }
        for (int z = 2; z <= 5; z++) {
            bp.set(1, 5, z, VoxelBlueprint.canopySlab(SlabType.BOTTOM));
            bp.set(6, 5, z, VoxelBlueprint.canopySlab(SlabType.BOTTOM));
        }

        // Corner hanging lanterns & side wooden benches/planters
        bp.set(2, 4, 2, hangingLantern());
        bp.set(5, 4, 5, hangingLantern());
        bp.set(1, 1, 3, VoxelBlueprint.twilightOakStairs(Direction.EAST, Half.BOTTOM));
        bp.set(1, 1, 4, VoxelBlueprint.twilightOakStairs(Direction.EAST, Half.BOTTOM));
        bp.set(6, 1, 3, VoxelBlueprint.twilightOakStairs(Direction.WEST, Half.BOTTOM));
        bp.set(6, 1, 4, VoxelBlueprint.twilightOakStairs(Direction.WEST, Half.BOTTOM));
        bp.set(3, 1, 1, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(4, 1, 1, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());

        // Lush floral & mushroom rim around the 2x2 portal
        bp.set(2, 2, 2, flower(2));
        bp.set(3, 2, 2, flower(0));
        bp.set(4, 2, 2, flower(3));
        bp.set(5, 2, 2, fireflyJar());
        bp.set(2, 2, 3, flower(1));
        bp.set(2, 2, 4, flower(4));
        bp.set(5, 2, 3, flower(4));
        bp.set(5, 2, 4, flower(0));
        bp.set(2, 2, 5, fireflyJar());
        bp.set(5, 2, 5, flower(1));
        return bp;
    }

    // Variant 2: Moonlit Standing-Stone Portal (古月石祭坛传送门)
    private static VoxelBlueprint buildTwilightPortalC() {
        VoxelBlueprint bp = new VoxelBlueprint(9, 8, 9, 4, false, true);
        buildPortalPoolBase(bp);

        BlockState moonRock = TwilightMoonshine.MOON_ROCK.get().defaultBlockState();
        BlockState moonBrick = TwilightMoonshine.MOON_STONE.get().defaultBlockState();
        BlockState moonSlab = TwilightMoonshine.MOON_STONE_SLAB.get().defaultBlockState();

        // Moonstone brick front steps
        bp.set(3, 1, 6, TwilightMoonshine.MOON_STONE_STAIRS.get().defaultBlockState()
            .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
            .setValue(BlockStateProperties.HALF, Half.BOTTOM));
        bp.set(4, 1, 6, TwilightMoonshine.MOON_STONE_STAIRS.get().defaultBlockState()
            .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
            .setValue(BlockStateProperties.HALF, Half.BOTTOM));

        // 4 weathered standing-stone obelisks with Moon Stone accents & top lanterns
        int[][] obelisks = {{1, 1}, {6, 1}, {1, 6}, {6, 6}};
        for (int idx = 0; idx < obelisks.length; idx++) {
            int ox = obelisks[idx][0];
            int oz = obelisks[idx][1];
            bp.setCobble(ox, 1, oz);
            bp.set(ox, 2, oz, moonBrick);
            bp.set(ox, 3, oz, moonRock);
            if (idx < 2) {
                bp.set(ox, 4, oz, moonBrick);
                bp.set(ox, 5, oz, standingLantern());
            } else {
                bp.set(ox, 4, oz, standingLantern());
            }
        }

        // Back moonstone altar stone & low mossy border
        bp.set(3, 1, 1, moonRock);
        bp.set(4, 1, 1, moonRock);
        bp.set(3, 2, 1, moonSlab);
        bp.set(4, 2, 1, moonSlab);
        bp.set(1, 1, 3, Blocks.MOSS_BLOCK.defaultBlockState());
        bp.set(1, 1, 4, Blocks.MOSS_BLOCK.defaultBlockState());
        bp.set(6, 1, 3, Blocks.MOSS_BLOCK.defaultBlockState());
        bp.set(6, 1, 4, Blocks.MOSS_BLOCK.defaultBlockState());

        // Ring of Twilight flowers & firefly jars
        bp.set(2, 2, 2, fireflyJar());
        bp.set(3, 2, 2, flower(4));
        bp.set(4, 2, 2, flower(1));
        bp.set(5, 2, 2, fireflyJar());
        bp.set(2, 2, 3, flower(0));
        bp.set(2, 2, 4, flower(2));
        bp.set(5, 2, 3, flower(3));
        bp.set(5, 2, 4, flower(0));
        bp.set(2, 2, 5, flower(1));
        bp.set(5, 2, 5, flower(2));
        return bp;
    }
}
