package nadiendev.utilitiesextras.tweaks.portal;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;

/**
 * Foto de los bloques del destino: una caja de {@code SIZE_X x SIZE_Y x SIZE_Z} alrededor de {@code anchor}.
 *
 * @param axis    eje del portal de destino (0 X, 1 Z), o -1 si se mira hacia {@code facing}
 * @param facing  dirección horizontal en datos 2D
 * @param effects id de los efectos de dimensión del destino (cielo y niebla)
 * @param time    hora del día del destino (0 a 1, como getTimeOfDay)
 * @param hash    huella de la foto (bloques, luz, orientación); nunca 0
 * @param palette ids de estado de bloque
 * @param blocks  índice en la paleta por posición (orden y, z, x)
 * @param light   luz ya combinada por posición
 */
public record PortalViewData(BlockPos portal, Vec3 anchor, int axis, int facing, ResourceLocation biome, boolean sky,
        ResourceLocation effects, float time, int hash, int[] palette, int[] blocks, byte[] light) implements CustomPacketPayload {

    public static final int RADIUS = 24;
    public static final int BELOW = 8;
    public static final int SIZE_X = RADIUS * 2 + 1;
    public static final int SIZE_Y = 32;
    public static final int SIZE_Z = RADIUS * 2 + 1;
    public static final int VOLUME = SIZE_X * SIZE_Y * SIZE_Z;

    public static final Type<PortalViewData> TYPE = new Type<>(UtilitiesExtras.id("portal_view_data"));
    public static final StreamCodec<FriendlyByteBuf, PortalViewData> CODEC =
            StreamCodec.of(PortalViewData::write, PortalViewData::read);

    public static BlockPos minCorner(Vec3 anchor) {
        return BlockPos.containing(anchor).offset(-RADIUS, -BELOW, -RADIUS);
    }

    private static void write(FriendlyByteBuf buffer, PortalViewData data) {
        buffer.writeBlockPos(data.portal);
        buffer.writeVec3(data.anchor);
        buffer.writeByte(data.axis);
        buffer.writeByte(data.facing);
        buffer.writeResourceLocation(data.biome);
        buffer.writeBoolean(data.sky);
        buffer.writeResourceLocation(data.effects);
        buffer.writeFloat(data.time);
        buffer.writeInt(data.hash);
        buffer.writeVarIntArray(data.palette);
        for (int index : data.blocks) {
            buffer.writeVarInt(index);
        }
        buffer.writeBytes(data.light);
    }

    private static PortalViewData read(FriendlyByteBuf buffer) {
        BlockPos portal = buffer.readBlockPos();
        Vec3 anchor = buffer.readVec3();
        int axis = buffer.readByte();
        int facing = buffer.readByte();
        ResourceLocation biome = buffer.readResourceLocation();
        boolean sky = buffer.readBoolean();
        ResourceLocation effects = buffer.readResourceLocation();
        float time = buffer.readFloat();
        int hash = buffer.readInt();
        int[] palette = buffer.readVarIntArray(VOLUME);
        int[] blocks = new int[VOLUME];
        for (int i = 0; i < VOLUME; i++) {
            blocks[i] = buffer.readVarInt();
        }
        byte[] light = new byte[VOLUME];
        buffer.readBytes(light);
        return new PortalViewData(portal, anchor, axis, facing, biome, sky, effects, time, hash, palette, blocks, light);
    }

    /** Aporte de una celda a la huella: se suma, así un cambio suelto se aplica sin recorrer toda la foto. */
    public static int cellHash(int index, int stateId, int light) {
        int h = index * 0x9E3779B1 ^ (stateId + 0x7F4A7C15) * 0x85EBCA6B ^ (light & 255) * 0xC2B2AE35;
        h ^= h >>> 15;
        h *= 0x2C1B3C6D;
        h ^= h >>> 12;
        return h;
    }

    /** Huella a partir de la suma de las celdas y la orientación; nunca 0. */
    public static int finishHash(int cells, int axis, int facing) {
        int hash = cells + axis * 7 + facing;
        return hash == 0 ? 1 : hash;
    }

    /** Id global del estado de la celda. */
    public int stateAt(int index) {
        return palette[blocks[index]];
    }

    /**
     * Aplica cambios sobre los arrays de esta foto (se modifican en su sitio) y devuelve la foto con la huella al día.
     * La paleta crece si llega un estado nuevo.
     */
    public PortalViewData applied(PortalViewDelta delta) {
        int[] newPalette = palette;
        int sum = hash - axis * 7 - facing;
        for (int i = 0; i < delta.cells().length; i++) {
            int cell = delta.cells()[i];
            if (cell < 0 || cell >= VOLUME) {
                continue;
            }
            int state = delta.states()[i];
            int newLight = delta.light()[i];
            sum -= cellHash(cell, newPalette[blocks[cell]], light[cell]);
            int entry = -1;
            for (int p = 0; p < newPalette.length; p++) {
                if (newPalette[p] == state) {
                    entry = p;
                    break;
                }
            }
            if (entry < 0) {
                newPalette = Arrays.copyOf(newPalette, newPalette.length + 1);
                newPalette[newPalette.length - 1] = state;
                entry = newPalette.length - 1;
            }
            blocks[cell] = entry;
            light[cell] = (byte) newLight;
            sum += cellHash(cell, state, newLight);
        }
        return new PortalViewData(portal, anchor, axis, facing, biome, sky, effects, time,
                finishHash(sum, axis, facing), newPalette, blocks, light);
    }

    /** Posición de {@code pos} en {@code blocks} y {@code light}, o -1 si queda fuera de la foto. */
    public int index(BlockPos pos) {
        BlockPos min = minCorner(anchor);
        int x = pos.getX() - min.getX();
        int y = pos.getY() - min.getY();
        int z = pos.getZ() - min.getZ();
        if (x < 0 || y < 0 || z < 0 || x >= SIZE_X || y >= SIZE_Y || z >= SIZE_Z) {
            return -1;
        }
        return (y * SIZE_Z + z) * SIZE_X + x;
    }

    /** La misma foto pedida desde otro portal de origen. */
    public PortalViewData forPortal(BlockPos other) {
        return new PortalViewData(other, anchor, axis, facing, biome, sky, effects, time, hash, palette, blocks, light);
    }

    @Override
    public Type<PortalViewData> type() {
        return TYPE;
    }
}
