package nadiendev.utilitiesextras.tweaks.portal;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Cambios sueltos de la foto de un portal: por cada celda, su índice, el id global del estado de bloque y la luz.
 *
 * @param resync si es true no trae cambios: hay demasiados y el cliente debe pedir la foto entera
 */
public record PortalViewDelta(BlockPos portal, boolean resync, int[] cells, int[] states, byte[] light)
        implements CustomPacketPayload {

    /** Máximo de celdas por paquete (también protege la lectura). */
    public static final int MAX_CELLS = 1024;

    public static final Type<PortalViewDelta> TYPE = new Type<>(UtilitiesExtras.id("portal_view_delta"));
    public static final StreamCodec<FriendlyByteBuf, PortalViewDelta> CODEC =
            StreamCodec.of(PortalViewDelta::write, PortalViewDelta::read);

    private static void write(FriendlyByteBuf buffer, PortalViewDelta delta) {
        buffer.writeBlockPos(delta.portal);
        buffer.writeBoolean(delta.resync);
        buffer.writeVarInt(delta.cells.length);
        for (int i = 0; i < delta.cells.length; i++) {
            buffer.writeVarInt(delta.cells[i]);
            buffer.writeVarInt(delta.states[i]);
            buffer.writeByte(delta.light[i]);
        }
    }

    private static PortalViewDelta read(FriendlyByteBuf buffer) {
        BlockPos portal = buffer.readBlockPos();
        boolean resync = buffer.readBoolean();
        int count = buffer.readVarInt();
        if (count < 0 || count > MAX_CELLS) {
            throw new IllegalArgumentException("Too many cells in portal view delta: " + count);
        }
        int[] cells = new int[count];
        int[] states = new int[count];
        byte[] light = new byte[count];
        for (int i = 0; i < count; i++) {
            cells[i] = buffer.readVarInt();
            states[i] = buffer.readVarInt();
            light[i] = buffer.readByte();
        }
        return new PortalViewDelta(portal, resync, cells, states, light);
    }

    @Override
    public Type<PortalViewDelta> type() {
        return TYPE;
    }
}
