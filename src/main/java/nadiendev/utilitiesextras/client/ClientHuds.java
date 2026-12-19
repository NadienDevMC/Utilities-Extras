package nadiendev.utilitiesextras.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.command.ModCommands;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/** Enganches de eventos del módulo. Solo se carga en el cliente. */
final class ClientHuds {

    private static boolean openEditorPending;

    private ClientHuds() {
    }

    static void register(IEventBus modBus) {
        modBus.addListener(ClientHuds::registerLayers);

        IEventBus bus = NeoForge.EVENT_BUS;
        bus.addListener(ClientHuds::onTick);
        bus.addListener(ClientHuds::onLogout);
        bus.addListener(ClientHuds::onCommands);
        bus.addListener(ClientHuds::onVanillaLayer);
        bus.addListener(ClientHuds::onInventoryEffects);
        bus.addListener(ClientHuds::onContainerForeground);
        bus.addListener(ClientHuds::onRenderLevel);
    }

    private static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.EFFECTS, UtilitiesExtras.id("potion_hud"), PotionHud::renderLayer);
        event.registerAbove(VanillaGuiLayers.HOTBAR, UtilitiesExtras.id("armor_hud"), ArmorStatusHud::renderLayer);
        event.registerAbove(VanillaGuiLayers.BOSS_OVERLAY, UtilitiesExtras.id("target_panel"), TargetPanel::renderLayer);
    }

    private static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        // Se abre un tick después: el chat cierra su pantalla tras ejecutar el comando.
        if (openEditorPending && mc.screen == null) {
            openEditorPending = false;
            mc.setScreen(new HudEditScreen(null, false));
        }
        if (mc.level == null || mc.player == null || mc.isPaused()) {
            return;
        }
        PotionHud.tick(mc.player);
        DamageNumbers.tick(mc.level, mc.player);
        TargetPanel.tick(mc.level, mc.player);
    }

    private static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        openEditorPending = false;
        PotionHud.clear();
        DamageNumbers.clear();
        TargetPanel.clear();
    }

    private static void onCommands(RegisterClientCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(armorStatusCommand());
        ModCommands.register(dispatcher, ClientHuds::armorStatusCommand);
        ModCommands.register(dispatcher, () -> Commands.literal("hud")
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    openEditorPending = true;
                    return 1;
                }));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> armorStatusCommand() {
        return Commands.literal("armorstatus")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("config").executes(context -> {
                    openEditorPending = true;
                    return 1;
                }));
    }

    private static void onVanillaLayer(RenderGuiLayerEvent.Pre event) {
        if (VanillaGuiLayers.EFFECTS.equals(event.getName()) && ClientConfig.POTION_ENABLED.get()) {
            event.setCanceled(true);
        }
    }

    private static void onInventoryEffects(ScreenEvent.RenderInventoryMobEffects event) {
        if (ClientConfig.POTION_ENABLED.get() && ClientConfig.POTION_IN_INVENTORY.get()) {
            event.setCanceled(true);
        }
    }

    private static void onContainerForeground(ContainerScreenEvent.Render.Foreground event) {
        PotionHud.renderInContainer(event.getGuiGraphics(), event.getContainerScreen());
    }

    private static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            DamageNumbers.render(event.getPoseStack(), event.getCamera(), event.getPartialTick().getGameTimeDeltaPartialTick(false));
        }
    }
}
