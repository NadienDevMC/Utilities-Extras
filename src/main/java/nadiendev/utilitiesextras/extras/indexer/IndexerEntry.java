package nadiendev.utilitiesextras.extras.indexer;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/** Un tipo de ítem de la red y cuántos hay en total. */
public record IndexerEntry(ItemStack stack, long count) {

    public static final StreamCodec<RegistryFriendlyByteBuf, IndexerEntry> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, IndexerEntry::stack,
            ByteBufCodecs.VAR_LONG, IndexerEntry::count,
            IndexerEntry::new);
}
