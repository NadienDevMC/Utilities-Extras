package nadiendev.utilitiesextras.registry;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.extras.ExtrasFeature;
import nadiendev.utilitiesextras.extras.item.ExtrasBlockItem;
import nadiendev.utilitiesextras.extras.item.FireExtinguisherItem;
import nadiendev.utilitiesextras.extras.item.PrecisionShearsItem;
import nadiendev.utilitiesextras.extras.item.SonarGogglesItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ExtrasItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(UtilitiesExtras.MOD_ID);

    public static final DeferredItem<PrecisionShearsItem> PRECISION_SHEARS = ITEMS.register("precision_shears",
            () -> new PrecisionShearsItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<SonarGogglesItem> SONAR_GOGGLES = ITEMS.register("sonar_goggles",
            () -> new SonarGogglesItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<FireExtinguisherItem> FIRE_EXTINGUISHER = ITEMS.register("fire_extinguisher",
            () -> new FireExtinguisherItem(new Item.Properties().durability(64)));

    public static final DeferredItem<ExtrasBlockItem> TRADING_POST =
            block(ExtrasFeature.TRADING_POST, ExtrasBlocks.TRADING_POST);
    public static final DeferredItem<ExtrasBlockItem> ADVANCED_REPEATER =
            block(ExtrasFeature.ADVANCED_REPEATER, ExtrasBlocks.ADVANCED_REPEATER);
    public static final DeferredItem<ExtrasBlockItem> POTION_VAPORIZER =
            block(ExtrasFeature.POTION_VAPORIZER, ExtrasBlocks.POTION_VAPORIZER);
    public static final DeferredItem<ExtrasBlockItem> RAIN_MUFFLER =
            block(ExtrasFeature.RAIN_MUFFLER, ExtrasBlocks.RAIN_MUFFLER);

    private ExtrasItems() {
    }

    private static DeferredItem<ExtrasBlockItem> block(ExtrasFeature feature, DeferredBlock<?> block) {
        return ITEMS.register(block.getId().getPath(),
                () -> new ExtrasBlockItem(feature, block.get(), new Item.Properties()));
    }
}
