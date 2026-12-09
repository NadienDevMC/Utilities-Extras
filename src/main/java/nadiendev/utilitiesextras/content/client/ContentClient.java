package nadiendev.utilitiesextras.content.client;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.registry.ContentEntities;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ContentClient {

    private ContentClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> event.registerEntityRenderer(
                ContentEntities.TEMPORAL_ACCELERATOR.get(), TemporalAcceleratorRenderer::new));
        NautilusClient.init(modBus);
        modBus.addListener((RegisterGuiLayersEvent event) ->
                event.registerAboveAll(UtilitiesExtras.id("uiia"), CatSpin::renderOverlay));
        NeoForge.EVENT_BUS.addListener(CatSpin::tick);
        NeoForge.EVENT_BUS.addListener(InfinitySpearTooltip::onTooltip);
    }

}
