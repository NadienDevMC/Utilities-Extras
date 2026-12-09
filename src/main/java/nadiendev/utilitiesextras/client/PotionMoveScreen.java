package nadiendev.utilitiesextras.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/** Drag the potion and armor HUDs with the mouse; positions are saved on close. */
public class PotionMoveScreen extends Screen {

    private final Screen parent;
    private final boolean inventory;
    private double pendingX;
    private double pendingY;
    private boolean draggingArmor;

    public PotionMoveScreen(Screen parent, boolean inventory) {
        super(Component.translatable("utilitiesextras.potionMove.title"));
        this.parent = parent;
        this.inventory = inventory;
        PotionHud.editingInventory = inventory;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        List<Rect2i> areas = PotionHud.slotAreas();
        if (areas.isEmpty()) {
            // Without active effects, a sample box marks the position.
            int size = ClientConfig.POTION_BOX_SIZE.get();
            int x = inventory ? (width - size) / 2 + ClientConfig.POTION_INVENTORY_OFFSET_X.get()
                    : MinimapArea.rightEdge(width) - ClientConfig.POTION_OFFSET_X.get() - size;
            int y = inventory ? ClientConfig.POTION_INVENTORY_OFFSET_Y.get() : ClientConfig.POTION_OFFSET_Y.get();
            graphics.fill(x, y, x + size, y + size, 0xD0151515);
            graphics.renderOutline(x, y, size, size, 0xFF35D6CF);
        } else {
            PotionHud.draw(graphics);
        }
        graphics.drawCenteredString(font, title, width / 2, height / 2, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("utilitiesextras.potionMove.help"),
                width / 2, height / 2 + 12, 0xFFAAAAAA);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        Rect2i armor = ArmorStatusHud.lastArea;
        draggingArmor = ClientConfig.ARMOR_MOVABLE.get() && armor != null && armor.contains((int) mouseX, (int) mouseY);
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        pendingX += dragX;
        pendingY += dragY;
        int stepX = (int) pendingX;
        int stepY = (int) pendingY;
        pendingX -= stepX;
        pendingY -= stepY;
        if (draggingArmor) {
            HudAnchor anchor = ClientConfig.ARMOR_ANCHOR.get();
            move(ClientConfig.ARMOR_OFFSET_X, anchor.isRight() ? -stepX : stepX);
            move(ClientConfig.ARMOR_OFFSET_Y, anchor.isBottom() ? -stepY : stepY);
            return true;
        }
        if (!ClientConfig.POTION_MOVABLE.get()) {
            return true;
        }
        // The normal position is measured from the right edge, so X is inverted.
        if (inventory) {
            move(ClientConfig.POTION_INVENTORY_OFFSET_X, stepX);
            move(ClientConfig.POTION_INVENTORY_OFFSET_Y, stepY);
        } else {
            move(ClientConfig.POTION_OFFSET_X, -stepX);
            move(ClientConfig.POTION_OFFSET_Y, stepY);
        }
        return true;
    }

    private static void move(ModConfigSpec.IntValue value, int step) {
        value.set(Math.clamp(value.get() + step, -4000, 4000));
    }

    @Override
    public void onClose() {
        ClientConfig.SPEC.save();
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
