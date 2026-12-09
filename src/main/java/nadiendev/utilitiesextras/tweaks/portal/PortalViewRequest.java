package nadiendev.utilitiesextras.tweaks.portal;

import io.netty.buffer.ByteBuf;
import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** El cliente pide ver lo que hay al otro lado del portal que empieza en {@code portal}. */
public record PortalViewRequest(BlockPos portal) implements CustomPacketPayload {

    public static final Type<PortalViewRequest> TYPE = new Type<>(UtilitiesExtras.id("portal_view_request"));
    public static final StreamCodec<ByteBuf, PortalViewRequest> CODEC =
            BlockPos.STREAM_CODEC.map(PortalViewRequest::new, PortalViewRequest::portal);

    @Override
    public Type<PortalViewRequest> type() {
        return TYPE;
    }
}
