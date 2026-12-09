package nadiendev.utilitiesextras.extras.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

/** Botón lateral cuadrado con un icono de 12x12 y la descripción de su estado. */
class IndexerButton extends AbstractButton {

    static final int SIZE = 18;

    private final Supplier<String[]> icon;
    private final Supplier<Component> state;
    private final Runnable action;

    IndexerButton(int x, int y, Supplier<String[]> icon, Supplier<Component> state, Runnable action) {
        super(x, y, SIZE, SIZE, state.get());
        this.icon = icon;
        this.state = state;
        this.action = action;
        refresh();
    }

    private void refresh() {
        setMessage(state.get());
        setTooltip(Tooltip.create(state.get()));
    }

    @Override
    public void onPress() {
        action.run();
        refresh();
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int x = getX();
        int y = getY();
        graphics.fill(x, y, x + SIZE, y + SIZE, isHoveredOrFocused() ? 0xFFFFFFFF : 0xFF000000);
        graphics.fill(x + 1, y + 1, x + SIZE - 1, y + SIZE - 1, 0xFF555555);
        graphics.fill(x + 1, y + 1, x + SIZE - 2, y + SIZE - 2, 0xFFFFFFFF);
        graphics.fill(x + 2, y + 2, x + SIZE - 2, y + SIZE - 2, 0xFFC6C6C6);
        String[] rows = icon.get();
        for (int row = 0; row < rows.length; row++) {
            for (int column = 0; column < rows[row].length(); column++) {
                int color = color(rows[row].charAt(column));
                if (color != 0) {
                    graphics.fill(x + 3 + column, y + 3 + row, x + 4 + column, y + 4 + row, color);
                }
            }
        }
    }

    private static int color(char pixel) {
        return switch (pixel) {
            case '#' -> 0xFF373737;
            case 'g' -> 0xFF2E9E3A;
            case 'r' -> 0xFFB02A20;
            case 'b' -> 0xFF2F62B5;
            default -> 0;
        };
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
