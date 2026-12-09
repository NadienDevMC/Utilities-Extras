package nadiendev.utilitiesextras.extras.indexer;

import nadiendev.utilitiesextras.extras.ExtrasFeature;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.ArrayList;
import java.util.List;

/** Da función al indexador y al mando de Excessive Utilities, por encima de sus bloques y objetos. */
public final class IndexerCompat {

    public static final String EXCESSIVE = "excessive_utilities";
    public static final ResourceLocation BLOCK_ID = ResourceLocation.fromNamespaceAndPath(EXCESSIVE, "indexer");
    public static final ResourceLocation REMOTE_ID =
            ResourceLocation.fromNamespaceAndPath(EXCESSIVE, "indexer_remote");

    private IndexerCompat() {
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        List<Block> blocks = new ArrayList<>();
        BuiltInRegistries.BLOCK.getOptional(BLOCK_ID).ifPresent(blocks::add);
        event.registerBlock(Capabilities.ItemHandler.BLOCK,
                (level, pos, state, blockEntity, side) -> new IndexerAccess(level, pos.immutable()),
                blocks.toArray(Block[]::new));
    }

    private static boolean isRemote(ItemStack stack) {
        Item item = stack.getItem();
        return BuiltInRegistries.ITEM.getKey(item).equals(REMOTE_ID);
    }

    /** El dueño de la energía es quien lo coloca. */
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof Player player
                && event.getPlacedBlock().is(IndexerNetwork.INDEXERS)) {
            IndexerStorage.get(level).state(event.getPos()).setOwner(player.getUUID());
        }
    }

    /** Prioridad baja: las protecciones deciden antes. */
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getUseBlock() == TriState.FALSE) {
            return;
        }
        Level level = event.getLevel();
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        boolean indexer = level.getBlockState(event.getPos()).is(IndexerNetwork.INDEXERS);
        InteractionResult result = InteractionResult.sidedSuccess(level.isClientSide);
        if (indexer && isRemote(stack) && ExtrasFeature.INDEXER_REMOTE.enabled()) {
            IndexerRemote.link(stack, level, event.getPos(), player);
        } else if (BuiltInRegistries.BLOCK.getKey(level.getBlockState(event.getPos()).getBlock()).equals(BLOCK_ID)
                && ExtrasFeature.INDEXER.enabled() && !player.isSpectator()
                && !(player.isSecondaryUseActive() && !stack.isEmpty())) {
            if (player instanceof ServerPlayer serverPlayer) {
                IndexerMenu.open(serverPlayer, GlobalPos.of(level.dimension(), event.getPos().immutable()), false);
            }
        } else {
            return;
        }
        event.setCancellationResult(result);
        event.setCanceled(true);
    }

    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (isRemote(event.getItemStack()) && ExtrasFeature.INDEXER_REMOTE.enabled()
                && ExtrasFeature.INDEXER.enabled()) {
            event.setCancellationResult(IndexerRemote.open(event.getItemStack(), event.getLevel(), event.getEntity()));
            event.setCanceled(true);
        }
    }

    public static void onTooltip(ItemTooltipEvent event) {
        if (isRemote(event.getItemStack())) {
            IndexerRemote.tooltip(event.getItemStack(), event.getToolTip());
        }
    }
}
