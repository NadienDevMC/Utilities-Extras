package nadiendev.utilitiesextras.extras.indexer;

import nadiendev.utilitiesextras.extras.ExtrasFeature;
import nadiendev.utilitiesextras.registry.ExtrasMenus;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Panel de crafteo a la izquierda; a la derecha la lista de la red (no son huecos: va por paquetes),
 * la fila de salida, la de devolución y el inventario del jugador.
 */
public class IndexerMenu extends AbstractContainerMenu {

    /** Posiciones compartidas con la pantalla. */
    public static final int MAIN_X = 110;
    public static final int GRID_Y = 17;
    public static final int OUTPUT_Y = 93;
    public static final int RETURN_Y = 120;
    public static final int INVENTORY_Y = 146;
    public static final int CRAFT_Y = 17;

    private static final int RESULT_SLOT = 0;
    private static final int CRAFT_START = 1;
    private static final int OUTPUT_START = 10;
    private static final int RETURN_START = 19;
    private static final int PLAYER_START = 28;
    private static final int PLAYER_END = 64;
    private static final int REFRESH_TICKS = 20;
    private static final int MAX_ENTRIES = 4096;

    private final Player player;
    /** Solo en el servidor. */
    private final @Nullable GlobalPos target;
    private final boolean remote;
    private final CraftingContainer craft = new TransientCraftingContainer(this, 3, 3);
    private final ResultContainer result = new ResultContainer();

    private List<IndexerEntry> entries = List.of();
    private List<IndexerOrder> orders = List.of();
    private int inventories;
    private int version;
    private int ticks;
    private @Nullable List<IndexerEntry> sent;
    private int sentInventories = -1;
    private boolean hadOrders;
    private boolean filling;
    /** Lo sabe también el cliente, para tapar la lista. */
    private final DataSlot powered = DataSlot.standalone();

    public IndexerMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, null, false, new ItemStackHandler(IndexerState.ROW),
                new ItemStackHandler(IndexerState.ROW));
    }

    private IndexerMenu(int containerId, Inventory inventory, @Nullable GlobalPos target, boolean remote,
                        IItemHandler output, IItemHandler returns) {
        super(ExtrasMenus.INDEXER.get(), containerId);
        this.player = inventory.player;
        this.target = target;
        this.remote = remote;
        powered.set(1);
        addDataSlot(powered);

        addSlot(new ResultSlot(player, craft, result, 0, 87, CRAFT_Y + 19));
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                addSlot(new Slot(craft, column + row * 3, 7 + column * 18, CRAFT_Y + 1 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new SlotItemHandler(output, column, MAIN_X + 5 + column * 18, OUTPUT_Y + 1) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new SlotItemHandler(returns, column, MAIN_X + 5 + column * 18, RETURN_Y + 1));
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, MAIN_X + 5 + column * 18,
                        INVENTORY_Y + 1 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, MAIN_X + 5 + column * 18, INVENTORY_Y + 59));
        }
    }

    public static void open(ServerPlayer player, GlobalPos target, boolean remote) {
        ServerLevel level = player.server.getLevel(target.dimension());
        if (level == null || !level.getBlockState(target.pos()).is(IndexerNetwork.INDEXERS)) {
            return;
        }
        IndexerState indexer = IndexerStorage.get(level).state(target.pos());
        // Los colocados sin jugador (comandos, estructuras) pasan a ser del primero que los abre.
        if (indexer.owner() == null) {
            indexer.setOwner(player.getUUID());
        }
        player.openMenu(new SimpleMenuProvider(
                (containerId, inventory, opener) -> new IndexerMenu(containerId, inventory, target, remote,
                        indexer.output(), indexer.returns()),
                level.getBlockState(target.pos()).getBlock().getName()));
    }

    public List<IndexerEntry> entries() {
        return entries;
    }

    public List<IndexerOrder> orders() {
        return orders;
    }

    public boolean powered() {
        return powered.get() != 0;
    }

    public int inventories() {
        return inventories;
    }

    public int version() {
        return version;
    }

    public void setContents(int inventories, List<IndexerEntry> entries) {
        this.inventories = inventories;
        this.entries = entries;
        version++;
    }

    public void setOrders(List<IndexerOrder> orders) {
        this.orders = orders;
    }

    private @Nullable ServerLevel targetLevel() {
        MinecraftServer server = player.getServer();
        return server == null || target == null ? null : server.getLevel(target.dimension());
    }

    private @Nullable IndexerState indexer() {
        ServerLevel level = targetLevel();
        if (level == null || !level.isLoaded(target.pos())
                || !level.getBlockState(target.pos()).is(IndexerNetwork.INDEXERS)) {
            return null;
        }
        return IndexerStorage.get(level).state(target.pos());
    }

    @Override
    public boolean stillValid(Player player) {
        if (player.level().isClientSide) {
            return true;
        }
        IndexerState indexer = indexer();
        if (indexer == null || !ExtrasFeature.INDEXER.enabled()) {
            return false;
        }
        return remote ? ExtrasFeature.INDEXER_REMOTE.enabled()
                : targetLevel() == player.level() && player.canInteractWithBlock(target.pos(), 4.0D);
    }

    public void order(ItemStack wanted, boolean wholeStack) {
        IndexerState indexer = indexer();
        if (indexer != null && indexer.powered(targetLevel())) {
            indexer.order(wanted, wholeStack, remote ? 2 : 1);
        }
    }

    @Override
    public void broadcastChanges() {
        IndexerState state = indexer();
        if (state != null) {
            powered.set(state.powered(targetLevel()) ? 1 : 0);
        }
        super.broadcastChanges();
        if (!(player instanceof ServerPlayer serverPlayer) || !stillValid(player)) {
            return;
        }
        IndexerState indexer = indexer();
        List<IndexerOrder> current = indexer.orders();
        if (!current.isEmpty() || hadOrders) {
            hadOrders = !current.isEmpty();
            PacketDistributor.sendToPlayer(serverPlayer, new IndexerOrdersPayload(containerId, current));
        }
        // Sin energía la red no se vuelve a recorrer.
        if (powered() && ticks++ % REFRESH_TICKS == 0) {
            refresh(serverPlayer);
        }
    }

    private void refresh(ServerPlayer serverPlayer) {
        List<IItemHandler> network = IndexerNetwork.find(targetLevel(), target.pos());
        Map<Key, Long> totals = new LinkedHashMap<>();
        for (IItemHandler handler : network) {
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
                // Solo cuenta lo que se puede sacar.
                if (!stack.isEmpty() && !handler.extractItem(slot, 1, true).isEmpty() && (totals.size() < MAX_ENTRIES || totals.containsKey(new Key(stack)))) {
                    totals.merge(new Key(stack.copyWithCount(1)), (long) stack.getCount(), Long::sum);
                }
            }
        }
        List<IndexerEntry> current = new ArrayList<>(totals.size());
        totals.forEach((key, count) -> current.add(new IndexerEntry(key.stack(), count)));
        if (sent == null || sentInventories != network.size() || !same(sent, current)) {
            sent = current;
            sentInventories = network.size();
            PacketDistributor.sendToPlayer(serverPlayer,
                    new IndexerContentsPayload(containerId, network.size(), current));
        }
    }

    private static boolean same(List<IndexerEntry> first, List<IndexerEntry> second) {
        if (first.size() != second.size()) {
            return false;
        }
        for (int i = 0; i < first.size(); i++) {
            if (first.get(i).count() != second.get(i).count()
                    || !ItemStack.isSameItemSameComponents(first.get(i).stack(), second.get(i).stack())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Traspaso desde JEI, como en el original: si los ingredientes ya están en el inventario o en las
     * dos filas, van a la rejilla; si no (o la receta no es de crafteo), se piden a la red.
     */
    public void transferRecipe(Player player, List<List<ItemStack>> wanted, boolean crafting, boolean max) {
        ServerLevel level = targetLevel();
        if (level == null) {
            return;
        }
        if (crafting && wanted.size() == 9) {
            filling = true;
            for (int slot = 0; slot < 9; slot++) {
                ItemStack stack = craft.removeItemNoUpdate(slot);
                if (!stack.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(stack);
                }
            }
            boolean complete = available(wanted);
            if (complete) {
                fill(wanted, max);
            }
            filling = false;
            slotsChanged(craft);
            if (complete) {
                return;
            }
        }
        List<IItemHandler> network = IndexerNetwork.find(level, target.pos());
        for (List<ItemStack> options : wanted) {
            ItemStack found = inNetwork(network, options);
            if (!found.isEmpty()) {
                order(found, max);
            }
        }
    }

    /** Huecos de donde se puede tomar: las dos filas del indexador y el inventario. */
    private List<Slot> sources() {
        return slots.subList(OUTPUT_START, PLAYER_END);
    }

    private boolean available(List<List<ItemStack>> wanted) {
        List<ItemStack> pool = new ArrayList<>();
        sources().forEach(slot -> pool.add(slot.getItem().copy()));
        for (List<ItemStack> options : wanted) {
            if (!options.isEmpty() && pool.stream().noneMatch(stack -> {
                if (!matches(stack, options)) {
                    return false;
                }
                stack.shrink(1);
                return true;
            })) {
                return false;
            }
        }
        return true;
    }

    /** Una vuelta por unidad, para repartir por igual cuando no alcanza. */
    private void fill(List<List<ItemStack>> wanted, boolean max) {
        for (int round = 0; round < (max ? 64 : 1); round++) {
            for (int slot = 0; slot < 9; slot++) {
                ItemStack present = craft.getItem(slot);
                if (!present.isEmpty() && present.getCount() >= present.getMaxStackSize()) {
                    continue;
                }
                List<ItemStack> options = present.isEmpty() ? wanted.get(slot) : List.of(present);
                for (Slot source : sources()) {
                    if (matches(source.getItem(), options)) {
                        ItemStack taken = source.remove(1);
                        if (present.isEmpty()) {
                            craft.setItem(slot, taken);
                        } else {
                            present.grow(1);
                        }
                        break;
                    }
                }
            }
        }
    }

    private static boolean matches(ItemStack stack, List<ItemStack> options) {
        return !stack.isEmpty()
                && options.stream().anyMatch(option -> ItemStack.isSameItemSameComponents(stack, option));
    }

    private static ItemStack inNetwork(List<IItemHandler> network, List<ItemStack> options) {
        for (IItemHandler handler : network) {
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
                if (matches(stack, options)) {
                    return stack.copyWithCount(1);
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void slotsChanged(Container container) {
        if (filling || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        ServerLevel level = serverPlayer.serverLevel();
        CraftingInput input = craft.asCraftInput();
        ItemStack output = ItemStack.EMPTY;
        Optional<RecipeHolder<CraftingRecipe>> recipe =
                serverPlayer.server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level);
        if (recipe.isPresent() && result.setRecipeUsed(level, serverPlayer, recipe.get())) {
            ItemStack assembled = recipe.get().value().assemble(input, level.registryAccess());
            if (assembled.isItemEnabled(level.enabledFeatures())) {
                output = assembled;
            }
        }
        result.setItem(0, output);
        setRemoteSlot(RESULT_SLOT, output);
        serverPlayer.connection.send(
                new ClientboundContainerSetSlotPacket(containerId, incrementStateId(), RESULT_SLOT, output));
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide) {
            clearContainer(player, craft);
        }
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != result && super.canTakeItemForPickAll(stack, slot);
    }

    /** Del inventario va a la fila de devolución; de todo lo demás, al inventario. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem().copy();
        ItemStack moving = stack.copy();
        boolean moved = index >= PLAYER_START
                ? moveItemStackTo(moving, RETURN_START, PLAYER_START, false)
                : moveItemStackTo(moving, PLAYER_START, PLAYER_END, index == RESULT_SLOT);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (index == RESULT_SLOT) {
            slot.onQuickCraft(moving, stack);
        }
        if (index >= OUTPUT_START && index < RETURN_START) {
            slot.remove(stack.getCount() - moving.getCount());
        } else if (moving.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setByPlayer(moving);
        }
        slot.setChanged();
        if (moving.getCount() == stack.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, moving);
        if (index == RESULT_SLOT && !moving.isEmpty()) {
            player.drop(moving, false);
        }
        return stack;
    }

    private record Key(ItemStack stack) {
        @Override
        public boolean equals(Object other) {
            return other instanceof Key key && ItemStack.isSameItemSameComponents(stack, key.stack);
        }

        @Override
        public int hashCode() {
            return Objects.hash(stack.getItem(), stack.getComponents());
        }
    }
}
