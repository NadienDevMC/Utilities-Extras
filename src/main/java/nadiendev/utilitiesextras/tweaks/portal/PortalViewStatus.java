package nadiendev.utilitiesextras.tweaks.portal;

import io.netty.buffer.ByteBuf;
import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Respuesta corta a una petición: la foto que ya tiene el cliente sigue valiendo, o el portal no lleva a ningún sitio.
 *
 * @param state {@link #UNCHANGED} o {@link #CLOSED}
 * @param time  hora del día del destino, que cambia aunque los bloques no
 */
public record PortalViewStatus(BlockPos portal, int state, float time) implements CustomPacketPayload {

    public static final int UNCHANGED = 0;
    public static final int CLOSED = 1;

    public static final Type<PortalViewStatus> TYPE = new Type<>(UtilitiesExtras.id("portal_view_status"));
    public static final StreamCodec<ByteBuf, PortalViewStatus> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, PortalViewStatus::portal,
            ByteBufCodecs.VAR_INT, PortalViewStatus::state,
            ByteBufCodecs.FLOAT, PortalViewStatus::time,
            PortalViewStatus::new);

    @Override
    public Type<PortalViewStatus> type() {
        return TYPE;
    }
}
