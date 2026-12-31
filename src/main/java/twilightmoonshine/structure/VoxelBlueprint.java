package twilightmoonshine.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.storage.loot.LootTable;
import twilightforest.init.TFBlocks;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public final class VoxelBlueprint {

    public record ChestMarker(int x, int y, int z, ResourceKey<LootTable> lootTable) {}

    public enum EntityKind {
        VILLAGER,
        IRON_GOLEM,
        BIGHORN_SHEEP,
        DEER,
        BOAR
    }

    public record EntityMarker(
        int x,
        int y,
        int z,
        EntityKind kind,
        @Nullable ResourceKey<VillagerProfession> profession,
        boolean baby,
        @Nullable DyeColor sheepColor
    ) {}

    public final int width;
    public final int height;
    public final int depth;
    public final int doorLocalX;
    public final boolean hasDoorstep;
    public final boolean extendFoundation;

    private final BlockState[] voxels;
    private final boolean[] foundationColumns;
    private final List<ChestMarker> chests = new ArrayList<>();
    private final List<EntityMarker> entities = new ArrayList<>();

    public VoxelBlueprint(int width, int height, int depth, int doorLocalX, boolean hasDoorstep, boolean extendFoundation) {
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.doorLocalX = doorLocalX;
        this.hasDoorstep = hasDoorstep;
        this.extendFoundation = extendFoundation;
        this.voxels = new BlockState[width * height * depth];
        this.foundationColumns = new boolean[width * depth];
    }

    private int idx(int x, int y, int z) {
        return (y * depth + z) * width + x;
    }

    public boolean inBounds(int x, int y, int z) {
        return x >= 0 && x < width && y >= 0 && y < height && z >= 0 && z < depth;
    }

    public void set(int x, int y, int z, BlockState state) {
        if (!inBounds(x, y, z)) return;
        voxels[idx(x, y, z)] = state;
    }

    public void setAir(int x, int y, int z) {
        set(x, y, z, Blocks.AIR.defaultBlockState());
    }

    @Nullable
    public BlockState get(int x, int y, int z) {
        if (!inBounds(x, y, z)) return null;
        return voxels[idx(x, y, z)];
    }

    public void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    set(x, y, z, state);
                }
            }
        }
    }

    public void fillAir(int x0, int y0, int z0, int x1, int y1, int z1) {
        fill(x0, y0, z0, x1, y1, z1, Blocks.AIR.defaultBlockState());
    }

    public void markFoundation(int x0, int z0, int x1, int z1) {
        for (int x = Math.max(0, x0); x <= Math.min(width - 1, x1); x++) {
            for (int z = Math.max(0, z0); z <= Math.min(depth - 1, z1); z++) {
                foundationColumns[z * width + x] = true;
            }
        }
    }

    public boolean isFoundationColumn(int x, int z) {
        if (x < 0 || x >= width || z < 0 || z >= depth) return false;
        return foundationColumns[z * width + x];
    }

    public void setCobble(int x, int y, int z) {
        set(x, y, z, cobbleState(x, y, z));
    }

    public void fillCobble(int x0, int y0, int z0, int x1, int y1, int z1) {
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    setCobble(x, y, z);
                }
            }
        }
    }

    public void setCobbleWall(int x, int y, int z) {
        Block block = isMossy(x, y, z) ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.COBBLESTONE_WALL;
        set(x, y, z, block.defaultBlockState());
    }

    public void setCobbleStairs(int x, int y, int z, Direction facing, Half half) {
        Block block = isMossy(x, y, z) ? Blocks.MOSSY_COBBLESTONE_STAIRS : Blocks.COBBLESTONE_STAIRS;
        set(x, y, z, block.defaultBlockState()
            .setValue(StairBlock.FACING, facing)
            .setValue(StairBlock.HALF, half));
    }

    public void setCobbleSlab(int x, int y, int z, SlabType type) {
        Block block = isMossy(x, y, z) ? Blocks.MOSSY_COBBLESTONE_SLAB : Blocks.COBBLESTONE_SLAB;
        set(x, y, z, block.defaultBlockState().setValue(SlabBlock.TYPE, type));
    }

    public static boolean isMossy(int x, int y, int z) {
        int h = (x * 73856093) ^ (y * 19349663) ^ (z * 83492791);
        return Math.floorMod(h, 100) < 20;
    }

    public static BlockState cobbleState(int x, int y, int z) {
        return isMossy(x, y, z) ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState();
    }

    public void setStoneBrick(int x, int y, int z) {
        set(x, y, z, stoneBrickState(x, y, z));
    }

    public static BlockState stoneBrickState(int x, int y, int z) {
        return isMossy(x, y, z) ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState();
    }

    public void setStoneBrickStairs(int x, int y, int z, Direction facing, Half half) {
        set(x, y, z, stoneBrickStairState(x, y, z, facing, half));
    }

    public void setStoneBrickSlab(int x, int y, int z, SlabType type) {
        set(x, y, z, stoneBrickSlabState(x, y, z, type));
    }

    public static BlockState stoneBrickStairState(int x, int y, int z, Direction facing, Half half) {
        Block block = isMossy(x, y, z) ? Blocks.MOSSY_STONE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS;
        return block.defaultBlockState().setValue(StairBlock.FACING, facing).setValue(StairBlock.HALF, half);
    }

    public static BlockState stoneBrickSlabState(int x, int y, int z, SlabType type) {
        Block block = isMossy(x, y, z) ? Blocks.MOSSY_STONE_BRICK_SLAB : Blocks.STONE_BRICK_SLAB;
        return block.defaultBlockState().setValue(SlabBlock.TYPE, type);
    }

    public static BlockState strippedCanopyLog(Direction.Axis axis) {
        return TFBlocks.STRIPPED_CANOPY_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    public static BlockState canopyLog(Direction.Axis axis) {
        return strippedCanopyLog(axis);
    }

    public static BlockState twilightOakLog(Direction.Axis axis) {
        return TFBlocks.TWILIGHT_OAK_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    public static BlockState strippedTwilightOakLog(Direction.Axis axis) {
        return TFBlocks.STRIPPED_TWILIGHT_OAK_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    public static BlockState canopyStairs(Direction facing, Half half) {
        return TFBlocks.CANOPY_STAIRS.get().defaultBlockState()
            .setValue(StairBlock.FACING, facing)
            .setValue(StairBlock.HALF, half);
    }

    public static BlockState twilightOakStairs(Direction facing, Half half) {
        return TFBlocks.TWILIGHT_OAK_STAIRS.get().defaultBlockState()
            .setValue(StairBlock.FACING, facing)
            .setValue(StairBlock.HALF, half);
    }

    public static BlockState canopySlab(SlabType type) {
        return TFBlocks.CANOPY_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE, type);
    }

    public static BlockState twilightOakSlab(SlabType type) {
        return TFBlocks.TWILIGHT_OAK_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE, type);
    }

    public void setDoor(int x, int y, int z, Block doorBlock, Direction facing, DoorHingeSide hinge) {
        BlockState lower = doorBlock.defaultBlockState()
            .setValue(DoorBlock.FACING, facing)
            .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
            .setValue(DoorBlock.HINGE, hinge)
            .setValue(DoorBlock.OPEN, false);
        BlockState upper = lower.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
        set(x, y, z, lower);
        set(x, y + 1, z, upper);
    }

    public void setShutter(int x, int y, int z, Block trapdoorBlock, Direction outwardFacing) {
        set(x, y, z, trapdoorBlock.defaultBlockState()
            .setValue(TrapDoorBlock.FACING, outwardFacing)
            .setValue(TrapDoorBlock.HALF, Half.BOTTOM)
            .setValue(TrapDoorBlock.OPEN, true));
    }

    public void setClosedTrapdoor(int x, int y, int z, Block trapdoorBlock, Direction facing, Half half) {
        set(x, y, z, trapdoorBlock.defaultBlockState()
            .setValue(TrapDoorBlock.FACING, facing)
            .setValue(TrapDoorBlock.HALF, half)
            .setValue(TrapDoorBlock.OPEN, false));
    }

    public void setBed(int footX, int y, int footZ, Block bedBlock, Direction towardHead) {
        BlockState foot = bedBlock.defaultBlockState()
            .setValue(BedBlock.FACING, towardHead)
            .setValue(BedBlock.PART, BedPart.FOOT);
        BlockState head = bedBlock.defaultBlockState()
            .setValue(BedBlock.FACING, towardHead)
            .setValue(BedBlock.PART, BedPart.HEAD);
        set(footX, y, footZ, foot);
        set(footX + towardHead.getStepX(), y, footZ + towardHead.getStepZ(), head);
    }

    public void setChest(int x, int y, int z, Block chestBlock, Direction facing, ResourceKey<LootTable> lootTable) {
        set(x, y, z, chestBlock.defaultBlockState().setValue(ChestBlock.FACING, facing));
        chests.add(new ChestMarker(x, y, z, lootTable));
    }

    public void addVillager(int x, int y, int z, ResourceKey<VillagerProfession> profession) {
        entities.add(new EntityMarker(x, y, z, EntityKind.VILLAGER, profession, false, null));
    }

    public void addBabyVillager(int x, int y, int z) {
        entities.add(new EntityMarker(x, y, z, EntityKind.VILLAGER, VillagerProfession.NONE, true, null));
    }

    public void addIronGolem(int x, int y, int z) {
        entities.add(new EntityMarker(x, y, z, EntityKind.IRON_GOLEM, null, false, null));
    }

    public void addSheep(int x, int y, int z, DyeColor color) {
        entities.add(new EntityMarker(x, y, z, EntityKind.BIGHORN_SHEEP, null, false, color));
    }

    public void addDeer(int x, int y, int z) {
        entities.add(new EntityMarker(x, y, z, EntityKind.DEER, null, false, null));
    }

    public void addBoar(int x, int y, int z) {
        entities.add(new EntityMarker(x, y, z, EntityKind.BOAR, null, false, null));
    }

    public List<ChestMarker> chests() {
        return chests;
    }

    public List<EntityMarker> entities() {
        return entities;
    }

    public enum RoofStyle {
        CANOPY,
        TWILIGHT_OAK,
        CANOPY_OAK_TRIM,
        CANOPY_BRICK_TRIM,
        OAK_BRICK_TRIM,
        OAK_STONE_TRIM,
        CANOPY_STONE_TRIM,
        OAK_CANOPY_TRIM,
        COBBLE,
        STONE_BRICK
    }

    private BlockState roofStair(int x, int y, int z, Direction facing, Half half, RoofStyle style, boolean trim) {
        return switch (style) {
            case CANOPY -> canopyStairs(facing, half);
            case TWILIGHT_OAK -> twilightOakStairs(facing, half);
            case CANOPY_OAK_TRIM -> trim ? twilightOakStairs(facing, half) : canopyStairs(facing, half);
            case CANOPY_BRICK_TRIM, CANOPY_STONE_TRIM -> trim ? stoneBrickStairState(x, y, z, facing, half) : canopyStairs(facing, half);
            case OAK_BRICK_TRIM, OAK_STONE_TRIM -> trim ? stoneBrickStairState(x, y, z, facing, half) : twilightOakStairs(facing, half);
            case OAK_CANOPY_TRIM -> trim ? canopyStairs(facing, half) : twilightOakStairs(facing, half);
            case COBBLE -> trim ? stoneBrickStairState(x, y, z, facing, half) : cobbleStairState(x, y, z, facing, half);
            case STONE_BRICK -> stoneBrickStairState(x, y, z, facing, half);
        };
    }

    private BlockState roofSlab(int x, int y, int z, SlabType type, RoofStyle style, boolean trim) {
        return switch (style) {
            case CANOPY -> canopySlab(type);
            case TWILIGHT_OAK -> twilightOakSlab(type);
            case CANOPY_OAK_TRIM -> trim ? twilightOakSlab(type) : canopySlab(type);
            case CANOPY_BRICK_TRIM, CANOPY_STONE_TRIM -> trim ? stoneBrickSlabState(x, y, z, type) : canopySlab(type);
            case OAK_BRICK_TRIM, OAK_STONE_TRIM -> trim ? stoneBrickSlabState(x, y, z, type) : twilightOakSlab(type);
            case OAK_CANOPY_TRIM -> trim ? canopySlab(type) : twilightOakSlab(type);
            case COBBLE -> trim ? stoneBrickSlabState(x, y, z, type) : cobbleSlabState(x, y, z, type);
            case STONE_BRICK -> stoneBrickSlabState(x, y, z, type);
        };
    }

    private BlockState roofFill(int x, int y, int z, RoofStyle style) {
        return switch (style) {
            case TWILIGHT_OAK, OAK_BRICK_TRIM, OAK_STONE_TRIM, OAK_CANOPY_TRIM -> TFBlocks.TWILIGHT_OAK_PLANKS.get().defaultBlockState();
            case COBBLE, STONE_BRICK -> stoneBrickState(x, y, z);
            default -> TFBlocks.CANOPY_PLANKS.get().defaultBlockState();
        };
    }

    public static BlockState cobbleStairState(int x, int y, int z, Direction facing, Half half) {
        Block block = isMossy(x, y, z) ? Blocks.MOSSY_COBBLESTONE_STAIRS : Blocks.COBBLESTONE_STAIRS;
        return block.defaultBlockState().setValue(StairBlock.FACING, facing).setValue(StairBlock.HALF, half);
    }

    public static BlockState cobbleSlabState(int x, int y, int z, SlabType type) {
        Block block = isMossy(x, y, z) ? Blocks.MOSSY_COBBLESTONE_SLAB : Blocks.COBBLESTONE_SLAB;
        return block.defaultBlockState().setValue(SlabBlock.TYPE, type);
    }

    /**
     * Steep gabled Canopy roof whose ridge runs North-South (Z),
     * presenting gabled fronts toward South (+Z) and North (-Z) with 1-block overhangs on all 4 sides.
     */
    public void buildGableRoofZ(int x0, int x1, int z0, int z1, int baseY) {
        buildGableRoofZ(x0, x1, z0, z1, baseY, RoofStyle.CANOPY);
    }

    public void buildGableRoofZ(int x0, int x1, int z0, int z1, int baseY, RoofStyle style) {
        int leftX = x0 - 1;
        int rightX = x1 + 1;
        int minZ = z0 - 1;
        int maxZ = z1 + 1;
        BlockState planks = TFBlocks.TWILIGHT_OAK_PLANKS.get().defaultBlockState();

        int step = 0;
        while (leftX + step < rightX - step) {
            int y = baseY + step;
            int lx = leftX + step;
            int rx = rightX - step;

            for (int z = minZ; z <= maxZ; z++) {
                boolean trim = (z == minZ || z == maxZ);
                set(lx, y, z, roofStair(lx, y, z, Direction.EAST, Half.BOTTOM, style, trim));
                set(rx, y, z, roofStair(rx, y, z, Direction.WEST, Half.BOTTOM, style, trim));
            }
            if (step >= 1) {
                set(lx, y - 1, minZ, roofStair(lx, y - 1, minZ, Direction.WEST, Half.TOP, style, true));
                set(rx, y - 1, minZ, roofStair(rx, y - 1, minZ, Direction.EAST, Half.TOP, style, true));
                set(lx, y - 1, maxZ, roofStair(lx, y - 1, maxZ, Direction.WEST, Half.TOP, style, true));
                set(rx, y - 1, maxZ, roofStair(rx, y - 1, maxZ, Direction.EAST, Half.TOP, style, true));
            }
            for (int x = lx + 1; x <= rx - 1; x++) {
                set(x, y, z0, planks);
                set(x, y, z1, planks);
                for (int z = z0 + 1; z <= z1 - 1; z++) {
                    setAir(x, y, z);
                }
            }
            step++;
        }

        int peakY = baseY + step;
        if (leftX + step == rightX - step) {
            int midX = leftX + step;
            for (int z = minZ; z <= maxZ; z++) {
                boolean trim = (z == minZ || z == maxZ);
                set(midX, peakY - 1, z, strippedCanopyLog(Direction.Axis.Z));
                set(midX, peakY, z, roofSlab(midX, peakY, z, SlabType.BOTTOM, style, trim));
            }
            set(midX, peakY - 1, z0, roofFill(midX, peakY - 1, z0, style));
            set(midX, peakY - 1, z1, roofFill(midX, peakY - 1, z1, style));
        }
        extendCornerPillars(x0, x1, z0, z1, baseY);
        sealWallTopZ(x0, z0, z1, baseY);
        sealWallTopZ(x1, z0, z1, baseY);
    }

    /**
     * Steep gabled Canopy roof whose ridge runs East-West (X),
     * presenting overhanging eaves toward South (+Z) and North (-Z) and gables on East/West.
     */
    public void buildGableRoofX(int x0, int x1, int z0, int z1, int baseY) {
        buildGableRoofX(x0, x1, z0, z1, baseY, RoofStyle.CANOPY);
    }

    public void buildGableRoofX(int x0, int x1, int z0, int z1, int baseY, RoofStyle style) {
        int minX = x0 - 1;
        int maxX = x1 + 1;
        int frontZ = z1 + 1;
        int backZ = z0 - 1;
        BlockState planks = TFBlocks.TWILIGHT_OAK_PLANKS.get().defaultBlockState();

        int step = 0;
        while (backZ + step < frontZ - step) {
            int y = baseY + step;
            int bz = backZ + step;
            int fz = frontZ - step;

            for (int x = minX; x <= maxX; x++) {
                boolean trim = (x == minX || x == maxX);
                set(x, y, bz, roofStair(x, y, bz, Direction.SOUTH, Half.BOTTOM, style, trim));
                set(x, y, fz, roofStair(x, y, fz, Direction.NORTH, Half.BOTTOM, style, trim));
            }
            if (step >= 1) {
                set(minX, y - 1, bz, roofStair(minX, y - 1, bz, Direction.NORTH, Half.TOP, style, true));
                set(minX, y - 1, fz, roofStair(minX, y - 1, fz, Direction.SOUTH, Half.TOP, style, true));
                set(maxX, y - 1, bz, roofStair(maxX, y - 1, bz, Direction.NORTH, Half.TOP, style, true));
                set(maxX, y - 1, fz, roofStair(maxX, y - 1, fz, Direction.SOUTH, Half.TOP, style, true));
            }
            for (int z = bz + 1; z <= fz - 1; z++) {
                set(x0, y, z, planks);
                set(x1, y, z, planks);
                for (int x = x0 + 1; x <= x1 - 1; x++) {
                    setAir(x, y, z);
                }
            }
            step++;
        }

        int peakY = baseY + step;
        if (backZ + step == frontZ - step) {
            int midZ = backZ + step;
            for (int x = minX; x <= maxX; x++) {
                boolean trim = (x == minX || x == maxX);
                set(x, peakY - 1, midZ, strippedCanopyLog(Direction.Axis.X));
                set(x, peakY, midZ, roofSlab(x, peakY, midZ, SlabType.BOTTOM, style, trim));
            }
            set(x0, peakY - 1, midZ, roofFill(x0, peakY - 1, midZ, style));
            set(x1, peakY - 1, midZ, roofFill(x1, peakY - 1, midZ, style));
        }
        extendCornerPillars(x0, x1, z0, z1, baseY);
        sealWallTopX(x0, x1, z0, baseY);
        sealWallTopX(x0, x1, z1, baseY);
    }

    /**
     * Low, gentle 0.5-block-per-step slab roof whose ridge runs East-West (X).
     */
    public void buildShallowSlabRoofX(int x0, int x1, int z0, int z1, int baseY, RoofStyle style) {
        int minX = x0 - 1;
        int maxX = x1 + 1;
        int backZ = z0 - 1;
        int frontZ = z1 + 1;
        BlockState oak = TFBlocks.TWILIGHT_OAK_PLANKS.get().defaultBlockState();

        int step = 0;
        while (backZ + step <= frontZ - step) {
            int bz = backZ + step;
            int fz = frontZ - step;
            int y = baseY + (step / 2);
            boolean topHalf = (step % 2 == 1);
            SlabType slabType = topHalf ? SlabType.TOP : SlabType.BOTTOM;

            for (int x = minX; x <= maxX; x++) {
                boolean trim = (x == minX || x == maxX);
                boolean gableEnd = (x == x0 || x == x1);
                boolean onWallLineB = (bz == z0 || bz == z1) && x >= x0 && x <= x1;
                boolean onWallLineF = (fz == z0 || fz == z1) && x >= x0 && x <= x1;
                if (topHalf && ((gableEnd && bz >= z0 && bz <= z1) || onWallLineB)) {
                    set(x, y, bz, roofFill(x, y, bz, style));
                } else {
                    set(x, y, bz, roofSlab(x, y, bz, slabType, style, trim));
                }
                if (fz != bz) {
                    if (topHalf && ((gableEnd && fz >= z0 && fz <= z1) || onWallLineF)) {
                        set(x, y, fz, roofFill(x, y, fz, style));
                    } else {
                        set(x, y, fz, roofSlab(x, y, fz, slabType, style, trim));
                    }
                }
            }
            for (int z = bz + 1; z <= fz - 1; z++) {
                if (z >= z0 && z <= z1) {
                    set(x0, y, z, oak);
                    set(x1, y, z, oak);
                }
            }
            step++;
        }
        extendCornerPillars(x0, x1, z0, z1, baseY);
    }

    /**
     * Four-sided hipped roof sloping inward from all 4 overhanging eaves.
     * Always uses a single unified roof wood (never two-layer top/bottom wood bands).
     */
    public void buildHipRoof(int x0, int x1, int z0, int z1, int baseY, RoofStyle style) {
        RoofStyle unified = switch (style) {
            case CANOPY_OAK_TRIM -> RoofStyle.CANOPY;
            case OAK_CANOPY_TRIM -> RoofStyle.TWILIGHT_OAK;
            default -> style;
        };
        int lx = x0 - 1;
        int rx = x1 + 1;
        int bz = z0 - 1;
        int fz = z1 + 1;
        int step = 0;
        for (int x = x0; x <= x1; x++) {
            set(x, baseY, z0, roofFill(x, baseY, z0, unified));
            set(x, baseY, z1, roofFill(x, baseY, z1, unified));
        }
        for (int z = z0; z <= z1; z++) {
            set(x0, baseY, z, roofFill(x0, baseY, z, unified));
            set(x1, baseY, z, roofFill(x1, baseY, z, unified));
        }

        while (lx < rx && bz < fz) {
            int y = baseY + step;
            for (int x = lx; x <= rx; x++) {
                set(x, y, bz, roofStair(x, y, bz, Direction.SOUTH, Half.BOTTOM, unified, false));
                set(x, y, fz, roofStair(x, y, fz, Direction.NORTH, Half.BOTTOM, unified, false));
            }
            for (int z = bz; z <= fz; z++) {
                set(lx, y, z, roofStair(lx, y, z, Direction.EAST, Half.BOTTOM, unified, false));
                set(rx, y, z, roofStair(rx, y, z, Direction.WEST, Half.BOTTOM, unified, false));
            }
            // Seal inner roof corner transitions so interior stays dark/watertight
            if (step >= 1) {
                for (int x = lx + 1; x <= rx - 1; x++) {
                    for (int z = bz + 1; z <= fz - 1; z++) {
                        setAir(x, y, z);
                    }
                }
            }
            if (rx - lx <= 2 || fz - bz <= 2) {
                for (int x = lx + 1; x <= rx - 1; x++) {
                    for (int z = bz + 1; z <= fz - 1; z++) {
                        set(x, y, z, roofFill(x, y, z, unified));
                        set(x, y + 1, z, roofSlab(x, y + 1, z, SlabType.BOTTOM, unified, false));
                    }
                }
                return;
            }
            lx++;
            rx--;
            bz++;
            fz--;
            step++;
        }
    }

    /**
     * Two-pitch rustic barn/gambrel roof whose ridge runs North-South (Z):
     * steep 2-step lower slopes breaking into a gentler flat-crowned upper deck.
     */
    public void buildGambrelRoofZ(int x0, int x1, int z0, int z1, int baseY, RoofStyle lowerStyle, RoofStyle crownStyle) {
        int minZ = z0 - 1;
        int maxZ = z1 + 1;
        BlockState oak = TFBlocks.TWILIGHT_OAK_PLANKS.get().defaultBlockState();

        // Step 0: outer eave stairs at x0-1 and x1+1
        for (int z = minZ; z <= maxZ; z++) {
            boolean trim = (z == minZ || z == maxZ);
            set(x0 - 1, baseY, z, roofStair(x0 - 1, baseY, z, Direction.EAST, Half.BOTTOM, lowerStyle, trim));
            set(x1 + 1, baseY, z, roofStair(x1 + 1, baseY, z, Direction.WEST, Half.BOTTOM, lowerStyle, trim));
        }
        for (int x = x0; x <= x1; x++) {
            set(x, baseY, z0, oak);
            set(x, baseY, z1, oak);
        }
        for (int z = z0; z <= z1; z++) {
            set(x0, baseY, z, oak);
            set(x1, baseY, z, oak);
        }

        // Step 1: steep upper shoulder stairs at x0 and x1
        for (int z = minZ; z <= maxZ; z++) {
            boolean trim = (z == minZ || z == maxZ);
            set(x0, baseY + 1, z, roofStair(x0, baseY + 1, z, Direction.EAST, Half.BOTTOM, lowerStyle, trim));
            set(x1, baseY + 1, z, roofStair(x1, baseY + 1, z, Direction.WEST, Half.BOTTOM, lowerStyle, trim));
        }
        set(x0, baseY, minZ, roofStair(x0, baseY, minZ, Direction.WEST, Half.TOP, lowerStyle, true));
        set(x1, baseY, minZ, roofStair(x1, baseY, minZ, Direction.EAST, Half.TOP, lowerStyle, true));
        set(x0, baseY, maxZ, roofStair(x0, baseY, maxZ, Direction.WEST, Half.TOP, lowerStyle, true));
        set(x1, baseY, maxZ, roofStair(x1, baseY, maxZ, Direction.EAST, Half.TOP, lowerStyle, true));
        for (int x = x0 + 1; x <= x1 - 1; x++) {
            set(x, baseY + 1, z0, oak);
            set(x, baseY + 1, z1, oak);
        }

        // Step 2: gentle gambrel crown (BOTTOM slabs on shoulders, full blocks + ridge on center)
        for (int z = minZ; z <= maxZ; z++) {
            boolean trim = (z == minZ || z == maxZ);
            set(x0 + 1, baseY + 2, z, roofSlab(x0 + 1, baseY + 2, z, SlabType.BOTTOM, crownStyle, trim));
            set(x1 - 1, baseY + 2, z, roofSlab(x1 - 1, baseY + 2, z, SlabType.BOTTOM, crownStyle, trim));
            for (int x = x0 + 2; x <= x1 - 2; x++) {
                if (trim) {
                    set(x, baseY + 2, z, roofSlab(x, baseY + 2, z, SlabType.TOP, crownStyle, true));
                } else {
                    set(x, baseY + 2, z, roofFill(x, baseY + 2, z, crownStyle));
                }
            }
        }
        extendCornerPillars(x0, x1, z0, z1, baseY);
    }

    /**
     * Slightly steeper Taiga-style front-gabled roof (ridge along Z).
     * Adds 1 extra vertical rise near the crown for a cozy woodland cabin silhouette.
     */
    public void buildSteepGableRoofZ(int x0, int x1, int z0, int z1, int baseY, RoofStyle style) {
        int leftX = x0 - 1;
        int rightX = x1 + 1;
        int minZ = z0 - 1;
        int maxZ = z1 + 1;
        BlockState oak = TFBlocks.TWILIGHT_OAK_PLANKS.get().defaultBlockState();
        int lx = leftX;
        int rx = rightX;
        int y = baseY;
        int step = 0;

        while (lx < rx) {
            for (int z = minZ; z <= maxZ; z++) {
                boolean trim = (z == minZ || z == maxZ);
                set(lx, y, z, roofStair(lx, y, z, Direction.EAST, Half.BOTTOM, style, trim));
                set(rx, y, z, roofStair(rx, y, z, Direction.WEST, Half.BOTTOM, style, trim));
            }
            if (step >= 1) {
                set(lx, y - 1, minZ, roofStair(lx, y - 1, minZ, Direction.WEST, Half.TOP, style, true));
                set(rx, y - 1, minZ, roofStair(rx, y - 1, minZ, Direction.EAST, Half.TOP, style, true));
                set(lx, y - 1, maxZ, roofStair(lx, y - 1, maxZ, Direction.WEST, Half.TOP, style, true));
                set(rx, y - 1, maxZ, roofStair(rx, y - 1, maxZ, Direction.EAST, Half.TOP, style, true));
            }
            for (int x = lx + 1; x <= rx - 1; x++) {
                set(x, y, z0, oak);
                set(x, y, z1, oak);
                for (int z = z0 + 1; z <= z1 - 1; z++) {
                    setAir(x, y, z);
                }
            }
            if (rx - lx == 2) {
                int midX = lx + 1;
                for (int z = minZ; z <= maxZ; z++) {
                    boolean trim = (z == minZ || z == maxZ);
                    set(lx, y, z, roofFill(lx, y, z, style));
                    set(rx, y, z, roofFill(rx, y, z, style));
                    set(lx, y + 1, z, roofStair(lx, y + 1, z, Direction.EAST, Half.BOTTOM, style, trim));
                    set(rx, y + 1, z, roofStair(rx, y + 1, z, Direction.WEST, Half.BOTTOM, style, trim));
                    set(midX, y + 1, z, roofFill(midX, y + 1, z, style));
                    set(midX, y + 2, z, roofSlab(midX, y + 2, z, SlabType.BOTTOM, style, trim));
                }
                set(midX, y, z0, oak);
                set(midX, y, z1, oak);
                extendCornerPillars(x0, x1, z0, z1, baseY);
                sealWallTopZ(x0, z0, z1, baseY);
                sealWallTopZ(x1, z0, z1, baseY);
                return;
            }
            lx++;
            rx--;
            y++;
            step++;
        }
        if (lx == rx) {
            for (int z = minZ; z <= maxZ; z++) {
                boolean trim = (z == minZ || z == maxZ);
                set(lx, y - 1, z, strippedCanopyLog(Direction.Axis.Z));
                set(lx, y, z, roofSlab(lx, y, z, SlabType.BOTTOM, style, trim));
            }
        }
        extendCornerPillars(x0, x1, z0, z1, baseY);
        sealWallTopZ(x0, z0, z1, baseY);
        sealWallTopZ(x1, z0, z1, baseY);
    }

    /**
     * Clean watertight L-shaped intersecting gable roof: main East-West ridge (X) merged cleanly
     * with a front-projecting North-South wing (Z). Never pokes through the main back slope and
     * produces proper inner-corner valley stairs along the 45-degree intersection line.
     */
    public void buildLGableRoof(int mainX0, int mainX1, int mainZ0, int mainZ1,
                                int wingX0, int wingX1, int wingZ0, int wingZ1,
                                int baseY, RoofStyle style) {
        buildGableRoofX(mainX0, mainX1, mainZ0, mainZ1, baseY, style);

        int mainBackZ = mainZ0 - 1;
        int mainFrontZ = mainZ1 + 1;
        int mainFrontRidgeZ = (mainBackZ + mainFrontZ + 1) / 2;
        int wingLeftX = wingX0 - 1;
        int wingRightX = wingX1 + 1;
        int wingMaxZ = wingZ1 + 1;
        BlockState planks = TFBlocks.TWILIGHT_OAK_PLANKS.get().defaultBlockState();

        int step = 0;
        while (wingLeftX + step < wingRightX - step) {
            int y = baseY + step;
            int lx = wingLeftX + step;
            int rx = wingRightX - step;

            for (int z = mainFrontRidgeZ; z <= wingMaxZ; z++) {
                int mainY = (z <= mainFrontZ) ? (baseY + (mainFrontZ - z)) : Integer.MIN_VALUE;
                boolean frontTrim = (z == wingMaxZ);
                if (y > mainY) {
                    set(lx, y, z, roofStair(lx, y, z, Direction.EAST, Half.BOTTOM, style, frontTrim));
                    set(rx, y, z, roofStair(rx, y, z, Direction.WEST, Half.BOTTOM, style, frontTrim));
                } else if (y == mainY && z == mainFrontZ && lx == mainX0 - 1) {
                    set(lx, y, z, roofStair(lx, y, z, Direction.EAST, Half.BOTTOM, style, false));
                }
            }

            if (step >= 1) {
                set(lx, y - 1, wingMaxZ, roofStair(lx, y - 1, wingMaxZ, Direction.WEST, Half.TOP, style, true));
                set(rx, y - 1, wingMaxZ, roofStair(rx, y - 1, wingMaxZ, Direction.EAST, Half.TOP, style, true));
            }

            for (int x = lx + 1; x <= rx - 1; x++) {
                set(x, y, wingZ1, planks);
                for (int z = mainFrontRidgeZ; z <= wingZ1 - 1; z++) {
                    int mainY = (z <= mainFrontZ) ? (baseY + (mainFrontZ - z)) : Integer.MIN_VALUE;
                    if (y >= mainY) {
                        setAir(x, y, z);
                        if (z == mainFrontZ && y > mainY) {
                            setAir(x, mainY, z);
                        }
                    }
                }
            }
            step++;
        }

        int peakY = baseY + step;
        if (wingLeftX + step == wingRightX - step) {
            int midX = wingLeftX + step;
            for (int z = mainFrontRidgeZ; z <= wingMaxZ; z++) {
                boolean frontTrim = (z == wingMaxZ);
                if (z == wingZ1) {
                    set(midX, peakY - 1, z, roofFill(midX, peakY - 1, z, style));
                } else {
                    set(midX, peakY - 1, z, strippedCanopyLog(Direction.Axis.Z));
                }
                set(midX, peakY, z, roofSlab(midX, peakY, z, SlabType.BOTTOM, style, frontTrim));
            }
        }
        extendCornerPillar(wingX0, baseY, wingZ1);
        extendCornerPillar(wingX1, baseY, wingZ1);
        extendCornerPillar(wingX1, baseY, mainZ1);
        sealWallTopZ(wingX0, mainZ1, wingZ1, baseY);
        sealWallTopZ(wingX1, mainZ1, wingZ1, baseY);
    }

    /**
     * Clean watertight cross-gabled roof: taller/primary North-South nave (Z) merged cleanly
     * with an East-West transept (X) without any interior poke-throughs or floating trim stairs.
     */
    public void buildCrossGableRoof(int zX0, int zX1, int zZ0, int zZ1,
                                    int xX0, int xX1, int xZ0, int xZ1,
                                    int baseY, RoofStyle style) {
        buildGableRoofZ(zX0, zX1, zZ0, zZ1, baseY, style);

        int naveLeftX = zX0 - 1;
        int naveRightX = zX1 + 1;
        int minX = xX0 - 1;
        int maxX = xX1 + 1;
        int backZ = xZ0 - 1;
        int frontZ = xZ1 + 1;
        BlockState planks = TFBlocks.TWILIGHT_OAK_PLANKS.get().defaultBlockState();

        int step = 0;
        while (backZ + step < frontZ - step) {
            int y = baseY + step;
            int bz = backZ + step;
            int fz = frontZ - step;

            for (int x = minX; x <= maxX; x++) {
                int naveY = (x >= naveLeftX && x <= naveRightX)
                    ? (baseY + Math.min(x - naveLeftX, naveRightX - x))
                    : Integer.MIN_VALUE;
                boolean trim = (x == minX || x == maxX);
                if (y > naveY) {
                    set(x, y, bz, roofStair(x, y, bz, Direction.SOUTH, Half.BOTTOM, style, trim));
                    set(x, y, fz, roofStair(x, y, fz, Direction.NORTH, Half.BOTTOM, style, trim));
                }
            }

            if (step >= 1) {
                set(minX, y - 1, bz, roofStair(minX, y - 1, bz, Direction.NORTH, Half.TOP, style, true));
                set(minX, y - 1, fz, roofStair(minX, y - 1, fz, Direction.SOUTH, Half.TOP, style, true));
                set(maxX, y - 1, bz, roofStair(maxX, y - 1, bz, Direction.NORTH, Half.TOP, style, true));
                set(maxX, y - 1, fz, roofStair(maxX, y - 1, fz, Direction.SOUTH, Half.TOP, style, true));
            }

            for (int z = bz + 1; z <= fz - 1; z++) {
                set(xX0, y, z, planks);
                set(xX1, y, z, planks);
                for (int x = xX0 + 1; x <= xX1 - 1; x++) {
                    int naveY = (x >= naveLeftX && x <= naveRightX)
                        ? (baseY + Math.min(x - naveLeftX, naveRightX - x))
                        : Integer.MIN_VALUE;
                    if (y >= naveY) {
                        setAir(x, y, z);
                    }
                }
            }
            step++;
        }

        int peakY = baseY + step;
        if (backZ + step == frontZ - step) {
            int midZ = backZ + step;
            for (int x = minX; x <= maxX; x++) {
                int naveY = (x >= naveLeftX && x <= naveRightX)
                    ? (baseY + Math.min(x - naveLeftX, naveRightX - x))
                    : Integer.MIN_VALUE;
                boolean trim = (x == minX || x == maxX);
                if (peakY - 1 > naveY) {
                    set(x, peakY - 1, midZ, (x == xX0 || x == xX1)
                        ? roofFill(x, peakY - 1, midZ, style)
                        : strippedCanopyLog(Direction.Axis.X));
                }
                if (peakY > naveY) {
                    set(x, peakY, midZ, roofSlab(x, peakY, midZ, SlabType.BOTTOM, style, trim));
                }
            }
        }
        extendCornerPillars(xX0, xX1, xZ0, xZ1, baseY);
        sealWallTopX(xX0, xX1, xZ0, baseY);
        sealWallTopX(xX0, xX1, xZ1, baseY);
    }

    private void sealWallTopZ(int x, int z0, int z1, int baseY) {
        BlockState oak = TFBlocks.TWILIGHT_OAK_PLANKS.get().defaultBlockState();
        for (int z = z0 + 1; z <= z1 - 1; z++) {
            BlockState cur = get(x, baseY, z);
            if (cur == null || cur.isAir()) {
                if (isWallSupport(get(x, baseY - 1, z))) {
                    set(x, baseY, z, oak);
                }
            }
        }
    }

    private void sealWallTopX(int x0, int x1, int z, int baseY) {
        BlockState oak = TFBlocks.TWILIGHT_OAK_PLANKS.get().defaultBlockState();
        for (int x = x0 + 1; x <= x1 - 1; x++) {
            BlockState cur = get(x, baseY, z);
            if (cur == null || cur.isAir()) {
                if (isWallSupport(get(x, baseY - 1, z))) {
                    set(x, baseY, z, oak);
                }
            }
        }
    }

    private static boolean isWallSupport(@Nullable BlockState state) {
        if (state == null || state.isAir()) return false;
        Block block = state.getBlock();
        return block == TFBlocks.TWILIGHT_OAK_PLANKS.get()
            || block == TFBlocks.CANOPY_PLANKS.get()
            || block == Blocks.STONE_BRICKS
            || block == Blocks.MOSSY_STONE_BRICKS
            || block == Blocks.COBBLESTONE
            || block == Blocks.MOSSY_COBBLESTONE
            || block == TFBlocks.STRIPPED_CANOPY_LOG.get()
            || block == TFBlocks.STRIPPED_TWILIGHT_OAK_LOG.get()
            || block == TFBlocks.CANOPY_WINDOW_PANE.get()
            || block == Blocks.IRON_BARS;
    }

    private void extendCornerPillars(int x0, int x1, int z0, int z1, int baseY) {
        extendCornerPillar(x0, baseY, z0);
        extendCornerPillar(x1, baseY, z0);
        extendCornerPillar(x0, baseY, z1);
        extendCornerPillar(x1, baseY, z1);
    }

    private void extendCornerPillar(int x, int baseY, int z) {
        BlockState below = get(x, baseY - 1, z);
        if (below != null && below.is(TFBlocks.STRIPPED_CANOPY_LOG.get())
                && below.hasProperty(RotatedPillarBlock.AXIS)
                && below.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y) {
            set(x, baseY, z, strippedCanopyLog(Direction.Axis.Y));
        }
    }

    /**
     * Clean saltbox gable (ridge along X) whose front (+Z) roof slope sweeps smoothly down
     * by {@code porchDepth} extra blocks over an open front porch.
     */
    public void buildFrontPorchGableX(int x0, int x1, int z0, int z1, int porchDepth, int baseY, RoofStyle style) {
        buildGableRoofX(x0, x1, z0, z1, baseY, style);
        int minX = x0 - 1;
        int maxX = x1 + 1;
        for (int p = 1; p <= porchDepth; p++) {
            int z = z1 + 1 + p;
            int y = baseY - ((p + 1) / 2);
            SlabType slabType = (p % 2 == 1) ? SlabType.TOP : SlabType.BOTTOM;
            for (int x = minX; x <= maxX; x++) {
                boolean trim = (x == minX || x == maxX);
                set(x, y, z, roofSlab(x, y, z, slabType, style, trim));
            }
        }
    }

    /**
     * Clean vanilla-plus flower box outside a ground-floor window.
     */
    public void placeFlowerBox(int x, int y, int z, Direction outward, Block trapdoor, BlockState flower) {
        if (!inBounds(x, y, z)) return;
        set(x, y, z, Blocks.GRASS_BLOCK.defaultBlockState());
        set(x, y + 1, z, flower);
        int ox = x + outward.getStepX();
        int oz = z + outward.getStepZ();
        if (inBounds(ox, y, oz)) {
            BlockState cur = get(ox, y, oz);
            if (cur == null || cur.isAir()) {
                setShutter(ox, y, oz, trapdoor, outward);
            }
        }
        Direction left = outward.getCounterClockWise();
        int lx = x + left.getStepX();
        int lz = z + left.getStepZ();
        if (inBounds(lx, y, lz)) {
            BlockState cur = get(lx, y, lz);
            if (cur == null || cur.isAir()) {
                setShutter(lx, y, lz, trapdoor, left);
            }
        }
        Direction right = outward.getClockWise();
        int rx = x + right.getStepX();
        int rz = z + right.getStepZ();
        if (inBounds(rx, y, rz)) {
            BlockState cur = get(rx, y, rz);
            if (cur == null || cur.isAir()) {
                setShutter(rx, y, rz, trapdoor, right);
            }
        }
    }

    /**
     * Clean tapered stone-brick / cobblestone chimney (for chimneys embedded flush inside a stone/timber wall).
     */
    public void placeStoneChimney(int x, int baseY, int topY, int z, boolean withCampfire) {
        for (int y = baseY; y <= topY - 2; y++) {
            setStoneBrick(x, y, z);
        }
        if (withCampfire && topY - 1 >= baseY) {
            set(x, topY - 1, z, Blocks.CAMPFIRE.defaultBlockState()
                .setValue(CampfireBlock.LIT, true)
                .setValue(CampfireBlock.FACING, Direction.SOUTH));
            Block td = TFBlocks.CANOPY_TRAPDOOR.get();
            for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                int nx = x + dir.getStepX();
                int nz = z + dir.getStepZ();
                if (inBounds(nx, topY - 1, nz)) {
                    BlockState cur = get(nx, topY - 1, nz);
                    if (cur == null || cur.isAir()) {
                        setShutter(nx, topY - 1, nz, td, dir);
                    }
                }
            }
            setStoneBrickSlab(x, topY, z, SlabType.BOTTOM);
        } else {
            if (topY - 1 >= baseY) {
                set(x, topY - 1, z, Blocks.STONE_BRICK_WALL.defaultBlockState());
            }
            set(x, topY, z, Blocks.COBBLESTONE_WALL.defaultBlockState());
        }
    }

    /**
     * Clean tapered vanilla red-brick chimney (for chimneys protruding externally outside a house wall).
     */
    public void placeBrickChimney(int x, int baseY, int topY, int z, boolean withCampfire) {
        BlockState bricks = Blocks.BRICKS.defaultBlockState();
        for (int y = baseY; y <= topY - 2; y++) {
            set(x, y, z, bricks);
        }
        if (withCampfire && topY - 1 >= baseY) {
            set(x, topY - 1, z, Blocks.CAMPFIRE.defaultBlockState()
                .setValue(CampfireBlock.LIT, true)
                .setValue(CampfireBlock.FACING, Direction.SOUTH));
            Block td = TFBlocks.CANOPY_TRAPDOOR.get();
            for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                int nx = x + dir.getStepX();
                int nz = z + dir.getStepZ();
                if (inBounds(nx, topY - 1, nz)) {
                    BlockState cur = get(nx, topY - 1, nz);
                    if (cur == null || cur.isAir()) {
                        setShutter(nx, topY - 1, nz, td, dir);
                    }
                }
            }
            set(x, topY, z, Blocks.BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
        } else {
            if (topY - 1 >= baseY) {
                set(x, topY - 1, z, Blocks.BRICK_WALL.defaultBlockState());
            }
            set(x, topY, z, Blocks.BRICK_WALL.defaultBlockState());
        }
    }

    /**
     * Persistent woodland shrub (leaves never decay).
     */
    public void placeBush(int x, int y, int z, boolean flowering) {
        BlockState leaf = (flowering ? Blocks.FLOWERING_AZALEA_LEAVES : TFBlocks.TWILIGHT_OAK_LEAVES.get())
            .defaultBlockState()
            .setValue(LeavesBlock.PERSISTENT, true);
        set(x, y, z, leaf);
    }

    /**
     * Natural dirt-path & stepping-stone walkway leading from the road edge to the doorway.
     */
    public void placePathToDoor(int doorX, int startZ, int endZ) {
        int zMin = Math.min(startZ, endZ);
        int zMax = Math.max(startZ, endZ);
        for (int z = zMin; z <= zMax; z++) {
            if (inBounds(doorX, 0, z)) {
                set(doorX, 0, z, Blocks.DIRT_PATH.defaultBlockState());
            }
        }
    }

    /**
     * Tidy 2-or-3-block stacked stripped timber firewood pile beside a cottage wall.
     */
    public void placeFirewoodPile(int x0, int y, int z, int len, Direction.Axis axis) {
        for (int i = 0; i < len; i++) {
            int x = axis == Direction.Axis.X ? x0 + i : x0;
            int zz = axis == Direction.Axis.Z ? z + i : z;
            set(x, y, zz, (i % 2 == 0) ? strippedCanopyLog(axis) : strippedTwilightOakLog(axis));
        }
    }

    /**
     * Cozy 3-wide front doorway awning with a safe hanging lantern underneath one side.
     */
    public void placeDoorAwning(int doorX, int y, int frontZ, boolean canopy, boolean lanternLeft) {
        BlockState sideStair = canopy ? canopyStairs(Direction.NORTH, Half.BOTTOM) : twilightOakStairs(Direction.NORTH, Half.BOTTOM);
        BlockState midSlab = canopy ? canopySlab(SlabType.TOP) : twilightOakSlab(SlabType.TOP);
        set(doorX - 1, y, frontZ, sideStair);
        set(doorX, y, frontZ, midSlab);
        set(doorX + 1, y, frontZ, sideStair);
        int lx = lanternLeft ? doorX - 1 : doorX + 1;
        if (inBounds(lx, y - 1, frontZ)) {
            BlockState cur = get(lx, y - 1, frontZ);
            if (cur == null || cur.isAir()) {
                set(lx, y - 1, frontZ, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
            }
        }
    }

    /**
     * Clean 3-wide front-facing dormer window embedded into a side-facing (+Z) roof slope.
     */
    public void placeFrontDormer(int centerX, int baseY, int frontZ, RoofStyle style) {
        BlockState oak = TFBlocks.TWILIGHT_OAK_PLANKS.get().defaultBlockState();
        set(centerX - 1, baseY, frontZ, oak);
        set(centerX + 1, baseY, frontZ, oak);
        set(centerX, baseY, frontZ, TFBlocks.CANOPY_WINDOW_PANE.get().defaultBlockState());
        set(centerX, baseY, frontZ - 1, Blocks.AIR.defaultBlockState());
        set(centerX - 1, baseY + 1, frontZ, roofStair(centerX - 1, baseY + 1, frontZ, Direction.EAST, Half.BOTTOM, style, true));
        set(centerX + 1, baseY + 1, frontZ, roofStair(centerX + 1, baseY + 1, frontZ, Direction.WEST, Half.BOTTOM, style, true));
        set(centerX, baseY + 1, frontZ, oak);
        set(centerX, baseY + 2, frontZ, roofSlab(centerX, baseY + 2, frontZ, SlabType.BOTTOM, style, true));
        set(centerX - 1, baseY + 1, frontZ - 1, roofFill(centerX - 1, baseY + 1, frontZ - 1, style));
        set(centerX + 1, baseY + 1, frontZ - 1, roofFill(centerX + 1, baseY + 1, frontZ - 1, style));
        set(centerX, baseY + 1, frontZ - 1, roofFill(centerX, baseY + 1, frontZ - 1, style));
        set(centerX, baseY + 2, frontZ - 1, roofSlab(centerX, baseY + 2, frontZ - 1, SlabType.BOTTOM, style, false));
    }

    /**
     * Hangs an interior lantern directly beneath the first solid roof/ceiling block above (x, minY, z).
     */
    public void placeCeilingLantern(int x, int minY, int z) {
        for (int y = minY; y < height - 1; y++) {
            BlockState above = get(x, y + 1, z);
            if (above != null && !above.isAir()) {
                if (above.getBlock() instanceof SlabBlock && above.getValue(SlabBlock.TYPE) == SlabType.TOP) {
                    set(x, y + 1, z, TFBlocks.CANOPY_PLANKS.get().defaultBlockState());
                }
                set(x, y, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
                return;
            }
        }
    }

    /**
     * Pre-solves internal FenceBlock, IronBarsBlock (Canopy Window Panes & Iron Bars),
     * WallBlock, FenceGateBlock, and StairBlock connections so cross-chunk placement has zero
     * disconnected fences, panes, walls, or stair corners.
     */
    public VoxelBlueprint resolveConnections() {
        BlockState[] solved = voxels.clone();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                for (int z = 0; z < depth; z++) {
                    BlockState state = get(x, y, z);
                    if (state == null || state.isAir()) continue;

                    Block block = state.getBlock();
                    if (block instanceof FenceBlock) {
                        solved[idx(x, y, z)] = state
                            .setValue(CrossCollisionBlock.NORTH, connectsFence(x, y, z - 1, Direction.NORTH))
                            .setValue(CrossCollisionBlock.SOUTH, connectsFence(x, y, z + 1, Direction.SOUTH))
                            .setValue(CrossCollisionBlock.EAST, connectsFence(x + 1, y, z, Direction.EAST))
                            .setValue(CrossCollisionBlock.WEST, connectsFence(x - 1, y, z, Direction.WEST));
                    } else if (block instanceof IronBarsBlock) {
                        solved[idx(x, y, z)] = state
                            .setValue(CrossCollisionBlock.NORTH, connectsPane(x, y, z - 1))
                            .setValue(CrossCollisionBlock.SOUTH, connectsPane(x, y, z + 1))
                            .setValue(CrossCollisionBlock.EAST, connectsPane(x + 1, y, z))
                            .setValue(CrossCollisionBlock.WEST, connectsPane(x - 1, y, z));
                    } else if (block instanceof WallBlock) {
                        boolean n = connectsWall(x, y, z - 1, Direction.NORTH);
                        boolean s = connectsWall(x, y, z + 1, Direction.SOUTH);
                        boolean e = connectsWall(x + 1, y, z, Direction.EAST);
                        boolean w = connectsWall(x - 1, y, z, Direction.WEST);
                        BlockState above = get(x, y + 1, z);
                        boolean coveredAbove = above != null && !above.isAir()
                            && (isFullSolidCube(above) || above.getBlock() instanceof WallBlock);
                        WallSide ns = n ? (coveredAbove ? WallSide.TALL : WallSide.LOW) : WallSide.NONE;
                        WallSide ss = s ? (coveredAbove ? WallSide.TALL : WallSide.LOW) : WallSide.NONE;
                        WallSide es = e ? (coveredAbove ? WallSide.TALL : WallSide.LOW) : WallSide.NONE;
                        WallSide ws = w ? (coveredAbove ? WallSide.TALL : WallSide.LOW) : WallSide.NONE;
                        boolean straightLine = (n && s && !e && !w) || (e && w && !n && !s);
                        boolean hasAboveAccent = above != null && !above.isAir();
                        boolean up = !straightLine || hasAboveAccent;
                        solved[idx(x, y, z)] = state
                            .setValue(WallBlock.NORTH, ns)
                            .setValue(WallBlock.SOUTH, ss)
                            .setValue(WallBlock.EAST, es)
                            .setValue(WallBlock.WEST, ws)
                            .setValue(WallBlock.UP, up);
                    } else if (block instanceof FenceGateBlock) {
                        Direction gateFacing = state.getValue(FenceGateBlock.FACING);
                        Direction side1 = gateFacing.getClockWise();
                        Direction side2 = gateFacing.getCounterClockWise();
                        BlockState n1 = get(x + side1.getStepX(), y, z + side1.getStepZ());
                        BlockState n2 = get(x + side2.getStepX(), y, z + side2.getStepZ());
                        boolean inWall = (n1 != null && n1.getBlock() instanceof WallBlock)
                            || (n2 != null && n2.getBlock() instanceof WallBlock);
                        solved[idx(x, y, z)] = state.setValue(FenceGateBlock.IN_WALL, inWall);
                    } else if (block instanceof StairBlock) {
                        solved[idx(x, y, z)] = state.setValue(StairBlock.SHAPE, computeStairShape(x, y, z, state));
                    }
                }
            }
        }
        System.arraycopy(solved, 0, voxels, 0, voxels.length);
        return this;
    }

    private boolean connectsFence(int nx, int ny, int nz, Direction towardNeighbor) {
        BlockState neighbor = get(nx, ny, nz);
        if (neighbor == null || neighbor.isAir()) return false;
        Block nb = neighbor.getBlock();
        if (nb instanceof FenceBlock) return true;
        if (nb instanceof FenceGateBlock) {
            return neighbor.getValue(FenceGateBlock.FACING).getAxis() != towardNeighbor.getAxis();
        }
        return isFullSolidCube(neighbor);
    }

    private boolean connectsPane(int nx, int ny, int nz) {
        BlockState neighbor = get(nx, ny, nz);
        if (neighbor == null || neighbor.isAir()) return false;
        Block nb = neighbor.getBlock();
        if (nb instanceof IronBarsBlock) return true;
        return isFullSolidCube(neighbor);
    }

    private boolean connectsWall(int nx, int ny, int nz, Direction towardNeighbor) {
        BlockState neighbor = get(nx, ny, nz);
        if (neighbor == null || neighbor.isAir()) return false;
        Block nb = neighbor.getBlock();
        if (nb instanceof WallBlock) return true;
        if (nb instanceof FenceGateBlock) {
            return neighbor.getValue(FenceGateBlock.FACING).getAxis() != towardNeighbor.getAxis();
        }
        return isFullSolidCube(neighbor);
    }

    private static boolean isFullSolidCube(BlockState state) {
        Block block = state.getBlock();
        if (state.isAir()) return false;
        if (block instanceof LeavesBlock
            || block instanceof StairBlock
            || block instanceof SlabBlock
            || block instanceof FenceBlock
            || block instanceof FenceGateBlock
            || block instanceof WallBlock
            || block instanceof IronBarsBlock
            || block instanceof DoorBlock
            || block instanceof TrapDoorBlock
            || block instanceof BedBlock
            || block instanceof ChestBlock) {
            return false;
        }
        return state.canOcclude();
    }

    private StairsShape computeStairShape(int x, int y, int z, BlockState state) {
        Direction facing = state.getValue(StairBlock.FACING);
        Half half = state.getValue(StairBlock.HALF);

        BlockState front = get(x + facing.getStepX(), y, z + facing.getStepZ());
        if (front != null && front.getBlock() instanceof StairBlock && front.getValue(StairBlock.HALF) == half) {
            Direction frontFacing = front.getValue(StairBlock.FACING);
            if (frontFacing.getAxis() != facing.getAxis()
                && !isSameStair(x - frontFacing.getStepX(), y, z - frontFacing.getStepZ(), facing, half)) {
                return frontFacing == facing.getCounterClockWise() ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT;
            }
        }

        BlockState back = get(x - facing.getStepX(), y, z - facing.getStepZ());
        if (back != null && back.getBlock() instanceof StairBlock && back.getValue(StairBlock.HALF) == half) {
            Direction backFacing = back.getValue(StairBlock.FACING);
            if (backFacing.getAxis() != facing.getAxis()
                && !isSameStair(x + backFacing.getStepX(), y, z + backFacing.getStepZ(), facing, half)) {
                return backFacing == facing.getCounterClockWise() ? StairsShape.INNER_LEFT : StairsShape.INNER_RIGHT;
            }
        }
        return StairsShape.STRAIGHT;
    }

    private boolean isSameStair(int x, int y, int z, Direction facing, Half half) {
        BlockState other = get(x, y, z);
        return other != null
            && other.getBlock() instanceof StairBlock
            && other.getValue(StairBlock.FACING) == facing
            && other.getValue(StairBlock.HALF) == half;
    }

    public int rotatedWidth(Rotation rotation) {
        return (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90) ? depth : width;
    }

    public int rotatedDepth(Rotation rotation) {
        return (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90) ? width : depth;
    }

    public BlockPos toWorldPos(int originX, int originY, int originZ, Rotation rotation, int lx, int ly, int lz) {
        int rx;
        int rz;
        switch (rotation) {
            case CLOCKWISE_90 -> {
                rx = (depth - 1) - lz;
                rz = lx;
            }
            case CLOCKWISE_180 -> {
                rx = (width - 1) - lx;
                rz = (depth - 1) - lz;
            }
            case COUNTERCLOCKWISE_90 -> {
                rx = lz;
                rz = (width - 1) - lx;
            }
            default -> {
                rx = lx;
                rz = lz;
            }
        }
        return new BlockPos(originX + rx, originY + ly, originZ + rz);
    }
}
