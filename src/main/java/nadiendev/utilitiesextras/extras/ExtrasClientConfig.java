package nadiendev.utilitiesextras.extras;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Preferencias de cada jugador; se cambian con los botones de la pantalla del indexador. */
public final class ExtrasClientConfig {

    public enum IndexerSort {
        NAME,
        AMOUNT,
        MOD
    }

    public static final ModConfigSpec.BooleanValue INDEXER_SYNC_JEI;
    public static final ModConfigSpec.EnumValue<IndexerSort> INDEXER_SORT;
    public static final ModConfigSpec.BooleanValue INDEXER_SORT_DESCENDING;
    public static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        INDEXER_SYNC_JEI = builder.comment("Share the Indexer search text with JEI")
                .define("indexerSyncJei", true);
        INDEXER_SORT = builder.defineEnum("indexerSort", IndexerSort.NAME);
        INDEXER_SORT_DESCENDING = builder.define("indexerSortDescending", false);
        SPEC = builder.build();
    }

    private ExtrasClientConfig() {
    }
}
