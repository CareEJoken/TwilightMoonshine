package twilightmoonshine.structure;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import twilightmoonshine.structure.TwilightVillageDecorPiece.DecorType;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class TwilightVillageStructure extends LandmarkStructure {

    public static final MapCodec<TwilightVillageStructure> CODEC = RecordCodecBuilder.mapCodec(
        instance -> landmarkCodec(instance).apply(instance, TwilightVillageStructure::new)
    );

    private static final int MAX_ROAD_RADIUS = 44;
    private static final int MAX_BUILDING_RADIUS = 50;
    private static final int MAX_DOORWAY_RADIUS = 47;
    private static final int MAX_ROAD_DEPTH = 3;
    private static final int MAX_STREET_SEGMENTS = 18;

    private record Rect2D(int minX, int minZ, int maxX, int maxZ) {
        boolean intersects(Rect2D other, int pad) {
            return this.minX - pad <= other.maxX && this.maxX + pad >= other.minX
                && this.minZ - pad <= other.maxZ && this.maxZ + pad >= other.minZ;
        }

        boolean contains(int x, int z, int pad) {
            return x >= this.minX - pad && x <= this.maxX + pad
                && z >= this.minZ - pad && z <= this.maxZ + pad;
        }
    }

    private record StreetSocket(int x, int z, Direction dir, int depth) {}

    private record FrontageCandidate(int edgeX, int edgeZ, Direction faceTowardRoad, boolean cornerSpot) {}

    private record PlannedBuilding(BuildingType type, int variant, int wx, int lotY, int wz, Rotation rot) {}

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
        BuildingType.FISHERMAN_COTTAGE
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
        Rotation plazaRot = Rotation.getRandom(random);
        List<BuildingType> chosenBuildings = pickVillageRoster(random);
        Map<BuildingType, List<Integer>> variantDecks = new EnumMap<>(BuildingType.class);

        Rect2D plazaRect = new Rect2D(-5, -5, 5, 5);
        Set<Long> allRoadCells = new HashSet<>();
        List<Set<Long>> roadPieceCellGroups = new ArrayList<>();
        List<FrontageCandidate> frontagePool = new ArrayList<>();
        List<FrontageCandidate> decorPool = new ArrayList<>();

        // 1. Vanilla Jigsaw-inspired BFS branching street network starting from the central Well Plaza
        generateStreetNetwork(context, centerX, plazaY, centerZ, random, plazaRect,
            allRoadCells, roadPieceCellGroups, frontagePool, decorPool);

        // 2. Dock buildings organically along generated streets, staying inside villager 48-block POI radius
        List<Rect2D> occupiedBuildings = new ArrayList<>();
        occupiedBuildings.add(plazaRect);
        List<PlannedBuilding> placedBuildings = new ArrayList<>();
        Set<Long> spurCells = new HashSet<>();
        List<Set<Long>> spurCellGroups = new ArrayList<>();

        List<FrontageCandidate> orderedFrontages = new ArrayList<>(frontagePool);
        shuffleList(orderedFrontages, random);
        orderedFrontages.sort(Comparator.comparingInt(c -> {
            int dist = Math.abs(c.edgeX()) + Math.abs(c.edgeZ());
            int bucket = dist / 14;
            return bucket;
        }));

        List<BuildingType> unplaced = new ArrayList<>();
        for (BuildingType type : chosenBuildings) {
            int variant = drawVariant(type, variantDecks, random);
            VoxelBlueprint bp = TwilightVillageBlueprints.get(type, variant);
            if (!tryDockBuilding(context, centerX, plazaY, centerZ, random, type, variant, bp, 2,
                orderedFrontages, occupiedBuildings, allRoadCells, spurCells, placedBuildings, spurCellGroups)) {
                unplaced.add(type);
            }
        }
        for (BuildingType type : unplaced) {
            int variant = drawVariant(type, variantDecks, random);
            VoxelBlueprint bp = TwilightVillageBlueprints.get(type, variant);
            tryDockBuilding(context, centerX, plazaY, centerZ, random, type, variant, bp, 1,
                orderedFrontages, occupiedBuildings, allRoadCells, spurCells, placedBuildings, spurCellGroups);
        }
        allRoadCells.addAll(spurCells);

        // Emit road & doorway spur pieces first so building doorsteps and foundations sit cleanly above paths
        for (Set<Long> group : roadPieceCellGroups) {
            addOrganicRoadPiece(builder, centerX, centerZ, plazaY, group);
        }
        for (Set<Long> spur : spurCellGroups) {
            addOrganicRoadPiece(builder, centerX, centerZ, plazaY, spur);
        }

        // Emit all docked village buildings
        for (PlannedBuilding pb : placedBuildings) {
            builder.addPiece(new TwilightVillagePiece(pb.type(), pb.variant(), pb.wx(), pb.lotY(), pb.wz(), pb.rot()));
        }

        // 3. Central Well Plaza placed after roads so its mossy courtyard and bell stay pristine
        int plazaVariant = drawVariant(BuildingType.WELL_PLAZA, variantDecks, random);
        builder.addPiece(new TwilightVillagePiece(
            BuildingType.WELL_PLAZA,
            plazaVariant,
            centerX - 5,
            plazaY,
            centerZ - 5,
            plazaRot
        ));

        // 4. Scatter organic Twilight-themed roadside decorations & firefly lamps along streets
        placeRoadsideDecorations(builder, context, centerX, plazaY, centerZ, random,
            decorPool, frontagePool, occupiedBuildings, allRoadCells);
    }

    private void generateStreetNetwork(GenerationContext context, int centerX, int plazaY, int centerZ,
                                       RandomSource random, Rect2D plazaRect,
                                       Set<Long> allRoadCells, List<Set<Long>> pieceGroups,
                                       List<FrontageCandidate> frontagePool, List<FrontageCandidate> decorPool) {
        List<Direction> initialDirs = new ArrayList<>(List.of(
            Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
        ));
        shuffleList(initialDirs, random);
        int startBranchCount = random.nextInt(5) == 0 ? 3 : 4;

        Deque<StreetSocket> queue = new ArrayDeque<>();
        for (int index = 0; index < startBranchCount; index++) {
            Direction dir = initialDirs.get(index);
            int startX = dir.getStepX() * 6;
            int startZ = dir.getStepZ() * 6;
            queue.add(new StreetSocket(startX, startZ, dir, 0));
        }

        int segmentsBuilt = 0;
        while (!queue.isEmpty()) {
            StreetSocket socket = queue.poll();
            boolean canGrow = socket.depth() < MAX_ROAD_DEPTH
                && segmentsBuilt < MAX_STREET_SEGMENTS
                && Math.hypot(socket.x(), socket.z()) < MAX_ROAD_RADIUS - 4;

            if (!canGrow) {
                Set<Long> termCells = new LinkedHashSet<>();
                buildTerminator(socket.x(), socket.z(), socket.dir(), random, plazaRect, termCells, allRoadCells, frontagePool);
                if (!termCells.isEmpty()) {
                    pieceGroups.add(termCells);
                }
                continue;
            }

            Set<Long> segCells = new LinkedHashSet<>();
            List<StreetSocket> nextSockets = new ArrayList<>();
            List<FrontageCandidate> segFrontages = new ArrayList<>();
            List<FrontageCandidate> segDecors = new ArrayList<>();

            int archetype = pickStreetArchetype(socket.depth(), random);
            boolean ok = switch (archetype) {
                case 0 -> buildStraightSegment(context, centerX, plazaY, centerZ, socket, random, plazaRect,
                    allRoadCells, segCells, nextSockets, segFrontages, segDecors);
                case 1 -> buildTurnJogSegment(context, centerX, plazaY, centerZ, socket, random, plazaRect,
                    allRoadCells, segCells, nextSockets, segFrontages, segDecors);
                case 2 -> buildCornerSegment(context, centerX, plazaY, centerZ, socket, random, plazaRect,
                    allRoadCells, segCells, nextSockets, segFrontages, segDecors);
                case 3 -> buildTBranchSegment(context, centerX, plazaY, centerZ, socket, random, plazaRect,
                    allRoadCells, segCells, nextSockets, segFrontages, segDecors);
                default -> buildStaggeredCrossSegment(context, centerX, plazaY, centerZ, socket, random, plazaRect,
                    allRoadCells, segCells, nextSockets, segFrontages, segDecors);
            };

            if (ok && segCells.size() >= 9) {
                allRoadCells.addAll(segCells);
                pieceGroups.add(segCells);
                frontagePool.addAll(segFrontages);
                decorPool.addAll(segDecors);
                segmentsBuilt++;
                for (StreetSocket child : nextSockets) {
                    queue.add(child);
                }
            } else {
                Set<Long> termCells = new LinkedHashSet<>();
                buildTerminator(socket.x(), socket.z(), socket.dir(), random, plazaRect, termCells, allRoadCells, frontagePool);
                if (!termCells.isEmpty()) {
                    pieceGroups.add(termCells);
                }
            }
        }
    }

    private static int pickStreetArchetype(int depth, RandomSource random) {
        int roll = random.nextInt(20);
        if (depth == 0) {
            if (roll < 5) return 1; // TURN_JOG (vanilla turn_01)
            if (roll < 10) return 3; // T_BRANCH (vanilla crossroad_01)
            if (roll < 14) return 2; // CORNER (vanilla corner_01/02)
            if (roll < 17) return 4; // STAGGERED_CROSS (vanilla crossroad_03)
            return 0; // STRAIGHT
        }
        if (depth == 1) {
            if (roll < 6) return 1; // TURN_JOG
            if (roll < 11) return 2; // CORNER
            if (roll < 15) return 3; // T_BRANCH
            if (roll < 17) return 4; // STAGGERED_CROSS
            return 0; // STRAIGHT
        }
        if (roll < 8) return 1; // TURN_JOG
        if (roll < 14) return 2; // CORNER
        return 0; // STRAIGHT
    }

    private boolean buildStraightSegment(GenerationContext context, int centerX, int plazaY, int centerZ,
                                         StreetSocket socket, RandomSource random, Rect2D plazaRect,
                                         Set<Long> existingRoads, Set<Long> outCells,
                                         List<StreetSocket> nextSockets,
                                         List<FrontageCandidate> frontages, List<FrontageCandidate> decors) {
        int length = 9 + random.nextInt(6);
        Direction dir = socket.dir();
        Direction right = dir.getClockWise();
        int lastGood = -1;
        for (int step = 0; step < length; step++) {
            int cx = socket.x() + dir.getStepX() * step;
            int cz = socket.z() + dir.getStepZ() * step;
            if (!isRoadCenterValid(context, centerX, plazaY, centerZ, cx, cz, socket.x(), socket.z(), step >= 2, plazaRect, existingRoads)) {
                break;
            }
            stampBand(cx, cz, right, 1, plazaRect, outCells);
            if (step >= 2 && step <= length - 2 && step % 2 == 0) {
                addSideFrontages(cx, cz, right, false, frontages, decors);
            }
            lastGood = step;
        }
        if (lastGood < 4) return false;
        int endX = socket.x() + dir.getStepX() * (lastGood + 1);
        int endZ = socket.z() + dir.getStepZ() * (lastGood + 1);
        nextSockets.add(new StreetSocket(endX, endZ, dir, socket.depth() + 1));
        return true;
    }

    private boolean buildTurnJogSegment(GenerationContext context, int centerX, int plazaY, int centerZ,
                                        StreetSocket socket, RandomSource random, Rect2D plazaRect,
                                        Set<Long> existingRoads, Set<Long> outCells,
                                        List<StreetSocket> nextSockets,
                                        List<FrontageCandidate> frontages, List<FrontageCandidate> decors) {
        int length = 10 + random.nextInt(4);
        int shiftTotal = 2 + random.nextInt(2);
        int shiftSign = random.nextBoolean() ? 1 : -1;
        Direction dir = socket.dir();
        Direction right = dir.getClockWise();

        int prevLateral = 0;
        int lastX = socket.x();
        int lastZ = socket.z();
        int stepsBuilt = 0;

        for (int step = 0; step < length; step++) {
            int lateral = (step < 2) ? 0 : Math.min(shiftTotal, (step - 1) / 2);
            int signedLat = lateral * shiftSign;
            int cx = socket.x() + dir.getStepX() * step + right.getStepX() * signedLat;
            int cz = socket.z() + dir.getStepZ() * step + right.getStepZ() * signedLat;
            if (!isRoadCenterValid(context, centerX, plazaY, centerZ, cx, cz, socket.x(), socket.z(), step >= 2, plazaRect, existingRoads)) {
                break;
            }
            if (signedLat != prevLateral) {
                int bridgeX = socket.x() + dir.getStepX() * step + right.getStepX() * prevLateral;
                int bridgeZ = socket.z() + dir.getStepZ() * step + right.getStepZ() * prevLateral;
                stampBand(bridgeX, bridgeZ, right, 1, plazaRect, outCells);
                prevLateral = signedLat;
            }
            stampBand(cx, cz, right, 1, plazaRect, outCells);
            if (step >= 3 && step % 2 == 1) {
                addSideFrontages(cx, cz, right, step == 3, frontages, decors);
            }
            lastX = cx;
            lastZ = cz;
            stepsBuilt++;
        }
        if (stepsBuilt < 5) return false;
        nextSockets.add(new StreetSocket(lastX + dir.getStepX(), lastZ + dir.getStepZ(), dir, socket.depth() + 1));
        return true;
    }

    private boolean buildCornerSegment(GenerationContext context, int centerX, int plazaY, int centerZ,
                                       StreetSocket socket, RandomSource random, Rect2D plazaRect,
                                       Set<Long> existingRoads, Set<Long> outCells,
                                       List<StreetSocket> nextSockets,
                                       List<FrontageCandidate> frontages, List<FrontageCandidate> decors) {
        int leg1 = 5 + random.nextInt(4);
        int leg2 = 6 + random.nextInt(5);
        Direction dir1 = socket.dir();
        Direction right1 = dir1.getClockWise();
        boolean turnRight = random.nextBoolean();
        Direction dir2 = turnRight ? dir1.getClockWise() : dir1.getCounterClockWise();
        Direction right2 = dir2.getClockWise();

        int pivotX = socket.x() + dir1.getStepX() * leg1;
        int pivotZ = socket.z() + dir1.getStepZ() * leg1;
        if (!isRoadCenterValid(context, centerX, plazaY, centerZ, pivotX, pivotZ, socket.x(), socket.z(), true, plazaRect, existingRoads)) {
            return false;
        }

        for (int step = 0; step < leg1; step++) {
            int cx = socket.x() + dir1.getStepX() * step;
            int cz = socket.z() + dir1.getStepZ() * step;
            if (!isRoadCenterValid(context, centerX, plazaY, centerZ, cx, cz, socket.x(), socket.z(), step >= 2, plazaRect, existingRoads)) {
                return false;
            }
            stampBand(cx, cz, right1, 1, plazaRect, outCells);
            if (step == leg1 / 2) {
                addSideFrontages(cx, cz, right1, false, frontages, decors);
            }
        }

        // Rounded/beveled corner hub (vanilla corner_02 style: omits sharp outer corner pixel)
        for (int ox = -1; ox <= 1; ox++) {
            for (int oz = -1; oz <= 1; oz++) {
                int fwdDot = ox * dir1.getStepX() + oz * dir1.getStepZ();
                int outDot = -(ox * dir2.getStepX() + oz * dir2.getStepZ());
                if (fwdDot == 1 && outDot == 1) continue;
                addCellIfNotPlaza(pivotX + ox, pivotZ + oz, plazaRect, outCells);
            }
        }
        // Mark outer corner as a scenic decor / lamp spot
        int outerDecorX = pivotX + dir1.getStepX() * 2 - dir2.getStepX() * 2;
        int outerDecorZ = pivotZ + dir1.getStepZ() * 2 - dir2.getStepZ() * 2;
        decors.add(new FrontageCandidate(outerDecorX, outerDecorZ, dir1.getOpposite(), true));

        int lastLeg2 = 0;
        for (int step = 1; step <= leg2; step++) {
            int cx = pivotX + dir2.getStepX() * step;
            int cz = pivotZ + dir2.getStepZ() * step;
            if (!isRoadCenterValid(context, centerX, plazaY, centerZ, cx, cz, pivotX, pivotZ, step >= 2, plazaRect, existingRoads)) {
                break;
            }
            stampBand(cx, cz, right2, 1, plazaRect, outCells);
            if (step >= 3 && step % 2 == 1) {
                addSideFrontages(cx, cz, right2, false, frontages, decors);
            }
            lastLeg2 = step;
        }
        if (lastLeg2 < 3) return false;
        nextSockets.add(new StreetSocket(
            pivotX + dir2.getStepX() * (lastLeg2 + 1),
            pivotZ + dir2.getStepZ() * (lastLeg2 + 1),
            dir2,
            socket.depth() + 1
        ));
        return true;
    }

    private boolean buildTBranchSegment(GenerationContext context, int centerX, int plazaY, int centerZ,
                                        StreetSocket socket, RandomSource random, Rect2D plazaRect,
                                        Set<Long> existingRoads, Set<Long> outCells,
                                        List<StreetSocket> nextSockets,
                                        List<FrontageCandidate> frontages, List<FrontageCandidate> decors) {
        int length = 11 + random.nextInt(4);
        int branchStep = 4 + random.nextInt(Math.max(1, length - 7));
        Direction dir = socket.dir();
        Direction right = dir.getClockWise();
        Direction sideDir = random.nextBoolean() ? dir.getClockWise() : dir.getCounterClockWise();
        Direction sideRight = sideDir.getClockWise();

        int lastGood = -1;
        for (int step = 0; step < length; step++) {
            int cx = socket.x() + dir.getStepX() * step;
            int cz = socket.z() + dir.getStepZ() * step;
            if (!isRoadCenterValid(context, centerX, plazaY, centerZ, cx, cz, socket.x(), socket.z(), step >= 2, plazaRect, existingRoads)) {
                break;
            }
            stampBand(cx, cz, right, 1, plazaRect, outCells);
            if (step >= 2 && step % 2 == 0 && Math.abs(step - branchStep) >= 3) {
                addSideFrontages(cx, cz, right, false, frontages, decors);
            }
            lastGood = step;
        }
        if (lastGood < branchStep + 2) return false;

        int jx = socket.x() + dir.getStepX() * branchStep;
        int jz = socket.z() + dir.getStepZ() * branchStep;
        int stubLen = 4 + random.nextInt(3);
        int lastStub = 0;
        for (int step = 1; step <= stubLen; step++) {
            int cx = jx + sideDir.getStepX() * step;
            int cz = jz + sideDir.getStepZ() * step;
            if (!isRoadCenterValid(context, centerX, plazaY, centerZ, cx, cz, jx, jz, step >= 2, plazaRect, existingRoads)) {
                break;
            }
            stampBand(cx, cz, sideRight, 1, plazaRect, outCells);
            lastStub = step;
        }
        if (lastStub >= 3) {
            nextSockets.add(new StreetSocket(
                jx + sideDir.getStepX() * (lastStub + 1),
                jz + sideDir.getStepZ() * (lastStub + 1),
                sideDir,
                socket.depth() + 1
            ));
            decors.add(new FrontageCandidate(
                jx - sideDir.getStepX() * 2,
                jz - sideDir.getStepZ() * 2,
                sideDir,
                true
            ));
        }
        nextSockets.add(new StreetSocket(
            socket.x() + dir.getStepX() * (lastGood + 1),
            socket.z() + dir.getStepZ() * (lastGood + 1),
            dir,
            socket.depth() + 1
        ));
        return true;
    }

    private boolean buildStaggeredCrossSegment(GenerationContext context, int centerX, int plazaY, int centerZ,
                                               StreetSocket socket, RandomSource random, Rect2D plazaRect,
                                               Set<Long> existingRoads, Set<Long> outCells,
                                               List<StreetSocket> nextSockets,
                                               List<FrontageCandidate> frontages, List<FrontageCandidate> decors) {
        int length = 12 + random.nextInt(4);
        int leftStep = 3 + random.nextInt(3);
        int rightStep = Math.min(length - 3, leftStep + 4 + random.nextInt(3));
        Direction dir = socket.dir();
        Direction right = dir.getClockWise();
        Direction left = dir.getCounterClockWise();

        int lastGood = -1;
        for (int step = 0; step < length; step++) {
            int cx = socket.x() + dir.getStepX() * step;
            int cz = socket.z() + dir.getStepZ() * step;
            if (!isRoadCenterValid(context, centerX, plazaY, centerZ, cx, cz, socket.x(), socket.z(), step >= 2, plazaRect, existingRoads)) {
                break;
            }
            stampBand(cx, cz, right, 1, plazaRect, outCells);
            if (step >= 2 && step % 2 == 0
                && Math.abs(step - leftStep) >= 2 && Math.abs(step - rightStep) >= 2) {
                addSideFrontages(cx, cz, right, false, frontages, decors);
            }
            lastGood = step;
        }
        if (lastGood < rightStep + 1) return false;

        tryAddSideStub(context, centerX, plazaY, centerZ,
            socket.x() + dir.getStepX() * leftStep,
            socket.z() + dir.getStepZ() * leftStep,
            left, socket.depth() + 1, plazaRect, existingRoads, outCells, nextSockets, decors);
        tryAddSideStub(context, centerX, plazaY, centerZ,
            socket.x() + dir.getStepX() * rightStep,
            socket.z() + dir.getStepZ() * rightStep,
            right, socket.depth() + 1, plazaRect, existingRoads, outCells, nextSockets, decors);

        nextSockets.add(new StreetSocket(
            socket.x() + dir.getStepX() * (lastGood + 1),
            socket.z() + dir.getStepZ() * (lastGood + 1),
            dir,
            socket.depth() + 1
        ));
        return true;
    }

    private void tryAddSideStub(GenerationContext context, int centerX, int plazaY, int centerZ,
                                int jx, int jz, Direction sideDir, int nextDepth, Rect2D plazaRect,
                                Set<Long> existingRoads, Set<Long> outCells,
                                List<StreetSocket> nextSockets, List<FrontageCandidate> decors) {
        Direction sideRight = sideDir.getClockWise();
        int lastStub = 0;
        for (int step = 1; step <= 4; step++) {
            int cx = jx + sideDir.getStepX() * step;
            int cz = jz + sideDir.getStepZ() * step;
            if (!isRoadCenterValid(context, centerX, plazaY, centerZ, cx, cz, jx, jz, step >= 2, plazaRect, existingRoads)) {
                break;
            }
            stampBand(cx, cz, sideRight, 1, plazaRect, outCells);
            lastStub = step;
        }
        if (lastStub >= 3) {
            nextSockets.add(new StreetSocket(
                jx + sideDir.getStepX() * (lastStub + 1),
                jz + sideDir.getStepZ() * (lastStub + 1),
                sideDir,
                nextDepth
            ));
            decors.add(new FrontageCandidate(
                jx + sideDir.getStepX() * 2 + sideRight.getStepX() * 2,
                jz + sideDir.getStepZ() * 2 + sideRight.getStepZ() * 2,
                sideRight.getOpposite(),
                true
            ));
        }
    }

    private static void buildTerminator(int startX, int startZ, Direction dir, RandomSource random,
                                        Rect2D plazaRect, Set<Long> outCells, Set<Long> allRoadCells,
                                        List<FrontageCandidate> frontages) {
        Direction right = dir.getClockWise();
        int lean = random.nextBoolean() ? 1 : -1;
        // Organic tapered dead-end (vanilla terminator_01 / terminator_04 style)
        addCellIfNotPlaza(startX, startZ, plazaRect, outCells);
        addCellIfNotPlaza(startX + right.getStepX(), startZ + right.getStepZ(), plazaRect, outCells);
        addCellIfNotPlaza(startX - right.getStepX(), startZ - right.getStepZ(), plazaRect, outCells);

        int x1 = startX + dir.getStepX();
        int z1 = startZ + dir.getStepZ();
        addCellIfNotPlaza(x1, z1, plazaRect, outCells);
        addCellIfNotPlaza(x1 + right.getStepX() * lean, z1 + right.getStepZ() * lean, plazaRect, outCells);

        if (random.nextBoolean()) {
            int x2 = x1 + dir.getStepX() + right.getStepX() * (random.nextInt(3) - 1);
            int z2 = z1 + dir.getStepZ() + right.getStepZ() * (random.nextInt(3) - 1);
            addCellIfNotPlaza(x2, z2, plazaRect, outCells);
        }
        allRoadCells.addAll(outCells);
        frontages.add(new FrontageCandidate(
            startX + dir.getStepX() * 2,
            startZ + dir.getStepZ() * 2,
            dir.getOpposite(),
            true
        ));
    }

    private boolean isRoadCenterValid(GenerationContext context, int centerX, int plazaY, int centerZ,
                                      int relX, int relZ, int originX, int originZ, boolean checkRoadProximity,
                                      Rect2D plazaRect, Set<Long> existingRoads) {
        if (plazaRect.contains(relX, relZ, 0)) return false;
        if (Math.hypot(relX, relZ) > MAX_ROAD_RADIUS) return false;
        if (checkRoadProximity) {
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) > 5) continue;
                    int nx = relX + dx;
                    int nz = relZ + dz;
                    if (Math.abs(nx - originX) <= 2 && Math.abs(nz - originZ) <= 2) continue;
                    if (existingRoads.contains(cellKey(nx, nz))) {
                        return false;
                    }
                }
            }
        }
        int sy = surfaceY(context, centerX + relX, centerZ + relZ);
        return Math.abs(sy - plazaY) <= 8;
    }

    private static void stampBand(int cx, int cz, Direction perp, int halfWidth, Rect2D plazaRect, Set<Long> cells) {
        for (int off = -halfWidth; off <= halfWidth; off++) {
            addCellIfNotPlaza(cx + perp.getStepX() * off, cz + perp.getStepZ() * off, plazaRect, cells);
        }
    }

    private static void addCellIfNotPlaza(int x, int z, Rect2D plazaRect, Set<Long> cells) {
        if (!plazaRect.contains(x, z, 0)) {
            cells.add(cellKey(x, z));
        }
    }

    private static void addSideFrontages(int cx, int cz, Direction right, boolean cornerSpot,
                                         List<FrontageCandidate> frontages, List<FrontageCandidate> decors) {
        FrontageCandidate rightSlot = new FrontageCandidate(
            cx + right.getStepX() * 2,
            cz + right.getStepZ() * 2,
            right.getOpposite(),
            cornerSpot
        );
        FrontageCandidate leftSlot = new FrontageCandidate(
            cx - right.getStepX() * 2,
            cz - right.getStepZ() * 2,
            right,
            cornerSpot
        );
        frontages.add(rightSlot);
        frontages.add(leftSlot);
        decors.add(rightSlot);
        decors.add(leftSlot);
    }

    private boolean tryDockBuilding(GenerationContext context, int centerX, int plazaY, int centerZ,
                                    RandomSource random, BuildingType type, int variant, VoxelBlueprint bp,
                                    int buildingPad, List<FrontageCandidate> frontages, List<Rect2D> occupied,
                                    Set<Long> streetCells, Set<Long> spurCells, List<PlannedBuilding> placedBuildings,
                                    List<Set<Long>> spurGroups) {
        int[] setbackOrder = random.nextBoolean() ? new int[]{0, 1, 2} : new int[]{1, 0, 2};
        int[] lateralOffsets = {0, 2, -2};
        for (FrontageCandidate slot : frontages) {
            Rotation rot = rotationFacing(slot.faceTowardRoad());
            int rotW = bp.rotatedWidth(rot);
            int rotD = bp.rotatedDepth(rot);
            Direction awayFromRoad = slot.faceTowardRoad().getOpposite();
            Direction alongRoad = slot.faceTowardRoad().getClockWise();

            for (int setback : setbackOrder) {
                for (int lateral : lateralOffsets) {
                    int frontX = slot.edgeX() + awayFromRoad.getStepX() * setback + alongRoad.getStepX() * lateral;
                    int frontZ = slot.edgeZ() + awayFromRoad.getStepZ() * setback + alongRoad.getStepZ() * lateral;

                    int relMinX;
                    int relMinZ;
                    int doorWorldRelX;
                    int doorWorldRelZ;

                    switch (rot) {
                        case CLOCKWISE_180 -> {
                            relMinX = frontX - (bp.width - 1 - bp.doorLocalX);
                            relMinZ = frontZ;
                            doorWorldRelX = frontX;
                            doorWorldRelZ = relMinZ - 1;
                        }
                        case CLOCKWISE_90 -> {
                            relMinX = frontX;
                            relMinZ = frontZ - bp.doorLocalX;
                            doorWorldRelX = relMinX - 1;
                            doorWorldRelZ = frontZ;
                        }
                        case COUNTERCLOCKWISE_90 -> {
                            relMinX = frontX - rotW + 1;
                            relMinZ = frontZ - (bp.width - 1 - bp.doorLocalX);
                            doorWorldRelX = frontX + 1;
                            doorWorldRelZ = frontZ;
                        }
                        default -> {
                            relMinX = frontX - bp.doorLocalX;
                            relMinZ = frontZ - rotD + 1;
                            doorWorldRelX = frontX;
                            doorWorldRelZ = frontZ + 1;
                        }
                    }

                    Rect2D rect = new Rect2D(relMinX, relMinZ, relMinX + rotW - 1, relMinZ + rotD - 1);
                    double centerDist = Math.hypot(relMinX + rotW * 0.5, relMinZ + rotD * 0.5);
                    if (centerDist > MAX_BUILDING_RADIUS) continue;
                    if (Math.hypot(doorWorldRelX, doorWorldRelZ) > MAX_DOORWAY_RADIUS) continue;

                    boolean collides = false;
                    for (Rect2D existing : occupied) {
                        if (rect.intersects(existing, buildingPad)) {
                            collides = true;
                            break;
                        }
                    }
                    if (collides) continue;

                    for (int rx = rect.minX(); rx <= rect.maxX() && !collides; rx++) {
                        for (int rz = rect.minZ(); rz <= rect.maxZ(); rz++) {
                            long key = cellKey(rx, rz);
                            if (streetCells.contains(key) || spurCells.contains(key)) {
                                collides = true;
                                break;
                            }
                        }
                    }
                    if (collides) continue;

                    int wx = centerX + rect.minX();
                    int wz = centerZ + rect.minZ();
                    int midX = wx + rotW / 2;
                    int midZ = wz + rotD / 2;
                    int midY = surfaceY(context, midX, midZ);
                    if (!isDryLand(context, midX, midZ, midY) || Math.abs(midY - plazaY) > 7) {
                        continue;
                    }

                    int lotY = averageFootprintY(context, wx, wz, rotW, rotD);
                    lotY = Math.max(plazaY - 5, Math.min(plazaY + 5, lotY));

                    occupied.add(rect);
                    placedBuildings.add(new PlannedBuilding(type, variant, wx, lotY, wz, rot));

                    Set<Long> spur = new LinkedHashSet<>();
                    Direction toRoad = slot.faceTowardRoad();
                    Direction perp = toRoad.getClockWise();
                    for (int s = 0; s <= setback + 1; s++) {
                        int sx = doorWorldRelX + toRoad.getStepX() * s;
                        int sz = doorWorldRelZ + toRoad.getStepZ() * s;
                        spur.add(cellKey(sx, sz));
                        spur.add(cellKey(sx + perp.getStepX(), sz + perp.getStepZ()));
                        if (s > 0) {
                            spur.add(cellKey(sx - perp.getStepX(), sz - perp.getStepZ()));
                        }
                    }
                    spurCells.addAll(spur);
                    spurGroups.add(spur);
                    return true;
                }
            }
        }
        return false;
    }

    private void placeRoadsideDecorations(StructurePiecesBuilder builder, GenerationContext context,
                                          int centerX, int plazaY, int centerZ, RandomSource random,
                                          List<FrontageCandidate> decorPool, List<FrontageCandidate> frontagePool,
                                          List<Rect2D> occupiedBuildings, Set<Long> allRoadCells) {
        List<FrontageCandidate> candidates = new ArrayList<>(decorPool);
        candidates.addAll(frontagePool);
        shuffleList(candidates, random);
        candidates.sort((a, b) -> Boolean.compare(b.cornerSpot(), a.cornerSpot()));

        List<int[]> placedDecorPositions = new ArrayList<>();
        List<int[]> placedLampPositions = new ArrayList<>();
        int lampsPlaced = 0;
        int propsPlaced = 0;
        int targetLamps = 9 + random.nextInt(4);
        int targetProps = 13 + random.nextInt(5);

        DecorType[] propDeck = {
            DecorType.HAY_PILE,
            DecorType.PUMPKIN_PILE,
            DecorType.WOODPILE,
            DecorType.BERRY_MUSHGLOOM_PATCH,
            DecorType.ROADSIDE_BENCH
        };
        int deckCursor = random.nextInt(propDeck.length);

        for (FrontageCandidate slot : candidates) {
            if (lampsPlaced >= targetLamps && propsPlaced >= targetProps) break;

            boolean wantLamp = lampsPlaced < targetLamps
                && (slot.cornerSpot() || random.nextInt(3) == 0);
            int pushOut = wantLamp ? 0 : (1 + random.nextInt(2));
            Direction away = slot.faceTowardRoad().getOpposite();
            int rx = slot.edgeX() + away.getStepX() * pushOut;
            int rz = slot.edgeZ() + away.getStepZ() * pushOut;

            if (Math.hypot(rx, rz) > MAX_BUILDING_RADIUS) continue;

            int clearance = wantLamp ? 0 : 1;
            if (overlapsAnyRoad(rx, rz, clearance, allRoadCells)) continue;
            if (overlapsAnyBuilding(rx, rz, wantLamp ? 1 : 2, occupiedBuildings)) continue;

            if (wantLamp) {
                if (tooClose(rx, rz, 11, placedLampPositions) || tooClose(rx, rz, 4, placedDecorPositions)) {
                    continue;
                }
            } else {
                if (propsPlaced >= targetProps || tooClose(rx, rz, 7, placedDecorPositions)) {
                    continue;
                }
            }

            int wx = centerX + rx;
            int wz = centerZ + rz;
            int sy = surfaceY(context, wx, wz);
            if (!isDryLand(context, wx, wz, sy) || Math.abs(sy - plazaY) > 7) continue;

            DecorType chosenType;
            if (wantLamp) {
                chosenType = DecorType.FIREFLY_LAMP;
                placedLampPositions.add(new int[]{rx, rz});
                lampsPlaced++;
            } else {
                chosenType = propDeck[deckCursor % propDeck.length];
                deckCursor++;
                propsPlaced++;
            }
            placedDecorPositions.add(new int[]{rx, rz});
            builder.addPiece(new TwilightVillageDecorPiece(
                chosenType,
                wx,
                sy,
                wz,
                slot.faceTowardRoad(),
                random.nextInt()
            ));
        }
    }

    private static boolean overlapsAnyRoad(int rx, int rz, int pad, Set<Long> roadCells) {
        for (int dx = -pad; dx <= pad; dx++) {
            for (int dz = -pad; dz <= pad; dz++) {
                if (roadCells.contains(cellKey(rx + dx, rz + dz))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean overlapsAnyBuilding(int rx, int rz, int pad, List<Rect2D> buildings) {
        for (Rect2D rect : buildings) {
            if (rect.contains(rx, rz, pad)) {
                return true;
            }
        }
        return false;
    }

    private static boolean tooClose(int rx, int rz, int minDist, List<int[]> existing) {
        int minDistSq = minDist * minDist;
        for (int[] pos : existing) {
            int dx = rx - pos[0];
            int dz = rz - pos[1];
            if (dx * dx + dz * dz < minDistSq) {
                return true;
            }
        }
        return false;
    }

    private static Rotation rotationFacing(Direction dir) {
        return switch (dir) {
            case NORTH -> Rotation.CLOCKWISE_180;
            case WEST -> Rotation.CLOCKWISE_90;
            case EAST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    private static void addOrganicRoadPiece(StructurePiecesBuilder builder, int centerX, int centerZ,
                                            int baseY, Set<Long> cells) {
        if (cells.isEmpty()) return;
        int[] packed = new int[cells.size()];
        int index = 0;
        for (long key : cells) {
            int dx = (int) (key >> 32);
            int dz = (int) key;
            packed[index++] = TwilightVillageRoadPiece.packCell(dx, dz);
        }
        builder.addPiece(new TwilightVillageRoadPiece(centerX, centerZ, baseY, packed));
    }

    private static long cellKey(int x, int z) {
        return (((long) x) << 32) | (z & 0xFFFFFFFFL);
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
        List<BuildingType> roster = new ArrayList<>(19);
        roster.add(BuildingType.BIG_HOUSE);
        roster.add(BuildingType.TWILIGHT_PORTAL);

        BuildingType civic = random.nextBoolean() ? BuildingType.LIBRARY : BuildingType.TEMPLE;
        BuildingType[] smithPool = {
            BuildingType.WEAPONSMITH_FORGE,
            BuildingType.ARMORER_HOUSE,
            BuildingType.TOOLSMITH_HOUSE
        };
        BuildingType smith = smithPool[random.nextInt(smithPool.length)];

        List<BuildingType> inner = new ArrayList<>(List.of(
            civic, smith, BuildingType.MEDIUM_HOUSE, BuildingType.MEDIUM_HOUSE
        ));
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

        List<BuildingType> outer = new ArrayList<>(13);
        outer.add(BuildingType.SMALL_HOUSE);
        outer.add(BuildingType.SMALL_HOUSE);
        outer.add(BuildingType.SMALL_HOUSE);
        outer.add(BuildingType.SMALL_HOUSE);
        outer.add(BuildingType.FARM_PLOT);
        outer.add(BuildingType.FARM_PLOT);
        outer.add(BuildingType.ANIMAL_PEN);
        for (int index = 0; index < 6 && index < remaining.size(); index++) {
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
