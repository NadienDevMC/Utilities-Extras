package nadiendev.utilitiesextras.extras.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.recipe.transfer.IUniversalRecipeTransferHandler;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.runtime.IIngredientFilter;
import mezz.jei.api.runtime.IJeiRuntime;
import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.extras.client.IndexerScreen;
import nadiendev.utilitiesextras.extras.indexer.IndexerMenu;
import nadiendev.utilitiesextras.extras.indexer.IndexerRecipePayload;
import nadiendev.utilitiesextras.registry.ExtrasMenus;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/** Traspaso de recetas a la rejilla del indexador, y buscador compartido. */
@JeiPlugin
public class IndexerJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return UtilitiesExtras.id("indexer");
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        IRecipeTransferHandlerHelper helper = registration.getTransferHelper();
        registration.addRecipeTransferHandler(new Transfer(helper), RecipeTypes.CRAFTING);
        registration.addUniversalRecipeTransferHandler(new AnyTransfer(helper));
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        IIngredientFilter filter = runtime.getIngredientFilter();
        IndexerScreen.shareSearch(filter::getFilterText, filter::setFilterText);
    }

    /** Envía los ingredientes; si ninguno está a mano ni en la red, lo dice el botón. */
    private static @Nullable IRecipeTransferError send(IRecipeTransferHandlerHelper helper, IndexerMenu menu,
                                                       IRecipeSlotsView slots, boolean crafting, boolean max,
                                                       boolean doTransfer) {
        List<List<ItemStack>> wanted = slots.getSlotViews(RecipeIngredientRole.INPUT).stream()
                .limit(crafting ? 9 : 64)
                .map(view -> view.getItemStacks().limit(64).toList())
                .toList();
        boolean found = wanted.stream().flatMap(List::stream).anyMatch(option ->
                menu.entries().stream().anyMatch(entry -> ItemStack.isSameItemSameComponents(entry.stack(), option))
                        || menu.slots.stream().anyMatch(slot ->
                        ItemStack.isSameItemSameComponents(slot.getItem(), option)));
        if (!found) {
            return helper.createUserErrorWithTooltip(Component.translatable("message.utilitiesextras.indexer_no_ingredients"));
        }
        if (doTransfer) {
            PacketDistributor.sendToServer(new IndexerRecipePayload(menu.containerId, wanted, crafting, max));
        }
        return null;
    }

    private record Transfer(IRecipeTransferHandlerHelper helper)
            implements IRecipeTransferHandler<IndexerMenu, RecipeHolder<CraftingRecipe>> {

        @Override
        public Class<IndexerMenu> getContainerClass() {
            return IndexerMenu.class;
        }

        @Override
        public Optional<MenuType<IndexerMenu>> getMenuType() {
            return Optional.of(ExtrasMenus.INDEXER.get());
        }

        @Override
        public RecipeType<RecipeHolder<CraftingRecipe>> getRecipeType() {
            return RecipeTypes.CRAFTING;
        }

        @Override
        public @Nullable IRecipeTransferError transferRecipe(IndexerMenu menu, RecipeHolder<CraftingRecipe> recipe,
                                                             IRecipeSlotsView slots, Player player,
                                                             boolean maxTransfer, boolean doTransfer) {
            return send(helper, menu, slots, true, maxTransfer, doTransfer);
        }
    }

    /** El resto de categorías: pide los ingredientes a la red. */
    private record AnyTransfer(IRecipeTransferHandlerHelper helper)
            implements IUniversalRecipeTransferHandler<IndexerMenu> {

        @Override
        public Class<IndexerMenu> getContainerClass() {
            return IndexerMenu.class;
        }

        @Override
        public Optional<MenuType<IndexerMenu>> getMenuType() {
            return Optional.of(ExtrasMenus.INDEXER.get());
        }

        @Override
        public @Nullable IRecipeTransferError transferRecipe(IndexerMenu menu, Object recipe, IRecipeSlotsView slots,
                                                             Player player, boolean maxTransfer, boolean doTransfer) {
            return send(helper, menu, slots, false, maxTransfer, doTransfer);
        }
    }
}
