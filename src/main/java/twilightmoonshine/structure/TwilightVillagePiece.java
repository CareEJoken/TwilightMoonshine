package twilightmoonshine.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.LootTable;
import twilightforest.block.BanisterBlock;
import twilightforest.entity.passive.Bighorn;
import twilightforest.entity.passive.Boar;
import twilightforest.entity.passive.Deer;
import twilightforest.init.TFEntities;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.structure.TwilightVillageBlueprints.BuildingType;

import java.util.Locale;
import java.util.Optional;

public class TwilightVillagePiece extends StructurePiece {

    private final BuildingType buildingType;
    private final int variant;
    private final int originX;
    private final int originY;
    private final int originZ;
    private final Rotation rotation;

    public TwilightVillagePiece(BuildingType buildingType, int originX, int originY, int originZ, Rotation rotation) {
        this(buildingType, 0, originX, originY, originZ, rotation);
    }

    public TwilightVillagePiece(BuildingType buildingType, int variant, int originX, int originY, int originZ, Rotation rotation) {
        super(TwilightMoonshine.TWILIGHT_VILLAGE_PIECE.value(), 0,
            makeBoundingBox(buildingType, originX, originY, originZ, rotation));
        this.buildingType = buildingType;
        this.variant = Math.floorMod(variant, TwilightVillageBlueprints.variantCount(buildingType));
        this.originX = originX;
        this.originY = originY;
        this.originZ = originZ;
        this.rotation = rotation;
    }

    public TwilightVillagePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(TwilightMoonshine.TWILIGHT_VILLAGE_PIECE.value(), tag);
        this.buildingType = BuildingType.byName(tag.getStringOr("BType", BuildingType.SMALL_HOUSE.name()));
        this.variant = Math.floorMod(tag.getIntOr("Var", 0), TwilightVillageBlueprints.variantCount(this.buildingType));
        this.originX = tag.getIntOr("OX", 0);
        this.originY = tag.getIntOr("OY", 32);
        this.originZ = tag.getIntOr("OZ", 0);
        this.rotation = Rotation.values()[Math.floorMod(tag.getIntOr("Rot", 0), Rotation.values().length)];
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putString("BType", this.buildingType.name());
        tag.putInt("Var", this.variant);
        tag.putInt("OX", this.originX);
        tag.putInt("OY", this.originY);
        tag.putInt("OZ", this.originZ);
        tag.putInt("Rot", this.rotation.ordinal());
    }

    private static BoundingBox makeBoundingBox(BuildingType type, int ox, int oy, int oz, Rotation rot) {
        int rotW = (rot == Rotation.CLOCKWISE_90 || rot == Rotation.COUNTERCLOCKWISE_90) ? type.depth : type.width;
        int rotD = (rot == Rotation.CLOCKWISE_90 || rot == Rotation.COUNTERCLOCKWISE_90) ? type.width : type.depth;
        return new BoundingBox(
            ox - 2, oy - 8, oz - 2,
            ox + rotW + 1, oy + type.height + 6, oz + rotD + 1
        );
    }

    public static Identifier templateId(BuildingType type, int variant) {
        return Identifier.fromNamespaceAndPath(
            TwilightMoonshine.MODID,
            "village/" + type.name().toLowerCase(Locale.ROOT) + "_" + variant
        );
    }

    public static BlockPos templateAnchor(int originX, int originY, int originZ, int width, int depth, Rotation rotation) {
        return switch (rotation) {
            case CLOCKWISE_90 -> new BlockPos(originX + depth - 1, originY, originZ);
            case CLOCKWISE_180 -> new BlockPos(originX + width - 1, originY, originZ + depth - 1);
            case COUNTERCLOCKWISE_90 -> new BlockPos(originX, originY, originZ + width - 1);
            default -> new BlockPos(originX, originY, originZ);
        };
    }

    private static ResourceKey<LootTable> defaultLootTable(BuildingType type) {
        return switch (type) {
            case WEAPONSMITH_FORGE, ARMORER_HOUSE, TOOLSMITH_HOUSE -> TwilightVillageBlueprints.LOOT_SMITHY;
            case LIBRARY, CARTOGRAPHER_HOUSE, TEMPLE -> TwilightVillageBlueprints.LOOT_LIBRARY;
            default -> TwilightVillageBlueprints.LOOT_HOUSE;
        };
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager,
                            ChunkGenerator generator, RandomSource random,
                            BoundingBox chunkBB, ChunkPos chunkPos, BlockPos pos) {
        VoxelBlueprint bp = TwilightVillageBlueprints.get(this.buildingType, this.variant);
        Optional<StructureTemplate> overrideTemplate = level.getLevel()
            .getStructureManager()
            .get(templateId(this.buildingType, this.variant));

        // 1. Foundation skirt extending downward to solid ground
        if (bp.extendFoundation) {
            for (int lx = 0; lx < bp.width; lx++) {
                for (int lz = 0; lz < bp.depth; lz++) {
                    if (!bp.isFoundationColumn(lx, lz)) continue;
                    BlockPos basePos = bp.toWorldPos(originX, originY, originZ, rotation, lx, 0, lz);
                    if (!chunkBB.isInside(basePos.getX(), originY, basePos.getZ())) continue;

                    for (int dy = 1; dy <= 10; dy++) {
                        int wy = originY - dy;
                        if (wy <= level.getMinY() + 1) break;
                        BlockPos skirtPos = new BlockPos(basePos.getX(), wy, basePos.getZ());
                        BlockState existing = level.getBlockState(skirtPos);
                        if (isSolidTerrain(existing)) break;
                        level.setBlock(skirtPos, VoxelBlueprint.cobbleState(basePos.getX(), wy, basePos.getZ()), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }

        // 1b. Deep stone well shaft for central WELL_PLAZA
        if (this.buildingType == BuildingType.WELL_PLAZA) {
            for (int lx = 3; lx <= 7; lx++) {
                for (int lz = 3; lz <= 7; lz++) {
                    boolean wall = (lx == 3 || lx == 7 || lz == 3 || lz == 7);
                    for (int ly = -1; ly >= -5; ly--) {
                        BlockPos wp = bp.toWorldPos(originX, originY, originZ, rotation, lx, ly, lz);
                        if (!chunkBB.isInside(wp)) continue;
                        if (wall || ly == -5) {
                            level.setBlock(wp, VoxelBlueprint.cobbleState(wp.getX(), wp.getY(), wp.getZ()), Block.UPDATE_CLIENTS);
                        } else {
                            level.setBlock(wp, Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }

        // 2 & 3. Place NBT override template if present, otherwise fall back to procedural VoxelBlueprint
        if (overrideTemplate.isPresent()) {
            StructureTemplate template = overrideTemplate.get();
            Vec3i tplSize = template.getSize();
            int tplW = tplSize.getX() > 0 ? tplSize.getX() : bp.width;
            int tplH = tplSize.getY() > 0 ? tplSize.getY() : bp.height;
            int tplD = tplSize.getZ() > 0 ? tplSize.getZ() : bp.depth;
            BlockPos anchor = templateAnchor(originX, originY, originZ, tplW, tplD, this.rotation);
            StructurePlaceSettings settings = new StructurePlaceSettings()
                .setMirror(Mirror.NONE)
                .setRotation(this.rotation)
                .setBoundingBox(chunkBB)
                .setIgnoreEntities(true)
                .setKnownShape(true);
            template.placeInWorld(level, anchor, anchor, settings, random, Block.UPDATE_CLIENTS);

            ResourceKey<LootTable> fallbackLoot = defaultLootTable(this.buildingType);
            for (int ly = 0; ly < tplH; ly++) {
                for (int lx = 0; lx < tplW; lx++) {
                    for (int lz = 0; lz < tplD; lz++) {
                        BlockPos wp = bp.toWorldPos(originX, originY, originZ, rotation, lx, ly, lz);
                        if (!chunkBB.isInside(wp)) continue;
                        BlockState placed = level.getBlockState(wp);
                        if (placed.getBlock() instanceof ChestBlock) {
                            RandomizableContainer.setBlockEntityLootTable(level, random, wp, fallbackLoot);
                        } else if (placed.getBlock() instanceof BanisterBlock
                            && wp.getX() > chunkBB.minX() && wp.getX() < chunkBB.maxX()
                            && wp.getZ() > chunkBB.minZ() && wp.getZ() < chunkBB.maxZ()) {
                            BlockState updated = Block.updateFromNeighbourShapes(placed, level, wp);
                            if (updated != placed) {
                                level.setBlock(wp, updated, Block.UPDATE_CLIENTS);
                            }
                        }
                    }
                }
            }
        } else {
            for (int ly = 0; ly < bp.height; ly++) {
                for (int lx = 0; lx < bp.width; lx++) {
                    for (int lz = 0; lz < bp.depth; lz++) {
                        BlockState state = bp.get(lx, ly, lz);
                        if (state == null) continue;
                        BlockPos wp = bp.toWorldPos(originX, originY, originZ, rotation, lx, ly, lz);
                        if (!chunkBB.isInside(wp)) continue;
                        BlockState rotated = state.rotate(this.rotation);
                        level.setBlock(wp, rotated, Block.UPDATE_CLIENTS);
                    }
                }
            }

            for (int ly = 0; ly < bp.height; ly++) {
                for (int lx = 0; lx < bp.width; lx++) {
                    for (int lz = 0; lz < bp.depth; lz++) {
                        BlockState state = bp.get(lx, ly, lz);
                        if (state == null || !(state.getBlock() instanceof BanisterBlock)) continue;
                        BlockPos wp = bp.toWorldPos(originX, originY, originZ, rotation, lx, ly, lz);
                        if (wp.getX() <= chunkBB.minX() || wp.getX() >= chunkBB.maxX()
                            || wp.getZ() <= chunkBB.minZ() || wp.getZ() >= chunkBB.maxZ()) {
                            continue;
                        }
                        BlockState current = level.getBlockState(wp);
                        BlockState updated = Block.updateFromNeighbourShapes(current, level, wp);
                        if (updated != current) {
                            level.setBlock(wp, updated, Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }

        // 4. Doorway terrain steps & clearance right outside front entrance (local z = bp.depth)
        if (bp.hasDoorstep) {
            Direction intoBuilding = rotation.rotate(Direction.NORTH);
            for (int dx = -1; dx <= 1; dx++) {
                int lx = bp.doorLocalX + dx;
                BlockPos stepSpot = bp.toWorldPos(originX, originY, originZ, rotation, lx, 0, bp.depth);
                if (!chunkBB.isInside(stepSpot.getX(), originY, stepSpot.getZ())) continue;

                int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, stepSpot.getX(), stepSpot.getZ()) - 1;
                for (int clearY = originY + 1; clearY <= originY + 4; clearY++) {
                    BlockPos cp = new BlockPos(stepSpot.getX(), clearY, stepSpot.getZ());
                    if (chunkBB.isInside(cp)) {
                        level.setBlock(cp, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }

                if (surfaceY < originY) {
                    Block stairBlock = VoxelBlueprint.isMossy(stepSpot.getX(), originY, stepSpot.getZ())
                        ? Blocks.MOSSY_COBBLESTONE_STAIRS : Blocks.COBBLESTONE_STAIRS;
                    BlockState stair = stairBlock.defaultBlockState()
                        .setValue(StairBlock.FACING, intoBuilding)
                        .setValue(StairBlock.HALF, Half.BOTTOM);
                    level.setBlock(stepSpot, stair, Block.UPDATE_CLIENTS);
                    for (int wy = originY - 1; wy >= Math.max(surfaceY, originY - 6); wy--) {
                        BlockPos bpBelow = new BlockPos(stepSpot.getX(), wy, stepSpot.getZ());
                        if (isSolidTerrain(level.getBlockState(bpBelow))) break;
                        level.setBlock(bpBelow, VoxelBlueprint.cobbleState(stepSpot.getX(), wy, stepSpot.getZ()), Block.UPDATE_CLIENTS);
                    }
                } else {
                    level.setBlock(stepSpot, VoxelBlueprint.cobbleState(stepSpot.getX(), originY, stepSpot.getZ()), Block.UPDATE_CLIENTS);
                }
            }
        }

        // 5. Assign village chest loot tables (blueprint fallback path)
        if (overrideTemplate.isEmpty()) {
            for (VoxelBlueprint.ChestMarker marker : bp.chests()) {
                BlockPos wp = bp.toWorldPos(originX, originY, originZ, rotation, marker.x(), marker.y(), marker.z());
                if (!chunkBB.isInside(wp)) continue;
                RandomizableContainer.setBlockEntityLootTable(level, random, wp, marker.lootTable());
            }
        }

        // 6. Spawn Twilight Villagers, Baby Villagers, Iron Golems, and Sheep exactly once
        for (VoxelBlueprint.EntityMarker marker : bp.entities()) {
            BlockPos wp = bp.toWorldPos(originX, originY, originZ, rotation, marker.x(), marker.y(), marker.z());
            if (!chunkBB.isInside(wp)) continue;
            spawnEntity(level, random, wp, marker);
        }
    }

    private static void spawnEntity(WorldGenLevel level, RandomSource random, BlockPos wp, VoxelBlueprint.EntityMarker marker) {
        switch (marker.kind()) {
            case VILLAGER -> {
                var prof = marker.profession() != null ? marker.profession() : VillagerProfession.NONE;
                if (marker.baby() || prof.equals(VillagerProfession.NONE)) {
                    if (random.nextFloat() >= 0.25F) return;
                } else if (!prof.equals(VillagerProfession.CARTOGRAPHER)) {
                    if (random.nextFloat() >= 0.65F) return;
                }
                Villager villager = new Villager(EntityType.VILLAGER, level.getLevel(), TwilightMoonshine.TWILIGHT_VILLAGER_TYPE_KEY);
                villager.setPos(wp.getX() + 0.5, wp.getY(), wp.getZ() + 0.5);
                villager.setYRot(random.nextFloat() * 360.0F);
                villager.setPersistenceRequired();
                villager.finalizeSpawn(level, level.getCurrentDifficultyAt(wp), EntitySpawnReason.STRUCTURE, null);
                if (marker.baby()) {
                    villager.setBaby(true);
                    villager.setVillagerData(villager.getVillagerData()
                        .withType(level.registryAccess(), TwilightMoonshine.TWILIGHT_VILLAGER_TYPE_KEY)
                        .withProfession(level.registryAccess(), VillagerProfession.NONE));
                } else {
                    villager.setVillagerData(villager.getVillagerData()
                        .withType(level.registryAccess(), TwilightMoonshine.TWILIGHT_VILLAGER_TYPE_KEY)
                        .withProfession(level.registryAccess(), prof));
                }
                level.addFreshEntity(villager);
            }
            case IRON_GOLEM -> {
                IronGolem golem = new IronGolem(EntityType.IRON_GOLEM, level.getLevel());
                golem.setPos(wp.getX() + 0.5, wp.getY(), wp.getZ() + 0.5);
                golem.setYRot(random.nextFloat() * 360.0F);
                golem.setPlayerCreated(false);
                golem.setPersistenceRequired();
                golem.finalizeSpawn(level, level.getCurrentDifficultyAt(wp), EntitySpawnReason.STRUCTURE, null);
                level.addFreshEntity(golem);
            }
            case BIGHORN_SHEEP -> {
                Bighorn bighorn = TFEntities.BIGHORN_SHEEP.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
                if (bighorn != null) {
                    bighorn.setPos(wp.getX() + 0.5, wp.getY(), wp.getZ() + 0.5);
                    bighorn.setYRot(random.nextFloat() * 360.0F);
                    bighorn.setPersistenceRequired();
                    bighorn.finalizeSpawn(level, level.getCurrentDifficultyAt(wp), EntitySpawnReason.STRUCTURE, null);
                    if (marker.sheepColor() != null) {
                        bighorn.setColor(marker.sheepColor());
                    }
                    level.addFreshEntity(bighorn);
                }
            }
            case DEER -> {
                Deer deer = TFEntities.DEER.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
                if (deer != null) {
                    deer.setPos(wp.getX() + 0.5, wp.getY(), wp.getZ() + 0.5);
                    deer.setYRot(random.nextFloat() * 360.0F);
                    deer.setPersistenceRequired();
                    deer.finalizeSpawn(level, level.getCurrentDifficultyAt(wp), EntitySpawnReason.STRUCTURE, null);
                    level.addFreshEntity(deer);
                }
            }
            case BOAR -> {
                Boar boar = TFEntities.BOAR.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
                if (boar != null) {
                    boar.setPos(wp.getX() + 0.5, wp.getY(), wp.getZ() + 0.5);
                    boar.setYRot(random.nextFloat() * 360.0F);
                    boar.setPersistenceRequired();
                    boar.finalizeSpawn(level, level.getCurrentDifficultyAt(wp), EntitySpawnReason.STRUCTURE, null);
                    level.addFreshEntity(boar);
                }
            }
        }
    }

    private static boolean isSolidTerrain(BlockState state) {
        if (state.isAir() || !state.getFluidState().isEmpty()) return false;
        return state.is(Blocks.GRASS_BLOCK)
            || state.is(Blocks.DIRT)
            || state.is(Blocks.COARSE_DIRT)
            || state.is(Blocks.PODZOL)
            || state.is(Blocks.STONE)
            || state.is(Blocks.DEEPSLATE)
            || state.is(Blocks.GRAVEL)
            || state.is(Blocks.SAND)
            || state.is(Blocks.CLAY)
            || state.is(Blocks.ANDESITE)
            || state.is(Blocks.DIORITE)
            || state.is(Blocks.GRANITE);
    }
}
