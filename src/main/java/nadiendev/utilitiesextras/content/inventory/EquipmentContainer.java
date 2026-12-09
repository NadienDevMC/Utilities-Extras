package nadiendev.utilitiesextras.content.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** Un hueco que lee y escribe directamente el equipo de una entidad. */
record EquipmentContainer(Supplier<ItemStack> getter, Consumer<ItemStack> setter) implements Container {

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return getter.get().isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return getter.get();
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return amount > 0 ? removeItemNoUpdate(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = getter.get();
        setter.accept(ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        setter.accept(stack);
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        setter.accept(ItemStack.EMPTY);
    }
}
