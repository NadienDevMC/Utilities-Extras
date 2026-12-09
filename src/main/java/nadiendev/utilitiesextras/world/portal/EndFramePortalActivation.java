package nadiendev.utilitiesextras.world.portal;

import java.util.Optional;

import nadiendev.utilitiesextras.mixin.world.PortalShapeAccessor;
import nadiendev.utilitiesextras.registry.WorldBlocks;
import nadiendev.utilitiesextras.world.WorldServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalShape;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class EndFramePortalActivation {

    private EndFramePortalActivation() {
    }

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos clicked = event.getPos();
        Direction face = event.getFace();
        if (face == null || !event.getItemStack().is(Items.ENDER_EYE)
                || !WorldServerConfig.enabled(WorldServerConfig.END_FRAME_PORTALS)
                || level.dimension() != Level.OVERWORLD
                && !WorldServerConfig.enabled(WorldServerConfig.END_PORTALS_EVERYWHERE)
                || !level.getBlockState(clicked).isPortalFrame(level, clicked)) {
            return;
        }
        Optional<PortalShape> shape =
                PortalShape.findEmptyPortalShape(level, clicked.relative(face), Direction.Axis.X);
        if (shape.isEmpty()) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (level.isClientSide) {
            return;
        }
        Player player = event.getEntity();
        int needed = WorldServerConfig.END_FRAME_PORTAL_EYES.get();
        if (!player.hasInfiniteMaterials()) {
            Inventory inventory = player.getInventory();
            if (inventory.countItem(Items.ENDER_EYE) < needed) {
                player.displayClientMessage(
                        Component.translatable("message.utilitiesextras.end_portal_eyes", needed), true);
                return;
            }
            int left = needed;
            for (int slot = 0; slot < inventory.getContainerSize() && left > 0; slot++) {
                ItemStack stack = inventory.getItem(slot);
                if (stack.is(Items.ENDER_EYE)) {
                    int used = Math.min(left, stack.getCount());
                    stack.shrink(used);
                    left -= used;
                }
            }
        }
        place(level, (PortalShapeAccessor) shape.get());
        level.playSound(null, clicked, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 0.5F, 1.0F);
    }

    private static void place(Level level, PortalShapeAccessor shape) {
        BlockState state = WorldBlocks.END_FRAME_PORTAL.get().defaultBlockState()
                .setValue(EndFramePortalBlock.AXIS, shape.utilitiesextras$axis());
        BlockPos from = shape.utilitiesextras$bottomLeft();
        BlockPos to = from.relative(Direction.UP, shape.utilitiesextras$height() - 1)
                .relative(shape.utilitiesextras$rightDir(), shape.utilitiesextras$width() - 1);
        // Same flags as vanilla: no neighbour updates while the portal is incomplete.
        for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
            level.setBlock(pos, state, 18);
        }
    }
}
