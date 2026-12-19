package nadiendev.utilitiesextras.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class ArmorStatusHud {

    private static final int ICON = 16;
    private static final int PADDING = 2;
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    /** Un elemento del HUD: icono más texto opcional (nombre y/o valor). */
    private record Entry(ItemStack stack, List<Component> lines, int color, int textWidth) {
        int width() {
            return ICON + (textWidth > 0 ? PADDING + textWidth : 0);
        }
    }

    private ArmorStatusHud() {
    }

    static void renderLayer(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || player.isSpectator() || !ClientConfig.ARMOR_ENABLED.get()
                || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen() || mc.screen instanceof HudEditScreen) {
            return;
        }
        draw(graphics, false);
    }

    /**
     * Dibuja el HUD y devuelve la zona ocupada ({@code null} si no hay nada que mostrar).
     * Con {@code preview}, sin equipo se usa una armadura de muestra.
     */
    static Rect2i draw(GuiGraphics graphics, boolean preview) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        List<Entry> entries = collect(player, mc.font);
        if (entries.isEmpty() && preview) {
            for (var item : List.of(Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS)) {
                entries.add(entry(player, new ItemStack(item), mc.font));
            }
        }
        if (entries.isEmpty()) {
            return null;
        }

        boolean vertical = ClientConfig.ARMOR_ORIENTATION.get() == ClientConfig.Orientation.VERTICAL;
        HudAnchor anchor = ClientConfig.ARMOR_ANCHOR.get();
        int rowHeight = ClientConfig.ARMOR_SHOW_TEXT.get() && ClientConfig.ARMOR_SHOW_NAMES.get() ? 20 : ICON;
        int width = 0;
        int height = 0;
        for (Entry entry : entries) {
            if (vertical) {
                width = Math.max(width, entry.width());
                height += rowHeight + PADDING;
            } else {
                width += entry.width() + PADDING * 2;
                height = rowHeight;
            }
        }
        if (vertical) {
            height -= PADDING;
        } else {
            width -= PADDING * 2;
        }

        int x = anchor.x(graphics.guiWidth(), width, ClientConfig.ARMOR_OFFSET_X.get());
        int y = anchor.y(graphics.guiHeight(), height, ClientConfig.ARMOR_OFFSET_Y.get());
        Rect2i area = new Rect2i(x, y, width, height);
        // En vertical y pegado a la derecha, el icono va a la derecha y el texto a su izquierda.
        boolean mirrored = vertical && anchor.isRight();
        for (Entry entry : entries) {
            int entryX = mirrored ? x + width - entry.width() : x;
            drawEntry(graphics, mc.font, entry, entryX, y, rowHeight, mirrored);
            if (vertical) {
                y += rowHeight + PADDING;
            } else {
                x += entry.width() + PADDING * 2;
            }
        }
        return area;
    }

    private static void drawEntry(GuiGraphics graphics, Font font, Entry entry, int x, int y, int rowHeight, boolean mirrored) {
        int iconX = mirrored ? x + entry.width() - ICON : x;
        int iconY = y + (rowHeight - ICON) / 2;
        graphics.renderItem(entry.stack(), iconX, iconY);
        if (ClientConfig.ARMOR_SHOW_BAR.get()) {
            // La cantidad ya sale en el texto: aquí se pasa vacía.
            graphics.renderItemDecorations(font, entry.stack(), iconX, iconY, "");
        }
        List<Component> lines = entry.lines();
        int lineY = y + (rowHeight - lines.size() * 10) / 2 + 1;
        for (int i = 0; i < lines.size(); i++) {
            Component line = lines.get(i);
            int textX = mirrored ? iconX - PADDING - font.width(line) : iconX + ICON + PADDING;
            // La última línea es el valor y lleva el color según el daño; el nombre va en blanco.
            int color = i == lines.size() - 1 ? entry.color() : 0xFFFFFF;
            graphics.drawString(font, line, textX, lineY, 0xFF000000 | color, true);
            lineY += 10;
        }
    }

    private static List<Entry> collect(LocalPlayer player, Font font) {
        List<Entry> entries = new ArrayList<>();
        if (ClientConfig.ARMOR_SHOW_ARMOR.get()) {
            for (EquipmentSlot slot : ARMOR) {
                ItemStack stack = player.getItemBySlot(slot);
                if (!stack.isEmpty()) {
                    entries.add(entry(player, stack, font));
                }
            }
        }
        if (ClientConfig.ARMOR_SHOW_HELD.get()) {
            for (ItemStack stack : List.of(player.getMainHandItem(), player.getOffhandItem())) {
                if (!stack.isEmpty()) {
                    entries.add(entry(player, stack, font));
                }
            }
        }
        if (ClientConfig.ARMOR_SHOW_ARROWS.get()) {
            ItemStack weapon = player.getMainHandItem();
            if (!(weapon.getItem() instanceof ProjectileWeaponItem)) {
                weapon = player.getOffhandItem();
            }
            if (weapon.getItem() instanceof ProjectileWeaponItem item) {
                entries.add(arrows(player, weapon, item, font));
            }
        }
        return entries;
    }

    private static Entry arrows(LocalPlayer player, ItemStack weapon, ProjectileWeaponItem item, Font font) {
        ItemStack shown = player.getProjectile(weapon);
        if (shown.isEmpty()) {
            shown = new ItemStack(Items.ARROW);
        }
        int count = count(player, item.getAllSupportedProjectiles(weapon));
        List<Component> lines = new ArrayList<>();
        if (ClientConfig.ARMOR_SHOW_TEXT.get()) {
            lines.add(Component.literal(Integer.toString(count)));
        }
        int color = ClientConfig.rgb(count == 0 ? ClientConfig.ARMOR_COLOR_CRITICAL : ClientConfig.ARMOR_COLOR_HIGH);
        return new Entry(shown.copyWithCount(1), lines, color, widest(font, lines));
    }

    private static Entry entry(LocalPlayer player, ItemStack stack, Font font) {
        List<Component> lines = new ArrayList<>();
        int color = ClientConfig.rgb(ClientConfig.ARMOR_COLOR_HIGH);
        String value = null;
        if (stack.isDamageableItem()) {
            int max = stack.getMaxDamage();
            int left = max - stack.getDamageValue();
            int percent = Math.round(100.0F * left / Math.max(1, max));
            color = damageColor(percent);
            if (ClientConfig.ARMOR_DURABILITY_MODE.get() == ClientConfig.DurabilityMode.PERCENT) {
                value = percent + "%";
            } else {
                value = ClientConfig.ARMOR_SHOW_MAX.get() ? left + "/" + max : Integer.toString(left);
            }
        } else if (stack.isStackable()) {
            value = Integer.toString(count(player, other -> ItemStack.isSameItemSameComponents(stack, other)));
        }
        if (ClientConfig.ARMOR_SHOW_TEXT.get()) {
            if (ClientConfig.ARMOR_SHOW_NAMES.get()) {
                lines.add(stack.getHoverName());
            }
            if (value != null) {
                lines.add(Component.literal(value));
            } else {
                color = 0xFFFFFF;
            }
        }
        return new Entry(stack, lines, color, widest(font, lines));
    }

    private static int widest(Font font, List<Component> lines) {
        int width = 0;
        for (Component line : lines) {
            width = Math.max(width, font.width(line));
        }
        return width;
    }

    private static int count(LocalPlayer player, Predicate<ItemStack> filter) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && filter.test(stack)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static int damageColor(int percent) {
        if (percent <= ClientConfig.ARMOR_THRESHOLD_CRITICAL.get()) {
            return ClientConfig.rgb(ClientConfig.ARMOR_COLOR_CRITICAL);
        }
        if (percent <= ClientConfig.ARMOR_THRESHOLD_LOW.get()) {
            return ClientConfig.rgb(ClientConfig.ARMOR_COLOR_LOW);
        }
        if (percent <= ClientConfig.ARMOR_THRESHOLD_MEDIUM.get()) {
            return ClientConfig.rgb(ClientConfig.ARMOR_COLOR_MEDIUM);
        }
        return ClientConfig.rgb(ClientConfig.ARMOR_COLOR_HIGH);
    }
}
