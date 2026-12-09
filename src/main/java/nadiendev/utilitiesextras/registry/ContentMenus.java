package nadiendev.utilitiesextras.registry;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.content.inventory.NautilusInventoryMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ContentMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, UtilitiesExtras.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<NautilusInventoryMenu>> NAUTILUS =
            MENUS.register("nautilus", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
                    new NautilusInventoryMenu(id, inventory, buffer.readVarInt())));

    private ContentMenus() {
    }
}
