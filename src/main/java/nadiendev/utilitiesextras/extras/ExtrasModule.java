package nadiendev.utilitiesextras.extras;

import nadiendev.utilitiesextras.extras.client.ExtrasClient;
import nadiendev.utilitiesextras.extras.indexer.IndexerCompat;
import nadiendev.utilitiesextras.extras.indexer.IndexerPayloads;
import nadiendev.utilitiesextras.extras.indexer.IndexerStorage;
import nadiendev.utilitiesextras.registry.ExtrasBlocks;
import nadiendev.utilitiesextras.registry.ExtrasComponents;
import nadiendev.utilitiesextras.registry.ExtrasConditions;
import nadiendev.utilitiesextras.registry.ExtrasItems;
import nadiendev.utilitiesextras.registry.ExtrasMenus;
import nadiendev.utilitiesextras.registry.ExtrasTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

public final class ExtrasModule {

    private ExtrasModule() {
    }

    public static void init(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, ExtrasConfig.SPEC, "utilitiesextras/extras-server.toml");
        container.registerConfig(ModConfig.Type.CLIENT, ExtrasClientConfig.SPEC, "utilitiesextras/extras-client.toml");

        ExtrasBlocks.register(modBus);
        ExtrasItems.ITEMS.register(modBus);
        ExtrasConditions.CONDITIONS.register(modBus);
        ExtrasTabs.TABS.register(modBus);
        ExtrasMenus.MENUS.register(modBus);
        ExtrasComponents.COMPONENTS.register(modBus);
        modBus.addListener(IndexerPayloads::register);
        modBus.addListener(IndexerCompat::registerCapabilities);
        NeoForge.EVENT_BUS.addListener(IndexerStorage::tick);
        NeoForge.EVENT_BUS.addListener(IndexerCompat::onPlace);
        // Prioridad baja: si una protección cancela la interacción, no se abre.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, IndexerCompat::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, IndexerCompat::onRightClickItem);
        NeoForge.EVENT_BUS.addListener(IndexerCompat::onTooltip);

        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> ExtrasCondition.refreshRecipes());
        modBus.addListener((ModConfigEvent.Reloading event) -> {
            if (event.getConfig().getSpec() == ExtrasConfig.SPEC) {
                ExtrasCondition.refreshRecipes();
            }
        });

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ExtrasClient.init(modBus, NeoForge.EVENT_BUS);
        }
    }
}
