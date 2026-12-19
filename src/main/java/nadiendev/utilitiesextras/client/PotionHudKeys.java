package nadiendev.utilitiesextras.client;

import com.mojang.blaze3d.platform.InputConstants;
import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = UtilitiesExtras.MOD_ID, value = Dist.CLIENT)
public final class PotionHudKeys {

    private static final KeyMapping MOVE = new KeyMapping("key.utilitiesextras.move_potion_hud",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.utilitiesextras");

    private PotionHudKeys() {
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(MOVE);
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        while (MOVE.consumeClick()) {
            if (Minecraft.getInstance().screen == null) {
                Minecraft.getInstance().setScreen(new HudEditScreen(null, false));
            }
        }
    }

    /** Inside an inventory the editor works on the inventory position. */
    @SubscribeEvent
    public static void onScreenKey(ScreenEvent.KeyPressed.Post event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> screen
                // Escribiendo en un buscador la tecla es una letra, no un atajo.
                && !(screen.getFocused() instanceof EditBox box && box.canConsumeInput())
                && MOVE.isActiveAndMatches(InputConstants.getKey(event.getKeyCode(), event.getScanCode()))) {
            Minecraft.getInstance().setScreen(new HudEditScreen(screen, PotionHud.usesInventoryPosition()));
            event.setCanceled(true);
        }
    }
}
