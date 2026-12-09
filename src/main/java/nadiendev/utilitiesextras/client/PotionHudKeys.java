package nadiendev.utilitiesextras.client;

import com.mojang.blaze3d.platform.InputConstants;
import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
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

    private static boolean movable() {
        return ClientConfig.POTION_MOVABLE.get() || ClientConfig.ARMOR_MOVABLE.get();
    }

    private PotionHudKeys() {
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(MOVE);
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        while (MOVE.consumeClick()) {
            if (movable() && Minecraft.getInstance().screen == null) {
                Minecraft.getInstance().setScreen(new PotionMoveScreen(null, false));
            }
        }
    }

    /** Inside an inventory the key moves the inventory position. */
    @SubscribeEvent
    public static void onScreenKey(ScreenEvent.KeyPressed.Post event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> screen && movable()
                && MOVE.isActiveAndMatches(InputConstants.getKey(event.getKeyCode(), event.getScanCode()))) {
            Minecraft.getInstance().setScreen(new PotionMoveScreen(screen, PotionHud.usesInventoryPosition()));
            event.setCanceled(true);
        }
    }
}
