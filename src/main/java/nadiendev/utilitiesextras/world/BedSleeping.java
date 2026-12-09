package nadiendev.utilitiesextras.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;

/** Permite dormir en las dimensiones "no naturales", como el Nether y el End. */
public final class BedSleeping {

    private BedSleeping() {
    }

    public static void onCanSleep(CanPlayerSleepEvent event) {
        if (event.getProblem() != Player.BedSleepingProblem.NOT_POSSIBLE_HERE
                || !WorldServerConfig.enabled(WorldServerConfig.BEDS_IN_ALL_DIMENSIONS)) {
            return;
        }
        // Al rechazar por la dimensión, vanilla no llega a mirar los monstruos.
        event.setProblem(monstersNearby(event.getEntity(), event.getPos())
                ? Player.BedSleepingProblem.NOT_SAFE : null);
    }

    private static boolean monstersNearby(ServerPlayer player, BlockPos bed) {
        if (player.isCreative()) {
            return false;
        }
        Vec3 center = Vec3.atBottomCenterOf(bed);
        AABB area = new AABB(center.x() - 8, center.y() - 5, center.z() - 8,
                center.x() + 8, center.y() + 5, center.z() + 8);
        return !player.level().getEntitiesOfClass(Monster.class, area,
                monster -> monster.isPreventingPlayerRest(player)).isEmpty();
    }
}
