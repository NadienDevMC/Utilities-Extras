package nadiendev.utilitiesextras.content;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Condición de datos: la receta solo carga si la función está activada en la config SERVER. */
public record ContentFeatureCondition(String feature) implements ICondition {

    public static final String TEMPORAL_BOTTLE = "temporal_bottle";
    public static final String AVARITIA_SPEARS = "avaritia_spears";
    public static final String NAUTILUS = "nautilus";

    public static final MapCodec<ContentFeatureCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(Codec.STRING.fieldOf("feature").forGetter(ContentFeatureCondition::feature))
            .apply(instance, ContentFeatureCondition::new));

    /** Valores usados en la última carga de datos, para saber si hay que recargar. */
    private static final Map<String, Boolean> LOADED = new ConcurrentHashMap<>();

    private static boolean current(String feature) {
        ModConfigSpec.BooleanValue value = switch (feature) {
            case TEMPORAL_BOTTLE -> ContentConfig.TEMPORAL_BOTTLE;
            case AVARITIA_SPEARS -> ContentConfig.AVARITIA_SPEARS;
            case NAUTILUS -> ContentConfig.NAUTILUS;
            default -> null;
        };
        return value != null && ContentConfig.flag(value);
    }

    /** Recarga los datapacks si algún interruptor de recetas cambió desde la última carga. */
    public static void refreshRecipes() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        server.execute(() -> {
            boolean changed = LOADED.entrySet().stream()
                    .anyMatch(entry -> current(entry.getKey()) != entry.getValue());
            if (changed) {
                LOADED.replaceAll((feature, old) -> current(feature));
                server.reloadResources(server.getPackRepository().getSelectedIds());
            }
        });
    }

    @Override
    public boolean test(IContext context) {
        boolean enabled = current(feature);
        LOADED.put(feature, enabled);
        return enabled;
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
