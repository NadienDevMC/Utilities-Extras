package nadiendev.utilitiesextras.registry;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.extras.ExtrasFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ExtrasTabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, UtilitiesExtras.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXTRAS = TABS.register("extras",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.utilitiesextras.extras"))
                    .icon(() -> new ItemStack(ExtrasItems.PRECISION_SHEARS.get()))
                    .displayItems((parameters, output) -> {
                        add(output, ExtrasFeature.PRECISION_SHEARS, ExtrasItems.PRECISION_SHEARS.get());
                        add(output, ExtrasFeature.SONAR_GOGGLES, ExtrasItems.SONAR_GOGGLES.get());
                        add(output, ExtrasFeature.FIRE_EXTINGUISHER, ExtrasItems.FIRE_EXTINGUISHER.get());
                        add(output, ExtrasFeature.TRADING_POST, ExtrasItems.TRADING_POST.get());
                        add(output, ExtrasFeature.ADVANCED_REPEATER, ExtrasItems.ADVANCED_REPEATER.get());
                        add(output, ExtrasFeature.POTION_VAPORIZER, ExtrasItems.POTION_VAPORIZER.get());
                        add(output, ExtrasFeature.RAIN_MUFFLER, ExtrasItems.RAIN_MUFFLER.get());
                    })
                    .build());

    private ExtrasTabs() {
    }

    private static void add(CreativeModeTab.Output output, ExtrasFeature feature, ItemLike item) {
        if (feature.enabled()) {
            output.accept(item);
        }
    }
}
