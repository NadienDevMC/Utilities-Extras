package nadiendev.utilitiesextras.extras.indexer;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

/** Cliente a servidor: pedir un ítem (o un montón con mayúsculas). */
public record IndexerRequestPayload(int containerId, ItemStack wanted, boolean wholeStack) implements CustomPacketPayload {

    public static final Type<IndexerRequestPayload> TYPE = new Type<>(UtilitiesExtras.id("indexer_request"));

    public static final StreamCodec<RegistryFriendlyByteBuf, IndexerRequestPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, IndexerRequestPayload::containerId,
            ItemStack.STREAM_CODEC, IndexerRequestPayload::wanted,
            ByteBufCodecs.BOOL, IndexerRequestPayload::wholeStack,
            IndexerRequestPayload::new);

    @Override
    public Type<IndexerRequestPayload> type() {
        return TYPE;
    }
}
