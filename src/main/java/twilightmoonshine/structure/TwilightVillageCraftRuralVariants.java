package twilightmoonshine.structure;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LoomBlock;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.StonecutterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import twilightforest.init.TFBlocks;
import twilightmoonshine.structure.TwilightVillageBlueprints.BuildingType;

import static twilightmoonshine.structure.TwilightVillageBlueprints.*;

final class TwilightVillageCraftRuralVariants {

    private TwilightVillageCraftRuralVariants() {}

    static VoxelBlueprint build(BuildingType type, int variant) {
        return switch (type) {
            case BUTCHER_SHOP -> variant == 1 ? buildButcherB() : buildButcherC();
            case TANNERY -> variant == 1 ? buildTanneryB() : buildTanneryC();
            case MASON_HOUSE -> variant == 1 ? buildMasonB() : buildMasonC();
            case FLETCHER_HOUSE -> variant == 1 ? buildFletcherB() : buildFletcherC();
            case SHEPHERD_HOUSE -> variant == 1 ? buildShepherdB() : buildShepherdC();
            case FISHERMAN_COTTAGE -> variant == 1 ? buildFishermanB() : buildFishermanC();
            default -> throw new IllegalArgumentException("Not a craft/rural type: " + type);
        };
    }

    private static VoxelBlueprint buildButcherB() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 10, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 7, 0, 6);
        bp.fill(3, 0, 2, 6, 0, 5, oakPlanks());
        bp.markFoundation(2, 1, 9, 6);
        bp.placePathToDoor(4, 7, 8);

        buildTimberShell(bp, 2, 7, 1, 6, 3);
        bp.buildGambrelRoofZ(2, 7, 1, 6, 4, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);
        bp.placeBrickChimney(8, 1, 9, 2, true);

        bp.setDoor(4, 1, 6, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(4, 3, 7, true, true);
        bp.set(6, 2, 6, canopyPane());
        bp.set(2, 2, 3, canopyPane());
        bp.set(7, 2, 4, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.placeFlowerBox(6, 1, 7, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(1));
        bp.placeFirewoodPile(8, 1, 4, 2, Direction.Axis.Z);
        bp.placeBush(1, 1, 5, true);
        bp.set(9, 1, 6, Blocks.HAY_BLOCK.defaultBlockState());
        bp.set(1, 1, 7, flower(0));

        bp.set(6, 1, 2, Blocks.SMOKER.defaultBlockState().setValue(SmokerBlock.FACING, Direction.WEST));
        bp.setChest(3, 1, 2, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(3, 1, 4, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.set(4, 5, 4, hangingLantern());

        bp.addVillager(4, 1, 4, VillagerProfession.BUTCHER);
        return bp;
    }

    private static VoxelBlueprint buildButcherC() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 10, 9, 6, true, true);
        fillLawn(bp);
        bp.fillCobble(1, 0, 1, 9, 0, 7);
        bp.fill(2, 0, 2, 8, 0, 4, oakPlanks());
        bp.fill(2, 0, 5, 4, 0, 6, oakPlanks());
        bp.markFoundation(1, 1, 9, 7);
        bp.placePathToDoor(6, 6, 8);

        buildStoneTimberShell(bp, 1, 9, 1, 5, 1, 3);
        buildStoneTimberShell(bp, 1, 5, 3, 7, 1, 3);
        bp.fillAir(2, 1, 3, 5, 3, 4);
        bp.fillAir(2, 1, 5, 4, 3, 5);
        bp.setStoneBrick(1, 1, 3);
        bp.set(1, 2, 3, oakPlanks());
        bp.set(1, 3, 3, oakPlanks());
        bp.buildLGableRoof(1, 9, 1, 5, 1, 5, 3, 7, 4, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);
        bp.placeStoneChimney(8, 5, 9, 2, true);

        bp.setDoor(6, 1, 5, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(7, 3, 6, hangingLantern());
        bp.set(8, 1, 6, smoothStoneSlab(SlabType.TOP));
        bp.set(3, 2, 7, canopyPane());
        bp.set(1, 2, 5, canopyPane());
        bp.placeFlowerBox(3, 1, 8, Direction.SOUTH, TFBlocks.CANOPY_TRAPDOOR.get(), flower(2));
        bp.placeBush(9, 1, 6, true);
        bp.placeFirewoodPile(7, 1, 7, 2, Direction.Axis.X);

        bp.set(8, 1, 2, Blocks.SMOKER.defaultBlockState().setValue(SmokerBlock.FACING, Direction.WEST));
        bp.setChest(2, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(4, 1, 2, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.set(4, 4, 3, hangingLantern());

        bp.addVillager(4, 1, 3, VillagerProfession.BUTCHER);
        return bp;
    }

    private static VoxelBlueprint buildTanneryB() {
        VoxelBlueprint bp = new VoxelBlueprint(10, 10, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 7, 0, 7);
        bp.fill(3, 0, 2, 6, 0, 4, oakPlanks());
        bp.markFoundation(2, 1, 7, 7);
        bp.placePathToDoor(4, 7, 8);

        buildTimberShell(bp, 2, 7, 1, 5, 3);
        bp.buildFrontPorchGableX(2, 7, 1, 5, 1, 4, VoxelBlueprint.RoofStyle.OAK_CANOPY_TRIM);
        for (int y = 1; y <= 3; y++) {
            bp.set(2, y, 7, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(7, y, 7, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        }
        bp.set(3, 3, 6, hangingLantern());
        bp.set(6, 1, 6, waterCauldron());
        bp.set(5, 1, 6, waterCauldron());

        bp.setDoor(4, 1, 5, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(6, 2, 5, canopyPane());
        bp.set(2, 2, 3, canopyPane());
        bp.set(7, 2, 3, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.placeFirewoodPile(8, 1, 3, 2, Direction.Axis.Z);
        bp.placeBush(1, 1, 6, true);
        bp.set(8, 1, 6, flower(0));

        bp.setBed(3, 1, 3, Blocks.BED.brown(), Direction.NORTH);
        bp.setChest(6, 1, 2, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(5, 1, 2, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.set(4, 5, 3, hangingLantern());

        bp.addVillager(4, 1, 4, VillagerProfession.LEATHERWORKER);
        return bp;
    }

    private static VoxelBlueprint buildTanneryC() {
        VoxelBlueprint bp = new VoxelBlueprint(10, 10, 9, 5, true, true);
        fillLawn(bp);
        bp.fillCobble(1, 0, 1, 8, 0, 7);
        bp.fill(2, 0, 2, 7, 0, 4, oakPlanks());
        bp.fill(2, 0, 5, 4, 0, 6, oakPlanks());
        bp.markFoundation(1, 1, 8, 7);
        bp.placePathToDoor(5, 6, 8);

        buildStoneTimberShell(bp, 1, 8, 1, 5, 1, 3);
        buildStoneTimberShell(bp, 1, 5, 3, 7, 1, 3);
        bp.fillAir(2, 1, 3, 5, 3, 4);
        bp.fillAir(2, 1, 5, 4, 3, 5);
        bp.setStoneBrick(1, 1, 3);
        bp.set(1, 2, 3, oakPlanks());
        bp.set(1, 3, 3, oakPlanks());
        bp.buildLGableRoof(1, 8, 1, 5, 1, 5, 3, 7, 4, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);

        bp.setDoor(6, 1, 5, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(7, 3, 6, hangingLantern());
        bp.set(8, 1, 6, waterCauldron());
        bp.set(8, 1, 7, waterCauldron());
        bp.set(3, 2, 7, canopyPane());
        bp.set(1, 2, 5, canopyPane());
        bp.placeFlowerBox(3, 1, 8, Direction.SOUTH, TFBlocks.CANOPY_TRAPDOOR.get(), flower(3));
        bp.placeBush(1, 1, 8, true);
        bp.set(7, 1, 7, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(7, 2, 7, fireflyJar());

        bp.setBed(2, 1, 6, Blocks.BED.brown(), Direction.NORTH);
        bp.setChest(7, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(4, 1, 2, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.set(4, 4, 3, hangingLantern());

        bp.addVillager(5, 1, 3, VillagerProfession.LEATHERWORKER);
        return bp;
    }

    private static VoxelBlueprint buildMasonB() {
        VoxelBlueprint bp = new VoxelBlueprint(10, 10, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 7, 0, 6);
        bp.fill(3, 0, 2, 6, 0, 5, VoxelBlueprint.stoneBrickState(3, 0, 2));
        bp.markFoundation(2, 1, 7, 6);
        bp.placePathToDoor(4, 7, 8);

        buildStoneTimberShell(bp, 2, 7, 1, 6, 2, 3);
        bp.buildGableRoofX(2, 7, 1, 6, 4, VoxelBlueprint.RoofStyle.OAK_BRICK_TRIM);

        bp.setDoor(4, 1, 6, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(3, 3, 7, hangingLantern());
        bp.set(6, 2, 6, canopyPane());
        bp.set(2, 2, 3, canopyPane());
        bp.set(7, 2, 3, canopyPane());
        bp.set(6, 1, 7, Blocks.STONECUTTER.defaultBlockState().setValue(StonecutterBlock.FACING, Direction.SOUTH));
        bp.set(7, 1, 7, Blocks.CLAY.defaultBlockState());
        bp.placeFlowerBox(2, 1, 7, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(1));
        bp.placeBush(8, 1, 5, true);
        bp.set(8, 1, 3, smoothStoneSlab(SlabType.BOTTOM));
        bp.set(1, 1, 6, flower(2));

        bp.setChest(3, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_SMITHY);
        bp.set(6, 1, 2, Blocks.CLAY.defaultBlockState());
        bp.placeCeilingLantern(4, 4, 4);

        bp.addVillager(4, 1, 4, VillagerProfession.MASON);
        return bp;
    }

    private static VoxelBlueprint buildMasonC() {
        VoxelBlueprint bp = new VoxelBlueprint(10, 10, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 7, 0, 6);
        bp.fill(3, 0, 2, 6, 0, 5, VoxelBlueprint.stoneBrickState(3, 0, 2));
        bp.markFoundation(2, 1, 7, 6);
        bp.placePathToDoor(4, 7, 8);

        buildStoneTimberShell(bp, 2, 7, 1, 6, 3, 3);
        bp.buildShallowSlabRoofX(2, 7, 1, 6, 4, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);

        bp.setDoor(4, 1, 6, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.RIGHT);
        bp.set(5, 3, 7, hangingLantern());
        bp.set(6, 2, 6, canopyPane());
        bp.set(2, 2, 3, canopyPane());
        bp.set(7, 2, 3, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.set(5, 2, 1, canopyPane());

        bp.set(6, 1, 7, Blocks.STONECUTTER.defaultBlockState().setValue(StonecutterBlock.FACING, Direction.SOUTH));
        bp.placeFlowerBox(2, 1, 7, Direction.SOUTH, TFBlocks.CANOPY_TRAPDOOR.get(), flower(0));
        bp.placeBrickChimney(8, 1, 8, 2, false);
        bp.placeBush(1, 1, 5, true);
        bp.set(8, 1, 6, Blocks.CLAY.defaultBlockState());

        bp.setChest(3, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_SMITHY);
        bp.set(6, 1, 2, Blocks.CRAFTING_TABLE.defaultBlockState());
        bp.placeCeilingLantern(4, 4, 4);

        bp.addVillager(4, 1, 4, VillagerProfession.MASON);
        return bp;
    }

    private static VoxelBlueprint buildFletcherB() {
        VoxelBlueprint bp = new VoxelBlueprint(10, 10, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 7, 0, 7);
        bp.fill(3, 0, 2, 6, 0, 4, oakPlanks());
        bp.markFoundation(2, 1, 7, 7);
        bp.placePathToDoor(4, 7, 8);

        buildTimberShell(bp, 2, 7, 1, 5, 3);
        bp.buildGableRoofX(2, 7, 1, 5, 4, VoxelBlueprint.RoofStyle.OAK_CANOPY_TRIM);
        for (int y = 1; y <= 3; y++) {
            bp.set(2, y, 6, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            bp.set(7, y, 6, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        }
        bp.set(3, 3, 6, hangingLantern());

        bp.setDoor(4, 1, 5, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(6, 2, 5, canopyPane());
        bp.set(2, 2, 3, canopyPane());
        bp.set(7, 2, 3, canopyPane());
        bp.set(8, 1, 3, Blocks.HAY_BLOCK.defaultBlockState());
        bp.set(8, 2, 3, Blocks.TARGET.defaultBlockState());
        bp.placeFlowerBox(6, 1, 7, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(2));
        bp.placeBush(1, 1, 6, true);
        bp.set(8, 1, 6, flower(0));

        bp.set(3, 1, 2, Blocks.FLETCHING_TABLE.defaultBlockState());
        bp.setChest(6, 1, 2, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(4, 5, 3, hangingLantern());

        bp.addVillager(4, 1, 3, VillagerProfession.FLETCHER);
        return bp;
    }

    private static VoxelBlueprint buildFletcherC() {
        VoxelBlueprint bp = new VoxelBlueprint(10, 10, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 7, 0, 6);
        bp.fill(3, 0, 2, 6, 0, 5, oakPlanks());
        bp.markFoundation(2, 1, 7, 6);
        bp.placePathToDoor(4, 7, 8);

        buildStoneTimberShell(bp, 2, 7, 1, 6, 1, 3);
        bp.buildShallowSlabRoofX(2, 7, 1, 6, 4, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);

        bp.setDoor(4, 1, 6, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(3, 3, 7, hangingLantern());
        bp.set(6, 2, 6, canopyPane());
        bp.set(2, 2, 3, canopyPane());
        bp.set(7, 2, 3, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.set(8, 1, 4, Blocks.HAY_BLOCK.defaultBlockState());
        bp.set(8, 2, 4, Blocks.TARGET.defaultBlockState());
        bp.placeFlowerBox(6, 1, 7, Direction.SOUTH, TFBlocks.CANOPY_TRAPDOOR.get(), flower(1));
        bp.placeBush(1, 1, 5, true);
        bp.placeBush(8, 1, 6, false);

        bp.set(3, 1, 2, Blocks.FLETCHING_TABLE.defaultBlockState());
        bp.setChest(6, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.placeCeilingLantern(4, 4, 4);

        bp.addVillager(4, 1, 4, VillagerProfession.FLETCHER);
        return bp;
    }

    private static VoxelBlueprint buildShepherdB() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 10, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 7, 0, 6);
        bp.fill(3, 0, 2, 6, 0, 5, oakPlanks());
        bp.markFoundation(2, 1, 9, 6);
        bp.placePathToDoor(4, 7, 8);

        buildTimberShell(bp, 2, 7, 1, 6, 3);
        bp.buildGableRoofX(2, 7, 1, 6, 4, VoxelBlueprint.RoofStyle.OAK_CANOPY_TRIM);

        bp.setDoor(4, 1, 6, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(3, 3, 7, hangingLantern());
        bp.set(6, 2, 6, canopyPane());
        bp.set(2, 2, 3, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.placeFlowerBox(2, 1, 7, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(0));

        for (int x = 8; x <= 9; x++) {
            bp.set(x, 1, 2, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            bp.set(x, 1, 6, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        }
        for (int z = 2; z <= 6; z++) {
            bp.set(9, 1, z, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
            BlockState wool = (z % 2 == 0) ? Blocks.WOOL.white().defaultBlockState() : Blocks.WOOL.green().defaultBlockState();
            bp.set(8, 4, z, wool);
            bp.set(9, 4, z, wool);
        }
        bp.set(9, 2, 2, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(9, 3, 2, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(9, 2, 6, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(9, 3, 6, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(8, 1, 6, TFBlocks.TWILIGHT_OAK_GATE.get().defaultBlockState().setValue(FenceGateBlock.FACING, Direction.NORTH));
        bp.set(8, 3, 5, hangingLantern());
        bp.placeBush(1, 1, 6, true);

        bp.set(3, 1, 2, Blocks.LOOM.defaultBlockState().setValue(LoomBlock.FACING, Direction.SOUTH));
        bp.setChest(6, 1, 2, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(3, 1, 4, Blocks.WOOL.white().defaultBlockState());
        bp.placeCeilingLantern(4, 4, 4);

        bp.addVillager(4, 1, 4, VillagerProfession.SHEPHERD);
        bp.addSheep(8, 1, 4, DyeColor.WHITE);
        return bp;
    }

    private static VoxelBlueprint buildShepherdC() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 10, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 7, 0, 6);
        bp.fill(3, 0, 2, 6, 0, 5, oakPlanks());
        bp.markFoundation(2, 1, 9, 6);
        bp.placePathToDoor(4, 7, 8);

        buildStoneTimberShell(bp, 2, 7, 1, 6, 1, 3);
        bp.buildGambrelRoofZ(2, 7, 1, 6, 4, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);

        bp.setDoor(4, 1, 6, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.placeDoorAwning(4, 3, 7, true, true);
        bp.set(6, 2, 6, canopyPane());
        bp.set(2, 2, 3, canopyPane());
        bp.set(7, 2, 3, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.placeFlowerBox(6, 1, 7, Direction.SOUTH, TFBlocks.TWILIGHT_OAK_TRAPDOOR.get(), flower(1));

        bp.set(8, 1, 3, Blocks.WOOL.white().defaultBlockState());
        bp.set(8, 1, 4, Blocks.WOOL.lime().defaultBlockState());
        bp.set(8, 2, 3, Blocks.WOOL.brown().defaultBlockState());
        bp.set(9, 1, 5, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(9, 2, 5, fireflyJar());
        bp.placeBush(1, 1, 5, true);
        bp.placeBush(9, 1, 6, true);

        bp.set(3, 1, 2, Blocks.LOOM.defaultBlockState().setValue(LoomBlock.FACING, Direction.SOUTH));
        bp.setChest(6, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.placeCeilingLantern(4, 4, 4);

        bp.addVillager(4, 1, 4, VillagerProfession.SHEPHERD);
        bp.addSheep(9, 1, 3, DyeColor.WHITE);
        return bp;
    }

    private static VoxelBlueprint buildFishermanB() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 10, 9, 4, true, true);
        fillLawn(bp);
        bp.fillCobble(2, 0, 1, 9, 0, 7);
        bp.fill(3, 0, 2, 6, 0, 4, oakPlanks());
        bp.markFoundation(2, 1, 9, 7);
        bp.placePathToDoor(4, 7, 8);

        buildTimberShell(bp, 2, 7, 1, 5, 3);
        bp.buildFrontPorchGableX(2, 7, 1, 5, 1, 4, VoxelBlueprint.RoofStyle.CANOPY_OAK_TRIM);
        for (int y = 1; y <= 3; y++) {
            bp.set(2, y, 7, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
            bp.set(7, y, 7, VoxelBlueprint.strippedCanopyLog(Direction.Axis.Y));
        }
        bp.set(3, 3, 6, hangingLantern());
        bp.set(6, 1, 6, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        bp.set(7, 1, 6, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.SOUTH));

        for (int z = 2; z <= 5; z++) {
            bp.set(8, 0, z, Blocks.WATER.defaultBlockState());
        }
        bp.set(9, 1, 2, TFBlocks.TWILIGHT_OAK_FENCE.get().defaultBlockState());
        bp.set(9, 2, 2, fireflyJar());
        bp.set(9, 1, 5, Blocks.FERN.defaultBlockState());

        bp.setDoor(4, 1, 5, TFBlocks.TWILIGHT_OAK_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(6, 2, 5, canopyPane());
        bp.set(2, 2, 3, canopyPane());
        bp.set(4, 2, 1, canopyPane());
        bp.placeBush(1, 1, 6, true);
        bp.set(1, 1, 7, flower(4));

        bp.setBed(3, 1, 3, Blocks.BED.green(), Direction.NORTH);
        bp.setChest(6, 1, 2, TFBlocks.TWILIGHT_OAK_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(4, 5, 3, hangingLantern());

        bp.addVillager(4, 1, 4, VillagerProfession.FISHERMAN);
        return bp;
    }

    private static VoxelBlueprint buildFishermanC() {
        VoxelBlueprint bp = new VoxelBlueprint(11, 10, 9, 5, true, true);
        fillLawn(bp);
        bp.fillCobble(1, 0, 1, 9, 0, 7);
        bp.fill(2, 0, 2, 8, 0, 4, oakPlanks());
        bp.fill(2, 0, 5, 4, 0, 6, oakPlanks());
        bp.markFoundation(1, 1, 9, 7);
        bp.placePathToDoor(5, 6, 8);

        buildStoneTimberShell(bp, 1, 8, 1, 5, 1, 3);
        buildStoneTimberShell(bp, 1, 5, 3, 7, 1, 3);
        bp.fillAir(2, 1, 3, 5, 3, 4);
        bp.fillAir(2, 1, 5, 4, 3, 5);
        bp.setStoneBrick(1, 1, 3);
        bp.set(1, 2, 3, oakPlanks());
        bp.set(1, 3, 3, oakPlanks());
        bp.buildLGableRoof(1, 8, 1, 5, 1, 5, 3, 7, 4, VoxelBlueprint.RoofStyle.CANOPY_BRICK_TRIM);

        bp.setDoor(6, 1, 5, TFBlocks.CANOPY_DOOR.get(), Direction.NORTH, DoorHingeSide.LEFT);
        bp.set(7, 3, 6, hangingLantern());
        bp.set(7, 0, 6, Blocks.WATER.defaultBlockState());
        bp.set(8, 0, 6, Blocks.WATER.defaultBlockState());
        bp.set(6, 0, 6, oakPlanks());
        bp.set(9, 1, 5, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        bp.set(9, 1, 6, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.SOUTH));
        bp.set(9, 2, 5, fireflyJar());
        bp.set(3, 2, 7, canopyPane());
        bp.set(1, 2, 5, canopyPane());
        bp.placeFlowerBox(3, 1, 8, Direction.SOUTH, TFBlocks.CANOPY_TRAPDOOR.get(), flower(4));
        bp.placeBush(1, 1, 8, true);

        bp.setBed(2, 1, 6, Blocks.BED.lime(), Direction.NORTH);
        bp.setChest(7, 1, 2, TFBlocks.CANOPY_CHEST.get(), Direction.SOUTH, LOOT_HOUSE);
        bp.set(4, 1, 2, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.SOUTH));
        bp.set(4, 4, 3, hangingLantern());

        bp.addVillager(4, 1, 3, VillagerProfession.FISHERMAN);
        return bp;
    }
}
