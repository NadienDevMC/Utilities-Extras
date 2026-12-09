package nadiendev.utilitiesextras.tweaks.portal;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/**
 * Foto de los bloques del destino: una caja de {@code SIZE_X x SIZE_Y x SIZE_Z} alrededor de {@code anchor}.
 *
 * @param axis    eje del portal de destino (0 X, 1 Z), o -1 si se mira hacia {@code facing}
 * @param facing  dirección horizontal en datos 2D
 * @param palette ids de estado de bloque
 * @param blocks  índice en la paleta por posición (orden y, z, x)
 * @param light   luz ya combinada por posición
 */
public record PortalViewData(BlockPos portal, Vec3 anchor, int axis, int facing, ResourceLocation biome, boolean sky,
        int[] palette, int[] blocks, byte[] light) implements CustomPacketPayload {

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
        int[] palette = buffer.readVarIntArray(VOLUME);
        int[] blocks = new int[VOLUME];
        for (int i = 0; i < VOLUME; i++) {
            blocks[i] = buffer.readVarInt();
        }
        byte[] light = new byte[VOLUME];
        buffer.readBytes(light);
        return new PortalViewData(portal, anchor, axis, facing, biome, sky, palette, blocks, light);
    }

    @Override
    public Type<PortalViewData> type() {
        return TYPE;
    }
}
