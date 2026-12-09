package nadiendev.utilitiesextras.client;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGlobalGuiHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;

/** Solo lo carga JEI: reserva el hueco del HUD de pociones y muestra los drops de discos. */
@JeiPlugin
public final class UtilitiesExtrasJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return UtilitiesExtras.id("client_hud");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new DiscDropCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(DiscDropCategory.TYPE, DiscSource.collect());
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGlobalGuiHandler(new IGlobalGuiHandler() {
            @Override
            public Collection<Rect2i> getGuiExtraAreas() {
                return PotionHud.areas();
            }
        });
    }
}
