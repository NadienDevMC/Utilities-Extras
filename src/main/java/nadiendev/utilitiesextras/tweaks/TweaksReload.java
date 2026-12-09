package nadiendev.utilitiesextras.tweaks;

import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;

/** Aplica en caliente lo que no se lee en cada uso cuando se recarga la config del servidor. */
final class TweaksReload {

    private static final Logger LOGGER = LogUtils.getLogger();

    private TweaksReload() {
    }

    static void onConfigReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() != TweaksConfig.SPEC) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        server.execute(() -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                server.getCommands().sendCommands(player);
            }
            if (ModList.get().isLoaded("ae2")) {
                repathAeGrids();
            }
        });
    }

    /** Lo mismo que hace el comando de modo de canales de AE2; por reflexión porque AE2 no está al compilar. */
    private static void repathAeGrids() {
        try {
            Class<?> handlerClass = Class.forName("appeng.hooks.ticking.TickHandler");
            Object handler = handlerClass.getMethod("instance").invoke(null);
            Iterable<?> grids = (Iterable<?>) handlerClass.getMethod("getGridList").invoke(handler);
            Class<?> pathing = Class.forName("appeng.api.networking.pathing.IPathingService");
            Class<?> gridClass = Class.forName("appeng.me.Grid");
            for (Object grid : grids) {
                pathing.getMethod("repath").invoke(gridClass.getMethod("getPathingService").invoke(grid));
            }
        } catch (ReflectiveOperationException e) {
            LOGGER.warn("Could not recalculate AE2 channels after config reload", e);
        }
    }
}
