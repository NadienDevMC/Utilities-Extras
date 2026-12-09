package nadiendev.utilitiesextras.content;

import nadiendev.utilitiesextras.content.client.ContentClient;
import nadiendev.utilitiesextras.registry.ContentAttachments;
import nadiendev.utilitiesextras.registry.ContentComponents;
import nadiendev.utilitiesextras.registry.ContentConditions;
import nadiendev.utilitiesextras.registry.ContentEffects;
import nadiendev.utilitiesextras.registry.ContentLootModifiers;
import nadiendev.utilitiesextras.registry.ContentMenus;
import nadiendev.utilitiesextras.registry.ContentEntities;
import nadiendev.utilitiesextras.registry.ContentItems;
import nadiendev.utilitiesextras.registry.ContentSounds;
import nadiendev.utilitiesextras.registry.ContentTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

public final class ContentModule {

    private ContentModule() {
    }

    public static void init(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, ContentConfig.SERVER_SPEC, "utilitiesextras/content-server.toml");
        container.registerConfig(ModConfig.Type.CLIENT, ContentConfig.CLIENT_SPEC, "utilitiesextras/content-client.toml");

        ContentComponents.COMPONENTS.register(modBus);
        ContentAttachments.ATTACHMENTS.register(modBus);
        AvaritiaSpearEvents.register(NeoForge.EVENT_BUS);
        container.registerConfig(ModConfig.Type.STARTUP, ContentConfig.STARTUP_SPEC, "utilitiesextras/content-startup.toml");
        modBus.addListener(VanillaSpears::modifyComponents);
        NeoForge.EVENT_BUS.addListener(VanillaSpears::onPlayerTick);
        ContentSounds.SOUNDS.register(modBus);
        ContentItems.ITEMS.register(modBus);
        ContentEntities.ENTITIES.register(modBus);
        ContentTabs.TABS.register(modBus);
        ContentConditions.CONDITIONS.register(modBus);
        ContentEffects.EFFECTS.register(modBus);
        ContentMenus.MENUS.register(modBus);
        ContentLootModifiers.SERIALIZERS.register(modBus);
        NautilusEvents.register(modBus, NeoForge.EVENT_BUS);

        modBus.addListener(ContentTabs::addToAvaritiaTab);
        NeoForge.EVENT_BUS.addListener(ContentEvents::onDrops);
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> ContentFeatureCondition.refreshRecipes());
        modBus.addListener((ModConfigEvent.Reloading event) -> {
            if (event.getConfig().getSpec() == ContentConfig.SERVER_SPEC) {
                ContentFeatureCondition.refreshRecipes();
            }
        });

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ContentClient.init(modBus);
        }
    }
}
