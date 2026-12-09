package nadiendev.utilitiesextras.registry;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.content.ContentConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ContentTabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, UtilitiesExtras.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CONTENT = TABS.register("content",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.utilitiesextras.content"))
                    .icon(() -> new ItemStack(ContentItems.TEMPORAL_BOTTLE.get()))
                    .displayItems((parameters, output) -> {
                        if (ContentConfig.flag(ContentConfig.TEMPORAL_BOTTLE)) {
                            output.accept(ContentItems.TEMPORAL_BOTTLE.get());
                        }
                        ContentItems.discs().forEach(disc -> output.accept(disc.get()));
                        if (ContentConfig.flag(ContentConfig.NAUTILUS)) {
                            ContentItems.nautilusArmors().forEach(armor -> output.accept(armor.get()));
                            output.accept(ContentItems.NAUTILUS_SPAWN_EGG.get());
                            output.accept(ContentItems.ZOMBIE_NAUTILUS_SPAWN_EGG.get());
                        }
                    })
                    .build());

private static final ResourceLocation AVARITIA_TAB =
        ResourceLocation.fromNamespaceAndPath("avaritia", "avaritia_group");

private ContentTabs() {
}

/** Las lanzas de Avaritia van en la pestaña de ese mod; solo existen si está instalado. */
public static void addToAvaritiaTab(BuildCreativeModeTabContentsEvent event) {
    if (event.getTabKey().location().equals(AVARITIA_TAB) && ContentConfig.flag(ContentConfig.AVARITIA_SPEARS)) {
        ContentItems.avaritiaSpears().forEach(spear -> event.accept(spear.get()));
    }
}
}
