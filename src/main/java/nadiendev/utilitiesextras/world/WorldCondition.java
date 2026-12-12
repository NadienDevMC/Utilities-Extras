package nadiendev.utilitiesextras.world;

import com.mojang.serialization.MapCodec;
import nadiendev.utilitiesextras.UtilitiesExtras;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Data condition: loads only when the Botania flowers in the Twilight Forest option is enabled. */
public record WorldCondition() implements ICondition {

    public static final MapCodec<WorldCondition> CODEC = MapCodec.unit(new WorldCondition());

    private static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, UtilitiesExtras.MOD_ID);

    static void register(IEventBus modBus) {
        CONDITIONS.register("twilight_botania_flora", () -> CODEC);
        CONDITIONS.register(modBus);
    }

    @Override
    public boolean test(IContext context) {
        return WorldCommonConfig.TWILIGHT_BOTANIA_FLORA.get();
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
