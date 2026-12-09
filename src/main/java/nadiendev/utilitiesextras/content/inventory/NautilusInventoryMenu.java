package nadiendev.utilitiesextras.content.inventory;

import nadiendev.utilitiesextras.content.entity.AbstractNautilus;
import nadiendev.utilitiesextras.registry.ContentMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;
import java.util.function.Predicate;

/** Inventario de la montura: silla y armadura, más el inventario del jugador. */
public class NautilusInventoryMenu extends AbstractContainerMenu {

    private static final int EQUIPMENT_SLOTS = 2;

    @Nullable
    private final AbstractNautilus nautilus;

    /** Cliente: los huecos son copias que rellena el servidor. */
    public NautilusInventoryMenu(int id, Inventory inventory, int entityId) {
        this(id, inventory,
                inventory.player.level().getEntity(entityId) instanceof AbstractNautilus found ? found : null,
                new SimpleContainer(1), new SimpleContainer(1));
    }

    public NautilusInventoryMenu(int id, Inventory inventory, AbstractNautilus nautilus) {
        this(id, inventory, nautilus,
                new EquipmentContainer(nautilus::getSaddleItem, nautilus::setSaddleItem),
                new EquipmentContainer(nautilus::getBodyArmorItem, nautilus::setBodyArmorItem));
    }

    private NautilusInventoryMenu(int id, Inventory inventory, @Nullable AbstractNautilus nautilus,
                                  Container saddle, Container armor) {
        super(ContentMenus.NAUTILUS.get(), id);
        this.nautilus = nautilus;
        addSlot(equipment(saddle, 18, stack -> stack.is(Items.SADDLE)));
        addSlot(equipment(armor, 36, stack -> nautilus != null && nautilus.isBodyArmorItem(stack)));
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 142));
        }
    }

    private Slot equipment(Container container, int y, Predicate<ItemStack> allowed) {
        return new Slot(container, 0, 8, y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return !hasItem() && isActive() && allowed.test(stack);
            }

            @Override
            public boolean isActive() {
                return NautilusInventoryMenu.this.nautilus != null
                        && NautilusInventoryMenu.this.nautilus.canWearEquipment();
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        };
    }

    @Nullable
    public AbstractNautilus nautilus() {
        return nautilus;
    }

    @Override
    public boolean stillValid(Player player) {
        return nautilus != null && nautilus.isAlive() && nautilus.distanceTo(player) < 8.0F;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < EQUIPMENT_SLOTS) {
            if (!moveItemStackTo(stack, EQUIPMENT_SLOTS, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, EQUIPMENT_SLOTS, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }
}
