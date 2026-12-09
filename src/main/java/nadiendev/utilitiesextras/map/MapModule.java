package nadiendev.utilitiesextras.map;

import nadiendev.utilitiesextras.map.client.CaveMapEvents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;

/** Extras for the FTB Chunks map. Nothing is registered without FTB Chunks. */
public final class MapModule {

    private MapModule() {
    }

    public static void init(IEventBus modBus, ModContainer container) {
        if (!ModList.get().isLoaded("ftbchunks")) {
            return;
        }
        container.registerConfig(ModConfig.Type.CLIENT, MapClientConfig.SPEC, "utilitiesextras/map-client.toml");
        container.registerConfig(ModConfig.Type.SERVER, MapServerConfig.SPEC, "utilitiesextras/map-server.toml");
        if (FMLEnvironment.dist.isClient()) {
            CaveMapEvents.register(modBus);
        }
    }
}
