package nadiendev.utilitiesextras.world.structure;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Landmark grid of the Twilight Forest, reached without a compile dependency. */
public final class TwilightLandmarks {

    private static final MethodHandle NEAREST_CENTER = find();

    private TwilightLandmarks() {
    }

    private static MethodHandle find() {
        try {
            Class<?> type = Class.forName("twilightforest.util.landmarks.LegacyLandmarkPlacements");
            return MethodHandles.publicLookup().findStatic(type, "getNearestCenterXZ",
                    MethodType.methodType(BlockPos.class, int.class, int.class));
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    public static boolean isNearLandmark(BoundingBox box, int margin) {
        if (NEAREST_CENTER == null || margin <= 0) {
            return false;
        }
        BlockPos middle = box.getCenter();
        return isNear(box, margin, middle.getX(), middle.getZ())
                || isNear(box, margin, box.minX(), box.minZ())
                || isNear(box, margin, box.minX(), box.maxZ())
                || isNear(box, margin, box.maxX(), box.minZ())
                || isNear(box, margin, box.maxX(), box.maxZ());
    }

    private static boolean isNear(BoundingBox box, int margin, int x, int z) {
        try {
            BlockPos center = (BlockPos) NEAREST_CENTER.invokeExact(
                    SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z));
            int dx = Math.max(0, Math.max(box.minX() - center.getX(), center.getX() - box.maxX()));
            int dz = Math.max(0, Math.max(box.minZ() - center.getZ(), center.getZ() - box.maxZ()));
            return Math.max(dx, dz) < margin;
        } catch (Throwable e) {
            throw new IllegalStateException("Could not read the Twilight Forest landmark grid", e);
        }
    }
}
