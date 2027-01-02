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

import java.util.HashSet;
import java.util.Set;

public class TwilightVillageRoadPiece extends StructurePiece {

    private final int originX;
    private final int originZ;
    private final int roadMinX;
    private final int roadMinZ;
    private final int roadMaxX;
    private final int roadMaxZ;
    private final int baseY;
    private final boolean alongX;
    private final boolean withLamps;
    private final int[] packedCells;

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
        this.originX = minX;
        this.originZ = minZ;
        this.roadMinX = minX;
        this.roadMinZ = minZ;
        this.roadMaxX = maxX;
        this.roadMaxZ = maxZ;
        this.baseY = baseY;
        this.alongX = alongX;
        this.withLamps = withLamps;
        this.packedCells = new int[0];
    }

    public TwilightVillageRoadPiece(int originX, int originZ, int baseY, int[] packedCells) {
        super(TwilightMoonshine.TWILIGHT_VILLAGE_ROAD_PIECE.value(), 0,
            boundsFromCells(originX, originZ, baseY, packedCells));
        BoundingBox bb = this.getBoundingBox();
        this.originX = originX;
        this.originZ = originZ;
        this.roadMinX = bb.minX();
        this.roadMinZ = bb.minZ();
        this.roadMaxX = bb.maxX();
        this.roadMaxZ = bb.maxZ();
        this.baseY = baseY;
        this.alongX = true;
        this.withLamps = false;
        this.packedCells = packedCells.clone();
    }

    public static int packCell(int dx, int dz) {
        return ((dx & 0xFFFF) << 16) | (dz & 0xFFFF);
    }

    private static int unpackDx(int packed) {
        return (short) (packed >>> 16);
    }

    private static int unpackDz(int packed) {
        return (short) (packed & 0xFFFF);
    }

    private static BoundingBox boundsFromCells(int originX, int originZ, int baseY, int[] cells) {
        if (cells.length == 0) {
            return new BoundingBox(originX, baseY - 8, originZ, originX, baseY + 12, originZ);
        }
        int minX = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        for (int packed : cells) {
            int wx = originX + unpackDx(packed);
            int wz = originZ + unpackDz(packed);
            if (wx < minX) minX = wx;
            if (wz < minZ) minZ = wz;
            if (wx > maxX) maxX = wx;
            if (wz > maxZ) maxZ = wz;
        }
        return new BoundingBox(minX, baseY - 8, minZ, maxX, baseY + 12, maxZ);
    }

    public TwilightVillageRoadPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(TwilightMoonshine.TWILIGHT_VILLAGE_ROAD_PIECE.value(), tag);
        int x0 = tag.contains("X0") ? tag.getInt("X0") : 0;
        int z0 = tag.contains("Z0") ? tag.getInt("Z0") : 0;
        this.originX = tag.contains("OX") ? tag.getInt("OX") : x0;
        this.originZ = tag.contains("OZ") ? tag.getInt("OZ") : z0;
        this.roadMinX = x0;
        this.roadMinZ = z0;
        this.roadMaxX = tag.contains("X1") ? tag.getInt("X1") : 0;
        this.roadMaxZ = tag.contains("Z1") ? tag.getInt("Z1") : 0;
        this.baseY = tag.contains("BY") ? tag.getInt("BY") : 32;
        this.alongX = !tag.contains("AX") || tag.getBoolean("AX");
        this.withLamps = tag.contains("WL") && tag.getBoolean("WL");
        this.packedCells = tag.getIntArray("Cells");
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OX", this.originX);
        tag.putInt("OZ", this.originZ);
        tag.putInt("X0", this.roadMinX);
        tag.putInt("Z0", this.roadMinZ);
        tag.putInt("X1", this.roadMaxX);
        tag.putInt("Z1", this.roadMaxZ);
        tag.putInt("BY", this.baseY);
        tag.putBoolean("AX", this.alongX);
        tag.putBoolean("WL", this.withLamps);
        if (this.packedCells.length > 0) {
            tag.putIntArray("Cells", this.packedCells);
        }
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager,
                            ChunkGenerator generator, RandomSource random,
                            BoundingBox chunkBB, ChunkPos chunkPos, BlockPos pos) {
        if (this.packedCells.length > 0) {
            postProcessOrganicCells(level, chunkBB);
            return;
        }
        int startX = Math.max(this.roadMinX, chunkBB.minX());
        int endX = Math.min(this.roadMaxX, chunkBB.maxX());
        int startZ = Math.max(this.roadMinZ, chunkBB.minZ());
        int endZ = Math.min(this.roadMaxZ, chunkBB.maxZ());

        for (int x = startX; x <= endX; x++) {
            for (int z = startZ; z <= endZ; z++) {
                boolean center = alongX
                    ? (z > roadMinZ && z < roadMaxZ)
                    : (x > roadMinX && x < roadMaxX);
                placeRoadColumn(level, x, z, center);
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

    private void postProcessOrganicCells(WorldGenLevel level, BoundingBox chunkBB) {
        Set<Integer> cellLookup = new HashSet<>(this.packedCells.length * 2);
        for (int packed : this.packedCells) {
            cellLookup.add(packed);
        }
        for (int packed : this.packedCells) {
            int dx = unpackDx(packed);
            int dz = unpackDz(packed);
            int wx = this.originX + dx;
            int wz = this.originZ + dz;
            if (!chunkBB.isInside(wx, this.baseY, wz)) continue;

            boolean interior = cellLookup.contains(packCell(dx + 1, dz))
                && cellLookup.contains(packCell(dx - 1, dz))
                && cellLookup.contains(packCell(dx, dz + 1))
                && cellLookup.contains(packCell(dx, dz - 1));
            placeRoadColumn(level, wx, wz, interior);
        }
    }

    private void placeRoadColumn(WorldGenLevel level, int x, int z, boolean interior) {
        int groundY = findSurfaceY(level, x, z);
        if (groundY < baseY - 8 || groundY > baseY + 8) return;

        BlockPos surfacePos = new BlockPos(x, groundY, z);
        BlockState existing = level.getBlockState(surfacePos);
        if (isProtectedVillageBlock(existing)) return;

        BlockState above = level.getBlockState(surfacePos.above());
        if (isProtectedVillageBlock(above)) return;

        boolean isWater = !existing.getFluidState().isEmpty();
        if (isWater) {
            level.setBlock(surfacePos, TFBlocks.TWILIGHT_OAK_PLANKS.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        } else {
            BlockState pathBlock = pickRoadBlock(x, groundY, z, interior);
            if (pathBlock != null) {
                level.setBlock(surfacePos, pathBlock, Block.UPDATE_CLIENTS);
            }
        }

        for (int dy = 1; dy <= 4; dy++) {
            BlockPos clearPos = surfacePos.above(dy);
            BlockState clearExisting = level.getBlockState(clearPos);
            if (isProtectedVillageBlock(clearExisting)) break;
            if (!clearExisting.isAir()) {
                level.setBlock(clearPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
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
        while (y > level.getMinBuildHeight() + 2) {
            BlockState state = level.getBlockState(new BlockPos(x, y, z));
            if (!state.isAir() && !state.canBeReplaced()) {
                return y;
            }
            y--;
        }
        return y;
    }

    private static BlockState pickRoadBlock(int x, int y, int z, boolean interior) {
        int hash = x * 374761393 ^ z * 668265263 ^ y * 1442695041;
        hash = (hash ^ (hash >>> 13)) * 1274126177;
        int roll = Math.floorMod(hash ^ (hash >>> 16), 100);
        int grassChance = interior ? 7 : 18;
        if (roll < grassChance) {
            return Blocks.GRASS_BLOCK.defaultBlockState();
        }
        return Blocks.DIRT_PATH.defaultBlockState();
    }

    static boolean isProtectedVillageBlock(BlockState state) {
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
            || state.is(Blocks.FARMLAND)
            || state.is(Blocks.HAY_BLOCK)
            || state.is(Blocks.PUMPKIN)
            || state.is(Blocks.JACK_O_LANTERN)
            || state.is(Blocks.CARVED_PUMPKIN)
            || state.is(Blocks.BARREL)
            || state.is(Blocks.COMPOSTER);
    }
}
