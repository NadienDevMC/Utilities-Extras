package nadiendev.utilitiesextras.content.client;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.content.entity.AbstractNautilus;
import nadiendev.utilitiesextras.content.inventory.NautilusInventoryMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

class NautilusInventoryScreen extends AbstractContainerScreen<NautilusInventoryMenu> {

    private static final ResourceLocation BACKGROUND = UtilitiesExtras.id("textures/gui/container/nautilus.png");
    private static final ResourceLocation SLOT = UtilitiesExtras.id("container/slot");
    private static final ResourceLocation SADDLE = UtilitiesExtras.id("container/slot/saddle");
    private static final ResourceLocation ARMOR = UtilitiesExtras.id("container/slot/nautilus_armor_inventory");

    NautilusInventoryScreen(NautilusInventoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        AbstractNautilus nautilus = menu.nautilus();
        if (nautilus == null) {
            return;
        }
        if (nautilus.canWearEquipment()) {
            slot(graphics, menu.slots.get(0), SADDLE);
            slot(graphics, menu.slots.get(1), ARMOR);
        }
        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, leftPos + 26, topPos + 18, leftPos + 78,
                topPos + 70, 17, 0.25F, mouseX, mouseY, nautilus);
    }

    private void slot(GuiGraphics graphics, Slot slot, ResourceLocation icon) {
        graphics.blitSprite(SLOT, leftPos + slot.x - 1, topPos + slot.y - 1, 18, 18);
        if (!slot.hasItem()) {
            graphics.blitSprite(icon, leftPos + slot.x, topPos + slot.y, 16, 16);
        }
    }
}
