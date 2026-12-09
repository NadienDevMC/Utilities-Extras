package nadiendev.utilitiesextras.extras.indexer;

import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

public final class IndexerPayloads {

    private IndexerPayloads() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("3");
        registrar.playToClient(IndexerContentsPayload.TYPE, IndexerContentsPayload.STREAM_CODEC, (payload, context) -> {
            IndexerMenu menu = open(context.player(), payload.containerId());
            if (menu != null) {
                menu.setContents(payload.inventories(), payload.entries());
            }
        });
        registrar.playToClient(IndexerOrdersPayload.TYPE, IndexerOrdersPayload.STREAM_CODEC, (payload, context) -> {
            IndexerMenu menu = open(context.player(), payload.containerId());
            if (menu != null) {
                menu.setOrders(payload.orders());
            }
        });
        registrar.playToServer(IndexerRequestPayload.TYPE, IndexerRequestPayload.STREAM_CODEC, (payload, context) -> {
            IndexerMenu menu = open(context.player(), payload.containerId());
            if (menu != null && menu.stillValid(context.player())) {
                menu.order(payload.wanted(), payload.wholeStack());
            }
        });
        registrar.playToServer(IndexerRecipePayload.TYPE, IndexerRecipePayload.STREAM_CODEC, (payload, context) -> {
            IndexerMenu menu = open(context.player(), payload.containerId());
            if (menu != null && menu.stillValid(context.player())) {
                menu.transferRecipe(context.player(), payload.slots(), payload.crafting(), payload.max());
            }
        });
    }

    private static @Nullable IndexerMenu open(Player player, int containerId) {
        return player.containerMenu instanceof IndexerMenu menu && menu.containerId == containerId ? menu : null;
    }
}
