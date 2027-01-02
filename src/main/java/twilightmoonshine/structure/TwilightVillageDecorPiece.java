package twilightmoonshine.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import twilightforest.block.TFBushBlock;
import twilightforest.init.TFBlocks;
import twilightmoonshine.TwilightMoonshine;

public class TwilightVillageDecorPiece extends StructurePiece {

    public enum DecorType {
        HAY_PILE,
        PUMPKIN_PILE,
        WOODPILE,
        BERRY_MUSHGLOOM_PATCH,
        ROADSIDE_BENCH,
        FIREFLY_LAMP;

        public static DecorType byName(String name) {
            for (DecorType type : values()) {
                if (type.name().equals(name)) {
                    return type;
                }
            }
            return HAY_PILE;
        }
    }

    private final DecorType decorType;
    private final int centerX;
    private final int baseY;
    private final int centerZ;
    private final Direction facing;
    private final int variantSeed;

    public TwilightVillageDecorPiece(DecorType decorType, int centerX, int baseY, int centerZ,
                                     Direction facing, int variantSeed) {
        super(TwilightMoonshine.TWILIGHT_VILLAGE_DECOR_PIECE.value(), 0,
            new BoundingBox(
                centerX - 3, baseY - 8, centerZ - 3,
                centerX + 3, baseY + 10, centerZ + 3
            ));
        this.decorType = decorType;
        this.centerX = centerX;
        this.baseY = baseY;
        this.centerZ = centerZ;
        this.facing = facing.getAxis().isHorizontal() ? facing : Direction.SOUTH;
        this.variantSeed = variantSeed;
    }

    public TwilightVillageDecorPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(TwilightMoonshine.TWILIGHT_VILLAGE_DECOR_PIECE.value(), tag);
        this.decorType = DecorType.byName(tag.contains("DType") ? tag.getString("DType") : DecorType.HAY_PILE.name());
        this.centerX = tag.contains("CX") ? tag.getInt("CX") : 0;
        this.baseY = tag.contains("BY") ? tag.getInt("BY") : 32;
        this.centerZ = tag.contains("CZ") ? tag.getInt("CZ") : 0;
        Direction loadedFacing = Direction.from2DDataValue(tag.contains("Fac") ? tag.getInt("Fac") : 0);
        this.facing = loadedFacing.getAxis().isHorizontal() ? loadedFacing : Direction.SOUTH;
        this.variantSeed = tag.contains("Seed") ? tag.getInt("Seed") : 0;
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putString("DType", this.decorType.name());
        tag.putInt("CX", this.centerX);
        tag.putInt("BY", this.baseY);
        tag.putInt("CZ", this.centerZ);
        tag.putInt("Fac", this.facing.get2DDataValue());
        tag.putInt("Seed", this.variantSeed);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager,
                            ChunkGenerator generator, RandomSource random,
                            BoundingBox chunkBB, ChunkPos chunkPos, BlockPos pos) {
        switch (this.decorType) {
            case HAY_PILE -> placeHayPile(level, chunkBB);
            case PUMPKIN_PILE -> placePumpkinPile(level, chunkBB);
            case WOODPILE -> placeWoodpile(level, chunkBB);
            case BERRY_MUSHGLOOM_PATCH -> placeBerryMushgloomPatch(level, chunkBB);
            case ROADSIDE_BENCH -> placeRoadsideBench(level, chunkBB);
            case FIREFLY_LAMP -> placeFireflyLamp(level, chunkBB);
        }
    }

    private void placeHayPile(WorldGenLevel level, BoundingBox chunkBB) {
        int[][] baseOffsets = {{0, 0}, {1, 0}, {0, 1}, {-1, 0}, {0, -1}, {1, 1}, {-1, 1}};
        int placedBase = 0;
        for (int index = 0; index < baseOffsets.length; index++) {
            int ox = baseOffsets[index][0];
            int oz = baseOffsets[index][1];
            int hash = mix(this.variantSeed, index * 31 + ox * 7 + oz * 13);
            if (index >= 3 && (hash & 3) == 0) continue;
            int wx = this.centerX + ox;
            int wz = this.centerZ + oz;
            BlockPos ground = validGround(level, chunkBB, wx, wz);
            if (ground == null) continue;
            Direction.Axis axis = pickAxis(hash);
            BlockState hay = Blocks.HAY_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
            if (tryPlaceAbove(level, chunkBB, ground, 1, hay)) {
                placedBase++;
                if ((ox == 0 && oz == 0) || (index <= 2 && (hash & 7) < 3)) {
                    BlockState topHay = Blocks.HAY_BLOCK.defaultBlockState()
                        .setValue(RotatedPillarBlock.AXIS, pickAxis(hash >>> 3));
                    tryPlaceAbove(level, chunkBB, ground, 2, topHay);
                }
            }
        }
        if (placedBase == 0) {
            BlockPos ground = validGround(level, chunkBB, this.centerX, this.centerZ);
            if (ground != null) {
                tryPlaceAbove(level, chunkBB, ground, 1, Blocks.HAY_BLOCK.defaultBlockState());
            }
        }
    }

    private void placePumpkinPile(WorldGenLevel level, BoundingBox chunkBB) {
        int[][] offsets = {{0, 0}, {1, 0}, {0, 1}, {-1, 0}, {0, -1}, {1, -1}, {-1, 1}};
        int jackPlaced = 0;
        for (int index = 0; index < offsets.length; index++) {
            int ox = offsets[index][0];
            int oz = offsets[index][1];
            int hash = mix(this.variantSeed + 17, index * 19 + ox * 11 + oz * 5);
            if (index >= 3 && (hash & 3) == 0) continue;
            BlockPos ground = validGround(level, chunkBB, this.centerX + ox, this.centerZ + oz);
            if (ground == null) continue;
            BlockState state;
            if (jackPlaced == 0 && (index == 0 || (hash & 3) == 1)) {
                state = Blocks.JACK_O_LANTERN.defaultBlockState()
                    .setValue(CarvedPumpkinBlock.FACING, this.facing);
                jackPlaced++;
            } else if ((hash & 7) == 0) {
                state = Blocks.CARVED_PUMPKIN.defaultBlockState()
                    .setValue(CarvedPumpkinBlock.FACING, Direction.from2DDataValue(hash >>> 3));
            } else {
                state = Blocks.PUMPKIN.defaultBlockState();
            }
            if (tryPlaceAbove(level, chunkBB, ground, 1, state) && index == 0 && (hash & 1) == 0) {
                BlockState topState = (jackPlaced == 0)
                    ? Blocks.JACK_O_LANTERN.defaultBlockState().setValue(CarvedPumpkinBlock.FACING, this.facing)
                    : Blocks.PUMPKIN.defaultBlockState();
                tryPlaceAbove(level, chunkBB, ground, 2, topState);
            }
        }
    }

    private void placeWoodpile(WorldGenLevel level, BoundingBox chunkBB) {
        Direction along = this.facing.getClockWise();
        Direction across = this.facing;
        Direction.Axis logAxis = along.getAxis();
        boolean useCanopy = (this.variantSeed & 1) == 0;
        BlockState horizontalLog = (useCanopy
            ? TFBlocks.STRIPPED_CANOPY_LOG.get()
            : TFBlocks.TWILIGHT_OAK_LOG.get())
            .defaultBlockState().setValue(RotatedPillarBlock.AXIS, logAxis);
        BlockState uprightStump = TFBlocks.TWILIGHT_OAK_LOG.get()
            .defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);

        for (int s = -1; s <= 1; s++) {
            for (int r = 0; r <= 1; r++) {
                int wx = this.centerX + along.getStepX() * s + across.getStepX() * r;
                int wz = this.centerZ + along.getStepZ() * s + across.getStepZ() * r;
                BlockPos ground = validGround(level, chunkBB, wx, wz);
                if (ground == null) continue;
                if (tryPlaceAbove(level, chunkBB, ground, 1, horizontalLog) && r == 0 && Math.abs(s) <= 1) {
                    if (s == 0 || (this.variantSeed & 2) == 0) {
                        tryPlaceAbove(level, chunkBB, ground, 2, horizontalLog);
                    }
                }
            }
        }

        int stumpX = this.centerX + along.getStepX() * 2;
        int stumpZ = this.centerZ + along.getStepZ() * 2;
        BlockPos stumpGround = validGround(level, chunkBB, stumpX, stumpZ);
        if (stumpGround != null && tryPlaceAbove(level, chunkBB, stumpGround, 1, uprightStump)) {
            if ((this.variantSeed & 4) == 0) {
                tryPlaceAbove(level, chunkBB, stumpGround, 2, TFBlocks.FIREFLY_JAR.get().defaultBlockState());
            }
        }
    }

    private void placeBerryMushgloomPatch(WorldGenLevel level, BoundingBox chunkBB) {
        boolean raspberry = (this.variantSeed & 1) == 0;
        BlockState berryBush = (raspberry
            ? TFBlocks.RASPBERRY_BUSH.get()
            : TFBlocks.BLUEBERRY_BUSH.get())
            .defaultBlockState().setValue(TFBushBlock.AGE, TFBushBlock.MAX_AGE);
        BlockState mushgloom = TFBlocks.MUSHGLOOM.get().defaultBlockState();
        BlockState mayapple = TFBlocks.MAYAPPLE.get().defaultBlockState();
        BlockState fiddlehead = TFBlocks.FIDDLEHEAD.get().defaultBlockState();
        BlockState clover = TFBlocks.CLOVER_PATCH.get().defaultBlockState();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int hash = mix(this.variantSeed + 73, dx * 29 + dz * 43);
                if ((dx != 0 || dz != 0) && (hash & 3) == 0) continue;
                BlockPos ground = validGround(level, chunkBB, this.centerX + dx, this.centerZ + dz);
                if (ground == null) continue;
                BlockState groundState = level.getBlockState(ground);
                if (!groundState.is(Blocks.GRASS_BLOCK) && !groundState.is(Blocks.DIRT)) continue;

                BlockState plant;
                int roll = Math.floorMod(hash >>> 2, 10);
                if ((dx == 0 && dz == 0) || roll < 4) {
                    plant = berryBush;
                } else if (roll < 6) {
                    plant = mushgloom;
                } else if (roll == 6) {
                    plant = mayapple;
                } else if (roll == 7) {
                    plant = fiddlehead;
                } else {
                    plant = clover;
                }
                tryPlaceAbove(level, chunkBB, ground, 1, plant);
            }
        }
    }

    private void placeRoadsideBench(WorldGenLevel level, BoundingBox chunkBB) {
        Direction along = this.facing.getClockWise();
        BlockState seat = TFBlocks.TWILIGHT_OAK_STAIRS.get().defaultBlockState()
            .setValue(StairBlock.FACING, this.facing.getOpposite())
            .setValue(StairBlock.HALF, Half.BOTTOM);

        for (int s = 0; s <= 1; s++) {
            int wx = this.centerX + along.getStepX() * s;
            int wz = this.centerZ + along.getStepZ() * s;
            BlockPos ground = validGround(level, chunkBB, wx, wz);
            if (ground != null) {
                tryPlaceAbove(level, chunkBB, ground, 1, seat);
            }
        }

        int sideX = this.centerX - along.getStepX();
        int sideZ = this.centerZ - along.getStepZ();
        BlockPos barrelGround = validGround(level, chunkBB, sideX, sideZ);
        if (barrelGround != null) {
            BlockState container = ((this.variantSeed & 1) == 0)
                ? Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP)
                : TFBlocks.TWILIGHT_OAK_LOG.get().defaultBlockState();
            if (tryPlaceAbove(level, chunkBB, barrelGround, 1, container)) {
                tryPlaceAbove(level, chunkBB, barrelGround, 2, TFBlocks.FIREFLY_JAR.get().defaultBlockState());
            }
        }
    }

    private void placeFireflyLamp(WorldGenLevel level, BoundingBox chunkBB) {
        BlockPos ground = validGround(level, chunkBB, this.centerX, this.centerZ);
        if (ground == null) return;
        for (int dy = 1; dy <= 4; dy++) {
            BlockPos target = ground.above(dy);
            if (!chunkBB.isInside(target)) return;
            BlockState existing = level.getBlockState(target);
            if (!existing.isAir() && !existing.canBeReplaced()) return;
        }
        BlockState baseWall = (VoxelBlueprint.isMossy(this.centerX, ground.getY() + 1, this.centerZ)
            ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.COBBLESTONE_WALL)
            .defaultBlockState().setValue(WallBlock.UP, true);
        BlockState canopyFence = TFBlocks.CANOPY_FENCE.get().defaultBlockState();
        level.setBlock(ground.above(1), baseWall, Block.UPDATE_CLIENTS);
        level.setBlock(ground.above(2), canopyFence, Block.UPDATE_CLIENTS);
        level.setBlock(ground.above(3), canopyFence, Block.UPDATE_CLIENTS);
        level.setBlock(ground.above(4), TFBlocks.FIREFLY_JAR.get().defaultBlockState(), Block.UPDATE_CLIENTS);
    }

    private BlockPos validGround(WorldGenLevel level, BoundingBox chunkBB, int x, int z) {
        if (!chunkBB.isInside(x, this.baseY, z)) return null;
        int groundY = findSurfaceY(level, x, z);
        if (groundY < this.baseY - 7 || groundY > this.baseY + 7) return null;
        BlockPos groundPos = new BlockPos(x, groundY, z);
        BlockState ground = level.getBlockState(groundPos);
        if (!ground.getFluidState().isEmpty() || TwilightVillageRoadPiece.isProtectedVillageBlock(ground)) {
            return null;
        }
        if (!ground.is(Blocks.GRASS_BLOCK) && !ground.is(Blocks.DIRT)
            && !ground.is(Blocks.COARSE_DIRT) && !ground.is(Blocks.PODZOL)) {
            return null;
        }
        return groundPos;
    }

    private static boolean tryPlaceAbove(WorldGenLevel level, BoundingBox chunkBB, BlockPos ground, int dy, BlockState state) {
        BlockPos target = ground.above(dy);
        if (!chunkBB.isInside(target)) return false;
        BlockState existing = level.getBlockState(target);
        if (!existing.isAir() && !existing.canBeReplaced()) return false;
        level.setBlock(target, state, Block.UPDATE_CLIENTS);
        return true;
    }

    private static int findSurfaceY(WorldGenLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        while (y > level.getMinBuildHeight() + 2) {
            BlockState state = level.getBlockState(new BlockPos(x, y, z));
            if (!state.isAir() && !state.canBeReplaced()) {
                return y;
            }
            y--;
        }
        return y;
    }

    private static Direction.Axis pickAxis(int hash) {
        return switch (Math.floorMod(hash, 3)) {
            case 0 -> Direction.Axis.Y;
            case 1 -> Direction.Axis.X;
            default -> Direction.Axis.Z;
        };
    }

    private static int mix(int seed, int salt) {
        int h = seed * 0x45D9F3B ^ salt * 0x27D4EB2D;
        h ^= (h >>> 16);
        h *= 0x45D9F3B;
        return h ^ (h >>> 16);
    }
}
