package nadiendev.utilitiesextras.client;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.command.ConfigCommand;
import nadiendev.utilitiesextras.command.ModCommands;
import net.minecraft.commands.Commands;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

import java.util.function.Predicate;

@Mod(value = UtilitiesExtras.MOD_ID, dist = Dist.CLIENT)
public final class UtilitiesExtrasClient {

    public UtilitiesExtrasClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        NeoForge.EVENT_BUS.addListener((RegisterClientCommandsEvent event) -> {
            Predicate<ModConfig.Type> types = type -> type == ModConfig.Type.CLIENT;
            ModCommands.register(event.getDispatcher(), () -> Commands.literal("client")
                    .then(ConfigCommand.configCommand(types, 2))
                    .then(ConfigCommand.reloadCommand(types, 2)));
        });
    }
}
