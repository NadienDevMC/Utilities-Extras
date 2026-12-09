package nadiendev.utilitiesextras.world.structure;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import nadiendev.utilitiesextras.mixin.world.ServerLevelAccessor;
import nadiendev.utilitiesextras.mixin.world.StructureCheckAccessor;
import nadiendev.utilitiesextras.world.UEStructureConfig;
import nadiendev.utilitiesextras.world.WorldServerConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

public final class StructureRules {

    private static final ResourceKey<Level> TWILIGHT_FOREST = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath("twilightforest", "twilight_forest"));

    private static final Map<ResourceKey<Level>, StructureSnapshot> SNAPSHOTS = new ConcurrentHashMap<>();

    private StructureRules() {
    }

    public static StructureSnapshot get(ResourceKey<Level> dimension) {
        return SNAPSHOTS.get(dimension);
    }

    public static void clear() {
        SNAPSHOTS.clear();
        TemplateAvailability.clear();
    }

    /** Applies a config change to the loaded levels. Only chunks generated from now on change. */
    public static void refresh(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            ((StructureStateAccess) level.getChunkSource().getGeneratorState()).utilitiesextras$rebuild();
            ((StructureCheckAccessor) ((ServerLevelAccessor) level).utilitiesextras$structureCheck())
                    .utilitiesextras$featureChecks().clear();
        }
    }

    public static StructureSnapshot build(
            ServerLevel level,
            Set<Holder<Biome>> dimensionBiomes,
            List<Holder<StructureSet>> vanillaSets,
            Set<ConcentricRingsStructurePlacement> vanillaRings,
            Function<Holder<StructureSet>, CompletableFuture<List<ChunkPos>>> ringGenerator) {
        RegistryAccess registries = level.registryAccess();
        boolean loaded = WorldServerConfig.SPEC.isLoaded();
        boolean twilight = loaded && WorldServerConfig.TWILIGHT_STRUCTURES.get()
                && level.dimension().equals(TWILIGHT_FOREST);
        boolean noRuinedPortals = loaded && WorldServerConfig.DISABLE_RUINED_PORTALS.get();
        Map<String, Set<String>> rules = loaded ? parseRules() : Map.of();
        boolean ancientCity = loaded && WorldServerConfig.TWILIGHT_ANCIENT_CITY.get();

        Set<Holder<Biome>> overworldBiomes = Set.of();
        Set<Holder<Biome>> twilightBiomes = Set.of();
        if (twilight) {
            LevelStem overworld = level.getServer().registryAccess()
                    .registryOrThrow(Registries.LEVEL_STEM).get(LevelStem.OVERWORLD);
            if (overworld != null) {
                overworldBiomes = overworld.generator().getBiomeSource().possibleBiomes();
            }
            List<? extends String> allowed = WorldServerConfig.TWILIGHT_BIOMES.get();
            twilightBiomes = dimensionBiomes.stream()
                    .filter(biome -> matches(biome, allowed))
                    .collect(Collectors.toSet());
        }

        Map<Structure, Predicate<Holder<Biome>>> overrides = new IdentityHashMap<>();
        Set<Structure> blocked = Collections.newSetFromMap(new IdentityHashMap<>());
        Set<Structure> added = Collections.newSetFromMap(new IdentityHashMap<>());
        String dimension = level.dimension().location().toString();

        for (Holder.Reference<Structure> holder : registries.registryOrThrow(Registries.STRUCTURE).holders().toList()) {
            Structure structure = holder.value();
            ResourceLocation id = holder.key().location();
            if (UEStructureConfig.isDisabled(id) || !TemplateAvailability.isAvailable(level.getServer(), id)) {
                blocked.add(structure);
                continue;
            }
            if (noRuinedPortals && structure.type() == StructureType.RUINED_PORTAL) {
                blocked.add(structure);
                continue;
            }
            Set<String> rule = rules.getOrDefault(id.toString(), rules.get(id.getNamespace()));
            if (rule != null && !rule.contains(dimension)) {
                blocked.add(structure);
                continue;
            }
            Predicate<Holder<Biome>> natural = structure.biomes()::contains;
            boolean toTwilight = twilight && !twilightBiomes.isEmpty()
                    && (ancientCity && structure.biomes().stream().anyMatch(biome -> biome.is(Biomes.DEEP_DARK))
                    || !listed(id, WorldServerConfig.TWILIGHT_BLACKLIST.get())
                    && isOverworldSurfaceOrCave(structure, id, overworldBiomes));
            if (toTwilight) {
                // Lo que busca el ojo de ender debe existir donde el ojo señala: sin filtros de bioma ni de landmark.
                boolean eyeLocated = holder.is(StructureTags.EYE_OF_ENDER_LOCATED);
                Set<Holder<Biome>> extra = eyeLocated ? dimensionBiomes : twilightBiomes;
                overrides.put(structure, natural.or(extra::contains));
                if (!eyeLocated) {
                    added.add(structure);
                }
            } else if (rule != null && dimensionBiomes.stream().noneMatch(natural)) {
                overrides.put(structure, dimensionBiomes::contains);
            }
        }

        List<Holder<StructureSet>> sets = new ArrayList<>(vanillaSets);
        registries.registryOrThrow(Registries.STRUCTURE_SET).holders().forEach(set -> {
            if (!sets.contains(set) && set.value().structures().stream().anyMatch(entry -> {
                Predicate<Holder<Biome>> override = overrides.get(entry.structure().value());
                return override != null && dimensionBiomes.stream().anyMatch(override);
            })) {
                sets.add(set);
            }
        });

        Map<Structure, List<StructurePlacement>> placements = new IdentityHashMap<>();
        Map<ConcentricRingsStructurePlacement, CompletableFuture<List<ChunkPos>>> extraRings = new IdentityHashMap<>();
        for (Holder<StructureSet> set : sets) {
            StructurePlacement placement = set.value().placement();
            boolean any = false;
            for (StructureSet.StructureSelectionEntry entry : set.value().structures()) {
                Structure structure = entry.structure().value();
                if (blocked.contains(structure)) {
                    continue;
                }
                Predicate<Holder<Biome>> biomes = overrides.getOrDefault(structure, structure.biomes()::contains);
                if (dimensionBiomes.stream().anyMatch(biomes)) {
                    placements.computeIfAbsent(structure, key -> new ArrayList<>()).add(placement);
                    any = true;
                }
            }
            if (any && placement instanceof ConcentricRingsStructurePlacement rings && !vanillaRings.contains(rings)) {
                extraRings.put(rings, ringGenerator.apply(set));
            }
        }

        StructureSnapshot snapshot = new StructureSnapshot(overrides, blocked, added,
                loaded ? WorldServerConfig.TWILIGHT_LANDMARK_MARGIN.get() : 0,
                loaded && WorldServerConfig.BURY_UNDERGROUND_STRUCTURES.get(),
                List.copyOf(sets), placements, extraRings);
        SNAPSHOTS.put(level.dimension(), snapshot);
        return snapshot;
    }

    /** Overworld structures only, leaving out those that live exclusively in oceans or very deep. */
    private static boolean isOverworldSurfaceOrCave(Structure structure, ResourceLocation id, Set<Holder<Biome>> overworld) {
        if (id.getNamespace().equals("twilightforest")) {
            return false;
        }
        List<? extends String> excluded = WorldServerConfig.TWILIGHT_EXCLUDED_SOURCE_BIOMES.get();
        return structure.biomes().stream()
                .anyMatch(biome -> overworld.contains(biome) && !matches(biome, excluded));
    }

    private static boolean matches(Holder<Biome> biome, List<? extends String> entries) {
        for (String entry : entries) {
            boolean tag = entry.startsWith("#");
            ResourceLocation id = ResourceLocation.tryParse(tag ? entry.substring(1) : entry);
            if (id != null && (tag ? biome.is(TagKey.create(Registries.BIOME, id)) : biome.is(id))) {
                return true;
            }
        }
        return false;
    }

    private static boolean listed(ResourceLocation id, List<? extends String> entries) {
        return entries.contains(id.toString()) || entries.contains(id.getNamespace());
    }

    private static Map<String, Set<String>> parseRules() {
        Map<String, Set<String>> rules = new HashMap<>();
        for (String line : WorldServerConfig.DIMENSION_RULES.get()) {
            int split = line.indexOf('=');
            if (split <= 0) {
                continue;
            }
            Set<String> dimensions = Arrays.stream(line.substring(split + 1).split(","))
                    .map(String::trim)
                    .filter(value -> !value.isEmpty())
                    .map(value -> value.contains(":") ? value : "minecraft:" + value)
                    .collect(Collectors.toSet());
            rules.put(line.substring(0, split).trim(), dimensions);
        }
        return rules;
    }
}
