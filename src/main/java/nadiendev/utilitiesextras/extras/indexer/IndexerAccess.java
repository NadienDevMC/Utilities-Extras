package nadiendev.utilitiesextras.extras.indexer;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/** Lo que ven tolvas y nodos: solo pueden sacar del búfer de transferencia. */
public record IndexerAccess(Level level, BlockPos pos) implements IItemHandler {

    private @Nullable IItemHandler buffer() {
        if (!(level instanceof ServerLevel server)) {
            return null;
        }
        IndexerState state = IndexerStorage.get(server).peek(pos);
        return state == null ? null : state.returns();
    }

    @Override
    public int getSlots() {
        return IndexerState.ROW;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        IItemHandler buffer = buffer();
        return buffer == null ? ItemStack.EMPTY : buffer.getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        IItemHandler buffer = buffer();
        return buffer == null ? ItemStack.EMPTY : buffer.extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        return 64;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return false;
    }
}
