package nadiendev.utilitiesextras.world;

import nadiendev.utilitiesextras.registry.WorldBlockEntities;
import nadiendev.utilitiesextras.registry.WorldBlocks;
import nadiendev.utilitiesextras.world.compat.LootrSupport;
import nadiendev.utilitiesextras.world.compat.LootrSupportConfig;
import nadiendev.utilitiesextras.world.ore.TwilightOres;
import nadiendev.utilitiesextras.world.portal.EndFramePortalActivation;
import nadiendev.utilitiesextras.world.structure.StructureRules;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public final class WorldModule {

    private WorldModule() {
    }

    public static void init(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, WorldServerConfig.SPEC, "utilitiesextras/world-server.toml");
        container.registerConfig(ModConfig.Type.COMMON, WorldCommonConfig.SPEC, "utilitiesextras/world-common.toml");
        container.registerConfig(ModConfig.Type.SERVER, UEStructureConfig.SPEC, "utilitiesextras/structures-server.toml");
        container.registerConfig(ModConfig.Type.SERVER, TwilightOreConfig.SPEC, "utilitiesextras/twilight-ores-server.toml");
        container.registerConfig(ModConfig.Type.SERVER, LootrSupportConfig.SPEC, "utilitiesextras/lootr-server.toml");
        LootrSupport.init();
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> TwilightOres.invalidate());
        WorldCondition.register(modBus);
        WorldBlocks.register(modBus);
        WorldBlockEntities.register(modBus);
        modBus.addListener(WorldModule::onConfigReload);
        NeoForge.EVENT_BUS.addListener(EndFramePortalActivation::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(BedSleeping::onCanSleep);
        NeoForge.EVENT_BUS.addListener(WitherEscape::onTick);
        NeoForge.EVENT_BUS.addListener(EndCreditsReturn::onRespawnPosition);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> StructureRules.clear());
    }

    private static void onConfigReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == TwilightOreConfig.SPEC) {
            TwilightOres.invalidate();
        }
        if (event.getConfig().getSpec() != WorldServerConfig.SPEC
                && event.getConfig().getSpec() != UEStructureConfig.SPEC) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            server.execute(() -> StructureRules.refresh(server));
        }
    }
}
