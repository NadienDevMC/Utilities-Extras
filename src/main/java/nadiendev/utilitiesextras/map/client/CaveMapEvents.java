package nadiendev.utilitiesextras.map.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.ftb.mods.ftbchunks.client.gui.LargeMapScreen;
import dev.ftb.mods.ftblibrary.ui.ScreenWrapper;
import nadiendev.utilitiesextras.map.CaveMode;
import nadiendev.utilitiesextras.map.MapClientConfig;
import nadiendev.utilitiesextras.map.MapServerConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

public final class CaveMapEvents {

    private static final String CATEGORY = "key.categories.utilitiesextras.map";
    private static final KeyMapping MODE = key("cave_mode", GLFW.GLFW_KEY_KP_MULTIPLY);
    private static final KeyMapping UP = key("cave_layer_up", GLFW.GLFW_KEY_KP_ADD);
    private static final KeyMapping DOWN = key("cave_layer_down", GLFW.GLFW_KEY_KP_SUBTRACT);

    private CaveMapEvents() {
    }

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.utilitiesextras." + name, InputConstants.Type.KEYSYM, code, CATEGORY);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            event.register(MODE);
            event.register(UP);
            event.register(DOWN);
        });
        NeoForge.EVENT_BUS.addListener(CaveMapEvents::onTick);
        NeoForge.EVENT_BUS.addListener(CaveMapEvents::onScreenKey);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> CaveMap.clear());
    }

    private static void onTick(ClientTickEvent.Post event) {
        while (MODE.consumeClick()) {
            cycleMode();
        }
        while (UP.consumeClick()) {
            shift(1);
        }
        while (DOWN.consumeClick()) {
            shift(-1);
        }
        CaveMap.tick();
    }

    /** The same keys work with the large map open. */
    private static void onScreenKey(ScreenEvent.KeyPressed.Pre event) {
        if (!(event.getScreen() instanceof ScreenWrapper wrapper) || !(wrapper.getGui() instanceof LargeMapScreen)) {
            return;
        }
        InputConstants.Key pressed = InputConstants.getKey(event.getKeyCode(), event.getScanCode());
        if (matches(MODE, pressed)) {
            cycleMode();
        } else if (matches(UP, pressed)) {
            shift(1);
        } else if (matches(DOWN, pressed)) {
            shift(-1);
        } else {
            return;
        }
        event.setCanceled(true);
    }

    private static boolean matches(KeyMapping mapping, InputConstants.Key pressed) {
        return !mapping.isUnbound() && mapping.getKey().equals(pressed);
    }

    private static void cycleMode() {
        if (!allowed()) {
            return;
        }
        CaveMode[] modes = CaveMode.values();
        CaveMode next = modes[(MapClientConfig.CAVE_MODE.get().ordinal() + 1) % modes.length];
        MapClientConfig.CAVE_MODE.set(next);
        MapClientConfig.CAVE_MODE.save();
        CaveMap.resetOffset();
        message(Component.translatable("message.utilitiesextras.cave_mode." + next.name().toLowerCase()));
    }

    private static void shift(int amount) {
        if (!allowed() || MapClientConfig.CAVE_MODE.get() == CaveMode.OFF) {
            return;
        }
        CaveMap.shiftLayer(amount);
        CaveMap.tick();
        message(Component.translatable("message.utilitiesextras.cave_layer", CaveMap.currentLayerY()));
    }

    private static boolean allowed() {
        if (MapServerConfig.caveMapAllowed()) {
            return true;
        }
        message(Component.translatable("message.utilitiesextras.cave_forbidden"));
        return false;
    }

    private static void message(Component text) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.displayClientMessage(text, true);
        }
    }
}
