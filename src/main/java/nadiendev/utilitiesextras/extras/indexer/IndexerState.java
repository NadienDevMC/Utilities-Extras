package nadiendev.utilitiesextras.extras.indexer;

import dev.aaronhowser.mods.excessive_utilities.handler.grid_power.GridPowerHandler;
import nadiendev.utilitiesextras.extras.ExtrasConfig;
import nadiendev.utilitiesextras.extras.ExtrasFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Búfer de recuperación (llegan los pedidos), búfer de transferencia y cola de pedidos de un indexador.
 * Los pedidos siguen aunque se cierre la pantalla.
 */
public class IndexerState {

    public static final int ROW = 9;
    private static final int RETURN_INTERVAL = 10;

    private final Runnable changed;

    private final ItemStackHandler output = new ItemStackHandler(ROW) {
        @Override
        protected void onContentsChanged(int slot) {
            changed.run();
        }
    };
    private final ItemStackHandler returns = new ItemStackHandler(ROW) {
        @Override
        protected void onContentsChanged(int slot) {
            changed.run();
        }
    };
    private final List<Pending> orders = new ArrayList<>();
    /** De quién es la red de energía que se consume. */
    private @Nullable UUID owner;
    private @Nullable IndexerPower power;

    IndexerState(Runnable changed) {
        this.changed = changed;
    }

    public boolean isEmpty() {
        if (!orders.isEmpty() || owner != null) {
            return false;
        }
        for (int slot = 0; slot < ROW; slot++) {
            if (!output.getStackInSlot(slot).isEmpty() || !returns.getStackInSlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public @Nullable UUID owner() {
        return owner;
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
        power = null;
        changed.run();
    }

    /** Si el consumo registrado sigue siendo el de este indexador. */
    boolean uses(IndexerPower consumer) {
        return power == consumer;
    }

    /** Sin energía suficiente en la red del dueño no muestra la lista ni acepta pedidos. */
    public boolean powered(ServerLevel level) {
        return ExtrasConfig.INDEXER_GRID_POWER.get() <= 0
                || owner != null && !GridPowerHandler.Companion.get(level).isOverloaded(owner);
    }

    private void drain(ServerLevel level, BlockPos pos) {
        if (owner == null || ExtrasConfig.INDEXER_GRID_POWER.get() <= 0) {
            return;
        }
        if (power == null) {
            power = new IndexerPower(level, pos.immutable());
        }
        // Es un conjunto: repetirlo no suma dos veces, y lo repone al volver a cargar el chunk.
        GridPowerHandler.Companion.get(level).getPlayerGrid(owner).addConsumer(power);
    }

    public ItemStackHandler output() {
        return output;
    }

    public ItemStackHandler returns() {
        return returns;
    }

    public List<IndexerOrder> orders() {
        return orders.stream()
                .map(order -> new IndexerOrder(order.stack.copy(), order.remaining, order.countdown, order.total))
                .toList();
    }

    /** Suma al pedido de ese ítem, hasta un montón. El mando (velocidad 2) tarda el doble. */
    public void order(ItemStack wanted, boolean wholeStack, int speed) {
        if (wanted.isEmpty()) {
            return;
        }
        int amount = wholeStack ? wanted.getMaxStackSize() : 1;
        int total = ExtrasConfig.INDEXER_ORDER_TICKS.get() * speed;
        for (Pending order : orders) {
            if (ItemStack.isSameItemSameComponents(order.stack, wanted)) {
                order.remaining = Math.min(wanted.getMaxStackSize(), order.remaining + amount);
                order.total = Math.min(order.total, total);
                changed.run();
                return;
            }
        }
        if (orders.size() < 64) {
            orders.add(new Pending(wanted.copyWithCount(1), amount, total, total));
            changed.run();
        }
    }

    void tick(ServerLevel server, BlockPos pos) {
        IndexerState indexer = this;
        if (!ExtrasFeature.INDEXER.enabled()) {
            return;
        }
        drain(server, pos);
        List<IItemHandler> network = null;
        for (int i = indexer.orders.size() - 1; i >= 0; i--) {
            Pending order = indexer.orders.get(i);
            if (--order.countdown > 0) {
                continue;
            }
            if (network == null) {
                network = IndexerNetwork.find(server, pos);
            }
            if (indexer.fetch(server, pos, network, order.stack)) {
                order.remaining--;
                order.countdown = order.total;
            } else {
                // Ya no queda o la salida está llena.
                order.remaining = 0;
            }
            if (order.remaining <= 0) {
                indexer.orders.remove(i);
            }
            indexer.changed.run();
        }
        if (server.getGameTime() % RETURN_INTERVAL == 0 && ExtrasConfig.INDEXER_AUTO_RETURN.get()) {
            indexer.giveBack(server, pos);
        }
    }

    /** Mueve un ítem de la red a la salida; primero comprueba que quepa. */
    private boolean fetch(ServerLevel level, BlockPos pos, List<IItemHandler> network, ItemStack wanted) {
        if (!ItemHandlerHelper.insertItemStacked(output, wanted.copyWithCount(1), true).isEmpty()) {
            return false;
        }
        for (IItemHandler handler : network) {
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                if (!ItemStack.isSameItemSameComponents(handler.getStackInSlot(slot), wanted)) {
                    continue;
                }
                ItemStack extracted = handler.extractItem(slot, 1, false);
                if (extracted.isEmpty()) {
                    continue;
                }
                ItemStack rest = ItemHandlerHelper.insertItemStacked(output, extracted, false);
                if (!rest.isEmpty()) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY() + 1,
                            pos.getZ(), rest);
                }
                return true;
            }
        }
        return false;
    }

    private void giveBack(ServerLevel level, BlockPos pos) {
        List<IItemHandler> network = null;
        for (int slot = 0; slot < ROW; slot++) {
            ItemStack stack = returns.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            if (network == null) {
                network = IndexerNetwork.find(level, pos);
            }
            ItemStack rest = stack.copy();
            // Primero donde ya hay de lo mismo, después en cualquier hueco.
            for (IItemHandler handler : network) {
                if (!rest.isEmpty() && holds(handler, rest)) {
                    rest = ItemHandlerHelper.insertItemStacked(handler, rest, false);
                }
            }
            for (IItemHandler handler : network) {
                if (!rest.isEmpty()) {
                    rest = ItemHandlerHelper.insertItemStacked(handler, rest, false);
                }
            }
            if (rest.getCount() != stack.getCount()) {
                returns.setStackInSlot(slot, rest);
            }
        }
    }

    private static boolean holds(IItemHandler handler, ItemStack wanted) {
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            if (ItemStack.isSameItemSameComponents(handler.getStackInSlot(slot), wanted)) {
                return true;
            }
        }
        return false;
    }

    public void dropContents(Level level, BlockPos pos) {
        for (ItemStackHandler handler : List.of(output, returns)) {
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), handler.getStackInSlot(slot));
                handler.setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
    }

    CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("output", output.serializeNBT(registries));
        tag.put("returns", returns.serializeNBT(registries));
        ListTag list = new ListTag();
        for (Pending order : orders) {
            CompoundTag entry = new CompoundTag();
            entry.put("item", order.stack.save(registries));
            entry.putInt("remaining", order.remaining);
            entry.putInt("total", order.total);
            list.add(entry);
        }
        tag.put("orders", list);
        if (owner != null) {
            tag.putUUID("owner", owner);
        }
        return tag;
    }

    void load(CompoundTag tag, HolderLookup.Provider registries) {
        output.deserializeNBT(registries, tag.getCompound("output"));
        returns.deserializeNBT(registries, tag.getCompound("returns"));
        orders.clear();
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
        for (Tag element : tag.getList("orders", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) element;
            ItemStack.parse(registries, entry.getCompound("item")).ifPresent(stack -> orders.add(
                    new Pending(stack, entry.getInt("remaining"), entry.getInt("total"), entry.getInt("total"))));
        }
    }

    private static final class Pending {
        private final ItemStack stack;
        private int remaining;
        private int countdown;
        private int total;

        private Pending(ItemStack stack, int remaining, int countdown, int total) {
            this.stack = stack;
            this.remaining = remaining;
            this.countdown = countdown;
            this.total = total;
        }
    }
}
