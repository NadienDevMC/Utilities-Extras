package nadiendev.utilitiesextras.tweaks.portal;

import io.netty.buffer.ByteBuf;
import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * El cliente pide ver lo que hay al otro lado del portal que empieza en {@code portal}.
 *
 * @param hash  huella de la foto que ya tiene (0 si no tiene ninguna): si no ha cambiado solo se contesta con un aviso
 * @param flags qué extras quiere, ver {@link #ENTITIES} y {@link #BLOCK_ENTITIES}
 */
public record PortalViewRequest(BlockPos portal, int hash, int flags) implements CustomPacketPayload {

    /** Quiere las entidades cercanas al destino. */
    public static final int ENTITIES = 1;
    /** Quiere los bloques con entidad (carteles, cofres...) que corresponden a su foto. */
    public static final int BLOCK_ENTITIES = 2;
    /** Quiere recibir los cambios de bloques del destino al momento ({@link PortalViewDelta}). */
    public static final int LIVE = 4;

    public static final Type<PortalViewRequest> TYPE = new Type<>(UtilitiesExtras.id("portal_view_request"));
    public static final StreamCodec<ByteBuf, PortalViewRequest> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, PortalViewRequest::portal,
            ByteBufCodecs.INT, PortalViewRequest::hash,
            ByteBufCodecs.VAR_INT, PortalViewRequest::flags,
            PortalViewRequest::new);

    @Override
    public Type<PortalViewRequest> type() {
        return TYPE;
    }
}
