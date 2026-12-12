package nadiendev.utilitiesextras.tweaks.portal;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidades y bloques con entidad del destino, para dibujarlos junto a la foto.
 *
 * @param dataHash     huella de la foto a la que pertenecen los bloques con entidad
 * @param hasBlocks    false si en este envío no van los bloques con entidad (el cliente conserva los que tiene)
 */
public record PortalViewExtras(BlockPos portal, int dataHash, boolean hasBlocks, List<Ghost> entities,
        List<BlockGhost> blocks) implements CustomPacketPayload {

    public static final int MAX_ENTITIES = 24;
    public static final int MAX_BLOCKS = 48;

    /** Una entidad: tipo, sitio, giros y los datos que cambian su aspecto (equipo, tamaño, variante...). */
    public record Ghost(int id, int type, Vec3 pos, float yaw, float pitch, float head, CompoundTag tag) {
    }

    public record BlockGhost(BlockPos pos, int type, CompoundTag tag) {
    }

    public static final Type<PortalViewExtras> TYPE = new Type<>(UtilitiesExtras.id("portal_view_extras"));
    public static final StreamCodec<FriendlyByteBuf, PortalViewExtras> CODEC =
            StreamCodec.of(PortalViewExtras::write, PortalViewExtras::read);

    private static void write(FriendlyByteBuf buffer, PortalViewExtras extras) {
        buffer.writeBlockPos(extras.portal);
        buffer.writeInt(extras.dataHash);
        buffer.writeBoolean(extras.hasBlocks);
        buffer.writeVarInt(extras.entities.size());
        for (Ghost ghost : extras.entities) {
            buffer.writeVarInt(ghost.id);
            buffer.writeVarInt(ghost.type);
            buffer.writeVec3(ghost.pos);
            buffer.writeFloat(ghost.yaw);
            buffer.writeFloat(ghost.pitch);
            buffer.writeFloat(ghost.head);
            buffer.writeNbt(ghost.tag);
        }
        buffer.writeVarInt(extras.blocks.size());
        for (BlockGhost ghost : extras.blocks) {
            buffer.writeBlockPos(ghost.pos);
            buffer.writeVarInt(ghost.type);
            buffer.writeNbt(ghost.tag);
        }
    }

    private static PortalViewExtras read(FriendlyByteBuf buffer) {
        BlockPos portal = buffer.readBlockPos();
        int dataHash = buffer.readInt();
        boolean hasBlocks = buffer.readBoolean();
        int entityCount = Math.min(buffer.readVarInt(), MAX_ENTITIES);
        List<Ghost> entities = new ArrayList<>();
        for (int i = 0; i < entityCount; i++) {
            int id = buffer.readVarInt();
            int type = buffer.readVarInt();
            Vec3 pos = buffer.readVec3();
            float yaw = buffer.readFloat();
            float pitch = buffer.readFloat();
            float head = buffer.readFloat();
            CompoundTag tag = buffer.readNbt();
            entities.add(new Ghost(id, type, pos, yaw, pitch, head, tag == null ? new CompoundTag() : tag));
        }
        int blockCount = Math.min(buffer.readVarInt(), MAX_BLOCKS);
        List<BlockGhost> blocks = new ArrayList<>();
        for (int i = 0; i < blockCount; i++) {
            BlockPos pos = buffer.readBlockPos();
            int type = buffer.readVarInt();
            CompoundTag tag = buffer.readNbt();
            blocks.add(new BlockGhost(pos, type, tag == null ? new CompoundTag() : tag));
        }
        return new PortalViewExtras(portal, dataHash, hasBlocks, entities, blocks);
    }

    @Override
    public Type<PortalViewExtras> type() {
        return TYPE;
    }
}
