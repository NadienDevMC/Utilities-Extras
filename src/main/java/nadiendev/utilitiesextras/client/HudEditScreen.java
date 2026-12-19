package nadiendev.utilitiesextras.client;

import nadiendev.utilitiesextras.content.ContentConfig;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/**
 * Editor de HUD: todos a la vez en su sitio, se arrastran con el ratón y cada uno tiene un engranaje
 * con sus opciones. La idea es la del editor de HUD de Draconic Evolution; el código es propio.
 */
public class HudEditScreen extends Screen {

    private static final int GEAR = 11;
    private static final int LINE = 14;

    /** Un HUD en pantalla y la zona que ocupó en el último dibujado. */
    private static final class Handle {
        private final HudElement element;
        private Rect2i area = new Rect2i(0, 0, 0, 0);

        private Handle(HudElement element) {
            this.element = element;
        }
    }

    private final Screen parent;
    private final List<Handle> handles = HudElement.all().stream().map(Handle::new).toList();
    private Handle dragging;
    private int grabX;
    private int grabY;
    private Handle menuOwner;
    private int menuX;
    private int menuY;
    private int menuWidth;

    public HudEditScreen(Screen parent, boolean inventory) {
        super(Component.translatable("utilitiesextras.hudEdit.title"));
        this.parent = parent;
        PotionHud.editingInventory = inventory;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 6, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("utilitiesextras.hudEdit.help"),
                width / 2, height / 2 + 6, 0xFFAAAAAA);

        // Color que recorre el arcoíris, para que las cajas se vean sobre cualquier fondo.
        int accent = 0xFF000000 | Mth.hsvToRgb((Util.getMillis() % 4000L) / 4000F, 0.8F, 1F);
        for (Handle handle : handles) {
            handle.area = handle.element.render(graphics);
            drawBox(graphics, handle, accent, mouseX, mouseY);
        }
        if (menuOwner != null) {
            drawMenu(graphics, mouseX, mouseY);
        }
    }

    private void drawBox(GuiGraphics graphics, Handle handle, int accent, int mouseX, int mouseY) {
        Rect2i area = handle.area;
        boolean on = handle.element.enabled.get();
        boolean active = dragging == handle || menuOwner == null && area.contains(mouseX, mouseY);
        graphics.pose().pushPose();
        // Por delante de los iconos y del retrato.
        graphics.pose().translate(0, 0, 700);
        if (!on) {
            graphics.fill(area.getX(), area.getY(), area.getX() + area.getWidth(), area.getY() + area.getHeight(), 0xB0202020);
        }
        graphics.renderOutline(area.getX() - 1, area.getY() - 1, area.getWidth() + 2, area.getHeight() + 2,
                on ? accent : 0xFF777777);
        if (active || !on) {
            Component label = on ? handle.element.name
                    : Component.translatable("utilitiesextras.hudEdit.disabled", handle.element.name);
            int half = font.width(label) / 2;
            int center = Math.clamp(area.getX() + area.getWidth() / 2, half + 2, Math.max(half + 2, width - half - 2));
            // Encima de la caja, o debajo si no cabe.
            int y = area.getY() > 12 ? area.getY() - 11 : area.getY() + area.getHeight() + 3;
            graphics.fill(center - half - 2, y - 1, center + half + 2, y + 9, 0xC0000000);
            graphics.drawCenteredString(font, label, center, y, 0xFFFFFFFF);
        }
        Rect2i gear = gear(area);
        boolean hover = gear.contains(mouseX, mouseY);
        graphics.fill(gear.getX(), gear.getY(), gear.getX() + GEAR, gear.getY() + GEAR, hover ? 0xF0505050 : 0xF0101010);
        graphics.drawCenteredString(font, "⚙", gear.getX() + GEAR / 2 + 1, gear.getY() + 2, hover ? accent : 0xFFFFFFFF);
        graphics.pose().popPose();
    }

    /** El engranaje va en la esquina superior derecha de la caja, sin salirse de la pantalla. */
    private Rect2i gear(Rect2i area) {
        int x = Math.clamp(area.getX() + area.getWidth() - GEAR, 0, Math.max(0, width - GEAR));
        int y = Math.clamp(area.getY(), 0, Math.max(0, height - GEAR));
        return new Rect2i(x, y, GEAR, GEAR);
    }

    /** Se reconstruye en cada uso para que los textos muestren el valor actual. */
    private List<HudElement.Option> menu() {
        HudElement element = menuOwner.element;
        List<HudElement.Option> options = new ArrayList<>();
        options.add(element.enabledOption());
        options.addAll(element.options());
        if (element.movable()) {
            options.add(new HudElement.Option(Component.translatable("utilitiesextras.hudEdit.reset"),
                    element::resetPosition));
        }
        return options;
    }

    private void drawMenu(GuiGraphics graphics, int mouseX, int mouseY) {
        List<HudElement.Option> options = menu();
        menuWidth = options.stream().mapToInt(option -> font.width(option.label())).max().orElse(0) + 10;
        int menuHeight = options.size() * LINE + 4;
        menuX = Math.clamp(menuX, 0, Math.max(0, width - menuWidth));
        menuY = Math.clamp(menuY, 0, Math.max(0, height - menuHeight));
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 900);
        graphics.fill(menuX, menuY, menuX + menuWidth, menuY + menuHeight, 0xF0101010);
        graphics.renderOutline(menuX, menuY, menuWidth, menuHeight, 0xFF8A8A8A);
        for (int i = 0; i < options.size(); i++) {
            int y = menuY + 2 + i * LINE;
            if (mouseX >= menuX && mouseX < menuX + menuWidth && mouseY >= y && mouseY < y + LINE) {
                graphics.fill(menuX + 1, y, menuX + menuWidth - 1, y + LINE, 0x40FFFFFF);
            }
            graphics.drawString(font, options.get(i).label(), menuX + 5, y + 3, 0xFFFFFFFF);
        }
        graphics.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (menuOwner != null) {
            List<HudElement.Option> options = menu();
            int index = (int) Math.floor((mouseY - menuY - 2) / LINE);
            if (mouseX >= menuX && mouseX < menuX + menuWidth && index >= 0 && index < options.size()) {
                options.get(index).action().run();
                click();
            } else {
                menuOwner = null;
            }
            return true;
        }
        // El último dibujado está encima, así que se revisa primero.
        for (int i = handles.size() - 1; i >= 0; i--) {
            Handle handle = handles.get(i);
            boolean onGear = gear(handle.area).contains((int) mouseX, (int) mouseY);
            if (!onGear && !handle.area.contains((int) mouseX, (int) mouseY)) {
                continue;
            }
            if (onGear || button == 1 || !handle.element.movable()) {
                menuOwner = handle;
                menuX = (int) mouseX;
                menuY = (int) mouseY;
                click();
            } else {
                dragging = handle;
                grabX = (int) mouseX - handle.area.getX();
                grabY = (int) mouseY - handle.area.getY();
            }
            return true;
        }
        return true;
    }

    private void click() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging == null) {
            return false;
        }
        Rect2i area = dragging.area;
        int x = Math.clamp((int) mouseX - grabX, 0, Math.max(0, width - area.getWidth()));
        int y = Math.clamp((int) mouseY - grabY, 0, Math.max(0, height - area.getHeight()));
        dragging.element.moveTo(x, y, area, width, height);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = null;
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (super.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        if (minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return false;
    }

    @Override
    public void onClose() {
        ClientConfig.SPEC.save();
        ContentConfig.CLIENT_SPEC.save();
        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        PotionHud.editingInventory = null;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
