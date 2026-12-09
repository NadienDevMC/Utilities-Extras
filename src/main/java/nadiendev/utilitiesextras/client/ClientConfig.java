package nadiendev.utilitiesextras.client;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.TranslatableEnum;

import java.util.Locale;
import java.util.function.Predicate;

/** Todos los valores se leen en el momento de usarlos, así que recargar el archivo se nota sin reiniciar. */
public final class ClientConfig {

    private static final String KEY = "utilitiesextras.configuration.client.";
    private static final Predicate<Object> HEX_COLOR = o -> o instanceof String s && s.matches("#?[0-9a-fA-F]{6}");

    public enum Orientation implements TranslatableEnum {
        VERTICAL, HORIZONTAL;

        @Override
        public Component getTranslatedName() {
            return Component.translatable(KEY + "orientation." + name().toLowerCase(Locale.ROOT));
        }
    }

    public enum DurabilityMode implements TranslatableEnum {
        VALUE, PERCENT;

        @Override
        public Component getTranslatedName() {
            return Component.translatable(KEY + "durabilityMode." + name().toLowerCase(Locale.ROOT));
        }
    }

    public static final ModConfigSpec SPEC;

    // HUD de pociones
    public static final ModConfigSpec.BooleanValue POTION_ENABLED;
    public static final ModConfigSpec.BooleanValue POTION_IN_INVENTORY;
    public static final ModConfigSpec.BooleanValue POTION_CENTER_WITH_JEI;
    public static final ModConfigSpec.BooleanValue POTION_MOVABLE;
    public static final ModConfigSpec.IntValue POTION_INVENTORY_OFFSET_X;
    public static final ModConfigSpec.IntValue POTION_INVENTORY_OFFSET_Y;
    public static final ModConfigSpec.IntValue POTION_OFFSET_X;
    public static final ModConfigSpec.IntValue POTION_OFFSET_Y;
    public static final ModConfigSpec.IntValue POTION_BOX_SIZE;
    public static final ModConfigSpec.IntValue POTION_PER_ROW;
    public static final ModConfigSpec.BooleanValue POTION_SHOW_LEVEL;

    // Armor Status HUD
    public static final ModConfigSpec.BooleanValue ARMOR_ENABLED;
    public static final ModConfigSpec.BooleanValue ARMOR_MOVABLE;
    public static final ModConfigSpec.EnumValue<HudAnchor> ARMOR_ANCHOR;
    public static final ModConfigSpec.EnumValue<Orientation> ARMOR_ORIENTATION;
    public static final ModConfigSpec.IntValue ARMOR_OFFSET_X;
    public static final ModConfigSpec.IntValue ARMOR_OFFSET_Y;
    public static final ModConfigSpec.BooleanValue ARMOR_SHOW_ARMOR;
    public static final ModConfigSpec.BooleanValue ARMOR_SHOW_HELD;
    public static final ModConfigSpec.BooleanValue ARMOR_SHOW_ARROWS;
    public static final ModConfigSpec.BooleanValue ARMOR_SHOW_TEXT;
    public static final ModConfigSpec.EnumValue<DurabilityMode> ARMOR_DURABILITY_MODE;
    public static final ModConfigSpec.BooleanValue ARMOR_SHOW_MAX;
    public static final ModConfigSpec.BooleanValue ARMOR_SHOW_NAMES;
    public static final ModConfigSpec.BooleanValue ARMOR_SHOW_BAR;
    public static final ModConfigSpec.IntValue ARMOR_THRESHOLD_MEDIUM;
    public static final ModConfigSpec.IntValue ARMOR_THRESHOLD_LOW;
    public static final ModConfigSpec.IntValue ARMOR_THRESHOLD_CRITICAL;
    public static final ModConfigSpec.ConfigValue<String> ARMOR_COLOR_HIGH;
    public static final ModConfigSpec.ConfigValue<String> ARMOR_COLOR_MEDIUM;
    public static final ModConfigSpec.ConfigValue<String> ARMOR_COLOR_LOW;
    public static final ModConfigSpec.ConfigValue<String> ARMOR_COLOR_CRITICAL;

    // Números de daño
    public static final ModConfigSpec.BooleanValue NUMBERS_ENABLED;
    public static final ModConfigSpec.BooleanValue NUMBERS_HEALING;
    public static final ModConfigSpec.BooleanValue NUMBERS_OWN_PLAYER;
    public static final ModConfigSpec.BooleanValue NUMBERS_SEE_THROUGH;
    public static final ModConfigSpec.IntValue NUMBERS_RANGE;
    public static final ModConfigSpec.DoubleValue NUMBERS_SCALE;
    public static final ModConfigSpec.ConfigValue<String> NUMBERS_COLOR_DAMAGE;
    public static final ModConfigSpec.ConfigValue<String> NUMBERS_COLOR_HEAL;

    // Panel de la entidad apuntada
    public static final ModConfigSpec.BooleanValue PANEL_ENABLED;
    public static final ModConfigSpec.EnumValue<HudAnchor> PANEL_ANCHOR;
    public static final ModConfigSpec.IntValue PANEL_OFFSET_X;
    public static final ModConfigSpec.IntValue PANEL_OFFSET_Y;
    public static final ModConfigSpec.IntValue PANEL_RANGE;
    public static final ModConfigSpec.IntValue PANEL_LINGER_TICKS;
    public static final ModConfigSpec.BooleanValue PANEL_SHOW_MODEL;
    public static final ModConfigSpec.BooleanValue PANEL_SHOW_ARMOR;
    public static final ModConfigSpec.DoubleValue PANEL_SCALE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        section(b, "potionHud");
        POTION_ENABLED = bool(b, "potionEnabled", true);
        POTION_IN_INVENTORY = bool(b, "potionInInventory", true);
        POTION_CENTER_WITH_JEI = bool(b, "potionCenterWithJei", true);
        POTION_MOVABLE = bool(b, "potionMovable", false);
        POTION_INVENTORY_OFFSET_X = integer(b, "potionInventoryOffsetX", 0, -4000, 4000);
        POTION_INVENTORY_OFFSET_Y = integer(b, "potionInventoryOffsetY", 2, -4000, 4000);
        POTION_OFFSET_X = integer(b, "potionOffsetX", 2, -4000, 4000);
        POTION_OFFSET_Y = integer(b, "potionOffsetY", 2, -4000, 4000);
        POTION_BOX_SIZE = integer(b, "potionBoxSize", 26, 22, 64);
        POTION_PER_ROW = integer(b, "potionPerRow", 8, 1, 64);
        POTION_SHOW_LEVEL = bool(b, "potionShowLevel", false);
        b.pop();

        section(b, "armorHud");
        ARMOR_ENABLED = bool(b, "armorEnabled", true);
        ARMOR_MOVABLE = bool(b, "armorMovable", false);
        ARMOR_ANCHOR = enumeration(b, "armorAnchor", HudAnchor.BOTTOM_LEFT);
        ARMOR_ORIENTATION = enumeration(b, "armorOrientation", Orientation.VERTICAL);
        ARMOR_OFFSET_X = integer(b, "armorOffsetX", 2, -4000, 4000);
        ARMOR_OFFSET_Y = integer(b, "armorOffsetY", 2, -4000, 4000);
        ARMOR_SHOW_ARMOR = bool(b, "armorShowArmor", true);
        ARMOR_SHOW_HELD = bool(b, "armorShowHeld", true);
        ARMOR_SHOW_ARROWS = bool(b, "armorShowArrows", true);
        ARMOR_SHOW_TEXT = bool(b, "armorShowText", true);
        ARMOR_DURABILITY_MODE = enumeration(b, "armorDurabilityMode", DurabilityMode.VALUE);
        ARMOR_SHOW_MAX = bool(b, "armorShowMax", false);
        ARMOR_SHOW_NAMES = bool(b, "armorShowNames", false);
        ARMOR_SHOW_BAR = bool(b, "armorShowBar", true);
        ARMOR_THRESHOLD_MEDIUM = integer(b, "armorThresholdMedium", 60, 0, 100);
        ARMOR_THRESHOLD_LOW = integer(b, "armorThresholdLow", 30, 0, 100);
        ARMOR_THRESHOLD_CRITICAL = integer(b, "armorThresholdCritical", 10, 0, 100);
        ARMOR_COLOR_HIGH = color(b, "armorColorHigh", "#FFFFFF");
        ARMOR_COLOR_MEDIUM = color(b, "armorColorMedium", "#FFFF55");
        ARMOR_COLOR_LOW = color(b, "armorColorLow", "#FFAA00");
        ARMOR_COLOR_CRITICAL = color(b, "armorColorCritical", "#FF5555");
        b.pop();

        section(b, "damageNumbers");
        NUMBERS_ENABLED = bool(b, "numbersEnabled", true);
        NUMBERS_HEALING = bool(b, "numbersHealing", true);
        NUMBERS_OWN_PLAYER = bool(b, "numbersOwnPlayer", false);
        NUMBERS_SEE_THROUGH = bool(b, "numbersSeeThrough", false);
        NUMBERS_RANGE = integer(b, "numbersRange", 48, 4, 256);
        NUMBERS_SCALE = b.translation(KEY + "numbersScale").defineInRange("numbersScale", 1.0, 0.25, 4.0);
        NUMBERS_COLOR_DAMAGE = color(b, "numbersColorDamage", "#FF4040");
        NUMBERS_COLOR_HEAL = color(b, "numbersColorHeal", "#40FF40");
        b.pop();

        section(b, "targetPanel");
        PANEL_ENABLED = bool(b, "panelEnabled", true);
        PANEL_ANCHOR = enumeration(b, "panelAnchor", HudAnchor.TOP_LEFT);
        PANEL_OFFSET_X = integer(b, "panelOffsetX", 2, -4000, 4000);
        PANEL_OFFSET_Y = integer(b, "panelOffsetY", 2, -4000, 4000);
        PANEL_RANGE = integer(b, "panelRange", 32, 4, 128);
        PANEL_LINGER_TICKS = integer(b, "panelLingerTicks", 30, 0, 200);
        PANEL_SHOW_MODEL = bool(b, "panelShowModel", true);
        PANEL_SHOW_ARMOR = bool(b, "panelShowArmor", false);
        PANEL_SCALE = b.translation(KEY + "panelScale").defineInRange("panelScale", 1.0, 0.5, 3.0);
        b.pop();

        SPEC = b.build();
    }

    private ClientConfig() {
    }

    public static int rgb(ModConfigSpec.ConfigValue<String> value) {
        return Integer.parseInt(value.get().replace("#", ""), 16);
    }

    private static void section(ModConfigSpec.Builder b, String name) {
        b.translation(KEY + name).push(name);
    }

    private static ModConfigSpec.BooleanValue bool(ModConfigSpec.Builder b, String name, boolean def) {
        return b.translation(KEY + name).define(name, def);
    }

    private static ModConfigSpec.IntValue integer(ModConfigSpec.Builder b, String name, int def, int min, int max) {
        return b.translation(KEY + name).defineInRange(name, def, min, max);
    }

    private static <E extends Enum<E>> ModConfigSpec.EnumValue<E> enumeration(ModConfigSpec.Builder b, String name, E def) {
        return b.translation(KEY + name).defineEnum(name, def);
    }

    private static ModConfigSpec.ConfigValue<String> color(ModConfigSpec.Builder b, String name, String def) {
        return b.translation(KEY + name).define(name, def, HEX_COLOR);
    }
}
