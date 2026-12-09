package nadiendev.utilitiesextras.mixin.map;

import dev.ftb.mods.ftbchunks.client.map.MapRegion;
import nadiendev.utilitiesextras.map.client.CaveMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Large map: show the cave layer instead of the surface. */
@Pseudo
@Mixin(targets = "dev.ftb.mods.ftbchunks.client.gui.MapTileWidget", remap = false)
public abstract class MapTileWidgetMixin {

    @Redirect(method = "draw", remap = false, at = @At(value = "INVOKE",
            target = "Ldev/ftb/mods/ftbchunks/client/map/MapRegion;getRenderedMapImageTextureId()I"))
    private int utilitiesextras$caveTexture(MapRegion region) {
        int cave = CaveMap.texture(region);
        return cave != -1 ? cave : region.getRenderedMapImageTextureId();
    }

    @Redirect(method = "draw", remap = false, at = @At(value = "INVOKE",
            target = "Ldev/ftb/mods/ftbchunks/client/map/MapRegion;isMapImageLoaded()Z"))
    private boolean utilitiesextras$caveLoaded(MapRegion region) {
        return CaveMap.image(region) != null || region.isMapImageLoaded();
    }
}
