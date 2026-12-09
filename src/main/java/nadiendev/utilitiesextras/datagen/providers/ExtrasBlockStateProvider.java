package nadiendev.utilitiesextras.datagen.providers;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.extras.block.AdvancedRepeaterBlock;
import nadiendev.utilitiesextras.registry.ExtrasBlocks;
import nadiendev.utilitiesextras.registry.ExtrasItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredItem;

/** Modelos del módulo extras. Texturas propias (la base de algunos bloques y el repetidor colocado siguen siendo vanilla). */
public class ExtrasBlockStateProvider extends BlockStateProvider {

    public ExtrasBlockStateProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, UtilitiesExtras.MOD_ID, helper);
    }

    @Override
    protected void registerStatesAndModels() {
        simpleBlockWithItem(ExtrasBlocks.TRADING_POST.get(), models().cubeBottomTop("trading_post",
                modLoc("block/trading_post_side"), mcLoc("block/oak_planks"), modLoc("block/trading_post_top")));
        simpleBlockWithItem(ExtrasBlocks.POTION_VAPORIZER.get(), models().cubeBottomTop("potion_vaporizer",
                modLoc("block/potion_vaporizer_side"), mcLoc("block/furnace_top"), modLoc("block/potion_vaporizer_top")));
        simpleBlockWithItem(ExtrasBlocks.RAIN_MUFFLER.get(),
                models().cubeAll("rain_muffler", modLoc("block/rain_muffler")));

        ModelFile off = repeater("advanced_repeater", "block/repeater_2tick");
        ModelFile on = repeater("advanced_repeater_on", "block/repeater_2tick_on");
        getVariantBuilder(ExtrasBlocks.ADVANCED_REPEATER.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                        .modelFile(state.getValue(AdvancedRepeaterBlock.POWERED) ? on : off)
                        .rotationY((int) state.getValue(AdvancedRepeaterBlock.FACING).toYRot())
                        .build(),
                AdvancedRepeaterBlock.ON_DELAY, AdvancedRepeaterBlock.OFF_DELAY);

        flat(ExtrasItems.ADVANCED_REPEATER, "item/advanced_repeater");
        flat(ExtrasItems.PRECISION_SHEARS, "item/precision_shears");
        flat(ExtrasItems.SONAR_GOGGLES, "item/sonar_goggles");
        flat(ExtrasItems.FIRE_EXTINGUISHER, "item/fire_extinguisher");
    }

    private ModelFile repeater(String name, String parent) {
        return models().withExistingParent(name, mcLoc(parent)).renderType("cutout");
    }

    private void flat(DeferredItem<?> item, String texture) {
        itemModels().withExistingParent(item.getId().getPath(), mcLoc("item/generated"))
                .texture("layer0", modLoc(texture));
    }

    @Override
    public String getName() {
        return "Utilities Extras Extras Block States";
    }
}
