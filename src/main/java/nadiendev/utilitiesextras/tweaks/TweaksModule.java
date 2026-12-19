package nadiendev.utilitiesextras.tweaks;

import nadiendev.utilitiesextras.tweaks.client.PortalInteractionClient;
import nadiendev.utilitiesextras.tweaks.client.PortalViewClient;
import nadiendev.utilitiesextras.tweaks.client.TweaksClient;
import nadiendev.utilitiesextras.tweaks.portal.PortalDestinations;
import nadiendev.utilitiesextras.tweaks.portal.PortalInteractionServer;
import nadiendev.utilitiesextras.tweaks.portal.PortalMemory;
import nadiendev.utilitiesextras.tweaks.portal.PortalNetwork;
import nadiendev.utilitiesextras.tweaks.portal.PortalViewTracker;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

public final class TweaksModule {

    private TweaksModule() {
    }

    public static void init(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, TweaksConfig.SPEC, "utilitiesextras/tweaks-server.toml");
        container.registerConfig(ModConfig.Type.COMMON, TweaksCommonConfig.SPEC, "utilitiesextras/tweaks-common.toml");
        modBus.addListener(TweaksReload::onConfigReload);

        modBus.addListener(PortalNetwork::register);
        PortalMemory.register(NeoForge.EVENT_BUS);
        PortalInteractionServer.register(NeoForge.EVENT_BUS);
        NeoForge.EVENT_BUS.addListener(PortalDestinations::onPlayerTick);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> PortalNetwork.clearCache());
        PortalViewTracker.register(NeoForge.EVENT_BUS);
        GameplayTweaks.register(NeoForge.EVENT_BUS);
        DimensionLock.register(NeoForge.EVENT_BUS);
        BoneMealTweaks.register(NeoForge.EVENT_BUS);
        RandomTeleport.register(NeoForge.EVENT_BUS);
        ClaimsCommand.register(NeoForge.EVENT_BUS);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            container.registerConfig(ModConfig.Type.CLIENT, TweaksClientConfig.SPEC, "utilitiesextras/tweaks-client.toml");
            TweaksClient.register(NeoForge.EVENT_BUS);
            PortalViewClient.register(modBus, NeoForge.EVENT_BUS);
            // Después de la vista: el contorno se dibuja encima de ella
            PortalInteractionClient.register(NeoForge.EVENT_BUS);
        }
    }
}
