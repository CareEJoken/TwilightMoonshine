package twilightmoonshine.structure;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import twilightforest.block.BanisterBlock;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.structure.TwilightVillageBlueprints.BuildingType;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@EventBusSubscriber(modid = TwilightMoonshine.MODID)
public final class TwilightVillageStudio {

    public static final String MANIFEST_FILE = "moonshine_village_studio.json";
    public static final int STUDIO_BASE_Y = 0;
    public static final int ROW_SPACING_Z = 24;
    public static final int PLOT_GAP_X = 8;
    public static final int EXTRA_EXPORT_HEIGHT = 6;

    public record StudioPlot(
        String id,
        BuildingType type,
        int variant,
        int x,
        int y,
        int z,
        int width,
        int height,
        int depth,
        int doorLocalX
    ) {}

    private TwilightVillageStudio() {}

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        MinecraftServer server = player.level().getServer();
        Path manifestPath = server.getWorldPath(LevelResource.ROOT).resolve(MANIFEST_FILE);
        if (!Files.exists(manifestPath)) return;

        try {
            String content = Files.readString(manifestPath, StandardCharsets.UTF_8);
            if (!content.contains("\"generated\": false") && !content.contains("\"generated\":false")) {
                return;
            }
        } catch (IOException ex) {
            TwilightMoonshine.LOGGER.warn("Failed reading village studio manifest", ex);
            return;
        }

        server.execute(() -> {
            ServerLevel overworld = server.overworld();
            List<StudioPlot> plots = buildStudioShowcase(overworld, manifestPath);
            player.setGameMode(GameType.CREATIVE);
            player.teleportTo(overworld, 5.5, STUDIO_BASE_Y + 2.0, 15.0, Set.of(), 180.0F, 12.0F, false);
            player.sendSystemMessage(Component.literal(
                "§a[Moonshine 村庄编辑存档] §f已按行铺开全部 §e" + plots.size()
                    + "§f 个暮色村庄建筑变种（18 类 × 3 变种）。\n"
                    + "§7- 黄陶瓦四角与平滑石外框内为建筑范围，门口朝南(+Z)。\n"
                    + "§7- 直接在创造模式修改建筑，改完保存退出存档告诉我即可回写模组！\n"
                    + "§7- 快捷指令：/moonshine_studio list | tp <类型> [变种] | export | rebuild"
            ));
        });
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("moonshine_studio")
            .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
            .then(Commands.literal("rebuild")
                .executes(context -> {
                    ServerLevel overworld = context.getSource().getServer().overworld();
                    Path manifestPath = context.getSource().getServer().getWorldPath(LevelResource.ROOT).resolve(MANIFEST_FILE);
                    List<StudioPlot> plots = buildStudioShowcase(overworld, manifestPath);
                    context.getSource().sendSuccess(
                        () -> Component.literal("§a已重新铺展全部 " + plots.size() + " 个暮色村庄建筑变种。"),
                        true
                    );
                    return plots.size();
                }))
            .then(Commands.literal("export")
                .executes(context -> {
                    ServerLevel overworld = context.getSource().getServer().overworld();
                    Path exportDir = context.getSource().getServer()
                        .getWorldPath(LevelResource.ROOT)
                        .resolve("moonshine_exported_nbt");
                    int exported = exportAllPlots(overworld, exportDir);
                    context.getSource().sendSuccess(
                        () -> Component.literal("§a已导出 " + exported + " 个建筑 .nbt 到: §f" + exportDir),
                        true
                    );
                    return exported;
                }))
            .then(Commands.literal("list")
                .executes(context -> {
                    StringBuilder builder = new StringBuilder("§e[暮色村庄建筑列表]\n");
                    List<StudioPlot> plots = computeLayout();
                    int row = 0;
                    for (BuildingType type : BuildingType.values()) {
                        StudioPlot first = plots.stream().filter(p -> p.type() == type && p.variant() == 0).findFirst().orElse(null);
                        int rowZ = first != null ? first.z() : row * ROW_SPACING_Z;
                        builder.append("§f").append(type.name().toLowerCase(Locale.ROOT))
                            .append(" §7(").append(chineseName(type)).append(") Z=").append(rowZ).append('\n');
                        row++;
                    }
                    context.getSource().sendSuccess(() -> Component.literal(builder.toString().trim()), false);
                    return row;
                }))
            .then(Commands.literal("tp")
                .then(Commands.argument("type", StringArgumentType.word())
                    .executes(context -> teleportToPlot(
                        context.getSource().getPlayerOrException(),
                        StringArgumentType.getString(context, "type"),
                        0
                    ))
                    .then(Commands.argument("variant", IntegerArgumentType.integer(0, 10))
                        .executes(context -> teleportToPlot(
                            context.getSource().getPlayerOrException(),
                            StringArgumentType.getString(context, "type"),
                            IntegerArgumentType.getInteger(context, "variant")
                        ))))));
    }

    private static int teleportToPlot(ServerPlayer player, String typeArg, int variant) {
        String normalized = typeArg.toUpperCase(Locale.ROOT);
        BuildingType matched = null;
        for (BuildingType candidate : BuildingType.values()) {
            if (candidate.name().equals(normalized) || candidate.name().toLowerCase(Locale.ROOT).contains(typeArg.toLowerCase(Locale.ROOT))) {
                matched = candidate;
                break;
            }
        }
        if (matched == null) {
            player.sendSystemMessage(Component.literal("§c未找到建筑类型: " + typeArg + "（可用 /moonshine_studio list 查看）"));
            return 0;
        }
        BuildingType targetType = matched;
        int clampedVariant = Math.floorMod(variant, TwilightVillageBlueprints.variantCount(targetType));
        StudioPlot plot = computeLayout().stream()
            .filter(p -> p.type() == targetType && p.variant() == clampedVariant)
            .findFirst()
            .orElse(null);
        if (plot == null) return 0;
        ServerLevel overworld = player.level().getServer().overworld();
        player.teleportTo(
            overworld,
            plot.x() + plot.width() / 2.0,
            plot.y() + 2.0,
            plot.z() + plot.depth() + 4.5,
            Set.of(),
            180.0F,
            12.0F,
            false
        );
        player.sendSystemMessage(Component.literal("§a已传送至 §f" + chineseName(targetType) + " (" + plot.id() + ")"));
        return 1;
    }

    public static List<StudioPlot> computeLayout() {
        List<StudioPlot> plots = new ArrayList<>();
        int rowIndex = 0;
        for (BuildingType type : BuildingType.values()) {
            int z0 = rowIndex * ROW_SPACING_Z;
            int xCursor = 0;
            int count = TwilightVillageBlueprints.variantCount(type);
            for (int variant = 0; variant < count; variant++) {
                VoxelBlueprint bp = TwilightVillageBlueprints.get(type, variant);
                String id = type.name().toLowerCase(Locale.ROOT) + "_" + variant;
                plots.add(new StudioPlot(id, type, variant, xCursor, STUDIO_BASE_Y, z0, bp.width, bp.height, bp.depth, bp.doorLocalX));
                xCursor += bp.width + PLOT_GAP_X;
            }
            rowIndex++;
        }
        return plots;
    }

    public static List<StudioPlot> buildStudioShowcase(ServerLevel level, Path manifestPath) {
        List<StudioPlot> plots = computeLayout();
        StructureTemplateManager templateManager = level.getStructureTemplateManager();

        for (StudioPlot plot : plots) {
            placePlot(level, templateManager, plot);
        }
        writeManifest(manifestPath, plots);
        return plots;
    }

    private static void placePlot(ServerLevel level, StructureTemplateManager templateManager, StudioPlot plot) {
        VoxelBlueprint bp = TwilightVillageBlueprints.get(plot.type(), plot.variant());
        int x0 = plot.x();
        int y0 = plot.y();
        int z0 = plot.z();
        int w = plot.width();
        int h = plot.height();
        int d = plot.depth();

        // Clear build envelope and normalize surrounding ground
        for (int lx = -2; lx <= w + 1; lx++) {
            for (int lz = -2; lz <= d + 3; lz++) {
                level.setBlock(new BlockPos(x0 + lx, y0, z0 + lz), Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
                for (int ly = 1; ly <= h + EXTRA_EXPORT_HEIGHT + 2; ly++) {
                    BlockPos p = new BlockPos(x0 + lx, y0 + ly, z0 + lz);
                    if (!level.getBlockState(p).isAir()) {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }

        // Well shaft for WELL_PLAZA
        if (plot.type() == BuildingType.WELL_PLAZA) {
            for (int lx = 3; lx <= 7; lx++) {
                for (int lz = 3; lz <= 7; lz++) {
                    boolean wall = (lx == 3 || lx == 7 || lz == 3 || lz == 7);
                    for (int ly = -1; ly >= -5; ly--) {
                        BlockPos wp = new BlockPos(x0 + lx, y0 + ly, z0 + lz);
                        level.setBlock(
                            wp,
                            (wall || ly == -5)
                                ? VoxelBlueprint.cobbleState(wp.getX(), wp.getY(), wp.getZ())
                                : Blocks.WATER.defaultBlockState(),
                            Block.UPDATE_CLIENTS
                        );
                    }
                }
            }
        }

        // Place override NBT if already present, else VoxelBlueprint
        Optional<StructureTemplate> override = templateManager.get(TwilightVillagePiece.templateId(plot.type(), plot.variant()));
        if (override.isPresent()) {
            BlockPos anchor = new BlockPos(x0, y0, z0);
            StructurePlaceSettings settings = new StructurePlaceSettings()
                .setMirror(Mirror.NONE)
                .setRotation(Rotation.NONE)
                .setIgnoreEntities(true)
                .setKnownShape(true);
            override.get().placeInWorld(level, anchor, anchor, settings, level.getRandom(), Block.UPDATE_CLIENTS);
        } else {
            for (int ly = 0; ly < h; ly++) {
                for (int lx = 0; lx < w; lx++) {
                    for (int lz = 0; lz < d; lz++) {
                        BlockState state = bp.get(lx, ly, lz);
                        if (state == null) continue;
                        level.setBlock(new BlockPos(x0 + lx, y0 + ly, z0 + lz), state, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }

        // Refresh banister shapes inside the placed plot
        for (int ly = 0; ly < h + EXTRA_EXPORT_HEIGHT; ly++) {
            for (int lx = 0; lx < w; lx++) {
                for (int lz = 0; lz < d; lz++) {
                    BlockPos wp = new BlockPos(x0 + lx, y0 + ly, z0 + lz);
                    BlockState current = level.getBlockState(wp);
                    if (current.getBlock() instanceof BanisterBlock) {
                        BlockState updated = Block.updateFromNeighbourShapes(current, level, wp);
                        if (updated != current) {
                            level.setBlock(wp, updated, Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }

        // Subtle 1-block-outside footprint border at y = 0
        BlockState edge = Blocks.SMOOTH_STONE.defaultBlockState();
        BlockState corner = Blocks.DYED_TERRACOTTA.yellow().defaultBlockState();
        for (int lx = -1; lx <= w; lx++) {
            boolean isCorner = (lx == -1 || lx == w);
            level.setBlock(new BlockPos(x0 + lx, y0, z0 - 1), isCorner ? corner : edge, Block.UPDATE_CLIENTS);
            boolean isDoorLane = bp.hasDoorstep && Math.abs(lx - plot.doorLocalX()) <= 1;
            BlockState frontState = isCorner ? corner : (isDoorLane ? Blocks.DIRT_PATH.defaultBlockState() : edge);
            level.setBlock(new BlockPos(x0 + lx, y0, z0 + d), frontState, Block.UPDATE_CLIENTS);
        }
        for (int lz = 0; lz < d; lz++) {
            level.setBlock(new BlockPos(x0 - 1, y0, z0 + lz), edge, Block.UPDATE_CLIENTS);
            level.setBlock(new BlockPos(x0 + w, y0, z0 + lz), edge, Block.UPDATE_CLIENTS);
        }

        // Readable waxed oak sign right outside the front edge
        BlockPos signPos = new BlockPos(x0 + w / 2, y0 + 1, z0 + d + 2);
        level.setBlock(
            signPos,
            Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, 0),
            Block.UPDATE_ALL
        );
        if (level.getBlockEntity(signPos) instanceof SignBlockEntity signBe) {
            List<Component> lines = List.of(
                Component.literal(chineseName(plot.type())),
                Component.literal(plot.id()),
                Component.literal(w + "x" + h + "x" + d + " #" + plot.variant()),
                Component.literal("黄框内编辑(朝南)")
            );
            SignText front = new SignText(lines, lines, DyeColor.BLACK, true);
            signBe.setText(front, SignTextSlot.FRONT);
            signBe.setWaxed(true);
            signBe.setChanged();
        }
    }

    public static int exportAllPlots(ServerLevel level, Path exportDir) {
        int count = 0;
        try {
            Files.createDirectories(exportDir);
        } catch (IOException ex) {
            TwilightMoonshine.LOGGER.error("Failed creating studio export dir {}", exportDir, ex);
            return 0;
        }
        for (StudioPlot plot : computeLayout()) {
            int maxLy = plot.height() - 1;
            for (int ly = plot.height(); ly < plot.height() + EXTRA_EXPORT_HEIGHT; ly++) {
                boolean rowHasBlock = false;
                for (int lx = 0; lx < plot.width() && !rowHasBlock; lx++) {
                    for (int lz = 0; lz < plot.depth(); lz++) {
                        if (!level.getBlockState(new BlockPos(plot.x() + lx, plot.y() + ly, plot.z() + lz)).isAir()) {
                            rowHasBlock = true;
                            break;
                        }
                    }
                }
                if (rowHasBlock) {
                    maxLy = ly;
                }
            }
            int exportHeight = maxLy + 1;
            StructureTemplate template = new StructureTemplate();
            template.fillFromWorld(
                level,
                new BlockPos(plot.x(), plot.y(), plot.z()),
                new Vec3i(plot.width(), exportHeight, plot.depth()),
                false,
                List.of(Blocks.STRUCTURE_VOID)
            );
            template.setAuthor("TwilightMoonshine");
            Path outFile = exportDir.resolve(plot.id() + ".nbt");
            try {
                StructureTemplateManager.save(outFile, template, false);
                count++;
            } catch (IOException ex) {
                TwilightMoonshine.LOGGER.error("Failed exporting studio plot {}", plot.id(), ex);
            }
        }
        return count;
    }

    private static void writeManifest(Path manifestPath, List<StudioPlot> plots) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"generated\": true,\n");
        sb.append("  \"baseY\": ").append(STUDIO_BASE_Y).append(",\n");
        sb.append("  \"extraExportHeight\": ").append(EXTRA_EXPORT_HEIGHT).append(",\n");
        sb.append("  \"plots\": [\n");
        for (int index = 0; index < plots.size(); index++) {
            StudioPlot plot = plots.get(index);
            sb.append("    {")
                .append("\"id\":\"").append(plot.id()).append("\",")
                .append("\"type\":\"").append(plot.type().name()).append("\",")
                .append("\"name\":\"").append(chineseName(plot.type())).append("\",")
                .append("\"variant\":").append(plot.variant()).append(',')
                .append("\"x\":").append(plot.x()).append(',')
                .append("\"y\":").append(plot.y()).append(',')
                .append("\"z\":").append(plot.z()).append(',')
                .append("\"width\":").append(plot.width()).append(',')
                .append("\"height\":").append(plot.height()).append(',')
                .append("\"depth\":").append(plot.depth()).append(',')
                .append("\"doorLocalX\":").append(plot.doorLocalX())
                .append('}');
            if (index + 1 < plots.size()) {
                sb.append(',');
            }
            sb.append('\n');
        }
        sb.append("  ]\n");
        sb.append("}\n");
        try {
            Files.writeString(manifestPath, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            TwilightMoonshine.LOGGER.error("Failed writing village studio manifest", ex);
        }
    }

    public static String chineseName(BuildingType type) {
        return switch (type) {
            case WELL_PLAZA -> "中心水井广场";
            case SMALL_HOUSE -> "小型民居";
            case MEDIUM_HOUSE -> "中型民居";
            case BIG_HOUSE -> "大型双层民居";
            case FARM_PLOT -> "农田地块";
            case LIBRARY -> "图书馆";
            case CARTOGRAPHER_HOUSE -> "制图师小屋";
            case TEMPLE -> "教堂/神殿";
            case WEAPONSMITH_FORGE -> "武器匠铁匠铺";
            case ARMORER_HOUSE -> "盔甲匠工坊";
            case TOOLSMITH_HOUSE -> "工具匠铺";
            case BUTCHER_SHOP -> "屠夫铺";
            case TANNERY -> "制革坊";
            case MASON_HOUSE -> "石匠屋";
            case FLETCHER_HOUSE -> "制箭师屋";
            case SHEPHERD_HOUSE -> "牧羊人屋";
            case FISHERMAN_COTTAGE -> "渔夫小屋";
            case ANIMAL_PEN -> "牲畜围栏";
            case TWILIGHT_PORTAL -> "暮色传送门";
        };
    }
}
