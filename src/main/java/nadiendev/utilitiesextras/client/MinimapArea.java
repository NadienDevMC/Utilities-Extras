package nadiendev.utilitiesextras.client;

import dev.ftb.mods.ftbchunks.FTBChunksWorldConfig;
import dev.ftb.mods.ftbchunks.client.FTBChunksClientConfig;
import dev.ftb.mods.ftbchunks.client.MinimapPosition;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.ModList;

/** Hueco que ocupa el minimapa de FTB Chunks arriba a la derecha. */
final class MinimapArea {

    private static final int MARGIN = 4;

    private MinimapArea() {
    }

    /** Borde derecho libre arriba: el de la pantalla, o justo antes del minimapa si está en esa esquina. */
    static int rightEdge(int screenWidth) {
        return ModList.get().isLoaded("ftbchunks") ? Ftb.rightEdge(screenWidth) : screenWidth;
    }

    /** Clase aparte para no cargar FTB Chunks cuando no está instalado. */
    private static final class Ftb {

        static int rightEdge(int screenWidth) {
            Minecraft mc = Minecraft.getInstance();
            MinimapPosition position = FTBChunksClientConfig.MINIMAP_POSITION.get();
            if (position != MinimapPosition.TOP_RIGHT || !FTBChunksClientConfig.MINIMAP_ENABLED.get()
                    || FTBChunksClientConfig.MINIMAP_VISIBILITY.get() == 0
                    || mc.player == null || !FTBChunksWorldConfig.shouldShowMinimap(mc.player)) {
                return screenWidth;
            }
            // Mismas cuentas que FTB Chunks al dibujar el mapa.
            double scale = FTBChunksClientConfig.MINIMAP_SCALE.get();
            int size = FTBChunksClientConfig.MINIMAP_PROPORTIONAL.get()
                    ? (int) (screenWidth / 10.0 * scale)
                    : (int) (64 * scale * 4 / mc.getWindow().getGuiScale());
            int left = position.getX(screenWidth, size);
            if (FTBChunksClientConfig.MINIMAP_POSITION_OFFSET_CONDITION.get().test(position)) {
                left -= FTBChunksClientConfig.MINIMAP_OFFSET_X.get();
            }
            return Math.min(screenWidth, left - MARGIN);
        }
    }
}
