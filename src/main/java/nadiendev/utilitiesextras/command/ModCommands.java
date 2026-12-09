package nadiendev.utilitiesextras.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import java.util.List;
import java.util.function.Supplier;

/** Every command of the mod hangs from these roots. */
public final class ModCommands {

    public static final List<String> ROOTS = List.of("utilitiesextras", "utilexrtras", "utilextras", "ue", "eux");

    private ModCommands() {
    }

    /**
     * Adds a subcommand under every root. Roots never carry a permission requirement
     * (Brigadier keeps the first one registered), so put {@code requires} on the subcommand.
     */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher,
                                Supplier<ArgumentBuilder<CommandSourceStack, ?>> subcommand) {
        for (String root : ROOTS) {
            dispatcher.register(Commands.literal(root).then(subcommand.get()));
        }
    }
}
