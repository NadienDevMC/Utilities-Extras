package nadiendev.utilitiesextras.registry;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.extras.indexer.IndexerMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ExtrasMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, UtilitiesExtras.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<IndexerMenu>> INDEXER = MENUS.register("indexer",
            () -> new MenuType<>(IndexerMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ExtrasMenus() {
    }
}
