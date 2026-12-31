package twilightmoonshine.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import twilightforest.init.TFBlocks;
import twilightmoonshine.TwilightMoonshine;

public class TwilightVillageRoadPiece extends StructurePiece {

    private final int roadMinX;
    private final int roadMinZ;
    private final int roadMaxX;
    private final int roadMaxZ;
    private final int baseY;
    private final boolean alongX;
    private final boolean withLamps;

    public TwilightVillageRoadPiece(int minX, int minZ, int maxX, int maxZ, int baseY, boolean alongX, boolean withLamps) {
        super(TwilightMoonshine.TWILIGHT_VILLAGE_ROAD_PIECE.value(), 0,
            new BoundingBox(
                minX - (withLamps ? 2 : 0),
                baseY - 8,
                minZ - (withLamps ? 2 : 0),
                maxX + (withLamps ? 2 : 0),
                baseY + 12,
                maxZ + (withLamps ? 2 : 0)
            ));
        this.roadMinX = minX;
        this.roadMinZ = minZ;
        this.roadMaxX = maxX;
        this.roadMaxZ = maxZ;
        this.baseY = baseY;
        this.alongX = alongX;
        this.withLamps = withLamps;
    }

    public TwilightVillageRoadPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(TwilightMoonshine.TWILIGHT_VILLAGE_ROAD_PIECE.value(), tag);
        this.roadMinX = tag.getIntOr("X0", 0);
        this.roadMinZ = tag.getIntOr("Z0", 0);
        this.roadMaxX = tag.getIntOr("X1", 0);
        this.roadMaxZ = tag.getIntOr("Z1", 0);
        this.baseY = tag.getIntOr("BY", 32);
        this.alongX = tag.getBooleanOr("AX", true);
        this.withLamps = tag.getBooleanOr("WL", false);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("X0", this.roadMinX);
        tag.putInt("Z0", this.roadMinZ);
        tag.putInt("X1", this.roadMaxX);
        tag.putInt("Z1", this.roadMaxZ);
        tag.putInt("BY", this.baseY);
        tag.putBoolean("AX", this.alongX);
        tag.putBoolean("WL", this.withLamps);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager,
                            ChunkGenerator generator, RandomSource random,
                            BoundingBox chunkBB, ChunkPos chunkPos, BlockPos pos) {
        int startX = Math.max(this.roadMinX, chunkBB.minX());
        int endX = Math.min(this.roadMaxX, chunkBB.maxX());
        int startZ = Math.max(this.roadMinZ, chunkBB.minZ());
        int endZ = Math.min(this.roadMaxZ, chunkBB.maxZ());

        for (int x = startX; x <= endX; x++) {
            for (int z = startZ; z <= endZ; z++) {
                int groundY = findSurfaceY(level, x, z);
                if (groundY < baseY - 8 || groundY > baseY + 8) continue;

                BlockPos surfacePos = new BlockPos(x, groundY, z);
                BlockState existing = level.getBlockState(surfacePos);
                if (isProtectedVillageBlock(existing)) continue;

                BlockState above = level.getBlockState(surfacePos.above());
                if (isProtectedVillageBlock(above)) continue;

                boolean isWater = !existing.getFluidState().isEmpty();
                if (isWater) {
                    level.setBlock(surfacePos, TFBlocks.TWILIGHT_OAK_PLANKS.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                } else {
                    boolean center = alongX
                        ? (z > roadMinZ && z < roadMaxZ)
                        : (x > roadMinX && x < roadMaxX);
                    BlockState pathBlock = pickRoadBlock(x, groundY, z, center);
                    if (pathBlock != null) {
                        level.setBlock(surfacePos, pathBlock, Block.UPDATE_CLIENTS);
                    }
                }

                // Keep lane unobstructed above ground
                for (int dy = 1; dy <= 4; dy++) {
                    BlockPos clearPos = surfacePos.above(dy);
                    BlockState clearExisting = level.getBlockState(clearPos);
                    if (isProtectedVillageBlock(clearExisting)) break;
                    if (!clearExisting.isAir()) {
                        level.setBlock(clearPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }

        // Place rustic Twilight Firefly streetlamps spaced cleanly beside main avenues
        if (this.withLamps) {
            if (this.alongX) {
                int lampIndex = 0;
                for (int x = roadMinX + 5; x <= roadMaxX - 4; x += 13) {
                    int lz = (lampIndex % 2 == 0) ? (roadMinZ - 1) : (roadMaxZ + 1);
                    lampIndex++;
                    tryPlaceLamp(level, chunkBB, x, lz);
                }
            } else {
                int lampIndex = 0;
                for (int z = roadMinZ + 5; z <= roadMaxZ - 4; z += 13) {
                    int lx = (lampIndex % 2 == 0) ? (roadMinX - 1) : (roadMaxX + 1);
                    lampIndex++;
                    tryPlaceLamp(level, chunkBB, lx, z);
                }
            }
        }
    }

    private void tryPlaceLamp(WorldGenLevel level, BoundingBox chunkBB, int x, int z) {
        if (!chunkBB.isInside(x, baseY, z)) return;
        int groundY = findSurfaceY(level, x, z);
        if (groundY < baseY - 7 || groundY > baseY + 7) return;

        BlockPos groundPos = new BlockPos(x, groundY, z);
        BlockState ground = level.getBlockState(groundPos);
        if (!ground.getFluidState().isEmpty() || isProtectedVillageBlock(ground)) return;
        if (!ground.is(Blocks.GRASS_BLOCK) && !ground.is(Blocks.DIRT) && !ground.is(Blocks.DIRT_PATH)) return;

        for (int dy = 1; dy <= 4; dy++) {
            BlockState s = level.getBlockState(groundPos.above(dy));
            if (!s.isAir() && !s.canBeReplaced()) return;
        }

        BlockState baseWall = (VoxelBlueprint.isMossy(x, groundY + 1, z)
            ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.COBBLESTONE_WALL)
            .defaultBlockState().setValue(WallBlock.UP, true);
        BlockState canopyFence = TFBlocks.CANOPY_FENCE.get().defaultBlockState();
        level.setBlock(groundPos.above(1), baseWall, Block.UPDATE_CLIENTS);
        level.setBlock(groundPos.above(2), canopyFence, Block.UPDATE_CLIENTS);
        level.setBlock(groundPos.above(3), canopyFence, Block.UPDATE_CLIENTS);
        level.setBlock(groundPos.above(4), TFBlocks.FIREFLY_JAR.get().defaultBlockState(), Block.UPDATE_CLIENTS);
    }

    private int findSurfaceY(WorldGenLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        while (y > level.getMinY() + 2) {
            BlockState state = level.getBlockState(new BlockPos(x, y, z));
            if (!state.isAir() && !state.canBeReplaced()) {
                return y;
            }
            y--;
        }
        return y;
    }

    private static BlockState pickRoadBlock(int x, int y, int z, boolean center) {
        return Blocks.DIRT_PATH.defaultBlockState();
    }

    private static boolean isProtectedVillageBlock(BlockState state) {
        if (state.isAir()) return false;
        return state.is(TFBlocks.TWILIGHT_OAK_PLANKS.get())
            || state.is(TFBlocks.CANOPY_PLANKS.get())
            || state.is(TFBlocks.CANOPY_LOG.get())
            || state.is(TFBlocks.STRIPPED_CANOPY_LOG.get())
            || state.is(TFBlocks.TWILIGHT_OAK_LOG.get())
            || state.is(TFBlocks.STRIPPED_TWILIGHT_OAK_LOG.get())
            || state.is(TFBlocks.TWILIGHT_OAK_STAIRS.get())
            || state.is(TFBlocks.CANOPY_STAIRS.get())
            || state.is(TFBlocks.TWILIGHT_OAK_SLAB.get())
            || state.is(TFBlocks.CANOPY_SLAB.get())
            || state.is(TFBlocks.TWILIGHT_OAK_FENCE.get())
            || state.is(TFBlocks.CANOPY_FENCE.get())
            || state.is(TFBlocks.TWILIGHT_OAK_GATE.get())
            || state.is(TFBlocks.CANOPY_GATE.get())
            || state.is(TFBlocks.TWILIGHT_OAK_BANISTER.get())
            || state.is(TFBlocks.CANOPY_BANISTER.get())
            || state.is(TFBlocks.TWILIGHT_OAK_DOOR.get())
            || state.is(TFBlocks.CANOPY_DOOR.get())
            || state.is(TFBlocks.FIREFLY_JAR.get())
            || state.is(Blocks.COBBLESTONE_STAIRS)
            || state.is(Blocks.MOSSY_COBBLESTONE_STAIRS)
            || state.is(Blocks.COBBLESTONE_SLAB)
            || state.is(Blocks.MOSSY_COBBLESTONE_SLAB)
            || state.is(Blocks.COBBLESTONE_WALL)
            || state.is(Blocks.MOSSY_COBBLESTONE_WALL)
            || state.is(Blocks.STONE_BRICKS)
            || state.is(Blocks.MOSSY_STONE_BRICKS)
            || state.is(Blocks.STONE_BRICK_STAIRS)
            || state.is(Blocks.MOSSY_STONE_BRICK_STAIRS)
            || state.is(Blocks.STONE_BRICK_SLAB)
            || state.is(Blocks.MOSSY_STONE_BRICK_SLAB)
            || state.is(Blocks.STONE_BRICK_WALL)
            || state.is(Blocks.MOSSY_STONE_BRICK_WALL)
            || state.is(Blocks.BRICKS)
            || state.is(Blocks.BRICK_STAIRS)
            || state.is(Blocks.BRICK_SLAB)
            || state.is(Blocks.BRICK_WALL)
            || state.is(Blocks.FARMLAND);
    }
}
