package nadiendev.utilitiesextras.client;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.TranslatableEnum;

import java.util.Locale;

/** Punto de la pantalla al que se pega un HUD. Los offsets empujan hacia dentro (o a la derecha/abajo si está centrado). */
public enum HudAnchor implements TranslatableEnum {
    TOP_LEFT(0, 0),
    TOP_CENTER(1, 0),
    TOP_RIGHT(2, 0),
    MIDDLE_LEFT(0, 1),
    MIDDLE_RIGHT(2, 1),
    BOTTOM_LEFT(0, 2),
    BOTTOM_CENTER(1, 2),
    BOTTOM_RIGHT(2, 2);

    private final int column;
    private final int row;

    HudAnchor(int column, int row) {
        this.column = column;
        this.row = row;
    }

    static HudAnchor of(int column, int row) {
        for (HudAnchor anchor : values()) {
            if (anchor.column == column && anchor.row == row) {
                return anchor;
            }
        }
        return TOP_LEFT;
    }

    public boolean isRight() {
        return column == 2;
    }

    public boolean isBottom() {
        return row == 2;
    }

    public int x(int screenWidth, int width, int offset) {
        return switch (column) {
            case 0 -> offset;
            case 1 -> (screenWidth - width) / 2 + offset;
            default -> screenWidth - width - offset;
        };
    }

    public int y(int screenHeight, int height, int offset) {
        return switch (row) {
            case 0 -> offset;
            case 1 -> (screenHeight - height) / 2 + offset;
            default -> screenHeight - height - offset;
        };
    }

    @Override
    public Component getTranslatedName() {
        return Component.translatable("utilitiesextras.configuration.client.anchor." + name().toLowerCase(Locale.ROOT));
    }
}
