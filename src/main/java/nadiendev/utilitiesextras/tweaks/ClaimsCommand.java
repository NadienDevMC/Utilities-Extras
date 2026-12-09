package nadiendev.utilitiesextras.tweaks;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import nadiendev.utilitiesextras.command.ModCommands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Collection;

/** /ue claims [jugador]. Solo se registra si FTB Chunks está instalado. */
public final class ClaimsCommand {

    private ClaimsCommand() {
    }

    static void register(IEventBus bus) {
        bus.addListener(ClaimsCommand::onRegisterCommands);
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        if (ModList.get().isLoaded("ftbchunks")) {
            ModCommands.register(event.getDispatcher(), ClaimsCommand::command);
        }
    }

    private static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("claims")
                .requires(source -> TweaksConfig.isOn(TweaksConfig.CLAIMS_COMMAND)
                        && source.hasPermission(TweaksConfig.CLAIMS_PERMISSION.get()))
                .executes(context -> FtbClaims.listAll(context.getSource()))
                .then(Commands.argument("player", GameProfileArgument.gameProfile())
                        .executes(ClaimsCommand::forPlayer));
    }

    private static int forPlayer(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<GameProfile> profiles = GameProfileArgument.getGameProfiles(context, "player");
        int total = 0;
        for (GameProfile profile : profiles) {
            total += FtbClaims.listPlayer(context.getSource(), profile);
        }
        return total;
    }
}
