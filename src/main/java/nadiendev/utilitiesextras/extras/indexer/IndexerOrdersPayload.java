package nadiendev.utilitiesextras.extras.indexer;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/** Servidor a cliente: pedidos en curso, para dibujar el reloj sobre cada ítem. */
public record IndexerOrdersPayload(int containerId, List<IndexerOrder> orders) implements CustomPacketPayload {

    public static final Type<IndexerOrdersPayload> TYPE = new Type<>(UtilitiesExtras.id("indexer_orders"));

    public static final StreamCodec<RegistryFriendlyByteBuf, IndexerOrdersPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, IndexerOrdersPayload::containerId,
            IndexerOrder.STREAM_CODEC.apply(ByteBufCodecs.list()), IndexerOrdersPayload::orders,
            IndexerOrdersPayload::new);

    @Override
    public Type<IndexerOrdersPayload> type() {
        return TYPE;
    }
}
