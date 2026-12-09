package nadiendev.utilitiesextras.extras.indexer;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Cliente a servidor: ingredientes de una receta, cada uno con las opciones que valen. Si es de crafteo
 * son las 9 casillas de la rejilla.
 */
public record IndexerRecipePayload(int containerId, List<List<ItemStack>> slots, boolean crafting, boolean max)
        implements CustomPacketPayload {

    public static final Type<IndexerRecipePayload> TYPE = new Type<>(UtilitiesExtras.id("indexer_recipe"));

    public static final StreamCodec<RegistryFriendlyByteBuf, IndexerRecipePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, IndexerRecipePayload::containerId,
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list(64)).apply(ByteBufCodecs.list(64)),
            IndexerRecipePayload::slots,
            ByteBufCodecs.BOOL, IndexerRecipePayload::crafting,
            ByteBufCodecs.BOOL, IndexerRecipePayload::max,
            IndexerRecipePayload::new);

    @Override
    public Type<IndexerRecipePayload> type() {
        return TYPE;
    }
}
