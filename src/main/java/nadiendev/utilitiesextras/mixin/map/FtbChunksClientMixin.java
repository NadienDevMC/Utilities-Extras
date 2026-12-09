package nadiendev.utilitiesextras.mixin.map;

import com.mojang.blaze3d.platform.NativeImage;
import dev.ftb.mods.ftbchunks.client.map.MapRegion;
import nadiendev.utilitiesextras.map.client.CaveMap;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Minimap image and entity icons while the cave layer is shown. */
@Pseudo
@Mixin(targets = "dev.ftb.mods.ftbchunks.client.FTBChunksClient", remap = false)
public abstract class FtbChunksClientMixin {

    @Redirect(method = "updateMinimapIfNeeded", remap = false, at = @At(value = "INVOKE",
            target = "Ldev/ftb/mods/ftbchunks/client/map/MapRegion;getRenderedMapImage()Lcom/mojang/blaze3d/platform/NativeImage;"))
    private NativeImage utilitiesextras$caveImage(MapRegion region) {
        NativeImage cave = CaveMap.image(region);
        return cave != null ? cave : region.getRenderedMapImage();
    }

    /** FTB's "only surface entities" would hide everything in a cave; treat it like a ceiling dimension. */
    @Redirect(method = "mapIcons", remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/dimension/DimensionType;hasCeiling()Z"))
    private boolean utilitiesextras$caveEntities(DimensionType type) {
        return CaveMap.isActive() || type.hasCeiling();
    }
}
