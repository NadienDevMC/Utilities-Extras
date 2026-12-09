package nadiendev.utilitiesextras.extras.indexer;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/** Pedido en curso: cuántos faltan y cuánto queda para que llegue el siguiente. */
public record IndexerOrder(ItemStack stack, int remaining, int countdown, int total) {

    public static final StreamCodec<RegistryFriendlyByteBuf, IndexerOrder> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, IndexerOrder::stack,
            ByteBufCodecs.VAR_INT, IndexerOrder::remaining,
            ByteBufCodecs.VAR_INT, IndexerOrder::countdown,
            ByteBufCodecs.VAR_INT, IndexerOrder::total,
            IndexerOrder::new);
}
