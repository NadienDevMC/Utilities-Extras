package nadiendev.utilitiesextras.datagen.providers;

import nadiendev.utilitiesextras.extras.ExtrasCondition;
import nadiendev.utilitiesextras.extras.ExtrasFeature;
import nadiendev.utilitiesextras.registry.ExtrasItems;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/** Recetas del módulo extras; las llama ContentRecipeProvider (solo puede haber un RecipeProvider). */
public final class ExtrasRecipeProvider {

    private ExtrasRecipeProvider() {
    }

    public static void build(RecipeOutput output) {
        shaped(ExtrasItems.PRECISION_SHEARS.get(), Items.DIAMOND, " I ", "DSD", " I ")
                .define('I', Items.IRON_INGOT).define('D', Items.DIAMOND).define('S', Items.SHEARS)
                .save(only(output, ExtrasFeature.PRECISION_SHEARS));
        shaped(ExtrasItems.SONAR_GOGGLES.get(), Items.ECHO_SHARD, "III", "AEA")
                .define('I', Items.IRON_INGOT).define('A', Items.AMETHYST_SHARD).define('E', Items.ENDER_EYE)
                .save(only(output, ExtrasFeature.SONAR_GOGGLES));
        shaped(ExtrasItems.FIRE_EXTINGUISHER.get(), Items.IRON_INGOT, "IL ", "ISI", "III")
                .define('I', Items.IRON_INGOT).define('L', Items.LEVER).define('S', Items.SNOW_BLOCK)
                .save(only(output, ExtrasFeature.FIRE_EXTINGUISHER));
        shaped(ExtrasItems.TRADING_POST.get(), Items.EMERALD, "PEP", "PBP", "PPP")
                .define('P', Items.OAK_PLANKS).define('E', Items.EMERALD).define('B', Items.BOOK)
                .save(only(output, ExtrasFeature.TRADING_POST));
        shaped(ExtrasItems.ADVANCED_REPEATER.get(), Items.REPEATER, " Q ", "RPR", "SSS")
                .define('Q', Items.QUARTZ).define('R', Items.REDSTONE).define('P', Items.REPEATER)
                .define('S', Items.STONE)
                .save(only(output, ExtrasFeature.ADVANCED_REPEATER));
        shaped(ExtrasItems.POTION_VAPORIZER.get(), Items.BREWING_STAND, "SGS", "SBS", "SSS")
                .define('S', Items.STONE).define('G', Items.GLASS).define('B', Items.BREWING_STAND)
                .save(only(output, ExtrasFeature.POTION_VAPORIZER));
        shaped(ExtrasItems.RAIN_MUFFLER.get(), Items.WATER_BUCKET, "WWW", "WBW", "WWW")
                .define('W', Items.WHITE_WOOL).define('B', Items.WATER_BUCKET)
                .save(only(output, ExtrasFeature.RAIN_MUFFLER));
    }

    private static RecipeOutput only(RecipeOutput output, ExtrasFeature feature) {
        return output.withConditions(new ExtrasCondition(feature));
    }

    private static ShapedRecipeBuilder shaped(Item result, ItemLike unlock, String... rows) {
        ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                .unlockedBy("has_ingredient", InventoryChangeTrigger.TriggerInstance.hasItems(unlock));
        for (String row : rows) {
            builder.pattern(row);
        }
        return builder;
    }
}
