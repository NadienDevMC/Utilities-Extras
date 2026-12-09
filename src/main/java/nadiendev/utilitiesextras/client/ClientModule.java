package nadiendev.utilitiesextras.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;

public final class ClientModule {

    private ClientModule() {
    }

    public static void init(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC, "utilitiesextras/client-client.toml");
        if (FMLEnvironment.dist.isClient()) {
            ClientHuds.register(modBus, container);
        }
    }
}
