package nadiendev.utilitiesextras.datagen.providers;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.content.ContentFeatureCondition;
import nadiendev.utilitiesextras.registry.ContentItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

/** RecipeProvider.getName es final: si hay otro RecipeProvider en el mod, hay que llamar a build. */
public class ContentRecipeProvider extends RecipeProvider {

    public ContentRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        build(output);
    }

    public static void build(RecipeOutput output) {
        ExtrasRecipeProvider.build(output);
        RecipeOutput bottle = output.withConditions(
                new ContentFeatureCondition(ContentFeatureCondition.TEMPORAL_BOTTLE));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ContentItems.TEMPORAL_BOTTLE.get())
                .pattern("GGG")
                .pattern("DCD")
                .pattern("LBL")
                .define('G', Tags.Items.INGOTS_GOLD)
                .define('D', Tags.Items.GEMS_DIAMOND)
                .define('C', Items.CLOCK)
                .define('L', Tags.Items.GEMS_LAPIS)
                .define('B', Items.GLASS_BOTTLE)
                .unlockedBy("has_clock", has(Items.CLOCK))
                .save(bottle);


        SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                        Ingredient.of(ContentItems.DIAMOND_NAUTILUS_ARMOR.get()),
                        Ingredient.of(Tags.Items.INGOTS_NETHERITE),
                        RecipeCategory.COMBAT, ContentItems.NETHERITE_NAUTILUS_ARMOR.get())
                .unlocks("has_netherite_ingot", has(Tags.Items.INGOTS_NETHERITE))
                .save(output.withConditions(new ContentFeatureCondition(ContentFeatureCondition.NAUTILUS)),
                        UtilitiesExtras.id("netherite_nautilus_armor_smithing"));
    }
}
