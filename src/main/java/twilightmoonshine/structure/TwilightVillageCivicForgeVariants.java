package twilightmoonshine.structure;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.BlastFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import twilightforest.init.TFBlocks;
import twilightmoonshine.structure.TwilightVillageBlueprints.BuildingType;

import static twilightmoonshine.structure.TwilightVillageBlueprints.*;

final class TwilightVillageCivicForgeVariants {

    private TwilightVillageCivicForgeVariants() {}

    static VoxelBlueprint build(BuildingType type, int variant) {
        return switch (type) {
            case LIBRARY -> variant == 1 ? buildLibraryB() : buildLibraryC();
            case CARTOGRAPHER_HOUSE -> variant == 1 ? buildCartographerB() : buildCartographerC();
            case TEMPLE -> variant == 1 ? buildTempleB() : buildTempleC();
            case WEAPONSMITH_FORGE -> variant == 1 ? buildWeaponsmithB() : buildWeaponsmithC();
            case ARMORER_HOUSE -> variant == 1 ? buildArmorerB() : buildArmorerC();
            case TOOLSMITH_HOUSE -> variant == 1 ? buildToolsmithB() : buildToolsmithC();
            default -> throw new IllegalArgumentException("Not a civic/forge type: " + type);
        };
    }

    private static VoxelBlueprint buildLibraryB() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 12, 9, 6, true, true);
        fillLawn(bp);
        bp.fillCobble(1, 0, 1, 9, 0, 7);
        bp.fill(2, 0, 2, 8, 0, 4, oakPlanks());
        bp.fill(2, 0, 5, 4, 0, 6, oakPlanks());
        bp.markFoundation(1, 1, 9, 7);
        bp.placePathToDoor(6, 6, 8);

        buildStoneTimberShell(bp, 1, 9, 1, 5, 1, 4);
        buildStoneTimberShell(bp, 1, 5, 3, 7, 1, 4);
        bp.fillAir(2, 1, 3, 5, 4, 4);
        bp.fillAir(2, 1, 5, 4, 4, 5);
        bp.setStoneBrick(1, 1, 3);
        for (int y = 2; y <= 4; y++) {
            bp.set(1, y, 3, oakPlanks());
        }
        bp.buildLGableRoof(1, 9, 1, 5, 1, 5, 3, 7, 5, VoxelBlueprint.RoofStyle.OAK_CANOPY_TRIM);

        bp.setDoor(7, 1, 5, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.setStoneBrick(7, 0, 6);
        bp.set(8, 4, 6, hangingLantern());
        bp.set(3, 2, 7, canopyPane());
        bp.set(3, 3, 7, canopyPane());
        bp.set(1, 2, 5, canopyPane());
        bp.set(9, 2, 3, canopyPane());
        bp.set(5, 2, 1, canopyPane());
        bp.set(7, 2, 1, canopyPane());

        bp.placeFlowerBox(3, 1, 8, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(2));
        bp.set(8, 1, 7, VoxelBlueprint.twilightOakStairs(Direction.NORTH, Half.BOTTOM));
        bp.set(9, 1, 7, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        bp.set(9, 2, 7, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(9, 3, 7, fireflyJar());
        bp.placeBush(1, 1, 8, true);
        bp.set(6, 0, 7, Blocks.GRASS_BLOCK.defaultBlockState());
        bp.set(6, 1, 7, flower(0));

        for (int z = 2; z <= 6; z++) {
            bp.set(2, 1, z, TFBlocks.CANOPY_BOOKSHELF.get().defaultBlockState());
        }
        bp.set(2, 2, 2, TFBlocks.CHISELED_CANOPY_BOOKSHELF.get().defaultBlockState());
        bp.set(8, 1, 2, TFBlocks.CANOPY_BOOKSHELF.get().defaultBlockState());
        bp.set(5, 1, 2, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.SOUTH));
        bp.setChest(6, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_LIBRARY);
        bp.set(5, 6, 3, hangingLantern());

        bp.addVillager(5, 1, 4, VillagerProfession.LIBRARIAN);
        return bp;
    }

    private static VoxelBlueprint buildLibraryC() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 12, 9, 5, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 8, 0, 6);
        bp.fill(3, 0, 2, 7, 0, 5, oakPlanks());
        bp.markFoundation(2, 1, 8, 6);
        bp.placePathToDoor(5, 7, 8);

        buildStoneTimberShell(bp, 2, 8, 1, 6, 1, 4);
        bp.buildGableRoofX(2, 8, 1, 6, 5, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);
        bp.placeFrontDormer(5, 6, 6, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);

        bp.setDoor(5, 1, 6, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.RIGHT);
        bp.set(4, 4, 7, hangingLantern());
        bp.set(6, 4, 7, hangingLantern());

        bp.set(3, 2, 6, canopyPane());
        bp.set(3, 3, 6, canopyPane());
        bp.set(7, 2, 6, canopyPane());
        bp.set(7, 3, 6, canopyPane());
        bp.set(2, 2, 3, canopyPane());
        bp.set(2, 2, 4, canopyPane());
        bp.set(8, 2, 3, canopyPane());
        bp.set(8, 2, 4, canopyPane());
        bp.set(5, 2, 1, canopyPane());

        bp.placeFlowerBox(3, 1, 7, Direction.SOUTH, TFBlocks.CANOPY_TRAPDOOR.get(), flower(1));
        bp.placeFlowerBox(7, 1, 7, Direction.SOUTH, TFBlocks.CANOPY_TRAPDOOR.get(), flower(3));
        bp.placeBrickChimney(9, 1, 10, 2, false);
        bp.placeBush(1, 1, 6, true);
        bp.placeBush(9, 1, 6, false);

        for (int z = 2; z <= 5; z++) {
            bp.set(3, 1, z, TFBlocks.CANOPY_BOOKSHELF.get().defaultBlockState());
            bp.set(7, 1, z, TFBlocks.CANOPY_BOOKSHELF.get().defaultBlockState());
        }
        bp.set(5, 1, 2, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.SOUTH));
        bp.setChest(6, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_LIBRARY);
        bp.placeCeilingLantern(5, 5, 4);

        bp.addVillager(5, 1, 4, VillagerProfession.LIBRARIAN);
        return bp;
    }

    private static VoxelBlueprint buildCartographerB() {
        VoxelBlueprint bp = new VoxelBlueprint(9, 13, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 6, 0, 6);
        bp.fill(3, 0, 2, 5, 0, 5, oakPlanks());
        bp.markFoundation(2, 1, 6, 6);
        bp.placePathToDoor(4, 7, 8);

        buildTimberShell(bp, 2, 6, 1, 6, 3);
        bp.buildGableRoofX(2, 6, 1, 6, 4, VoxelBlueprint.RoofStyle.OAK_CANOPY_TRIM);
        bp.fill(3, 7, 3, 5, 7, 4, oakPlanks());
        bp.set(3, 8, 4, oakBanister(Direction.SOUTH));
        bp.set(5, 8, 4, oakBanister(Direction.SOUTH));
        bp.set(3, 8, 3, fireflyJar());
        placeRooftopTelescope(bp, 4, 8, 3, Direction.SOUTH);

        bp.setDoor(4, 1, 6, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(3, 3, 7, hangingLantern());
        bp.set(2, 2, 3, canopyPane());
        bp.set(2, 2, 4, canopyPane());
        bp.set(6, 2, 3, canopyPane());
        bp.set(6, 2, 4, canopyPane());
        bp.set(4, 2, 1, canopyPane());

        bp.placeFlowerBox(5, 1, 7, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(0));
        bp.placeFirewoodPile(7, 1, 2, 2, Direction.Axis.Z);
        bp.placeBush(1, 1, 6, true);
        bp.set(7, 1, 6, flower(2));

        bp.set(3, 1, 2, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        bp.setChest(5, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_LIBRARY);
        bp.set(5, 1, 4, TFBlocks.CANOPY_BOOKSHELF.get().defaultBlockState());
        bp.placeCeilingLantern(4, 4, 4);

        bp.addVillager(4, 1, 4, VillagerProfession.CARTOGRAPHER);
        return bp;
    }

    private static VoxelBlueprint buildCartographerC() {
        VoxelBlueprint bp = new VoxelBlueprint(9, 13, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 6, 0, 7);
        bp.fill(3, 0, 2, 5, 0, 4, oakPlanks());
        bp.markFoundation(2, 1, 6, 7);
        bp.placePathToDoor(4, 7, 8);

        buildStoneTimberShell(bp, 2, 6, 1, 5, 1, 3);
        bp.buildFrontPorchGableX(2, 6, 1, 5, 1, 4, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);
        bp.set(4, 7, 3, oakPlanks());
        placeRooftopTelescope(bp, 4, 8, 3, Direction.WEST);
        for (int y = 1; y <= 3; y++) {
            bp.set(2, y, 7, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(6, y, 7, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        }
        bp.set(3, 1, 7, oakBanister(Direction.SOUTH));
        bp.set(5, 1, 7, oakBanister(Direction.SOUTH));
        bp.set(3, 3, 6, hangingLantern());
        bp.set(5, 3, 6, fireflyJar());

        bp.setDoor(4, 1, 5, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(2, 2, 3, canopyPane());
        bp.set(6, 2, 3, canopyPane());
        bp.set(4, 2, 1, canopyPane());

        bp.placeBrickChimney(7, 1, 8, 2, false);
        bp.placeBush(1, 1, 6, true);
        bp.set(7, 1, 6, flower(1));
        bp.set(1, 1, 7, flower(3));

        bp.set(3, 1, 2, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        bp.setChest(5, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_LIBRARY);
        bp.set(4, 5, 3, hangingLantern());

        bp.addVillager(4, 1, 3, VillagerProfession.CARTOGRAPHER);
        return bp;
    }

    private static VoxelBlueprint buildTempleB() {
        VoxelBlueprint bp = new VoxelBlueprint(9, 14, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 6, 0, 7);
        bp.fill(3, 0, 2, 5, 0, 6, VoxelBlueprint.stoneBrickState(3, 0, 2));
        bp.markFoundation(2, 1, 6, 7);
        bp.placePathToDoor(4, 8, 8);

        buildStoneTimberShell(bp, 2, 6, 1, 7, 3, 5);
        bp.buildSteepGableRoofZ(2, 6, 1, 7, 6, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);
        bp.set(4, 7, 8, Blocks.BELL.defaultBlockState()
            .setValue(BellBlock.FACING, Direction.SOUTH)
            .setValue(BellBlock.ATTACHMENT, BellAttachType.CEILING));
        bp.set(4, 8, 8, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));

        bp.setDoor(4, 1, 7, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(4, 4, 8, true, false);
        bp.set(2, 2, 3, canopyPane());
        bp.set(2, 3, 3, canopyPane());
        bp.set(2, 2, 5, canopyPane());
        bp.set(2, 3, 5, canopyPane());
        bp.set(6, 2, 3, canopyPane());
        bp.set(6, 3, 3, canopyPane());
        bp.set(6, 2, 5, canopyPane());
        bp.set(6, 3, 5, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.set(4, 3, 1, canopyPane());

        bp.placeFlowerBox(2, 1, 8, Direction.SOUTH, TFBlocks.CANOPY_TRAPDOOR.get(), flower(2));
        bp.placeFlowerBox(6, 1, 8, Direction.SOUTH, TFBlocks.CANOPY_TRAPDOOR.get(), flower(3));
        bp.placeBush(1, 1, 6, true);
        bp.placeBush(7, 1, 6, true);

        bp.set(4, 1, 2, VoxelBlueprint.stoneBrickState(4, 1, 2));
        bp.set(4, 2, 2, Blocks.BREWING_STAND.defaultBlockState());
        bp.setChest(3, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_LIBRARY);
        bp.set(5, 1, 2, TFBlocks.POTTED_MAYAPPLE.get().defaultBlockState());
        bp.placeCeilingLantern(4, 5, 4);

        bp.addVillager(4, 1, 5, VillagerProfession.CLERIC);
        return bp;
    }

    private static VoxelBlueprint buildTempleC() {
        VoxelBlueprint bp = new VoxelBlueprint(9, 14, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(1, 0, 1, 7, 0, 7);
        bp.fill(2, 0, 2, 6, 0, 6, VoxelBlueprint.stoneBrickState(2, 0, 2));
        bp.markFoundation(1, 1, 7, 7);
        bp.placePathToDoor(4, 8, 8);

        buildStoneTimberShell(bp, 2, 6, 1, 7, 4, 4);
        buildStoneTimberShell(bp, 1, 7, 3, 5, 4, 4);
        bp.fillAir(2, 1, 3, 6, 4, 5);
        bp.buildCrossGableRoof(2, 6, 1, 7, 1, 7, 3, 5, 5, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);

        for (int y = 7; y <= 9; y++) {
            bp.set(3, y, 3, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(5, y, 3, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(3, y, 5, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(5, y, 5, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        }
        bp.set(4, 9, 4, VoxelBlueprint.strippedCanopyLog(Direction.Axis.X));
        bp.set(4, 8, 4, Blocks.BELL.defaultBlockState()
            .setValue(BellBlock.FACING, Direction.SOUTH)
            .setValue(BellBlock.ATTACHMENT, BellAttachType.CEILING));
        for (int x = 3; x <= 5; x++) {
            bp.set(x, 10, 3, VoxelBlueprint.canopyStairs(Direction.SOUTH, Half.BOTTOM));
            bp.set(x, 10, 5, VoxelBlueprint.canopyStairs(Direction.NORTH, Half.BOTTOM));
        }
        bp.set(3, 10, 4, VoxelBlueprint.canopyStairs(Direction.EAST, Half.BOTTOM));
        bp.set(5, 10, 4, VoxelBlueprint.canopyStairs(Direction.WEST, Half.BOTTOM));
        bp.set(4, 10, 4, canopyPlanks());
        bp.set(4, 11, 4, VoxelBlueprint.canopySlab(SlabType.BOTTOM));

        bp.setDoor(4, 1, 7, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(4, 4, 8, true, true);
        bp.set(1, 2, 4, canopyPane());
        bp.set(1, 3, 4, canopyPane());
        bp.set(7, 2, 4, canopyPane());
        bp.set(7, 3, 4, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.set(4, 3, 1, canopyPane());

        bp.placeBush(1, 1, 7, true);
        bp.placeBush(7, 1, 7, true);
        bp.set(1, 0, 6, Blocks.GRASS_BLOCK.defaultBlockState());
        bp.set(7, 0, 6, Blocks.GRASS_BLOCK.defaultBlockState());
        bp.set(1, 1, 6, flower(0));
        bp.set(7, 1, 6, flower(1));

        bp.set(4, 1, 2, VoxelBlueprint.stoneBrickState(4, 1, 2));
        bp.set(4, 2, 2, Blocks.BREWING_STAND.defaultBlockState());
        bp.setChest(3, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_LIBRARY);
        bp.set(4, 5, 4, hangingLantern());

        bp.addVillager(4, 1, 5, VillagerProfession.CLERIC);
        return bp;
    }

    private static VoxelBlueprint buildWeaponsmithB() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 11, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(1, 0, 1, 9, 0, 6);
        bp.fill(2, 0, 2, 5, 0, 5, oakPlanks());
        bp.markFoundation(1, 1, 9, 6);
        bp.placePathToDoor(4, 7, 8);

        buildStoneTimberShell(bp, 1, 6, 1, 6, 2, 4);
        bp.buildGableRoofZ(1, 6, 1, 6, 5, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);
        bp.placeStoneChimney(2, 7, 10, 2, true);

        for (int y = 1; y <= 3; y++) {
            bp.set(9, y, 2, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(9, y, 5, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        }
        for (int z = 2; z <= 5; z++) {
            bp.set(7, 4, z, VoxelBlueprint.canopySlab(SlabType.BOTTOM));
            bp.set(8, 3, z, VoxelBlueprint.canopyStairs(Direction.WEST, Half.BOTTOM));
            bp.set(9, 3, z, VoxelBlueprint.canopySlab(SlabType.BOTTOM));
        }
        bp.set(8, 1, 2, litCampfire(Direction.SOUTH));
        bp.set(7, 1, 2, furnace(Direction.SOUTH));
        bp.set(7, 1, 5, Blocks.GRINDSTONE.defaultBlockState()
            .setValue(GrindstoneBlock.FACE, AttachFace.FLOOR)
            .setValue(GrindstoneBlock.FACING, Direction.SOUTH));
        bp.set(8, 1, 4, Blocks.ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, Direction.EAST));
        bp.set(8, 2, 5, hangingLantern());

        bp.setDoor(4, 1, 6, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(4, 4, 7, true, false);
        bp.set(2, 2, 6, Blocks.IRON_BARS.defaultBlockState());
        bp.set(1, 2, 4, canopyPane());
        bp.placeFirewoodPile(7, 1, 7, 2, Direction.Axis.X);
        bp.placeBush(1, 1, 7, false);

        bp.setChest(2, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_SMITHY);
        bp.set(5, 1, 2, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.placeCeilingLantern(4, 4, 4);

        bp.addVillager(4, 1, 4, VillagerProfession.WEAPONSMITH);
        return bp;
    }

    private static VoxelBlueprint buildWeaponsmithC() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 11, 9, 6, true, true);
        fillLawn(bp);
        bp.fillCobble(1, 0, 1, 9, 0, 7);
        bp.fill(2, 0, 2, 8, 0, 4, VoxelBlueprint.stoneBrickState(2, 0, 2));
        bp.fill(2, 0, 5, 4, 0, 6, oakPlanks());
        bp.markFoundation(1, 1, 9, 7);
        bp.placePathToDoor(6, 6, 8);

        buildStoneTimberShell(bp, 1, 9, 1, 5, 2, 4);
        buildStoneTimberShell(bp, 1, 5, 3, 7, 2, 4);
        bp.fillAir(2, 1, 3, 5, 4, 4);
        bp.fillAir(2, 1, 5, 4, 4, 5);
        bp.setStoneBrick(1, 1, 3);
        bp.setStoneBrick(1, 2, 3);
        bp.set(1, 3, 3, oakPlanks());
        bp.set(1, 4, 3, oakPlanks());
        bp.buildLGableRoof(1, 9, 1, 5, 1, 5, 3, 7, 5, VoxelBlueprint.RoofStyle.OAK_BRICK_TRIM);
        bp.placeStoneChimney(8, 6, 10, 2, true);

        bp.setDoor(6, 1, 5, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(7, 4, 6, hangingLantern());
        bp.set(8, 1, 6, Blocks.GRINDSTONE.defaultBlockState()
            .setValue(GrindstoneBlock.FACE, AttachFace.FLOOR)
            .setValue(GrindstoneBlock.FACING, Direction.SOUTH));
        bp.set(9, 1, 6, Blocks.ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, Direction.NORTH));
        bp.set(3, 2, 7, Blocks.IRON_BARS.defaultBlockState());
        bp.set(1, 2, 5, canopyPane());
        bp.placeFirewoodPile(8, 1, 7, 2, Direction.Axis.X);
        bp.placeBush(1, 1, 8, true);

        bp.set(8, 1, 2, furnace(Direction.WEST));
        bp.setChest(2, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_SMITHY);
        bp.set(4, 1, 2, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.set(4, 5, 3, hangingLantern());

        bp.addVillager(5, 1, 3, VillagerProfession.WEAPONSMITH);
        return bp;
    }

    private static VoxelBlueprint buildArmorerB() {
        VoxelBlueprint bp = new VoxelBlueprint(10, 11, 9, 5, true, true);
        fillLawn(bp);
        bp.fillCobble(1, 0, 1, 8, 0, 7);
        bp.fill(2, 0, 2, 7, 0, 4, VoxelBlueprint.stoneBrickState(2, 0, 2));
        bp.fill(2, 0, 5, 4, 0, 6, VoxelBlueprint.stoneBrickState(2, 0, 5));
        bp.markFoundation(1, 1, 8, 7);
        bp.placePathToDoor(5, 6, 8);

        buildStoneTimberShell(bp, 1, 8, 1, 5, 2, 4);
        buildStoneTimberShell(bp, 1, 5, 3, 7, 2, 4);
        bp.fillAir(2, 1, 3, 5, 4, 4);
        bp.fillAir(2, 1, 5, 4, 4, 5);
        bp.setStoneBrick(1, 1, 3);
        bp.setStoneBrick(1, 2, 3);
        bp.set(1, 3, 3, oakPlanks());
        bp.set(1, 4, 3, oakPlanks());
        bp.buildLGableRoof(1, 8, 1, 5, 1, 5, 3, 7, 5, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);
        bp.placeStoneChimney(7, 6, 10, 2, true);

        bp.setDoor(6, 1, 5, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.setStoneBrick(6, 0, 6);
        bp.set(7, 4, 6, hangingLantern());
        bp.set(3, 2, 7, Blocks.IRON_BARS.defaultBlockState());
        bp.set(1, 2, 5, canopyPane());
        bp.placeFlowerBox(3, 1, 8, Direction.SOUTH, TFBlocks.CANOPY_TRAPDOOR.get(), flower(0));
        bp.placeFirewoodPile(7, 1, 7, 2, Direction.Axis.X);
        bp.placeBush(1, 1, 8, false);

        bp.set(7, 1, 2, Blocks.BLAST_FURNACE.defaultBlockState().setValue(BlastFurnaceBlock.FACING, Direction.WEST));
        bp.set(2, 1, 6, Blocks.ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, Direction.EAST));
        bp.setChest(4, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_SMITHY);
        bp.set(4, 5, 3, hangingLantern());

        bp.addVillager(4, 1, 3, VillagerProfession.ARMORER);
        return bp;
    }

    private static VoxelBlueprint buildArmorerC() {
        VoxelBlueprint bp = new VoxelBlueprint(10, 11, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 7, 0, 7);
        bp.fill(3, 0, 2, 6, 0, 4, VoxelBlueprint.stoneBrickState(3, 0, 2));
        bp.markFoundation(2, 1, 7, 7);
        bp.placePathToDoor(4, 7, 8);

        buildStoneTimberShell(bp, 2, 7, 1, 5, 2, 4);
        bp.buildFrontPorchGableX(2, 7, 1, 5, 1, 5, VoxelBlueprint.RoofStyle.OAK_BRICK_TRIM);
        for (int y = 1; y <= 4; y++) {
            bp.set(2, y, 7, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(7, y, 7, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        }
        bp.set(3, 4, 6, hangingLantern());
        bp.set(6, 1, 6, Blocks.ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, Direction.SOUTH));
        bp.placeBrickChimney(8, 1, 10, 2, true);

        bp.setDoor(4, 1, 5, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(6, 2, 5, Blocks.IRON_BARS.defaultBlockState());
        bp.set(2, 2, 3, canopyPane());
        bp.set(7, 2, 3, canopyPane());
        bp.placeBush(1, 1, 6, true);
        bp.placeFirewoodPile(8, 1, 4, 2, Direction.Axis.Z);

        bp.set(6, 1, 2, Blocks.BLAST_FURNACE.defaultBlockState().setValue(BlastFurnaceBlock.FACING, Direction.WEST));
        bp.setChest(3, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_SMITHY);
        bp.placeCeilingLantern(4, 4, 3);

        bp.addVillager(4, 1, 3, VillagerProfession.ARMORER);
        return bp;
    }

    private static VoxelBlueprint buildToolsmithB() {
        VoxelBlueprint bp = new VoxelBlueprint(9, 9, 8, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 6, 0, 6);
        bp.fill(3, 0, 2, 5, 0, 4, oakPlanks());
        bp.markFoundation(2, 1, 6, 6);
        bp.placePathToDoor(4, 6, 7);

        buildTimberShell(bp, 2, 6, 1, 5, 3);
        bp.buildGableRoofX(2, 6, 1, 5, 4, VoxelBlueprint.RoofStyle.OAK_CANOPY_TRIM);
        for (int y = 1; y <= 3; y++) {
            bp.set(2, y, 6, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            bp.set(6, y, 6, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        }
        bp.set(3, 3, 6, hangingLantern());

        bp.setDoor(4, 1, 5, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(2, 2, 3, canopyPane());
        bp.set(6, 2, 3, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.set(5, 1, 6, smoothStoneSlab(SlabType.TOP));
        bp.placeBrickChimney(1, 1, 8, 2, false);
        bp.placeFirewoodPile(7, 1, 3, 2, Direction.Axis.Z);
        bp.placeBush(7, 1, 6, true);
        bp.set(1, 1, 6, flower(0));

        bp.set(3, 1, 2, Blocks.SMITHING_TABLE.defaultBlockState());
        bp.setChest(5, 1, 2, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_SMITHY);
        bp.set(4, 5, 3, hangingLantern());

        bp.addVillager(4, 1, 3, VillagerProfession.TOOLSMITH);
        return bp;
    }

    private static VoxelBlueprint buildToolsmithC() {
        VoxelBlueprint bp = new VoxelBlueprint(9, 9, 8, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 6, 0, 5);
        bp.fill(3, 0, 2, 5, 0, 4, oakPlanks());
        bp.markFoundation(2, 1, 6, 5);
        bp.placePathToDoor(4, 6, 7);

        buildStoneTimberShell(bp, 2, 6, 1, 5, 1, 3);
        bp.buildShallowSlabRoofX(2, 6, 1, 5, 4, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);

        bp.setDoor(4, 1, 5, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.RIGHT);
        bp.set(3, 3, 6, hangingLantern());
        bp.set(2, 2, 3, canopyPane());
        bp.set(6, 2, 3, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.placeFlowerBox(2, 1, 6, Direction.SOUTH, TFBlocks.CANOPY_TRAPDOOR.get(), flower(2));
        bp.set(6, 1, 6, smoothStoneSlab(SlabType.BOTTOM));
        bp.placeBush(7, 1, 4, true);
        bp.set(1, 1, 5, flower(1));

        bp.set(5, 1, 2, Blocks.SMITHING_TABLE.defaultBlockState());
        bp.setChest(3, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_SMITHY);
        bp.set(3, 1, 4, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.placeCeilingLantern(4, 4, 3);

        bp.addVillager(4, 1, 3, VillagerProfession.TOOLSMITH);
        return bp;
    }
}
