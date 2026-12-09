package nadiendev.utilitiesextras.extras.indexer;

import nadiendev.utilitiesextras.extras.ExtrasConfig;
import nadiendev.utilitiesextras.registry.ExtrasComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

/** Lógica del mando, común al nuestro y al de Excessive Utilities. */
public final class IndexerRemote {

    private IndexerRemote() {
    }

    public static void link(ItemStack stack, Level level, BlockPos pos, Player player) {
        if (!level.isClientSide) {
            stack.set(ExtrasComponents.INDEXER_LINK.get(), GlobalPos.of(level.dimension(), pos.immutable()));
            player.displayClientMessage(Component.translatable("message.utilitiesextras.indexer_linked"), true);
        }
    }

    public static InteractionResult open(ItemStack stack, Level level, Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        GlobalPos link = stack.get(ExtrasComponents.INDEXER_LINK.get());
        ServerLevel target = link == null ? null : serverPlayer.server.getLevel(link.dimension());
        // Nunca se cargan chunks: el indexador tiene que estar cargado.
        if (target == null || !target.isLoaded(link.pos())
                || !target.getBlockState(link.pos()).is(IndexerNetwork.INDEXERS)
                || target != level && !ExtrasConfig.INDEXER_CROSS_DIMENSION.get()) {
            player.displayClientMessage(Component.translatable("message.utilitiesextras.indexer_unreachable"), true);
            return InteractionResult.FAIL;
        }
        IndexerMenu.open(serverPlayer, link, true);
        return InteractionResult.CONSUME;
    }

    public static void tooltip(ItemStack stack, List<Component> tooltip) {
        GlobalPos link = stack.get(ExtrasComponents.INDEXER_LINK.get());
        if (link != null) {
            tooltip.add(Component.literal(link.pos().toShortString() + " (" + link.dimension().location() + ")")
                    .withStyle(ChatFormatting.AQUA));
        }
    }
}
