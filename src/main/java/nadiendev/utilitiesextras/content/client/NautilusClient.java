package nadiendev.utilitiesextras.content.client;

import nadiendev.utilitiesextras.registry.ContentEntities;
import nadiendev.utilitiesextras.registry.ContentMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

final class NautilusClient {

    private NautilusClient() {
    }

    static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            event.registerEntityRenderer(ContentEntities.NAUTILUS.get(), NautilusRenderer::new);
            event.registerEntityRenderer(ContentEntities.ZOMBIE_NAUTILUS.get(), NautilusRenderer::new);
        });
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> {
            event.registerLayerDefinition(NautilusModel.ADULT, NautilusModel::adultLayer);
            event.registerLayerDefinition(NautilusModel.BABY, NautilusModel::babyLayer);
            event.registerLayerDefinition(NautilusModel.SADDLE, NautilusModel::saddleLayer);
            event.registerLayerDefinition(NautilusModel.ARMOR, NautilusModel::armorLayer);
            event.registerLayerDefinition(NautilusModel.CORAL, NautilusModel::coralLayer);
        });
        modBus.addListener((RegisterMenuScreensEvent event) ->
                event.register(ContentMenus.NAUTILUS.get(), NautilusInventoryScreen::new));
    }
}
