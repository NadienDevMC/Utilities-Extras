package nadiendev.utilitiesextras.world;

import nadiendev.utilitiesextras.world.portal.PortalLinks;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerRespawnPositionEvent;

/** La primera salida del End pasa por los créditos y reaparece: también ahí se vuelve al portal. */
public final class EndCreditsReturn {

    private EndCreditsReturn() {
    }

    public static void onRespawnPosition(PlayerRespawnPositionEvent event) {
        if (event.isFromEndFight() && event.getEntity() instanceof ServerPlayer player
                && WorldServerConfig.enabled(WorldServerConfig.END_PORTAL_LINK_FIX)) {
            PortalLinks.endReturnOrStronghold(player).ifPresent(event::setDimensionTransition);
        }
    }
}
