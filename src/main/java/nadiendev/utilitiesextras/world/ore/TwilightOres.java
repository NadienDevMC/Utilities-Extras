package nadiendev.utilitiesextras.world.ore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import nadiendev.utilitiesextras.world.TwilightOreConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;

/**
 * Generates mod ores in the Twilight Forest after its normal decoration. No biome is modified:
 * the list of veins is built on first use and rebuilt after a config reload.
 */
public final class TwilightOres {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation TWILIGHT =
            ResourceLocation.fromNamespaceAndPath("twilightforest", "twilight_forest");
    private static final String VANILLA = "minecraft";

    private record Entry(ResourceLocation id, PlacedFeature feature) {
    }

    private record Plan(MinecraftServer server, List<Entry> entries) {
    }

    /** Overworld ore found in the biome modifiers or biomes of other mods. */
    private record Candidate(ResourceLocation id, PlacedFeature placed, String mod, Set<String> materials) {
    }

    private static volatile Plan plan;

    private TwilightOres() {
    }

    public static void invalidate() {
        plan = null;
    }

    public static void decorate(WorldGenLevel level, ChunkAccess chunk, ChunkGenerator generator) {
        if (!TwilightOreConfig.SPEC.isLoaded() || !TwilightOreConfig.ENABLED.get()) {
            return;
        }
        ServerLevel serverLevel = level.getLevel();
        if (!serverLevel.dimension().location().equals(TWILIGHT)) {
            return;
        }
        List<Entry> entries = plan(serverLevel).entries();
        BlockPos origin = SectionPos.of(chunk.getPos(), level.getMinSection()).origin();
        WorldgenRandom random = new WorldgenRandom(new XoroshiroRandomSource(level.getSeed()));
        long decorationSeed = random.setDecorationSeed(level.getSeed(), origin.getX(), origin.getZ());
        for (Entry entry : entries) {
            random.setFeatureSeed(decorationSeed, Math.floorMod(entry.id().hashCode(), 100000),
                    GenerationStep.Decoration.UNDERGROUND_ORES.ordinal());
            try {
                entry.feature().place(level, generator, random, origin);
            } catch (RuntimeException exception) {
                LOGGER.error("Could not place the Twilight Forest ore {}", entry.id(), exception);
            }
        }
    }

    private static Plan plan(ServerLevel level) {
        Plan current = plan;
        if (current != null && current.server() == level.getServer()) {
            return current;
        }
        synchronized (TwilightOres.class) {
            current = plan;
            if (current == null || current.server() != level.getServer()) {
                current = new Plan(level.getServer(), build(level));
                plan = current;
            }
            return current;
        }
    }

    private static List<Entry> build(ServerLevel twilight) {
        RegistryAccess access = twilight.registryAccess();
        Registry<ConfiguredFeature<?, ?>> configured = access.registryOrThrow(Registries.CONFIGURED_FEATURE);
        Registry<PlacedFeature> placedFeatures = access.registryOrThrow(Registries.PLACED_FEATURE);
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, access);
        List<? extends String> blacklist = TwilightOreConfig.BLACKLIST.get();
        List<? extends String> priority = TwilightOreConfig.PRIORITY.get();

        // What the biomes already generate (own ores or a datapack): never generated twice.
        Set<ConfiguredFeature<?, ?>> present = Collections.newSetFromMap(new IdentityHashMap<>());
        Set<String> covered = new LinkedHashSet<>();
        for (Holder<Biome> biome : twilight.getChunkSource().getGenerator().getBiomeSource().possibleBiomes()) {
            for (HolderSet<PlacedFeature> step : biome.value().getGenerationSettings().features()) {
                for (Holder<PlacedFeature> holder : step) {
                    ConfiguredFeature<?, ?> feature = holder.value().feature().value();
                    if (present.add(feature)) {
                        covered.addAll(materials(oreBlocks(feature, ops)));
                    }
                }
            }
        }

        List<Entry> entries = new ArrayList<>();
        Set<ConfiguredFeature<?, ?>> known = Collections.newSetFromMap(new IdentityHashMap<>());
        String first = priority.isEmpty() ? "" : priority.get(0);
        Set<String> firstMaterials = new LinkedHashSet<>();
        for (TwilightOreTable.Vein vein : TwilightOreTable.VEINS) {
            ResourceLocation id = ResourceLocation.parse(vein.feature());
            if (!vein.asPlaced() && id.getNamespace().equals(first)) {
                configured.getOptional(id).ifPresent(f -> firstMaterials.addAll(materials(oreBlocks(f, ops))));
            }
        }

        for (TwilightOreTable.Vein vein : TwilightOreTable.VEINS) {
            ResourceLocation id = ResourceLocation.parse(vein.feature());
            Holder<ConfiguredFeature<?, ?>> holder;
            List<PlacementModifier> placement = new ArrayList<>();
            if (vein.asPlaced()) {
                PlacedFeature placed = placedFeatures.get(id);
                if (placed == null) {
                    continue;
                }
                holder = placed.feature();
                placement.addAll(placed.placement());
            } else {
                var reference = configured.getHolder(ResourceKey.create(Registries.CONFIGURED_FEATURE, id));
                if (reference.isEmpty()) {
                    continue;
                }
                holder = reference.get();
                placement.add(vein.rarity() > 1
                        ? RarityFilter.onAverageOnceEvery(vein.rarity())
                        : CountPlacement.of(ConstantInt.of(vein.count())));
                placement.add(InSquarePlacement.spread());
                placement.add(HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(1),
                        VerticalAnchor.absolute(TwilightOreConfig.MAX_Y.get())));
                if (vein.feature().equals(TwilightOreTable.CAVE_CEILING_FEATURE)) {
                    placement.add(EnvironmentScanPlacement.scanningFor(Direction.UP,
                            BlockPredicate.hasSturdyFace(Direction.DOWN),
                            BlockPredicate.matchesBlocks(Blocks.AIR), 12));
                    placement.add(RandomOffsetPlacement.vertical(ConstantInt.of(-1)));
                }
                // Keep the switches of the mod itself, such as create:config_filter.
                PlacedFeature own = placedFeatures.get(id);
                if (own != null) {
                    own.placement().stream().filter(TwilightOres::isModdedFilter).forEach(placement::add);
                }
            }
            ConfiguredFeature<?, ?> feature = holder.value();
            Set<Block> blocks = oreBlocks(feature, ops);
            Set<String> materials = materials(blocks);
            if (isBlacklisted(blacklist, id, id.getNamespace(), blocks, materials)) {
                continue;
            }
            known.add(feature);
            boolean replaced = !id.getNamespace().equals(first) && !materials.isEmpty()
                    && firstMaterials.containsAll(materials);
            if (replaced) {
                continue;
            }
            covered.addAll(materials);
            if (!present.contains(feature)) {
                entries.add(entry(id, holder, placement, false));
            }
        }

        if (TwilightOreConfig.AUTOMATIC.get()) {
            List<Candidate> candidates = new ArrayList<>();
            overworldFeatures(access).forEach((placed, id) -> {
                ConfiguredFeature<?, ?> feature = placed.feature().value();
                if (known.contains(feature) || present.contains(feature)) {
                    return;
                }
                Set<Block> blocks = oreBlocks(feature, ops);
                blocks.removeIf(block -> BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(VANILLA));
                Set<String> materials = materials(blocks);
                if (materials.isEmpty()) {
                    return;
                }
                String mod = BuiltInRegistries.BLOCK.getKey(blocks.iterator().next()).getNamespace();
                ResourceLocation featureId = placed.feature().unwrapKey().map(ResourceKey::location).orElse(id);
                if (!isBlacklisted(blacklist, id, mod, blocks, materials)
                        && !isBlacklisted(blacklist, featureId, featureId.getNamespace(), blocks, materials)) {
                    candidates.add(new Candidate(id, placed, mod, materials));
                }
            });

            Map<String, String> winners = new LinkedHashMap<>();
            for (Candidate candidate : candidates) {
                for (String material : candidate.materials()) {
                    winners.merge(material, candidate.mod(),
                            (a, b) -> compareMods(priority, a, b) <= 0 ? a : b);
                }
            }
            for (Candidate candidate : candidates) {
                boolean wins = candidate.materials().stream().allMatch(
                        material -> !covered.contains(material) && candidate.mod().equals(winners.get(material)));
                if (wins) {
                    entries.add(entry(candidate.id(), candidate.placed().feature(),
                            new ArrayList<>(candidate.placed().placement()),
                            TwilightOreConfig.FOLD_HIGH_VEINS.get()));
                }
            }
        }

        LOGGER.info("Twilight Forest ores: {}", entries.stream().map(Entry::id).toList());
        return List.copyOf(entries);
    }

    /**
     * Placed features of the overworld biomes and everything the biome modifiers add to them.
     * Removals are ignored on purpose: a pack may strip the overworld and still want the ores here.
     */
    private static Map<PlacedFeature, ResourceLocation> overworldFeatures(RegistryAccess access) {
        List<BiomeModifier> modifiers = access.registryOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS)
                .stream().toList();
        Map<PlacedFeature, ResourceLocation> found = new LinkedHashMap<>();
        Registry<Biome> biomes = access.registryOrThrow(Registries.BIOME);
        for (Holder<Biome> biome : biomes.getTagOrEmpty(BiomeTags.IS_OVERWORLD)) {
            ModifiableBiomeInfo.BiomeInfo.Builder builder = ModifiableBiomeInfo.BiomeInfo.Builder
                    .copyOf(biome.value().modifiableBiomeInfo().getOriginalBiomeInfo());
            for (BiomeModifier modifier : modifiers) {
                try {
                    modifier.modify(biome, BiomeModifier.Phase.ADD, builder);
                } catch (RuntimeException exception) {
                    LOGGER.debug("Biome modifier {} could not be read", modifier, exception);
                }
            }
            for (GenerationStep.Decoration step : GenerationStep.Decoration.values()) {
                for (Holder<PlacedFeature> holder : builder.getGenerationSettings().getFeatures(step)) {
                    holder.unwrapKey().ifPresent(key -> found.putIfAbsent(holder.value(), key.location()));
                }
            }
        }
        return found;
    }

    private static Entry entry(ResourceLocation id, Holder<ConfiguredFeature<?, ?>> feature,
            List<PlacementModifier> placement, boolean fold) {
        List<PlacementModifier> modifiers = new ArrayList<>();
        modifiers.add(multiplier(TwilightOreConfig.COUNT_MULTIPLIER.get()));
        placement.stream().filter(m -> m.type() != PlacementModifierType.BIOME_FILTER).forEach(modifiers::add);
        if (fold) {
            modifiers.add(fold(TwilightOreConfig.MAX_Y.get()));
        }
        modifiers.add(biomes(List.copyOf(TwilightOreConfig.BIOMES.get())));
        if (TwilightOreConfig.DEEPSLATE_VARIANTS.get()) {
            feature = withDeepslate(feature);
        }
        return new Entry(id, new PlacedFeature(feature, modifiers));
    }

    @SuppressWarnings("unchecked")
    private static Holder<ConfiguredFeature<?, ?>> withDeepslate(Holder<ConfiguredFeature<?, ?>> holder) {
        ConfiguredFeature<?, ?> feature = holder.value();
        if (!(feature.config() instanceof OreConfiguration ore) || ore.targetStates.stream()
                .anyMatch(t -> BuiltInRegistries.BLOCK.getKey(t.state.getBlock()).getPath().contains("deepslate"))) {
            return holder;
        }
        for (OreConfiguration.TargetBlockState target : ore.targetStates) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(target.state.getBlock());
            BlockState deepslate = BuiltInRegistries.BLOCK
                    .getOptional(id.withPrefix("deepslate_"))
                    .map(Block::defaultBlockState).orElse(null);
            if (deepslate != null) {
                List<OreConfiguration.TargetBlockState> targets = new ArrayList<>();
                targets.add(OreConfiguration.target(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), deepslate));
                targets.addAll(ore.targetStates);
                return Holder.direct(new ConfiguredFeature<>((Feature<OreConfiguration>) feature.feature(),
                        new OreConfiguration(targets, ore.size, ore.discardChanceOnAirExposure)));
            }
        }
        return holder;
    }

    private static PlacementModifier multiplier(double amount) {
        return new PlacementModifier() {
            @Override
            public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
                int whole = (int) amount;
                int times = random.nextDouble() < amount - whole ? whole + 1 : whole;
                return IntStream.range(0, times).mapToObj(i -> pos);
            }

            @Override
            public PlacementModifierType<?> type() {
                return PlacementModifierType.COUNT;
            }
        };
    }

    private static PlacementModifier fold(int maxY) {
        return new PlacementModifier() {
            @Override
            public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
                int min = context.getMinGenY() + 1;
                if (pos.getY() <= maxY || maxY <= min) {
                    return Stream.of(pos);
                }
                return Stream.of(pos.atY(min + Math.floorMod(pos.getY() - min, maxY - min + 1)));
            }

            @Override
            public PlacementModifierType<?> type() {
                return PlacementModifierType.HEIGHT_RANGE;
            }
        };
    }

    private static PlacementModifier biomes(List<String> allowed) {
        return new PlacementFilter() {
            @Override
            protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
                Holder<Biome> biome = context.getLevel().getBiome(pos);
                for (String name : allowed) {
                    boolean tag = name.startsWith("#");
                    ResourceLocation id = ResourceLocation.tryParse(tag ? name.substring(1) : name);
                    if (id != null && (tag ? biome.is(TagKey.create(Registries.BIOME, id)) : biome.is(id))) {
                        return true;
                    }
                }
                return false;
            }

            @Override
            public PlacementModifierType<?> type() {
                return PlacementModifierType.BIOME_FILTER;
            }
        };
    }

    private static boolean isModdedFilter(PlacementModifier modifier) {
        ResourceLocation type = BuiltInRegistries.PLACEMENT_MODIFIER_TYPE.getKey(modifier.type());
        return modifier instanceof PlacementFilter && type != null && !type.getNamespace().equals(VANILLA);
    }

    /** Blocks tagged as ores among those written in the feature; works with custom feature types. */
    private static Set<Block> oreBlocks(ConfiguredFeature<?, ?> feature, RegistryOps<JsonElement> ops) {
        Set<Block> blocks = new LinkedHashSet<>();
        try {
            ConfiguredFeature.DIRECT_CODEC.encodeStart(ops, feature).result()
                    .ifPresent(json -> collect(json, blocks));
        } catch (RuntimeException exception) {
            LOGGER.debug("Feature {} could not be read", feature, exception);
        }
        blocks.removeIf(block -> materials(Set.of(block)).isEmpty());
        return blocks;
    }

    private static void collect(JsonElement json, Set<Block> blocks) {
        if (json.isJsonArray()) {
            json.getAsJsonArray().forEach(element -> collect(element, blocks));
        } else if (json.isJsonObject()) {
            JsonObject object = json.getAsJsonObject();
            for (Map.Entry<String, JsonElement> member : object.entrySet()) {
                JsonElement value = member.getValue();
                if (value.isJsonPrimitive() && (member.getKey().equals("Name") || member.getKey().equals("block"))) {
                    ResourceLocation id = ResourceLocation.tryParse(value.getAsString());
                    if (id != null) {
                        BuiltInRegistries.BLOCK.getOptional(id).ifPresent(blocks::add);
                    }
                } else {
                    collect(value, blocks);
                }
            }
        }
    }

    private static Set<String> materials(Set<Block> blocks) {
        Set<String> materials = new LinkedHashSet<>();
        for (Block block : blocks) {
            block.builtInRegistryHolder().tags()
                    .map(TagKey::location)
                    .filter(tag -> tag.getNamespace().equals("c") && tag.getPath().startsWith("ores/"))
                    .forEach(tag -> materials.add(tag.toString()));
        }
        return materials;
    }

    private static boolean isBlacklisted(List<? extends String> blacklist, ResourceLocation feature, String mod,
            Set<Block> blocks, Set<String> materials) {
        return blacklist.contains(mod) || blacklist.contains(feature.toString())
                || blocks.stream().anyMatch(b -> blacklist.contains(BuiltInRegistries.BLOCK.getKey(b).toString()))
                || materials.stream().anyMatch(blacklist::contains);
    }

    private static int compareMods(List<? extends String> priority, String a, String b) {
        int left = priority.indexOf(a);
        int right = priority.indexOf(b);
        int order = Integer.compare(left < 0 ? Integer.MAX_VALUE : left, right < 0 ? Integer.MAX_VALUE : right);
        return order != 0 ? order : a.compareTo(b);
    }
}
