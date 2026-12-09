package nadiendev.utilitiesextras.command;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.toml.TomlParser;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.config.ModConfigs;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * {@code config list|get|set|reset} and {@code reload} over every config of this mod.
 * Una opción se nombra solo por su nombre; si se repite en varios archivos, con la ruta completa.
 */
public final class ConfigCommand {

    private ConfigCommand() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> reloadCommand(Predicate<ModConfig.Type> types, int permission) {
        return Commands.literal("reload")
                .requires(source -> source.hasPermission(permission))
                .executes(context -> reload(context.getSource(), types));
    }

    public static LiteralArgumentBuilder<CommandSourceStack> configCommand(Predicate<ModConfig.Type> types, int permission) {
        SuggestionProvider<CommandSourceStack> keys =
                (context, builder) -> SharedSuggestionProvider.suggest(names(types), builder);

        return Commands.literal("config")
                .requires(source -> source.hasPermission(permission))
                .then(Commands.literal("list")
                        .executes(context -> list(context.getSource(), types, ""))
                        .then(Commands.argument("filter", StringArgumentType.word())
                                .executes(context -> list(context.getSource(), types,
                                        StringArgumentType.getString(context, "filter")))))
                .then(Commands.literal("get")
                        .then(Commands.argument("key", StringArgumentType.word()).suggests(keys)
                                .executes(context -> get(context, types))))
                .then(Commands.literal("reset")
                        .then(Commands.argument("key", StringArgumentType.word()).suggests(keys)
                                .executes(context -> reset(context, types))))
                .then(Commands.literal("set")
                        .then(Commands.argument("key", StringArgumentType.word()).suggests(keys)
                                .then(Commands.argument("value", StringArgumentType.greedyString())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                values(context, types), builder))
                                        .executes(context -> set(context, types)))));
    }

    private static List<ModConfig> configs(Predicate<ModConfig.Type> types) {
        return ModConfigs.getModConfigs(UtilitiesExtras.MOD_ID).stream()
                .filter(config -> types.test(config.getType()))
                .toList();
    }

    private static Map<String, ModConfigSpec.ConfigValue<?>> entries(Predicate<ModConfig.Type> types) {
        Map<String, ModConfigSpec.ConfigValue<?>> result = new LinkedHashMap<>();
        for (ModConfig config : configs(types)) {
            if (config.getSpec() instanceof ModConfigSpec spec && spec.isLoaded()) {
                String file = config.getFileName();
                String name = file.substring(file.lastIndexOf('/') + 1).replace(".toml", "");
                collect(result, name, spec.getValues());
            }
        }
        return result;
    }

    private static void collect(Map<String, ModConfigSpec.ConfigValue<?>> result, String prefix, UnmodifiableConfig node) {
        node.valueMap().forEach((key, value) -> {
            String path = prefix + "." + key;
            if (value instanceof ModConfigSpec.ConfigValue<?> configValue) {
                result.put(path, configValue);
            } else if (value instanceof UnmodifiableConfig child) {
                collect(result, path, child);
            }
        });
    }

    private static int list(CommandSourceStack source, Predicate<ModConfig.Type> types, String filter) {
        int count = 0;
        for (Map.Entry<String, ModConfigSpec.ConfigValue<?>> entry : entries(types).entrySet()) {
            if (entry.getKey().contains(filter)) {
                show(source, entry.getKey(), entry.getValue());
                count++;
            }
        }
        return count;
    }

    private static void show(CommandSourceStack source, String key, ModConfigSpec.ConfigValue<?> value) {
        source.sendSuccess(() -> Component.literal(key + " = " + value.get()), false);
    }

    private static String shortName(String key) {
        return key.substring(key.lastIndexOf('.') + 1);
    }

    /** El nombre solo cuando no se repite; si no, la ruta completa. */
    private static List<String> names(Predicate<ModConfig.Type> types) {
        Set<String> keys = entries(types).keySet();
        return keys.stream()
                .map(key -> keys.stream().filter(other -> shortName(other).equals(shortName(key))).count() == 1
                        ? shortName(key) : key)
                .toList();
    }

    private static ModConfigSpec.ConfigValue<?> lookup(String key, Predicate<ModConfig.Type> types) {
        Map<String, ModConfigSpec.ConfigValue<?>> all = entries(types);
        if (all.containsKey(key)) {
            return all.get(key);
        }
        List<ModConfigSpec.ConfigValue<?>> matches = all.entrySet().stream()
                .filter(entry -> shortName(entry.getKey()).equals(key))
                .<ModConfigSpec.ConfigValue<?>>map(Map.Entry::getValue)
                .toList();
        return matches.size() == 1 ? matches.get(0) : null;
    }

    private static ModConfigSpec.ConfigValue<?> find(CommandContext<CommandSourceStack> context, Predicate<ModConfig.Type> types) {
        String key = StringArgumentType.getString(context, "key");
        ModConfigSpec.ConfigValue<?> value = lookup(key, types);
        if (value == null) {
            context.getSource().sendFailure(Component.literal("Unknown config key: " + key));
        }
        return value;
    }

    /** Valores que ofrece el autocompletado para la opción escrita. */
    private static List<String> values(CommandContext<CommandSourceStack> context, Predicate<ModConfig.Type> types) {
        ModConfigSpec.ConfigValue<?> value = lookup(StringArgumentType.getString(context, "key"), types);
        if (value == null) {
            return List.of();
        }
        Object fallback = value.getDefault();
        Set<String> options = new LinkedHashSet<>();
        if (fallback instanceof Boolean || value == TweaksConfig.KEEP_INVENTORY_DIMENSIONS) {
            options.add("true");
            options.add("false");
        }
        if (fallback instanceof Enum<?> current) {
            for (Enum<?> constant : current.getDeclaringClass().getEnumConstants()) {
                options.add(constant.name());
            }
        }
        if (fallback instanceof List<?>) {
            options.add("[]");
            if (shortName(StringArgumentType.getString(context, "key")).contains("Dimension")) {
                context.getSource().levels().forEach(level -> options.add(level.location().toString()));
            }
        }
        Object current = value.get();
        if (current instanceof List<?> list) {
            if (!list.isEmpty()) {
                options.add(String.join(",", list.stream().map(String::valueOf).toList()));
            }
        } else {
            options.add(String.valueOf(current));
            options.add(String.valueOf(fallback));
        }
        return List.copyOf(options);
    }

    private static int get(CommandContext<CommandSourceStack> context, Predicate<ModConfig.Type> types) {
        ModConfigSpec.ConfigValue<?> value = find(context, types);
        if (value == null) {
            return 0;
        }
        show(context.getSource(), StringArgumentType.getString(context, "key"), value);
        String comment = value.getSpec().getComment();
        if (comment != null) {
            context.getSource().sendSuccess(() -> Component.literal(comment), false);
        }
        return 1;
    }

    private static int set(CommandContext<CommandSourceStack> context, Predicate<ModConfig.Type> types) {
        ModConfigSpec.ConfigValue<?> value = find(context, types);
        if (value == null) {
            return 0;
        }
        String text = StringArgumentType.getString(context, "value").trim();
        if (value == TweaksConfig.KEEP_INVENTORY_DIMENSIONS
                && (text.equalsIgnoreCase("true") || text.equalsIgnoreCase("false"))) {
            return apply(context, value, keepInventoryHere(context.getSource(), Boolean.parseBoolean(text)));
        }
        Object parsed;
        try {
            parsed = parse(value.getDefault(), text);
        } catch (IllegalArgumentException exception) {
            parsed = null;
        }
        if (parsed == null || !value.getSpec().test(parsed)) {
            context.getSource().sendFailure(Component.literal("Invalid value: " + text));
            return 0;
        }
        return apply(context, value, parsed);
    }

    /** true o false valen para la dimensión donde está quien lo escribe. */
    private static List<String> keepInventoryHere(CommandSourceStack source, boolean keep) {
        String dimension = source.getLevel().dimension().location().toString();
        List<String> entries = new ArrayList<>(TweaksConfig.KEEP_INVENTORY_DIMENSIONS.get());
        entries.removeIf(entry -> entry.split(";", 2)[0].trim().equals(dimension));
        entries.add(keep ? dimension : dimension + ";false");
        return entries;
    }

    private static int reset(CommandContext<CommandSourceStack> context, Predicate<ModConfig.Type> types) {
        ModConfigSpec.ConfigValue<?> value = find(context, types);
        return value == null ? 0 : apply(context, value, value.getDefault());
    }

    @SuppressWarnings("unchecked")
    private static <T> int apply(CommandContext<CommandSourceStack> context, ModConfigSpec.ConfigValue<T> value, Object newValue) {
        value.set((T) newValue);
        value.save();
        String key = StringArgumentType.getString(context, "key");
        ModConfigSpec.RestartType restart = value.getSpec().restartType();
        String note = restart == ModConfigSpec.RestartType.NONE ? "" : " (needs " + restart.name().toLowerCase() + " restart)";
        context.getSource().sendSuccess(() -> Component.literal(key + " = " + newValue + note), true);
        return 1;
    }

    private static Object parse(Object defaultValue, String text) {
        if (defaultValue instanceof Boolean) {
            if (!text.equalsIgnoreCase("true") && !text.equalsIgnoreCase("false")) {
                return null;
            }
            return Boolean.parseBoolean(text);
        }
        if (defaultValue instanceof Integer) {
            return Integer.parseInt(text);
        }
        if (defaultValue instanceof Long) {
            return Long.parseLong(text);
        }
        if (defaultValue instanceof Double) {
            return Double.parseDouble(text);
        }
        if (defaultValue instanceof Enum<?> current) {
            return Arrays.stream(current.getDeclaringClass().getEnumConstants())
                    .filter(constant -> constant.name().equalsIgnoreCase(text))
                    .findFirst()
                    .orElse(null);
        }
        if (defaultValue instanceof List<?>) {
            // Comma separated; "[]" empties the list.
            String body = text.replaceAll("^\\[|]$", "");
            List<String> items = new ArrayList<>();
            for (String item : body.split(",")) {
                if (!item.isBlank()) {
                    items.add(item.trim().replace("\"", ""));
                }
            }
            return items;
        }
        return text;
    }

    /** Reads the files from disk again and applies them. */
    private static int reload(CommandSourceStack source, Predicate<ModConfig.Type> types) {
        int count = 0;
        for (ModConfig config : configs(types)) {
            IConfigSpec.ILoadedConfig loaded = config.getLoadedConfig();
            if (loaded == null || !(config.getSpec() instanceof ModConfigSpec spec)) {
                continue;
            }
            try (Reader reader = Files.newBufferedReader(config.getFullPath())) {
                CommentedConfig fromDisk = new TomlParser().parse(reader);
                if (!spec.isCorrect(fromDisk)) {
                    spec.correct(fromDisk);
                }
                loaded.config().putAll(fromDisk);
                spec.resetCaches(ModConfigSpec.RestartType.NONE);
                spec.afterReload();
                loaded.save();
                count++;
            } catch (IOException | RuntimeException exception) {
                source.sendFailure(Component.literal("Could not reload " + config.getFileName() + ": " + exception.getMessage()));
            }
        }
        int total = count;
        source.sendSuccess(() -> Component.literal("Reloaded " + total + " config file(s)"), true);
        return total;
    }
}
