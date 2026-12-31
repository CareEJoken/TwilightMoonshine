package twilightmoonshine.structure;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import twilightforest.init.TFBiomes;
import twilightforest.util.landmarks.LegacyLandmarkPlacements;
import twilightforest.world.components.structures.util.LandmarkStructure;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.structure.TwilightVillageBlueprints.BuildingType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class TwilightVillageStructure extends LandmarkStructure {

    public static final MapCodec<TwilightVillageStructure> CODEC = RecordCodecBuilder.mapCodec(
        instance -> landmarkCodec(instance).apply(instance, TwilightVillageStructure::new)
    );

    private record LotSlot(
        Rotation localRotation,
        int centerAlongRoad,
        int frontFaceCoord
    ) {}

    private static final List<LotSlot> VILLAGE_SLOTS = List.of(
        // 4 inner cardinal lots framing the central plaza (BIG_HOUSE + civic + smith + MEDIUM_HOUSE)
        new LotSlot(Rotation.NONE, 19, -7),
        new LotSlot(Rotation.CLOCKWISE_180, -18, 7),
        new LotSlot(Rotation.COUNTERCLOCKWISE_90, -24, -7),
        new LotSlot(Rotation.CLOCKWISE_90, 24, 7),
        // 8 staggered outer lots spreading naturally across the clearing
        new LotSlot(Rotation.CLOCKWISE_180, 28, 7),
        new LotSlot(Rotation.NONE, -28, -7),
        new LotSlot(Rotation.NONE, 43, -8),
        new LotSlot(Rotation.CLOCKWISE_180, 50, 7),
        new LotSlot(Rotation.CLOCKWISE_180, -43, 8),
        new LotSlot(Rotation.NONE, -50, -7),
        new LotSlot(Rotation.CLOCKWISE_90, -41, 7),
        new LotSlot(Rotation.COUNTERCLOCKWISE_90, 41, -7)
    );

    private static final List<BuildingType> OPTIONAL_OUTER_POOL = List.of(
        BuildingType.LIBRARY,
        BuildingType.TEMPLE,
        BuildingType.WEAPONSMITH_FORGE,
        BuildingType.ARMORER_HOUSE,
        BuildingType.TOOLSMITH_HOUSE,
        BuildingType.CARTOGRAPHER_HOUSE,
        BuildingType.BUTCHER_SHOP,
        BuildingType.TANNERY,
        BuildingType.MASON_HOUSE,
        BuildingType.FLETCHER_HOUSE,
        BuildingType.SHEPHERD_HOUSE,
        BuildingType.FISHERMAN_COTTAGE,
        BuildingType.ANIMAL_PEN
    );

    public TwilightVillageStructure(Optional<DecorationConfig> decorationConfig, boolean centerInChunk,
                                    Optional<Holder<MapDecorationType>> structureIcon,
                                    StructureSettings structureSettings) {
        super(decorationConfig, centerInChunk, structureIcon, structureSettings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        BlockPos landmarkCenter = LegacyLandmarkPlacements.getNearestCenterXZ(
            context.chunkPos().x(),
            context.chunkPos().z()
        );
        int centerX = landmarkCenter.getX();
        int centerZ = landmarkCenter.getZ();

        int centerY = surfaceY(context, centerX, centerZ);
        int seaLevel = context.chunkGenerator().getSeaLevel();
        if (centerY < seaLevel || !isDryLand(context, centerX, centerZ, centerY)) {
            return Optional.empty();
        }

        if (!isClearing(context, centerX, centerY, centerZ)) {
            return Optional.empty();
        }

        int dryHits = 0;
        int[][] ring16 = {
            {16, 0}, {-16, 0}, {0, 16}, {0, -16},
            {12, 12}, {-12, 12}, {12, -12}, {-12, -12}
        };
        for (int[] off : ring16) {
            int sx = centerX + off[0];
            int sz = centerZ + off[1];
            int sy = surfaceY(context, sx, sz);
            Holder<Biome> biome = sampleBiome(context, sx, sy, sz);
            if (!biome.is(TFBiomes.LAKE) && isDryLand(context, sx, sz, sy)) {
                dryHits++;
            }
        }
        if (dryHits < 4) {
            return Optional.empty();
        }

        int plazaY = averageFootprintY(context, centerX - 5, centerZ - 5, 11, 11);
        BlockPos stubPos = new BlockPos(centerX, plazaY, centerZ);
        return Optional.of(new GenerationStub(stubPos, builder -> buildVillage(builder, context, centerX, plazaY, centerZ)));
    }

    private void buildVillage(StructurePiecesBuilder builder, GenerationContext context, int centerX, int plazaY, int centerZ) {
        RandomSource random = context.random();
        Rotation villageRot = Rotation.getRandom(random);
        List<BuildingType> chosenBuildings = pickVillageRoster(random);
        Map<BuildingType, List<Integer>> variantDecks = new EnumMap<>(BuildingType.class);

        // 1. Place the 4 radiating cardinal roads first so building steps/porches cleanly sit above edges
        addRotatedRoad(builder, centerX, centerZ, plazaY, villageRot, -1, -46, 1, -6, false, true);
        addRotatedRoad(builder, centerX, centerZ, plazaY, villageRot, -1, 6, 1, 46, false, true);
        addRotatedRoad(builder, centerX, centerZ, plazaY, villageRot, 6, -1, 54, 1, true, true);
        addRotatedRoad(builder, centerX, centerZ, plazaY, villageRot, -54, -1, -6, 1, true, true);

        // 2. Place doorway connector spurs & buildings
        for (int index = 0; index < VILLAGE_SLOTS.size(); index++) {
            LotSlot slot = VILLAGE_SLOTS.get(index);
            BuildingType type = chosenBuildings.get(index);
            int variant = drawVariant(type, variantDecks, random);
            VoxelBlueprint bp = TwilightVillageBlueprints.get(type, variant);
            Rotation localRot = slot.localRotation();
            int localW = bp.rotatedWidth(localRot);
            int localD = bp.rotatedDepth(localRot);
            int alongCenter = slot.centerAlongRoad() + (random.nextInt(5) - 2);
            int extraSetback = random.nextInt(3);
            int frontCoord = slot.frontFaceCoord() + (slot.frontFaceCoord() < 0 ? -extraSetback : extraSetback);

            int relMinX;
            int relMinZ;
            int spurX0;
            int spurZ0;
            int spurX1;
            int spurZ1;
            boolean spurAlongX;

            switch (localRot) {
                case CLOCKWISE_180 -> {
                    relMinX = alongCenter - bp.width / 2;
                    relMinZ = frontCoord;
                    int doorX = relMinX + (bp.width - 1 - bp.doorLocalX);
                    spurX0 = doorX - 1;
                    spurX1 = doorX + 1;
                    spurZ0 = 2;
                    spurZ1 = frontCoord - 1;
                    spurAlongX = false;
                }
                case CLOCKWISE_90 -> {
                    relMinX = frontCoord;
                    relMinZ = alongCenter - bp.width / 2;
                    int doorZ = relMinZ + bp.doorLocalX;
                    spurX0 = 2;
                    spurX1 = frontCoord - 1;
                    spurZ0 = doorZ - 1;
                    spurZ1 = doorZ + 1;
                    spurAlongX = true;
                }
                case COUNTERCLOCKWISE_90 -> {
                    relMinX = frontCoord - bp.depth + 1;
                    relMinZ = alongCenter - bp.width / 2;
                    int doorZ = relMinZ + (bp.width - 1 - bp.doorLocalX);
                    spurX0 = frontCoord + 1;
                    spurX1 = -2;
                    spurZ0 = doorZ - 1;
                    spurZ1 = doorZ + 1;
                    spurAlongX = true;
                }
                default -> {
                    relMinX = alongCenter - bp.width / 2;
                    relMinZ = frontCoord - bp.depth + 1;
                    int doorX = relMinX + bp.doorLocalX;
                    spurX0 = doorX - 1;
                    spurX1 = doorX + 1;
                    spurZ0 = frontCoord + 1;
                    spurZ1 = -2;
                    spurAlongX = false;
                }
            }

            int[] bounds = rotateRect(relMinX, relMinZ, relMinX + localW - 1, relMinZ + localD - 1, villageRot);
            int wx = centerX + bounds[0];
            int wz = centerZ + bounds[1];
            int rotW = bounds[2] - bounds[0] + 1;
            int rotD = bounds[3] - bounds[1] + 1;

            // Skip outer lot only if its terrain falls into water or an extreme drop
            int midX = wx + rotW / 2;
            int midZ = wz + rotD / 2;
            int midY = surfaceY(context, midX, midZ);
            if (!isDryLand(context, midX, midZ, midY) || Math.abs(midY - plazaY) > 8) {
                continue;
            }

            int lotY = averageFootprintY(context, wx, wz, rotW, rotD);
            lotY = Math.max(plazaY - 5, Math.min(plazaY + 5, lotY));
            Rotation finalRot = localRot.getRotated(villageRot);

            addRotatedRoad(builder, centerX, centerZ, lotY, villageRot,
                spurX0, spurZ0, spurX1, spurZ1, spurAlongX, false);
            builder.addPiece(new TwilightVillagePiece(type, variant, wx, lotY, wz, finalRot));
        }

        // 3. Central Well Plaza placed last so its mossy courtyard stays pristine over road junctions
        int plazaVariant = drawVariant(BuildingType.WELL_PLAZA, variantDecks, random);
        builder.addPiece(new TwilightVillagePiece(
            BuildingType.WELL_PLAZA,
            plazaVariant,
            centerX - 5,
            plazaY,
            centerZ - 5,
            villageRot
        ));
    }

    private static int drawVariant(BuildingType type, Map<BuildingType, List<Integer>> decks, RandomSource random) {
        List<Integer> deck = decks.computeIfAbsent(type, k -> {
            int count = TwilightVillageBlueprints.variantCount(k);
            List<Integer> list = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                list.add(i);
            }
            shuffleList(list, random);
            return list;
        });
        if (deck.isEmpty()) {
            int count = TwilightVillageBlueprints.variantCount(type);
            for (int i = 0; i < count; i++) {
                deck.add(i);
            }
            shuffleList(deck, random);
        }
        return deck.remove(deck.size() - 1);
    }

    private static List<BuildingType> pickVillageRoster(RandomSource random) {
        List<BuildingType> roster = new ArrayList<>(VILLAGE_SLOTS.size());
        roster.add(BuildingType.BIG_HOUSE);

        BuildingType civic = random.nextBoolean() ? BuildingType.LIBRARY : BuildingType.TEMPLE;
        BuildingType[] smithPool = {
            BuildingType.WEAPONSMITH_FORGE,
            BuildingType.ARMORER_HOUSE,
            BuildingType.TOOLSMITH_HOUSE
        };
        BuildingType smith = smithPool[random.nextInt(smithPool.length)];

        List<BuildingType> inner = new ArrayList<>(List.of(civic, smith, BuildingType.MEDIUM_HOUSE));
        shuffleList(inner, random);
        roster.addAll(inner);

        Set<BuildingType> used = EnumSet.of(civic, smith);
        List<BuildingType> remaining = new ArrayList<>();
        for (BuildingType candidate : OPTIONAL_OUTER_POOL) {
            if (!used.contains(candidate)) {
                remaining.add(candidate);
            }
        }
        shuffleList(remaining, random);

        List<BuildingType> outer = new ArrayList<>(8);
        outer.add(BuildingType.SMALL_HOUSE);
        outer.add(BuildingType.SMALL_HOUSE);
        outer.add(BuildingType.FARM_PLOT);
        for (int index = 0; index < 5 && index < remaining.size(); index++) {
            outer.add(remaining.get(index));
        }
        shuffleList(outer, random);
        roster.addAll(outer);
        return roster;
    }

    private static <T> void shuffleList(List<T> list, RandomSource random) {
        for (int idx = list.size() - 1; idx > 0; idx--) {
            int swapIdx = random.nextInt(idx + 1);
            T tmp = list.get(idx);
            list.set(idx, list.get(swapIdx));
            list.set(swapIdx, tmp);
        }
    }

    private static void addRotatedRoad(StructurePiecesBuilder builder, int centerX, int centerZ, int baseY,
                                       Rotation rot, int x0, int z0, int x1, int z1, boolean alongX, boolean withLamps) {
        int[] b = rotateRect(x0, z0, x1, z1, rot);
        boolean rotatedAlongX = (rot == Rotation.CLOCKWISE_90 || rot == Rotation.COUNTERCLOCKWISE_90) ? !alongX : alongX;
        builder.addPiece(new TwilightVillageRoadPiece(
            centerX + b[0],
            centerZ + b[1],
            centerX + b[2],
            centerZ + b[3],
            baseY,
            rotatedAlongX,
            withLamps
        ));
    }

    private static int[] rotateRect(int x0, int z0, int x1, int z1, Rotation rot) {
        int[][] corners = {{x0, z0}, {x1, z0}, {x0, z1}, {x1, z1}};
        int minX = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        for (int[] c : corners) {
            int rx;
            int rz;
            switch (rot) {
                case CLOCKWISE_90 -> {
                    rx = -c[1];
                    rz = c[0];
                }
                case CLOCKWISE_180 -> {
                    rx = -c[0];
                    rz = -c[1];
                }
                case COUNTERCLOCKWISE_90 -> {
                    rx = c[1];
                    rz = -c[0];
                }
                default -> {
                    rx = c[0];
                    rz = c[1];
                }
            }
            minX = Math.min(minX, rx);
            minZ = Math.min(minZ, rz);
            maxX = Math.max(maxX, rx);
            maxZ = Math.max(maxZ, rz);
        }
        return new int[]{minX, minZ, maxX, maxZ};
    }

    private static int surfaceY(GenerationContext context, int x, int z) {
        return context.chunkGenerator().getFirstOccupiedHeight(
            x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
    }

    private static int averageFootprintY(GenerationContext context, int x0, int z0, int w, int d) {
        int y1 = surfaceY(context, x0 + 1, z0 + 1);
        int y2 = surfaceY(context, x0 + w - 2, z0 + 1);
        int y3 = surfaceY(context, x0 + 1, z0 + d - 2);
        int y4 = surfaceY(context, x0 + w - 2, z0 + d - 2);
        int yc = surfaceY(context, x0 + w / 2, z0 + d / 2);
        return (y1 + y2 + y3 + y4 + yc * 2 + 3) / 6;
    }

    private static boolean isDryLand(GenerationContext context, int x, int z, int topY) {
        NoiseColumn col = context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor(), context.randomState());
        BlockState top = col.getBlock(topY);
        BlockState above = col.getBlock(topY + 1);
        return top.getFluidState().isEmpty() && above.getFluidState().isEmpty();
    }

    private static Holder<Biome> sampleBiome(GenerationContext context, int x, int y, int z) {
        return context.biomeSource().getNoiseBiome(
            QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z),
            context.randomState().sampler());
    }

    private static boolean isClearing(GenerationContext context, int x, int y, int z) {
        return sampleBiome(context, x, y, z).is(TFBiomes.CLEARING);
    }

    @Override
    protected StructurePiece getFirstPiece(GenerationContext context, RandomSource random,
                                           ChunkPos chunkPos, int x, int y, int z) {
        return null;
    }

    @Override
    public StructureType<?> type() {
        return TwilightMoonshine.TWILIGHT_VILLAGE_TYPE.get();
    }
}
