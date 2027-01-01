package twilightmoonshine.moonlight;

import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.WeatherAttributes;
import net.minecraft.world.clock.ClockManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.timeline.Timeline;
import net.neoforged.neoforge.common.world.NeoForgeEnvironmentAttributes;

public final class MoonlightEnvironmentAttributes {

    private static final Set<EnvironmentAttribute<?>> TWILIGHT_SKIPPED_ATTRIBUTES = Set.of(
        EnvironmentAttributes.SKY_LIGHT_LEVEL,
        EnvironmentAttributes.SKY_LIGHT_COLOR,
        EnvironmentAttributes.SKY_LIGHT_FACTOR,
        EnvironmentAttributes.STAR_BRIGHTNESS,
        EnvironmentAttributes.CLOUD_COLOR,
        EnvironmentAttributes.CLOUD_HEIGHT,
        EnvironmentAttributes.CREAKING_ACTIVE,
        EnvironmentAttributes.EYEBLOSSOM_OPEN,
        NeoForgeEnvironmentAttributes.CUSTOM_SKYBOX
    );

    private static final Set<EnvironmentAttribute<?>> OVERWORLD_VISUAL_ATTRIBUTES = Set.of(
        EnvironmentAttributes.SKY_COLOR,
        EnvironmentAttributes.FOG_COLOR,
        EnvironmentAttributes.CLOUD_COLOR,
        EnvironmentAttributes.CLOUD_HEIGHT,
        EnvironmentAttributes.AMBIENT_LIGHT_COLOR
    );

    private MoonlightEnvironmentAttributes() {
    }

    public static EnvironmentAttributeSystem.Builder createBuilder(Level level) {
        RegistryAccess registries = level.registryAccess();
        DimensionType twilightType = level.dimensionType();
        DimensionType overworldType = registries.lookupOrThrow(Registries.DIMENSION_TYPE)
            .getOrThrow(BuiltinDimensionTypes.OVERWORLD)
            .value();

        EnvironmentAttributeSystem.Builder builder = EnvironmentAttributeSystem.builder();
        addFilteredConstantLayer(builder, twilightType.attributes(), TWILIGHT_SKIPPED_ATTRIBUTES, false);
        addFilteredConstantLayer(builder, overworldType.attributes(), OVERWORLD_VISUAL_ATTRIBUTES, true);
        addBiomeLayersWithoutSkyColor(builder, registries.lookupOrThrow(Registries.BIOME), level.getBiomeManager());

        ClockManager clockManager = level.clockManager();
        for (Holder<Timeline> timeline : overworldType.timelines()) {
            builder.addTimelineLayer(timeline, clockManager);
        }
        if (level.canHaveWeather()) {
            WeatherAttributes.addBuiltinLayers(builder, WeatherAttributes.WeatherAccess.from(level));
        }
        return builder;
    }

    private static void addFilteredConstantLayer(
        EnvironmentAttributeSystem.Builder builder,
        EnvironmentAttributeMap source,
        Set<EnvironmentAttribute<?>> filter,
        boolean includeOnlyFilter
    ) {
        for (EnvironmentAttribute<?> attribute : source.keySet()) {
            boolean matches = filter.contains(attribute);
            if (includeOnlyFilter ? matches : !matches) {
                addConstantEntry(builder, attribute, source);
            }
        }
    }

    private static <Value> void addConstantEntry(
        EnvironmentAttributeSystem.Builder builder,
        EnvironmentAttribute<Value> attribute,
        EnvironmentAttributeMap source
    ) {
        EnvironmentAttributeMap.Entry<Value, ?> entry = source.get(attribute);
        if (entry != null) {
            builder.addConstantLayer(attribute, entry::applyModifier);
        }
    }

    private static void addBiomeLayersWithoutSkyColor(
        EnvironmentAttributeSystem.Builder builder,
        HolderLookup<Biome> biomes,
        BiomeManager biomeManager
    ) {
        biomes.listElements()
            .flatMap(biome -> biome.value().getAttributes().keySet().stream())
            .distinct()
            .filter(attribute -> attribute != EnvironmentAttributes.SKY_COLOR)
            .forEach(attribute -> addBiomeLayerForAttribute(builder, attribute, biomeManager));
    }

    private static <Value> void addBiomeLayerForAttribute(
        EnvironmentAttributeSystem.Builder builder,
        EnvironmentAttribute<Value> attribute,
        BiomeManager biomeManager
    ) {
        builder.addPositionalLayer(
            attribute,
            (baseValue, pos, biomeWeights) -> {
                if (biomeWeights != null && attribute.isSpatiallyInterpolated()) {
                    return biomeWeights.applyAttributeLayer(attribute, baseValue);
                }
                Holder<Biome> biome = attribute.isFullResolutionBiomes()
                    ? biomeManager.getBiome(Mth.floor(pos.x), Mth.floor(pos.y), Mth.floor(pos.z))
                    : biomeManager.getNoiseBiomeAtPosition(pos.x, pos.y, pos.z);
                return biome.value().getAttributes().applyModifier(attribute, baseValue);
            }
        );
    }
}
