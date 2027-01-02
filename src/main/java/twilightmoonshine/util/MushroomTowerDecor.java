package twilightmoonshine.util;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.loot.LootTable;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFEntities;
import twilightforest.loot.TFLootTables;
import twilightforest.world.components.structures.mushroomtower.MushroomTowerMainComponent;
import twilightforest.world.components.structures.type.MushroomTowerStructure;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.entity.MushroomKing;
import twilightmoonshine.entity.MushroomMonster;
import twilightmoonshine.mixin.TFStructureComponentOldAccessor;
import twilightmoonshine.mixin.TowerWingComponentAccessor;

public final class MushroomTowerDecor {

	private static final int FLOOR_HEIGHT = 4;
	private static final int MIN_DECOR_SIZE = 7;
	private static final int PORCH_DEPTH = 4;
	private static final int STAIR_STEPS = 5;
	private static final int MAX_REACH = PORCH_DEPTH + STAIR_STEPS;
	private static final int BASE_SKIRT = 4;
	private static final int NO_GROUND = Integer.MIN_VALUE;

	private static final BlockState STEM = Blocks.MUSHROOM_STEM.defaultBlockState()
		.setValue(HugeMushroomBlock.UP, false)
		.setValue(HugeMushroomBlock.DOWN, false);
	private static final BlockState STEM_FULL = Blocks.MUSHROOM_STEM.defaultBlockState();

	private static final BlockState HANGING_LANTERN = Blocks.LANTERN.defaultBlockState()
		.setValue(LanternBlock.HANGING, true);
	private static final BlockState STANDING_LANTERN = Blocks.LANTERN.defaultBlockState()
		.setValue(LanternBlock.HANGING, false);
	private static final BlockState HANGING_SOUL_LANTERN = Blocks.SOUL_LANTERN.defaultBlockState()
		.setValue(LanternBlock.HANGING, true);

	private static final int THEME_LIBRARY = 0;
	private static final int THEME_CONSERVATORY = 1;
	private static final int THEME_APOTHECARY = 2;
	private static final int THEME_BANQUET = 3;
	private static final int THEME_SPORE_LAIR = 4;
	private static final int THEME_TREASURE = 5;
	private static final int NORMAL_THEMES = 4;

	private static final ResourceKey<LootTable> LOOT_COMMON = ResourceKey.create(
		Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "chests/mushroom_tower_common"));
	private static final ResourceKey<LootTable> LOOT_LIBRARY = ResourceKey.create(
		Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "chests/mushroom_tower_library"));
	private static final ResourceKey<LootTable> LOOT_TREASURE = ResourceKey.create(
		Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "chests/mushroom_tower_treasure"));

	private static final int[][] WALLS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

	public static void decorateTower(StructurePiece piece, WorldGenLevel world, StructureManager manager, ChunkPos chunkPos, BoundingBox sbb) {
		int size = ((TowerWingComponentAccessor) piece).twilightmoonshine$getSize();
		int height = ((TowerWingComponentAccessor) piece).twilightmoonshine$getHeight();
		if (size < MIN_DECOR_SIZE || height < FLOOR_HEIGHT * 2) return;

		int diameter = size / 2;
		int hollow = (int) (diameter * 0.8);
		int c = diameter;
		int k = hollow - 1;
		if (k < 1) return;

		int zOff = Math.min(2, diameter - 1);
		int ladderZ = diameter + zOff;
		int ladderX = -1;
		for (int d = diameter; d >= 0; d--) {
			int dist = (int) (Math.max(d, zOff) + Math.min(d, zOff) * 0.4);
			if (dist <= hollow) {
				ladderX = diameter + d;
				break;
			}
		}

		List<BlockPos> openings = ((TowerWingComponentAccessor) piece).twilightmoonshine$getOpenings();
		TFStructureComponentOldAccessor access = (TFStructureComponentOldAccessor) piece;
		BoundingBox box = piece.getBoundingBox();
		RandomSource rand = RandomSource.create(seedOf(piece, size));

		int floors = height / FLOOR_HEIGHT;
		boolean isBossTower = isPinnacleBossTower(piece, manager, chunkPos);

		buildTimberFramedWindows(access, world, sbb, box, c, diameter, hollow, floors, size, ladderX, ladderZ, openings);

		for (int i = 0; i < floors; i++) {
			int floor = i * FLOOR_HEIGHT;
			boolean isGroundFloor = (i == 0);
			boolean isTopFloor = (floors >= 3 && i == floors - 1);
			boolean isBossFloor = isBossTower && (i == floors - 1);
			boolean isSpawnerFloor = (i == floors / 2) && !isBossFloor;

			int theme;
			if (isTopFloor || isBossFloor) {
				theme = THEME_TREASURE;
			} else if (isSpawnerFloor) {
				theme = THEME_SPORE_LAIR;
			} else if (isGroundFloor) {
				theme = rand.nextBoolean() ? THEME_BANQUET : THEME_CONSERVATORY;
			} else {
				theme = (i + rand.nextInt(NORMAL_THEMES)) % NORMAL_THEMES;
			}

			int ceilingY = (i == floors - 1) ? height : (floor + FLOOR_HEIGHT);

			refinishFloor(access, world, sbb, c, hollow, floor, theme, ladderX, ladderZ, rand);
			decorateRoomLights(access, world, sbb, c, hollow, k, ceilingY - 1, size, theme, ladderX, ladderZ);
			decorateRoomTheme(access, world, sbb, c, hollow, k, floor, size, theme, isSpawnerFloor, isBossFloor, ladderX, ladderZ, openings, rand);

			if (isSpawnerFloor) {
				EntityType<?> mobType;
				if (rand.nextFloat() < 0.65F) {
					mobType = TwilightMoonshine.MUSHROOM_MONSTER.get();
				} else {
					mobType = switch (rand.nextInt(4)) {
						case 3 -> EntityTypes.CAVE_SPIDER;
						case 2 -> TFEntities.SWARM_SPIDER.get();
						case 1 -> TFEntities.HEDGE_SPIDER.get();
						default -> EntityTypes.SPIDER;
					};
				}
				safePlace(access, world, sbb, STEM_FULL, c, floor + 1, c, c, hollow, floor, ladderX, ladderZ, openings);
				spawner(access, world, sbb, box, c, floor + 2, c, mobType);
			}

			if (isBossFloor) {
				access.twilightmoonshine$placeBlock(world, TwilightMoonshine.MUSHROOM_KING_BOSS_SPAWNER.get().defaultBlockState(), c, floor + 2, c, sbb);
			} else if (isTopFloor || theme == THEME_SPORE_LAIR || rand.nextFloat() < 0.45F) {
				int count = (size >= 11 && theme == THEME_SPORE_LAIR && !isSpawnerFloor) ? 2 : 1;
				for (int m = 0; m < count; m++) {
					int mx = c + (m == 0 ? 2 : -2) * (rand.nextBoolean() ? 1 : -1);
					int mz = c + (m == 0 ? -1 : 1);
					if (isInsideRoom(mx, mz, c, hollow) && !isReserved(mx, mz, floor, ladderX, ladderZ, openings)) {
						spawnMushroomMonster(access, world, sbb, box, mx, floor + 1, mz, isTopFloor);
					}
				}
			}

			int[][] chestOffsets = {{k, k}, {-k, -k}, {k, -k}, {-k, k}};
			for (int p = 0; p < chestOffsets.length; p++) {
				int q = p + rand.nextInt(chestOffsets.length - p);
				int[] tmp = chestOffsets[p];
				chestOffsets[p] = chestOffsets[q];
				chestOffsets[q] = tmp;
			}

			int chestCount = (isTopFloor || isSpawnerFloor) ? (size >= 11 ? 2 : 1) : rand.nextInt(2) + 1;
			int placed = 0;
			for (int n = 0; n < chestOffsets.length && placed < chestCount; n++) {
				int dx = chestOffsets[n][0];
				int dz = chestOffsets[n][1];
				int cx = c + dx;
				int cz = c + dz;
				if (!isInsideRoom(cx, cz, c, hollow) || isReserved(cx, cz, floor, ladderX, ladderZ, openings)) continue;
				ResourceKey<LootTable> loot = chooseLootTable(theme, isTopFloor, isSpawnerFloor, placed, rand);
				chest(access, world, sbb, box, cx, floor + 1, cz, facingTowardCenter(dx, dz), loot);
				placed++;
			}
		}
	}

	private static boolean isInsideRoom(int x, int z, int c, int hollow) {
		int ax = Math.abs(x - c);
		int az = Math.abs(z - c);
		return (int) (Math.max(ax, az) + Math.min(ax, az) * 0.4) <= hollow;
	}

	private static boolean isReserved(int x, int z, int floor, int ladderX, int ladderZ, List<BlockPos> openings) {
		if (Math.abs(x - ladderX) <= 1 && Math.abs(z - ladderZ) <= 1) return true;
		if (openings != null) {
			for (BlockPos op : openings) {
				if (op.getY() >= floor && op.getY() <= floor + 3) {
					if (Math.abs(x - op.getX()) + Math.abs(z - op.getZ()) <= 2) return true;
				}
			}
		}
		return false;
	}

	private static void safePlace(TFStructureComponentOldAccessor access, WorldGenLevel world, BoundingBox sbb,
								  BlockState state, int x, int y, int z, int c, int hollow, int floor,
								  int ladderX, int ladderZ, List<BlockPos> openings) {
		if (!isInsideRoom(x, z, c, hollow)) return;
		if (isReserved(x, z, floor, ladderX, ladderZ, openings)) return;
		access.twilightmoonshine$placeBlock(world, state, x, y, z, sbb);
	}

	private static void refinishFloor(TFStructureComponentOldAccessor access, WorldGenLevel world, BoundingBox sbb,
									  int c, int hollow, int floor, int theme, int ladderX, int ladderZ, RandomSource rand) {
		BlockState planks = Blocks.SPRUCE_PLANKS.defaultBlockState();
		BlockState strippedLog = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
		BlockState darkPlanks = Blocks.DARK_OAK_PLANKS.defaultBlockState();
		BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
		BlockState podzol = Blocks.PODZOL.defaultBlockState();
		BlockState mycelium = Blocks.MYCELIUM.defaultBlockState();

		for (int x = c - hollow; x <= c + hollow; x++) {
			for (int z = c - hollow; z <= c + hollow; z++) {
				if (!isInsideRoom(x, z, c, hollow)) continue;
				if (x == ladderX && z == ladderZ) continue;

				int ax = Math.abs(x - c);
				int az = Math.abs(z - c);
				int dist = (int) (Math.max(ax, az) + Math.min(ax, az) * 0.4);

				BlockState floorBlock = planks;
				if (theme == THEME_SPORE_LAIR) {
					float r = rand.nextFloat();
					if (r < 0.25F) floorBlock = moss;
					else if (r < 0.45F) floorBlock = podzol;
					else if (r < 0.60F) floorBlock = mycelium;
				} else if (theme == THEME_CONSERVATORY && dist >= hollow - 1) {
					floorBlock = darkPlanks;
				} else if (ax == 0 || az == 0) {
					floorBlock = darkPlanks;
				} else if (dist == hollow) {
					floorBlock = strippedLog;
				}
				access.twilightmoonshine$placeBlock(world, floorBlock, x, floor, z, sbb);
			}
		}
	}

	private static void decorateRoomLights(TFStructureComponentOldAccessor access, WorldGenLevel world, BoundingBox sbb,
										   int c, int hollow, int k, int lanternY, int size, int theme,
										   int ladderX, int ladderZ) {
		BlockState lantern = (theme == THEME_TREASURE || theme == THEME_SPORE_LAIR)
			? HANGING_SOUL_LANTERN : HANGING_LANTERN;
		int offset = Math.max(1, k - (size >= 11 ? 1 : 0));
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				int lx = c + sx * offset;
				int lz = c + sz * offset;
				if (isInsideRoom(lx, lz, c, hollow) && !(lx == ladderX && lz == ladderZ)) {
					access.twilightmoonshine$placeBlock(world, lantern, lx, lanternY, lz, sbb);
				}
			}
		}
	}

	private static void decorateRoomTheme(TFStructureComponentOldAccessor access, WorldGenLevel world, BoundingBox sbb,
										  int c, int hollow, int k, int floor, int size, int theme,
										  boolean isSpawnerFloor, boolean isBossFloor, int ladderX, int ladderZ,
										  List<BlockPos> openings, RandomSource rand) {
		BlockState redCarpet = Blocks.CARPET.red().defaultBlockState();
		BlockState brownCarpet = Blocks.CARPET.brown().defaultBlockState();
		BlockState mossCarpet = Blocks.MOSS_CARPET.defaultBlockState();
		BlockState mushgloom = TFBlocks.MUSHGLOOM.value().defaultBlockState();
		BlockState spruceSlabTop = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
		BlockState spruceSlabBot = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);

		int rugRadius = Math.max(1, hollow - 2);

		switch (theme) {
			case THEME_LIBRARY -> {
				placeRug(access, world, sbb, c, hollow, floor, rugRadius, redCarpet, brownCarpet, ladderX, ladderZ, openings);
				int startWall = rand.nextInt(4);
				for (int w = 0; w < 3; w++) {
					int[] dir = WALLS[(startWall + w) % 4];
					int perpX = dir[1];
					int perpZ = dir[0];
					int span = (size >= 11) ? 2 : 1;
					for (int s = -span; s <= span; s++) {
						int bx = c + dir[0] * hollow + perpX * s;
						int bz = c + dir[1] * hollow + perpZ * s;
						safePlace(access, world, sbb, Blocks.BOOKSHELF.defaultBlockState(), bx, floor + 1, bz, c, hollow, floor, ladderX, ladderZ, openings);
						safePlace(access, world, sbb, Blocks.BOOKSHELF.defaultBlockState(), bx, floor + 2, bz, c, hollow, floor, ladderX, ladderZ, openings);
						safePlace(access, world, sbb, spruceSlabTop, bx, floor + 3, bz, c, hollow, floor, ladderX, ladderZ, openings);
					}
				}
				if (!isSpawnerFloor) {
					int[] startDir = WALLS[startWall];
					Direction lectFacing = localDir(-startDir[0], -startDir[1]);
					safePlace(access, world, sbb, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, lectFacing),
						c, floor + 1, c, c, hollow, floor, ladderX, ladderZ, openings);
					safePlace(access, world, sbb, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, localDir(-1, 0)).setValue(StairBlock.HALF, Half.TOP),
						c - 1, floor + 1, c, c, hollow, floor, ladderX, ladderZ, openings);
					safePlace(access, world, sbb, Blocks.POTTED_RED_MUSHROOM.defaultBlockState(),
						c - 1, floor + 2, c, c, hollow, floor, ladderX, ladderZ, openings);
					safePlace(access, world, sbb, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, localDir(0, 1)),
						c, floor + 1, c + 1, c, hollow, floor, ladderX, ladderZ, openings);
				}
			}
			case THEME_CONSERVATORY -> {
				placeRug(access, world, sbb, c, hollow, floor, Math.max(1, rugRadius - 1), mossCarpet, mossCarpet, ladderX, ladderZ, openings);
				int r = Math.max(1, k - 1);
				for (int[] off : new int[][]{{r, 0}, {-r, 0}, {0, r}, {0, -r}}) {
					int px = c + off[0];
					int pz = c + off[1];
					safePlace(access, world, sbb, Blocks.PODZOL.defaultBlockState(), px, floor, pz, c, hollow, floor, ladderX, ladderZ, openings);
					BlockState flora = (rand.nextFloat() < 0.55F) ? mushgloom
						: (rand.nextBoolean() ? Blocks.RED_MUSHROOM.defaultBlockState() : Blocks.FERN.defaultBlockState());
					safePlace(access, world, sbb, flora, px, floor + 1, pz, c, hollow, floor, ladderX, ladderZ, openings);
				}
				int wIdx = rand.nextInt(4);
				for (int w = 0; w < 2; w++) {
					int[] dir = WALLS[(wIdx + w * 2) % 4];
					int px = dir[1], pz = dir[0];
					for (int s = -1; s <= 1; s++) {
						int bx = c + dir[0] * hollow + px * s;
						int bz = c + dir[1] * hollow + pz * s;
						safePlace(access, world, sbb, Blocks.MOSS_BLOCK.defaultBlockState(), bx, floor + 1, bz, c, hollow, floor, ladderX, ladderZ, openings);
						BlockState topPlant = (s == 0) ? mushgloom : (s < 0 ? Blocks.RED_MUSHROOM.defaultBlockState() : Blocks.BROWN_MUSHROOM.defaultBlockState());
						safePlace(access, world, sbb, topPlant, bx, floor + 2, bz, c, hollow, floor, ladderX, ladderZ, openings);
					}
				}
				if (!isSpawnerFloor) {
					safePlace(access, world, sbb, Blocks.MOSS_BLOCK.defaultBlockState(), c, floor + 1, c, c, hollow, floor, ladderX, ladderZ, openings);
					safePlace(access, world, sbb, mushgloom, c, floor + 2, c, c, hollow, floor, ladderX, ladderZ, openings);
					for (int[] adj : WALLS) {
						Direction trapDir = localDir(adj[0], adj[1]);
						safePlace(access, world, sbb, Blocks.SPRUCE_TRAPDOOR.defaultBlockState()
							.setValue(TrapDoorBlock.FACING, trapDir)
							.setValue(TrapDoorBlock.HALF, Half.BOTTOM)
							.setValue(TrapDoorBlock.OPEN, true),
							c + adj[0], floor + 1, c + adj[1], c, hollow, floor, ladderX, ladderZ, openings);
					}
				}
			}
			case THEME_APOTHECARY -> {
				placeRug(access, world, sbb, c, hollow, floor, rugRadius, brownCarpet, brownCarpet, ladderX, ladderZ, openings);
				int wIdx = rand.nextInt(4);
				int[] dir = WALLS[wIdx];
				int perpX = dir[1];
				int perpZ = dir[0];
				int baseX = c + dir[0] * hollow;
				int baseZ = c + dir[1] * hollow;
				safePlace(access, world, sbb, spruceSlabTop, baseX, floor + 1, baseZ, c, hollow, floor, ladderX, ladderZ, openings);
				safePlace(access, world, sbb, Blocks.BREWING_STAND.defaultBlockState(), baseX, floor + 2, baseZ, c, hollow, floor, ladderX, ladderZ, openings);
				safePlace(access, world, sbb, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3),
					baseX + perpX, floor + 1, baseZ + perpZ, c, hollow, floor, ladderX, ladderZ, openings);
				safePlace(access, world, sbb, Blocks.CRAFTING_TABLE.defaultBlockState(),
					baseX - perpX, floor + 1, baseZ - perpZ, c, hollow, floor, ladderX, ladderZ, openings);
				safePlace(access, world, sbb, Blocks.POTTED_BROWN_MUSHROOM.defaultBlockState(),
					baseX - perpX, floor + 2, baseZ - perpZ, c, hollow, floor, ladderX, ladderZ, openings);
				int[] opp = WALLS[(wIdx + 2) % 4];
				int ox = c + opp[0] * hollow;
				int oz = c + opp[1] * hollow;
				for (int s = -1; s <= 1; s++) {
					int bx = ox + opp[1] * s;
					int bz = oz + opp[0] * s;
					safePlace(access, world, sbb, (s == 0) ? Blocks.BOOKSHELF.defaultBlockState()
						: Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP),
						bx, floor + 1, bz, c, hollow, floor, ladderX, ladderZ, openings);
					safePlace(access, world, sbb, Blocks.BOOKSHELF.defaultBlockState(),
						bx, floor + 2, bz, c, hollow, floor, ladderX, ladderZ, openings);
				}
			}
			case THEME_BANQUET -> {
				placeRug(access, world, sbb, c, hollow, floor, rugRadius, redCarpet, brownCarpet, ladderX, ladderZ, openings);
				if (!isSpawnerFloor) {
					int halfLen = (size >= 11) ? 1 : 0;
					for (int dz = -halfLen; dz <= halfLen; dz++) {
						safePlace(access, world, sbb, Blocks.SPRUCE_FENCE.defaultBlockState(),
							c, floor + 1, c + dz, c, hollow, floor, ladderX, ladderZ, openings);
						safePlace(access, world, sbb, brownCarpet,
							c, floor + 2, c + dz, c, hollow, floor, ladderX, ladderZ, openings);
						safePlace(access, world, sbb, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, localDir(1, 0)),
							c + 1, floor + 1, c + dz, c, hollow, floor, ladderX, ladderZ, openings);
						safePlace(access, world, sbb, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, localDir(-1, 0)),
							c - 1, floor + 1, c + dz, c, hollow, floor, ladderX, ladderZ, openings);
					}
					safePlace(access, world, sbb, (rand.nextBoolean() ? Blocks.CAKE.defaultBlockState() : STANDING_LANTERN),
						c, floor + 2, c, c, hollow, floor, ladderX, ladderZ, openings);
				}
				int[] dir = WALLS[rand.nextInt(4)];
				int bx = c + dir[0] * hollow;
				int bz = c + dir[1] * hollow;
				safePlace(access, world, sbb, Blocks.SMOKER.defaultBlockState(),
					bx, floor + 1, bz, c, hollow, floor, ladderX, ladderZ, openings);
				safePlace(access, world, sbb, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP),
					bx + dir[1], floor + 1, bz + dir[0], c, hollow, floor, ladderX, ladderZ, openings);
				safePlace(access, world, sbb, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP),
					bx - dir[1], floor + 1, bz - dir[0], c, hollow, floor, ladderX, ladderZ, openings);
			}
			case THEME_SPORE_LAIR -> {
				for (int[] corner : new int[][]{{k, k}, {-k, -k}, {k, -k}, {-k, k}}) {
					int cx = c + corner[0];
					int cz = c + corner[1];
					safePlace(access, world, sbb, STEM_FULL, cx, floor + 1, cz, c, hollow, floor, ladderX, ladderZ, openings);
					safePlace(access, world, sbb, mushgloom, cx, floor + 2, cz, c, hollow, floor, ladderX, ladderZ, openings);
					if (rand.nextFloat() < 0.65F) {
						safePlace(access, world, sbb, Blocks.COBWEB.defaultBlockState(), cx, floor + 3, cz, c, hollow, floor, ladderX, ladderZ, openings);
					}
				}
				for (int[] dir : WALLS) {
					int mx = c + dir[0] * Math.max(1, k - 1);
					int mz = c + dir[1] * Math.max(1, k - 1);
					if (rand.nextFloat() < 0.70F) {
						safePlace(access, world, sbb, rand.nextBoolean() ? mushgloom : Blocks.RED_MUSHROOM.defaultBlockState(),
							mx, floor + 1, mz, c, hollow, floor, ladderX, ladderZ, openings);
					}
				}
			}
			case THEME_TREASURE -> {
				placeRug(access, world, sbb, c, hollow, floor, rugRadius, redCarpet, redCarpet, ladderX, ladderZ, openings);
				safePlace(access, world, sbb, STEM_FULL, c, floor, c, c, hollow, floor, ladderX, ladderZ, openings);
				if (!isSpawnerFloor && !isBossFloor) {
					safePlace(access, world, sbb, Blocks.ENCHANTING_TABLE.defaultBlockState(), c, floor + 1, c, c, hollow, floor, ladderX, ladderZ, openings);
				} else if (isBossFloor) {
					int tz = c - hollow;
					for (int dx = -1; dx <= 1; dx++) {
						safePlace(access, world, sbb, STEM_FULL, c + dx, floor + 1, tz, c, hollow, floor, ladderX, ladderZ, openings);
						safePlace(access, world, sbb, (dx == 0) ? STEM_FULL : Blocks.BOOKSHELF.defaultBlockState(),
							c + dx, floor + 2, tz, c, hollow, floor, ladderX, ladderZ, openings);
					}
					safePlace(access, world, sbb, Blocks.SHROOMLIGHT.defaultBlockState(), c, floor + 3, tz, c, hollow, floor, ladderX, ladderZ, openings);
				}
				for (int[] dir : WALLS) {
					if (isBossFloor && dir[1] == -1) continue;
					int bx = c + dir[0] * hollow;
					int bz = c + dir[1] * hollow;
					safePlace(access, world, sbb, Blocks.BOOKSHELF.defaultBlockState(), bx, floor + 1, bz, c, hollow, floor, ladderX, ladderZ, openings);
					safePlace(access, world, sbb, Blocks.BOOKSHELF.defaultBlockState(), bx, floor + 2, bz, c, hollow, floor, ladderX, ladderZ, openings);
					safePlace(access, world, sbb, spruceSlabBot, bx, floor + 3, bz, c, hollow, floor, ladderX, ladderZ, openings);
				}
			}
		}
	}

	private static void placeRug(TFStructureComponentOldAccessor access, WorldGenLevel world, BoundingBox sbb,
								 int c, int hollow, int floor, int radius, BlockState mainCarpet, BlockState borderCarpet,
								 int ladderX, int ladderZ, List<BlockPos> openings) {
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				int x = c + dx;
				int z = c + dz;
				BlockState carpet = (Math.abs(dx) == radius || Math.abs(dz) == radius) ? borderCarpet : mainCarpet;
				safePlace(access, world, sbb, carpet, x, floor + 1, z, c, hollow, floor, ladderX, ladderZ, openings);
			}
		}
	}

	private static Direction localDir(int dx, int dz) {
		if (dx > 0) return Direction.WEST;
		if (dx < 0) return Direction.EAST;
		if (dz > 0) return Direction.NORTH;
		return Direction.SOUTH;
	}

	private static ResourceKey<LootTable> chooseLootTable(int theme, boolean isTopFloor, boolean isSpawnerFloor,
														  int index, RandomSource rand) {
		if (isTopFloor) return LOOT_TREASURE;
		if (theme == THEME_LIBRARY || theme == THEME_APOTHECARY) return LOOT_LIBRARY;
		if (isSpawnerFloor && index == 0 && rand.nextFloat() < 0.45F) return LOOT_TREASURE;
		return LOOT_COMMON;
	}

	private static Direction facingTowardCenter(int dx, int dz) {
		if (Math.abs(dx) >= Math.abs(dz)) {
			return localDir(dx > 0 ? -1 : 1, 0);
		}
		return localDir(0, dz > 0 ? -1 : 1);
	}

	private static void buildTimberFramedWindows(TFStructureComponentOldAccessor access, WorldGenLevel world, BoundingBox sbb,
												 BoundingBox box, int c, int diameter, int hollow, int floors, int size,
												 int ladderX, int ladderZ, List<BlockPos> openings) {
		BlockState glassNS = TFBlocks.CANOPY_WINDOW_PANE.get().defaultBlockState()
			.setValue(IronBarsBlock.NORTH, true)
			.setValue(IronBarsBlock.SOUTH, true);
		BlockState glassEW = TFBlocks.CANOPY_WINDOW_PANE.get().defaultBlockState()
			.setValue(IronBarsBlock.EAST, true)
			.setValue(IronBarsBlock.WEST, true);
		BlockState sillSlab = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);

		for (int i = 0; i < floors; i++) {
			int floor = i * FLOOR_HEIGHT;
			for (int[] wall : WALLS) {
				int wxOuter = c + wall[0] * diameter;
				int wzOuter = c + wall[1] * diameter;
				if (Math.abs(wxOuter - ladderX) <= 2 && Math.abs(wzOuter - ladderZ) <= 2) continue;
				if (nearAnyOpening(wxOuter, floor + 1, wzOuter, openings, 3)) continue;

				BlockState pane = (wall[0] != 0) ? glassNS : glassEW;
				Direction outward = localDir(wall[0], wall[1]);
				Direction inward = outward.getOpposite();
				BlockState lintelStair = Blocks.SPRUCE_STAIRS.defaultBlockState()
					.setValue(StairBlock.FACING, inward)
					.setValue(StairBlock.HALF, Half.TOP);

				for (int r = hollow + 1; r <= diameter; r++) {
					int bx = c + wall[0] * r;
					int bz = c + wall[1] * r;
					if (bx < 0 || bx >= size || bz < 0 || bz >= size) continue;
					if (r == diameter) {
						access.twilightmoonshine$placeBlock(world, sillSlab, bx, floor, bz, sbb);
						access.twilightmoonshine$placeBlock(world, pane, bx, floor + 1, bz, sbb);
						access.twilightmoonshine$placeBlock(world, pane, bx, floor + 2, bz, sbb);
						access.twilightmoonshine$placeBlock(world, lintelStair, bx, floor + 3, bz, sbb);
						if (size >= 11) {
							int perpX = wall[1];
							int perpZ = wall[0];
							BlockState shutter = Blocks.SPRUCE_TRAPDOOR.defaultBlockState()
								.setValue(TrapDoorBlock.FACING, outward)
								.setValue(TrapDoorBlock.HALF, Half.BOTTOM)
								.setValue(TrapDoorBlock.OPEN, true);
							for (int side : new int[]{-1, 1}) {
								int backX = bx + perpX * side;
								int backZ = bz + perpZ * side;
								if (nearAnyOpening(backX, floor + 1, backZ, openings, 1)) continue;
								int sx = bx + wall[0] + perpX * side;
								int sz = bz + wall[1] + perpZ * side;
								for (int dy = 1; dy <= 2; dy++) {
									BlockPos shutterPos = worldPos(access, box, sx, floor + dy, sz);
									BlockPos backPos = worldPos(access, box, backX, floor + dy, backZ);
									if (sbb.isInside(shutterPos) && world.getBlockState(shutterPos).isAir()
										&& (!sbb.isInside(backPos) || !world.getBlockState(backPos).isAir())) {
										access.twilightmoonshine$placeBlock(world, shutter, sx, floor + dy, sz, sbb);
									}
								}
							}
						}
					} else {
						access.twilightmoonshine$placeBlock(world, Blocks.AIR.defaultBlockState(), bx, floor + 1, bz, sbb);
						access.twilightmoonshine$placeBlock(world, Blocks.AIR.defaultBlockState(), bx, floor + 2, bz, sbb);
					}
				}
			}
		}
	}

	private static boolean nearAnyOpening(int x, int y, int z, List<BlockPos> openings, int radius) {
		if (openings == null) return false;
		for (BlockPos op : openings) {
			if (Math.abs(op.getY() - y) <= 2 && Math.abs(op.getX() - x) + Math.abs(op.getZ() - z) <= radius) {
				return true;
			}
		}
		return false;
	}

	public static void decorateBridge(StructurePiece piece, WorldGenLevel world, BoundingBox sbb) {
		int size = ((TowerWingComponentAccessor) piece).twilightmoonshine$getSize();
		if (size < 3) return;

		TFStructureComponentOldAccessor access = (TFStructureComponentOldAccessor) piece;

		BlockState sprucePlanks = Blocks.SPRUCE_PLANKS.defaultBlockState();
		BlockState darkOakPlanks = Blocks.DARK_OAK_PLANKS.defaultBlockState();
		BlockState darkOakLog = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
		BlockState spruceSlabBot = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
		BlockState spruceSlabTop = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
		BlockState darkOakSlabTop = Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
		BlockState windowPane = TFBlocks.CANOPY_WINDOW_PANE.get().defaultBlockState()
			.setValue(IronBarsBlock.EAST, true)
			.setValue(IronBarsBlock.WEST, true);
		BlockState bracketNear = Blocks.DARK_OAK_STAIRS.defaultBlockState()
			.setValue(StairBlock.FACING, localDir(-1, 0)).setValue(StairBlock.HALF, Half.TOP);
		BlockState bracketFar = Blocks.DARK_OAK_STAIRS.defaultBlockState()
			.setValue(StairBlock.FACING, localDir(1, 0)).setValue(StairBlock.HALF, Half.TOP);
		int midX = size / 2;

		for (int x = 0; x < size; x++) {
			access.twilightmoonshine$placeBlock(world, darkOakPlanks, x, 0, 0, sbb);
			access.twilightmoonshine$placeBlock(world, sprucePlanks, x, 0, 1, sbb);
			access.twilightmoonshine$placeBlock(world, darkOakPlanks, x, 0, 2, sbb);
			access.twilightmoonshine$placeBlock(world, spruceSlabTop, x, -1, 1, sbb);

			if (x == 0 || x == 1) {
				access.twilightmoonshine$placeBlock(world, bracketNear, x, -1, 0, sbb);
				access.twilightmoonshine$placeBlock(world, bracketNear, x, -1, 2, sbb);
			} else if (x == size - 1 || x == size - 2) {
				access.twilightmoonshine$placeBlock(world, bracketFar, x, -1, 0, sbb);
				access.twilightmoonshine$placeBlock(world, bracketFar, x, -1, 2, sbb);
			}

			access.twilightmoonshine$placeBlock(world, Blocks.AIR.defaultBlockState(), x, 1, 1, sbb);
			access.twilightmoonshine$placeBlock(world, Blocks.AIR.defaultBlockState(), x, 2, 1, sbb);

			boolean isEndPost = (x == 0 || x == size - 1);
			boolean isWindow = (!isEndPost && x == midX);
			if (isEndPost) {
				access.twilightmoonshine$placeBlock(world, darkOakLog, x, 1, 0, sbb);
				access.twilightmoonshine$placeBlock(world, darkOakLog, x, 1, 2, sbb);
				access.twilightmoonshine$placeBlock(world, darkOakLog, x, 2, 0, sbb);
				access.twilightmoonshine$placeBlock(world, darkOakLog, x, 2, 2, sbb);
				access.twilightmoonshine$placeBlock(world, darkOakLog, x, 3, 0, sbb);
				access.twilightmoonshine$placeBlock(world, darkOakLog, x, 3, 2, sbb);
			} else if (isWindow) {
				access.twilightmoonshine$placeBlock(world, sprucePlanks, x, 1, 0, sbb);
				access.twilightmoonshine$placeBlock(world, sprucePlanks, x, 1, 2, sbb);
				access.twilightmoonshine$placeBlock(world, windowPane, x, 2, 0, sbb);
				access.twilightmoonshine$placeBlock(world, windowPane, x, 2, 2, sbb);
				access.twilightmoonshine$placeBlock(world, darkOakSlabTop, x, 3, 0, sbb);
				access.twilightmoonshine$placeBlock(world, darkOakSlabTop, x, 3, 2, sbb);
			} else {
				access.twilightmoonshine$placeBlock(world, sprucePlanks, x, 1, 0, sbb);
				access.twilightmoonshine$placeBlock(world, sprucePlanks, x, 1, 2, sbb);
				access.twilightmoonshine$placeBlock(world, sprucePlanks, x, 2, 0, sbb);
				access.twilightmoonshine$placeBlock(world, sprucePlanks, x, 2, 2, sbb);
				access.twilightmoonshine$placeBlock(world, darkOakSlabTop, x, 3, 0, sbb);
				access.twilightmoonshine$placeBlock(world, darkOakSlabTop, x, 3, 2, sbb);
			}

			access.twilightmoonshine$placeBlock(world, spruceSlabBot, x, 4, 1, sbb);
			if (isWindow || (size >= 7 && (x == 1 || x == size - 2))) {
				access.twilightmoonshine$placeBlock(world, HANGING_LANTERN, x, 3, 1, sbb);
			} else {
				access.twilightmoonshine$placeBlock(world, Blocks.AIR.defaultBlockState(), x, 3, 1, sbb);
			}
		}
	}

	public static void decorateMainEntrance(StructurePiece piece, WorldGenLevel world, BoundingBox sbb) {
		if (!(piece instanceof MushroomTowerMainComponent)) return;
		if (piece.getGenDepth() != 0) return;

		int size = ((TowerWingComponentAccessor) piece).twilightmoonshine$getSize();
		if (size < MIN_DECOR_SIZE) return;

		int doorZ = size / 2;
		int z0 = doorZ - 2;
		int z1 = doorZ + 2;

		TFStructureComponentOldAccessor access = (TFStructureComponentOldAccessor) piece;
		BoundingBox box = piece.getBoundingBox();

		int reach = 0;
		while (reach < MAX_REACH) {
			BlockPos p = worldPos(access, box, -(reach + 1), 0, doorZ);
			if (!chunkTouches(box, p.getX(), p.getZ())) break;
			reach++;
		}
		if (reach <= 0) return;

		int porchDepth = Math.min(PORCH_DEPTH, Math.max(0, reach - STAIR_STEPS));
		int steps = reach >= STAIR_STEPS ? STAIR_STEPS : 0;

		BlockState spruceLog = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
		BlockState sprucePlanks = Blocks.SPRUCE_PLANKS.defaultBlockState();
		BlockState spruceSlabBot = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
		BlockState stair = Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, localDir(1, 0));
		BlockState porchRail = Blocks.SPRUCE_FENCE.defaultBlockState()
			.setValue(FenceBlock.EAST, true)
			.setValue(FenceBlock.WEST, true);

		for (int z = doorZ - 1; z <= doorZ + 1; z++) {
			access.twilightmoonshine$placeBlock(world, spruceSlabBot, -1, 3, z, sbb);
		}
		for (int y = 1; y <= 3; y++) {
			access.twilightmoonshine$placeBlock(world, spruceLog, -1, y, z0, sbb);
			access.twilightmoonshine$placeBlock(world, spruceLog, -1, y, z1, sbb);
		}
		access.twilightmoonshine$placeBlock(world, HANGING_LANTERN, -1, 2, doorZ - 1, sbb);
		access.twilightmoonshine$placeBlock(world, HANGING_LANTERN, -1, 2, doorZ + 1, sbb);

		if (porchDepth <= 0 && steps <= 0) return;

		for (int d = 1; d <= porchDepth; d++) {
			int x = -d;
			for (int z = z0; z <= z1; z++) {
				BlockState deck = (d == porchDepth && steps > 0 && z > z0 && z < z1)
					? stair : STEM_FULL;
				access.twilightmoonshine$placeBlock(world, deck, x, 0, z, sbb);
				pillarToGround(access, world, sbb, box, x, -1, z, STEM);
				if (z > z0 && z < z1) {
					for (int cy = 1; cy <= 3; cy++) {
						if (d == 1 && cy >= 2) continue;
						access.twilightmoonshine$placeBlock(world, Blocks.AIR.defaultBlockState(), x, cy, z, sbb);
					}
				}
			}
			if (d < porchDepth) {
				access.twilightmoonshine$placeBlock(world, porchRail, x, 1, z0, sbb);
				access.twilightmoonshine$placeBlock(world, porchRail, x, 1, z1, sbb);
			}
			for (int z = z0; z <= z1; z++) {
				access.twilightmoonshine$placeBlock(world, (z == doorZ) ? sprucePlanks : spruceSlabBot, x, 4, z, sbb);
			}
		}

		if (porchDepth >= 2) {
			int px = -porchDepth;
			for (int y = 1; y <= 3; y++) {
				access.twilightmoonshine$placeBlock(world, spruceLog, px, y, z0, sbb);
				access.twilightmoonshine$placeBlock(world, spruceLog, px, y, z1, sbb);
			}
			access.twilightmoonshine$placeBlock(world, HANGING_LANTERN, px, 3, doorZ, sbb);
		}

		int placed = 0;
		for (int i = 1; i <= steps; i++) {
			int sx = -(porchDepth + i);
			int sy = -i;
			boolean allBuried = true;
			for (int z = doorZ - 1; z <= doorZ + 1; z++) {
				int gy = terrainUnder(world, worldPos(access, box, sx, sy, z));
				if (gy == NO_GROUND || gy < box.minY() + sy) {
					allBuried = false;
					break;
				}
			}
			if (allBuried) break;
			placed = i;
		}
		for (int i = 1; i <= placed; i++) {
			int sx = -(porchDepth + i);
			int sy = -i;
			for (int z = z0; z <= z1; z++) {
				BlockState stepBlock = (z == z0 || z == z1)
					? STEM_FULL : stair;
				access.twilightmoonshine$placeBlock(world, stepBlock, sx, sy, z, sbb);
				for (int cy = sy + 1; cy <= sy + 3; cy++) {
					access.twilightmoonshine$placeBlock(world, Blocks.AIR.defaultBlockState(), sx, cy, z, sbb);
				}
				pillarToGround(access, world, sbb, box, sx, sy - 1, z, STEM);
			}
		}
		if (placed > 0) {
			int bx = -(porchDepth + placed);
			int by = -placed;
			for (int z : new int[]{z0, z1}) {
				access.twilightmoonshine$placeBlock(world, STEM_FULL, bx, by + 1, z, sbb);
				access.twilightmoonshine$placeBlock(world, Blocks.SPRUCE_FENCE.defaultBlockState(), bx, by + 2, z, sbb);
				access.twilightmoonshine$placeBlock(world, STANDING_LANTERN, bx, by + 3, z, sbb);
			}
		}
	}

	public static void sealBase(StructurePiece piece, WorldGenLevel world, BoundingBox sbb) {
		int size = ((TowerWingComponentAccessor) piece).twilightmoonshine$getSize();
		if (size <= 3) return;

		int diameter = size / 2;
		int c = diameter;
		TFStructureComponentOldAccessor access = (TFStructureComponentOldAccessor) piece;

		for (int x = 0; x < size; x++) {
			for (int z = 0; z < size; z++) {
				int ax = Math.abs(x - c);
				int az = Math.abs(z - c);
				int dist = (int) (Math.max(ax, az) + Math.min(ax, az) * 0.4);
				if (dist > diameter) continue;
				for (int dy = -1; dy >= -BASE_SKIRT; dy--) {
					access.twilightmoonshine$placeBlock(world, STEM, x, dy, z, sbb);
				}
			}
		}
	}

	private static BlockPos worldPos(TFStructureComponentOldAccessor access, BoundingBox box, int x, int y, int z) {
		return new BlockPos(access.twilightmoonshine$getWorldX(x, z), box.minY() + y, access.twilightmoonshine$getWorldZ(x, z));
	}

	private static boolean chunkTouches(BoundingBox box, int worldX, int worldZ) {
		int cx = worldX >> 4;
		int cz = worldZ >> 4;
		return box.maxX() >= (cx << 4) && box.minX() <= (cx << 4) + 15
			&& box.maxZ() >= (cz << 4) && box.minZ() <= (cz << 4) + 15;
	}

	private static void pillarToGround(TFStructureComponentOldAccessor access, WorldGenLevel world, BoundingBox sbb, BoundingBox box,
									   int x, int topY, int z, BlockState material) {
		int groundY = groundUnder(world, worldPos(access, box, x, topY, z));
		if (groundY == NO_GROUND) return;
		for (int y = topY; box.minY() + y > groundY; y--) {
			access.twilightmoonshine$placeBlock(world, material, x, y, z, sbb);
		}
	}

	private static int groundUnder(WorldGenLevel world, BlockPos from) {
		for (int y = from.getY(); y >= world.getMinY(); y--) {
			BlockState state = world.getBlockState(new BlockPos(from.getX(), y, from.getZ()));
			if (state.isAir() || !state.getFluidState().isEmpty()) continue;
			return y;
		}
		return NO_GROUND;
	}

	private static int terrainUnder(WorldGenLevel world, BlockPos from) {
		for (int y = from.getY(); y >= world.getMinY(); y--) {
			BlockPos pos = new BlockPos(from.getX(), y, from.getZ());
			BlockState state = world.getBlockState(pos);
			if (state.isAir() || !state.getFluidState().isEmpty()) continue;
			if (state.canBeReplaced() || state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)) continue;
			if (state.is(Blocks.SPRUCE_STAIRS) || state.is(Blocks.MUSHROOM_STEM)
				|| state.is(Blocks.SPRUCE_FENCE) || state.is(Blocks.LANTERN)) continue;
			return y;
		}
		return NO_GROUND;
	}

	private static void spawner(TFStructureComponentOldAccessor access, WorldGenLevel world, BoundingBox sbb, BoundingBox box, int x, int y, int z, EntityType<?> type) {
		BlockPos pos = new BlockPos(access.twilightmoonshine$getWorldX(x, z), box.minY() + y, access.twilightmoonshine$getWorldZ(x, z));
		if (!sbb.isInside(pos)) return;

		world.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), Block.UPDATE_CLIENTS);
		if (world.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
			spawner.setEntityId(type, world.getRandom());
		}
	}

	private static void spawnMushroomMonster(TFStructureComponentOldAccessor access, WorldGenLevel world, BoundingBox sbb, BoundingBox box, int x, int y, int z, boolean persistent) {
		BlockPos pos = new BlockPos(access.twilightmoonshine$getWorldX(x, z), box.minY() + y, access.twilightmoonshine$getWorldZ(x, z));
		if (!sbb.isInside(pos)) return;

		MushroomMonster monster = TwilightMoonshine.MUSHROOM_MONSTER.get().create(world.getLevel(), EntitySpawnReason.STRUCTURE);
		if (monster == null) return;
		monster.snapTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, world.getRandom().nextFloat() * 360.0F, 0.0F);
		monster.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
		if (persistent) {
			monster.setPersistenceRequired();
		}
		world.addFreshEntity(monster);
	}

	private static void spawnMushroomKing(TFStructureComponentOldAccessor access, WorldGenLevel world, BoundingBox sbb, BoundingBox box, int x, int y, int z) {
		BlockPos pos = new BlockPos(access.twilightmoonshine$getWorldX(x, z), box.minY() + y, access.twilightmoonshine$getWorldZ(x, z));
		if (!sbb.isInside(pos)) return;

		MushroomKing king = TwilightMoonshine.MUSHROOM_KING.get().create(world.getLevel(), EntitySpawnReason.STRUCTURE);
		if (king == null) return;
		king.snapTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
		king.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
		king.setPersistenceRequired();
		world.addFreshEntity(king);
	}

	private static void chest(TFStructureComponentOldAccessor access, WorldGenLevel world, BoundingBox sbb, BoundingBox box, int x, int y, int z, Direction facing, ResourceKey<LootTable> lootTable) {
		access.twilightmoonshine$placeBlock(world, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing), x, y, z, sbb);

		BlockPos pos = new BlockPos(access.twilightmoonshine$getWorldX(x, z), box.minY() + y, access.twilightmoonshine$getWorldZ(x, z));
		if (sbb.isInside(pos)) {
			TFLootTables.generateChestContents(world, pos, lootTable);
		}
	}

	private static long seedOf(StructurePiece piece, int size) {
		BoundingBox box = piece.getBoundingBox();
		return box.minX() * 341873128712L + box.minZ() * 132897987541L + (long) box.minY() * 42317861L + size;
	}

	private static boolean isPinnacleBossTower(StructurePiece piece, StructureManager manager, ChunkPos chunkPos) {
		if (!(piece instanceof MushroomTowerMainComponent)) return false;
		BoundingBox targetBox = piece.getBoundingBox();
		for (StructureStart start : manager.startsForStructure(chunkPos.x(), chunkPos.z(), s -> s instanceof MushroomTowerStructure)) {
			if (!start.isValid()) continue;
			boolean containsPiece = false;
			StructurePiece best = null;
			for (StructurePiece candidate : start.getPieces()) {
				if (!(candidate instanceof MushroomTowerMainComponent)) continue;
				if (candidate == piece || candidate.getBoundingBox().equals(targetBox)) {
					containsPiece = true;
				}
				int candSize = ((TowerWingComponentAccessor) candidate).twilightmoonshine$getSize();
				int candHeight = ((TowerWingComponentAccessor) candidate).twilightmoonshine$getHeight();
				if (candSize < MIN_DECOR_SIZE || candHeight < FLOOR_HEIGHT * 2) continue;
				if (best == null || compareBossTowerPriority(candidate, best) > 0) {
					best = candidate;
				}
			}
			if (containsPiece && best != null) {
				return best == piece || best.getBoundingBox().equals(targetBox);
			}
		}
		return piece.getGenDepth() >= 3;
	}

	private static int compareBossTowerPriority(StructurePiece a, StructurePiece b) {
		BoundingBox ba = a.getBoundingBox();
		BoundingBox bb = b.getBoundingBox();
		int cmp = Integer.compare(ba.maxY(), bb.maxY());
		if (cmp != 0) return cmp;
		cmp = Integer.compare(a.getGenDepth(), b.getGenDepth());
		if (cmp != 0) return cmp;
		cmp = Integer.compare(ba.minX(), bb.minX());
		if (cmp != 0) return cmp;
		return Integer.compare(ba.minZ(), bb.minZ());
	}

	private MushroomTowerDecor() {}
}
