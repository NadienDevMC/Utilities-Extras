package nadiendev.utilitiesextras.extras;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** La receta solo carga si la función está activada. */
public record ExtrasCondition(ExtrasFeature feature) implements ICondition {

    public static final MapCodec<ExtrasCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(ExtrasFeature.CODEC.fieldOf("feature").forGetter(ExtrasCondition::feature))
            .apply(instance, ExtrasCondition::new));

    /** Valores usados en la última carga de datos, para saber si hay que recargar. */
    private static final Map<ExtrasFeature, Boolean> LOADED = new ConcurrentHashMap<>();

    public static void refreshRecipes() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        server.execute(() -> {
            if (LOADED.entrySet().stream().anyMatch(entry -> entry.getKey().enabled() != entry.getValue())) {
                LOADED.replaceAll((feature, old) -> feature.enabled());
                server.reloadResources(server.getPackRepository().getSelectedIds());
            }
        });
    }

    @Override
    public boolean test(IContext context) {
        boolean enabled = feature.enabled();
        LOADED.put(feature, enabled);
        return enabled;
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
