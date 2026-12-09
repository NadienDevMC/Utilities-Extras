package nadiendev.utilitiesextras.extras.indexer;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/** Servidor a cliente: contenido de la red (la búsqueda se hace en el cliente, en su idioma). */
public record IndexerContentsPayload(int containerId, int inventories, List<IndexerEntry> entries)
        implements CustomPacketPayload {

    public static final Type<IndexerContentsPayload> TYPE = new Type<>(UtilitiesExtras.id("indexer_contents"));

    public static final StreamCodec<RegistryFriendlyByteBuf, IndexerContentsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, IndexerContentsPayload::containerId,
            ByteBufCodecs.VAR_INT, IndexerContentsPayload::inventories,
            IndexerEntry.STREAM_CODEC.apply(ByteBufCodecs.list()), IndexerContentsPayload::entries,
            IndexerContentsPayload::new);

    @Override
    public Type<IndexerContentsPayload> type() {
        return TYPE;
    }
}
