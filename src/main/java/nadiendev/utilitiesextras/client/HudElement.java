package nadiendev.utilitiesextras.client;

import nadiendev.utilitiesextras.content.ContentConfig;
import nadiendev.utilitiesextras.content.client.CatSpin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.TranslatableEnum;

import java.util.List;

/** Un HUD que se puede colocar y configurar desde {@link HudEditScreen}. */
abstract class HudElement {

    private static final String KEY = "utilitiesextras.configuration.client.";

    /** Una línea del menú del engranaje: el texto con su valor y qué hace al pulsarla. */
    record Option(Component label, Runnable action) {
    }

    final Component name;
    final ModConfigSpec.BooleanValue enabled;
    private final String enabledKey;

    private HudElement(String id, String enabledKey, ModConfigSpec.BooleanValue enabled) {
        this.name = Component.translatable("utilitiesextras.hudEdit." + id);
        this.enabledKey = enabledKey;
        this.enabled = enabled;
    }

    Option enabledOption() {
        return toggle(enabledKey, enabled);
    }

    /** Falso para lo que no tiene un sitio fijo en pantalla: solo ofrece sus opciones. */
    boolean movable() {
        return true;
    }

    /** Dibuja el HUD (con contenido de muestra si ahora no hay nada) y devuelve la zona que ocupa. */
    abstract Rect2i render(GuiGraphics graphics);

    /** Guarda como posición la esquina superior izquierda indicada. */
    abstract void moveTo(int x, int y, Rect2i area, int screenWidth, int screenHeight);

    /** Opciones propias, sin contar "activado" ni "restablecer posición". */
    abstract List<Option> options();

    abstract void resetPosition();

    static List<HudElement> all() {
        return List.of(new Potions(), new Armor(), new Target(), new Cat(), new Numbers());
    }

    /** Las claves que empiezan por "cat" son de la config de content, que no usa el prefijo del cliente. */
    private static Option toggle(String key, ModConfigSpec.BooleanValue value) {
        return new Option(label(key, value.get() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF),
                () -> value.set(!value.get()));
    }

    private static <E extends Enum<E> & TranslatableEnum> Option cycle(String key, ModConfigSpec.EnumValue<E> value) {
        E current = value.get();
        return new Option(label(key, current.getTranslatedName()), () -> {
            E[] all = current.getDeclaringClass().getEnumConstants();
            value.set(all[(current.ordinal() + 1) % all.length]);
        });
    }

    private static Component label(String key, Component value) {
        String prefix = key.startsWith("cat") ? "utilitiesextras.configuration." : KEY;
        return Component.translatable(prefix + key).append(": ").append(value);
    }

    private static void reset(ModConfigSpec.ConfigValue<?>... values) {
        for (ModConfigSpec.ConfigValue<?> value : values) {
            resetOne(value);
        }
    }

    private static <T> void resetOne(ModConfigSpec.ConfigValue<T> value) {
        value.set(value.getDefault());
    }

    /**
     * Elige el borde o esquina más cercano y guarda la distancia a él, para que el HUD
     * siga en su sitio al cambiar la resolución o la escala de la interfaz.
     */
    private static void snap(ModConfigSpec.EnumValue<HudAnchor> anchorValue, ModConfigSpec.IntValue offsetX,
                             ModConfigSpec.IntValue offsetY, int x, int y, Rect2i area, int screenWidth, int screenHeight) {
        int centerX = x + area.getWidth() / 2;
        int centerY = y + area.getHeight() / 2;
        int column = centerX < screenWidth / 3 ? 0 : centerX > screenWidth * 2 / 3 ? 2 : 1;
        int row = centerY < screenHeight / 3 ? 0 : centerY > screenHeight * 2 / 3 ? 2 : 1;
        // No hay ancla en el centro de la pantalla: se usa el lateral más cercano.
        if (column == 1 && row == 1) {
            column = centerX < screenWidth / 2 ? 0 : 2;
        }
        HudAnchor anchor = HudAnchor.of(column, row);
        anchorValue.set(anchor);
        // anchor.x/y con offset 0 da el origen; a la derecha y abajo el offset crece hacia dentro.
        int dx = x - anchor.x(screenWidth, area.getWidth(), 0);
        int dy = y - anchor.y(screenHeight, area.getHeight(), 0);
        set(offsetX, anchor.isRight() ? -dx : dx);
        set(offsetY, anchor.isBottom() ? -dy : dy);
    }

    private static void set(ModConfigSpec.IntValue value, int amount) {
        value.set(Math.clamp(amount, -4000, 4000));
    }

    private static final class Potions extends HudElement {
        private Potions() {
            super("potion", "potionEnabled", ClientConfig.POTION_ENABLED);
        }

        @Override
        Rect2i render(GuiGraphics graphics) {
            return PotionHud.drawPreview(graphics);
        }

        @Override
        void moveTo(int x, int y, Rect2i area, int screenWidth, int screenHeight) {
            if (PotionHud.usesInventoryPosition()) {
                set(ClientConfig.POTION_INVENTORY_OFFSET_X, x - (screenWidth - area.getWidth()) / 2);
                set(ClientConfig.POTION_INVENTORY_OFFSET_Y, y);
            } else {
                // Las pociones crecen hacia la izquierda desde el borde derecho libre.
                set(ClientConfig.POTION_OFFSET_X, MinimapArea.rightEdge(screenWidth) - x - area.getWidth());
                set(ClientConfig.POTION_OFFSET_Y, y);
            }
        }

        @Override
        List<Option> options() {
            return List.of(toggle("potionInInventory", ClientConfig.POTION_IN_INVENTORY),
                    toggle("potionCenterWithJei", ClientConfig.POTION_CENTER_WITH_JEI),
                    toggle("potionShowLevel", ClientConfig.POTION_SHOW_LEVEL));
        }

        @Override
        void resetPosition() {
            if (PotionHud.usesInventoryPosition()) {
                reset(ClientConfig.POTION_INVENTORY_OFFSET_X, ClientConfig.POTION_INVENTORY_OFFSET_Y);
            } else {
                reset(ClientConfig.POTION_OFFSET_X, ClientConfig.POTION_OFFSET_Y);
            }
        }
    }

    private static final class Armor extends HudElement {
        private Armor() {
            super("armor", "armorEnabled", ClientConfig.ARMOR_ENABLED);
        }

        @Override
        Rect2i render(GuiGraphics graphics) {
            return ArmorStatusHud.draw(graphics, true);
        }

        @Override
        void moveTo(int x, int y, Rect2i area, int screenWidth, int screenHeight) {
            snap(ClientConfig.ARMOR_ANCHOR, ClientConfig.ARMOR_OFFSET_X, ClientConfig.ARMOR_OFFSET_Y,
                    x, y, area, screenWidth, screenHeight);
        }

        @Override
        List<Option> options() {
            return List.of(cycle("armorOrientation", ClientConfig.ARMOR_ORIENTATION),
                    cycle("armorDurabilityMode", ClientConfig.ARMOR_DURABILITY_MODE),
                    toggle("armorShowText", ClientConfig.ARMOR_SHOW_TEXT),
                    toggle("armorShowNames", ClientConfig.ARMOR_SHOW_NAMES),
                    toggle("armorShowBar", ClientConfig.ARMOR_SHOW_BAR));
        }

        @Override
        void resetPosition() {
            reset(ClientConfig.ARMOR_ANCHOR, ClientConfig.ARMOR_OFFSET_X, ClientConfig.ARMOR_OFFSET_Y);
        }
    }

    private static final class Target extends HudElement {
        private Target() {
            super("target", "panelEnabled", ClientConfig.PANEL_ENABLED);
        }

        @Override
        Rect2i render(GuiGraphics graphics) {
            return TargetPanel.drawPreview(graphics);
        }

        @Override
        void moveTo(int x, int y, Rect2i area, int screenWidth, int screenHeight) {
            snap(ClientConfig.PANEL_ANCHOR, ClientConfig.PANEL_OFFSET_X, ClientConfig.PANEL_OFFSET_Y,
                    x, y, area, screenWidth, screenHeight);
        }

        @Override
        List<Option> options() {
            return List.of(toggle("panelShowModel", ClientConfig.PANEL_SHOW_MODEL),
                    toggle("panelShowArmor", ClientConfig.PANEL_SHOW_ARMOR));
        }

        @Override
        void resetPosition() {
            reset(ClientConfig.PANEL_ANCHOR, ClientConfig.PANEL_OFFSET_X, ClientConfig.PANEL_OFFSET_Y);
        }
    }

    /** Imagen del gato que gira. */
    private static final class Cat extends HudElement {
        private Cat() {
            super("cat", "catSpinOverlay", ContentConfig.CAT_SPIN_OVERLAY);
        }

        @Override
        Rect2i render(GuiGraphics graphics) {
            return CatSpin.draw(graphics, true);
        }

        @Override
        void moveTo(int x, int y, Rect2i area, int screenWidth, int screenHeight) {
            snap(ContentConfig.CAT_SPIN_ANCHOR, ContentConfig.CAT_SPIN_OFFSET_X, ContentConfig.CAT_SPIN_OFFSET_Y,
                    x, y, area, screenWidth, screenHeight);
        }

        @Override
        List<Option> options() {
            return List.of(toggle("catSpin", ContentConfig.CAT_SPIN));
        }

        @Override
        void resetPosition() {
            reset(ContentConfig.CAT_SPIN_ANCHOR, ContentConfig.CAT_SPIN_OFFSET_X, ContentConfig.CAT_SPIN_OFFSET_Y);
        }
    }

    /** Los números de daño salen sobre cada criatura: aquí solo se muestran de muestra y se configuran. */
    private static final class Numbers extends HudElement {
        private Numbers() {
            super("numbers", "numbersEnabled", ClientConfig.NUMBERS_ENABLED);
        }

        @Override
        boolean movable() {
            return false;
        }

        @Override
        Rect2i render(GuiGraphics graphics) {
            Font font = Minecraft.getInstance().font;
            Rect2i area = new Rect2i(graphics.guiWidth() / 2 - 30, graphics.guiHeight() / 2 - 44, 60, 22);
            graphics.drawString(font, "-7", area.getX() + 8, area.getY() + 7,
                    0xFF000000 | ClientConfig.rgb(ClientConfig.NUMBERS_COLOR_DAMAGE), true);
            graphics.drawString(font, "+3", area.getX() + 30, area.getY() + 7,
                    0xFF000000 | ClientConfig.rgb(ClientConfig.NUMBERS_COLOR_HEAL), true);
            return area;
        }

        @Override
        void moveTo(int x, int y, Rect2i area, int screenWidth, int screenHeight) {
        }

        @Override
        List<Option> options() {
            return List.of(toggle("numbersHealing", ClientConfig.NUMBERS_HEALING),
                    toggle("numbersOwnPlayer", ClientConfig.NUMBERS_OWN_PLAYER),
                    toggle("numbersSeeThrough", ClientConfig.NUMBERS_SEE_THROUGH));
        }

        @Override
        void resetPosition() {
        }
    }
}
