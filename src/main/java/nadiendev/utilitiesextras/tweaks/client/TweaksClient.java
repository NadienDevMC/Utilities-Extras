package nadiendev.utilitiesextras.tweaks.client;

import nadiendev.utilitiesextras.mixin.tweaks.ImageButtonAccessor;
import nadiendev.utilitiesextras.tweaks.TweaksClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.client.gui.components.toasts.RecipeToast;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.world.level.material.FogType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.ToastAddEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

import java.util.List;

public final class TweaksClient {

    private TweaksClient() {
    }

    public static void register(IEventBus bus) {
        bus.addListener(TweaksClient::onToast);
        bus.addListener(TweaksClient::onClientTick);
        bus.addListener(TweaksClient::onScreenInit);
        bus.addListener(TweaksClient::onBlockOverlay);
        bus.addListener(TweaksClient::onFog);
    }

    private static void onToast(ToastAddEvent event) {
        if (shouldHide(event.getToast())) {
            event.setCanceled(true);
        }
    }

    private static boolean shouldHide(Toast toast) {
        if (toast instanceof AdvancementToast) {
            return TweaksClientConfig.isOn(TweaksClientConfig.HIDE_ADVANCEMENT_TOASTS);
        }
        if (toast instanceof RecipeToast) {
            return TweaksClientConfig.isOn(TweaksClientConfig.HIDE_RECIPE_TOASTS);
        }
        if (toast instanceof TutorialToast) {
            return TweaksClientConfig.isOn(TweaksClientConfig.HIDE_TUTORIAL);
        }
        if (!toast.getClass().getName().startsWith("net.minecraft.")) {
            return TweaksClientConfig.isOn(TweaksClientConfig.HIDE_MOD_TOASTS);
        }
        if (toast instanceof SystemToast) {
            return TweaksClientConfig.isOn(TweaksClientConfig.HIDE_SYSTEM_TOASTS);
        }
        return TweaksClientConfig.isOn(TweaksClientConfig.HIDE_OTHER_VANILLA_TOASTS);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.options.tutorialStep != TutorialSteps.NONE
                && TweaksClientConfig.isOn(TweaksClientConfig.HIDE_TUTORIAL)) {
            minecraft.getTutorial().setStep(TutorialSteps.NONE);
        }
    }

    private static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!TweaksClientConfig.isOn(TweaksClientConfig.DISABLE_RECIPE_BOOK)) {
            return;
        }
        for (GuiEventListener listener : List.copyOf(event.getListenersList())) {
            if (listener instanceof ImageButton button
                    && ((ImageButtonAccessor) button).utilitiesextras$getSprites() == RecipeBookComponent.RECIPE_BUTTON_SPRITES) {
                event.removeListener(button);
            }
        }
    }

    private static void onBlockOverlay(RenderBlockScreenEffectEvent event) {
        if (event.getOverlayType() == RenderBlockScreenEffectEvent.OverlayType.FIRE
                && TweaksClientConfig.isOn(TweaksClientConfig.HIDE_FIRE_OVERLAY)) {
            event.setCanceled(true);
        }
    }

    private static void onFog(ViewportEvent.RenderFog event) {
        if (event.getType() == FogType.LAVA && TweaksClientConfig.isOn(TweaksClientConfig.CLEAR_LAVA_VISION)) {
            event.setNearPlaneDistance(-8.0F);
            event.setFarPlaneDistance(event.getRenderer().getRenderDistance() * 0.5F);
            event.setCanceled(true);
        }
    }
}
