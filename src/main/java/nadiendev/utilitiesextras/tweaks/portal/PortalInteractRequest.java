package nadiendev.utilitiesextras.tweaks.portal;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

/**
 * El jugador actúa sobre un bloque que ve a través del portal que empieza en {@code portal}.
 * {@code target}, {@code face} y {@code hit} están en coordenadas de la dimensión de DESTINO
 * (las del bloque real al otro lado, no las de la vista girada del cliente).
 *
 * @param action   {@link #START_DESTROY}, {@link #ABORT_DESTROY}, {@link #STOP_DESTROY} o {@link #USE_ITEM_ON}
 * @param hand     mano con la que se usa el ítem (solo {@link #USE_ITEM_ON})
 * @param inside   la mira cae dentro del bloque (como en BlockHitResult)
 * @param sequence número de secuencia del cliente, como en los paquetes de vanilla
 */
public record PortalInteractRequest(BlockPos portal, int action, BlockPos target, Direction face, InteractionHand hand,
        Vec3 hit, boolean inside, int sequence) implements CustomPacketPayload {

    /** Empieza a romper (o rompe del tirón en creativo). */
    public static final int START_DESTROY = 0;
    /** Deja de romper antes de terminar. */
    public static final int ABORT_DESTROY = 1;
    /** Cree que ya terminó de romper; el servidor lo comprueba. */
    public static final int STOP_DESTROY = 2;
    /** Clic derecho: colocar un bloque o usar el bloque/ítem. */
    public static final int USE_ITEM_ON = 3;

    public static final Type<PortalInteractRequest> TYPE = new Type<>(UtilitiesExtras.id("portal_interact_request"));
    public static final StreamCodec<FriendlyByteBuf, PortalInteractRequest> CODEC =
            StreamCodec.of(PortalInteractRequest::write, PortalInteractRequest::read);

    private static void write(FriendlyByteBuf buffer, PortalInteractRequest request) {
        buffer.writeBlockPos(request.portal);
        buffer.writeVarInt(request.action);
        buffer.writeBlockPos(request.target);
        buffer.writeEnum(request.face);
        buffer.writeEnum(request.hand);
        buffer.writeVec3(request.hit);
        buffer.writeBoolean(request.inside);
        buffer.writeVarInt(request.sequence);
    }

    private static PortalInteractRequest read(FriendlyByteBuf buffer) {
        return new PortalInteractRequest(buffer.readBlockPos(), buffer.readVarInt(), buffer.readBlockPos(),
                buffer.readEnum(Direction.class), buffer.readEnum(InteractionHand.class), buffer.readVec3(),
                buffer.readBoolean(), buffer.readVarInt());
    }

    @Override
    public Type<PortalInteractRequest> type() {
        return TYPE;
    }
}
