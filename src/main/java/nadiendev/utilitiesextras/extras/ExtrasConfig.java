package nadiendev.utilitiesextras.extras;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.EnumMap;
import java.util.Map;

/** Config SERVER del módulo extras. Todo se lee en el momento. */
public final class ExtrasConfig {

    public static final ModConfigSpec SPEC;

    private static final Map<ExtrasFeature, ModConfigSpec.BooleanValue> FEATURES = new EnumMap<>(ExtrasFeature.class);

    public static final ModConfigSpec.DoubleValue PRECISION_SHEARS_HARDNESS;
    public static final ModConfigSpec.IntValue PRECISION_SHEARS_COOLDOWN;
    public static final ModConfigSpec.IntValue TRADING_POST_RADIUS;
    public static final ModConfigSpec.IntValue SONAR_RADIUS;
    public static final ModConfigSpec.IntValue VAPORIZER_RADIUS;
    public static final ModConfigSpec.IntValue RAIN_MUFFLER_RADIUS;
    public static final ModConfigSpec.IntValue EXTINGUISHER_RADIUS;
    public static final ModConfigSpec.IntValue INDEXER_MAX_BLOCKS;
    public static final ModConfigSpec.IntValue INDEXER_RANGE;
    public static final ModConfigSpec.BooleanValue INDEXER_CHAIN;
    public static final ModConfigSpec.BooleanValue INDEXER_CROSS_DIMENSION;
    public static final ModConfigSpec.IntValue INDEXER_ORDER_TICKS;
    public static final ModConfigSpec.BooleanValue INDEXER_AUTO_RETURN;
    public static final ModConfigSpec.DoubleValue INDEXER_GRID_POWER;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("features");
        for (ExtrasFeature feature : ExtrasFeature.values()) {
            FEATURES.put(feature, builder.define(feature.key(), true));
        }
        builder.pop();
        builder.push("settings");
        PRECISION_SHEARS_HARDNESS = builder.comment("Hardest block the Precision Shears can pick up")
                .defineInRange("precisionShearsMaxHardness", 50.0D, 0.0D, 1000.0D);
        PRECISION_SHEARS_COOLDOWN = builder.comment("Ticks between uses")
                .defineInRange("precisionShearsCooldown", 10, 0, 200);
        TRADING_POST_RADIUS = builder.defineInRange("tradingPostRadius", 16, 2, 64);
        SONAR_RADIUS = builder.defineInRange("sonarGogglesRadius", 12, 1, 24);
        VAPORIZER_RADIUS = builder.defineInRange("potionVaporizerRadius", 5, 1, 16);
        RAIN_MUFFLER_RADIUS = builder.defineInRange("rainMufflerRadius", 8, 1, 12);
        EXTINGUISHER_RADIUS = builder.defineInRange("fireExtinguisherRadius", 4, 1, 8);
        INDEXER_MAX_BLOCKS = builder.comment("Maximum pipes and inventories an Indexer can reach")
                .defineInRange("indexerMaxBlocks", 512, 8, 4096);
        INDEXER_RANGE = builder.comment("Maximum distance from the Indexer, in blocks along each axis added together")
                .defineInRange("indexerRange", 64, 1, 512);
        INDEXER_CHAIN = builder.comment("Also use inventories touching the Indexer or each other, without transfer pipes")
                .define("indexerChainInventories", false);
        INDEXER_CROSS_DIMENSION = builder.define("indexerRemoteCrossDimension", true);
        INDEXER_ORDER_TICKS = builder.comment("Ticks per retrieved item (the remote takes twice as long)")
                .defineInRange("indexerTicksPerItem", 10, 1, 200);
        INDEXER_AUTO_RETURN = builder.comment("Push the transfer buffer back into the network without transfer nodes")
                .define("indexerAutoReturn", false);
        INDEXER_GRID_POWER = builder.comment("Grid Power each placed Indexer drains from its owner's grid (0 to disable)")
                .defineInRange("indexerGridPower", 8.0D, 0.0D, 100000.0D);
        builder.pop();
        SPEC = builder.build();
    }

    private ExtrasConfig() {
    }

    /** Valor de la config SERVER, o el de por defecto si todavía no está cargada. */
    public static boolean enabled(ExtrasFeature feature) {
        ModConfigSpec.BooleanValue value = FEATURES.get(feature);
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    public static int intValue(ModConfigSpec.IntValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }
}
