package nadiendev.utilitiesextras;

import nadiendev.utilitiesextras.bosses.BossesModule;
import nadiendev.utilitiesextras.client.ClientModule;
import nadiendev.utilitiesextras.command.ConfigCommand;
import nadiendev.utilitiesextras.command.ModCommands;
import nadiendev.utilitiesextras.content.ContentModule;
import nadiendev.utilitiesextras.extras.ExtrasModule;
import nadiendev.utilitiesextras.map.MapModule;
import nadiendev.utilitiesextras.tweaks.TweaksModule;
import nadiendev.utilitiesextras.world.WorldModule;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.function.Predicate;

@Mod(UtilitiesExtras.MOD_ID)
public final class UtilitiesExtras {

    public static final String MOD_ID = "utilitiesextras";

    public UtilitiesExtras(IEventBus modBus, ModContainer container) {
        WorldModule.init(modBus, container);
        BossesModule.init(container);
        TweaksModule.init(modBus, container);
        ClientModule.init(modBus, container);
        ContentModule.init(modBus, container);
        ExtrasModule.init(modBus, container);
        MapModule.init(modBus, container);
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> {
            Predicate<ModConfig.Type> types = type -> type != ModConfig.Type.CLIENT;
            ModCommands.register(event.getDispatcher(), () -> ConfigCommand.configCommand(types, 2));
            ModCommands.register(event.getDispatcher(), () -> ConfigCommand.reloadCommand(types, 2));
        });
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
