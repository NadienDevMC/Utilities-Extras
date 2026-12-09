package nadiendev.utilitiesextras.mixin.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.portal.PortalShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PortalShape.class)
public interface PortalShapeAccessor {

    @Accessor("axis")
    Direction.Axis utilitiesextras$axis();

    @Accessor("rightDir")
    Direction utilitiesextras$rightDir();

    @Accessor("bottomLeft")
    BlockPos utilitiesextras$bottomLeft();

    @Accessor("width")
    int utilitiesextras$width();

    @Accessor("height")
    int utilitiesextras$height();
}
