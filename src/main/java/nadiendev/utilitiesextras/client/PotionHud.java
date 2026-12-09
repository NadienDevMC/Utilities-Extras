package nadiendev.utilitiesextras.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class PotionHud {

    private static final int GAP = 2;
    private static final int BACKGROUND = 0xD0151515;
    private static final int BORDER = 0xFF8A8A8A;
    private static final int BORDER_AMBIENT = 0xFF35D6CF;
    private static final int BAR_BACKGROUND = 0xFF000000;

    /** Mientras se mueve el HUD: true = posición de inventario, false = la normal, null = no se está moviendo. */
    static Boolean editingInventory;

    /** Mayor duración vista y última duración de cada efecto, para la barra. */
    private static final Map<Holder<MobEffect>, int[]> DURATIONS = new HashMap<>();

    private record Slot(MobEffectInstance effect, Rect2i area) {
    }

    private PotionHud() {
    }

    static void tick(LocalPlayer player) {
        DURATIONS.keySet().removeIf(effect -> !player.hasEffect(effect));
        for (MobEffectInstance effect : player.getActiveEffects()) {
            track(effect);
        }
    }

    static void clear() {
        DURATIONS.clear();
    }

    private static int[] track(MobEffectInstance effect) {
        int duration = effect.getDuration();
        int[] data = DURATIONS.computeIfAbsent(effect.getEffect(), key -> new int[]{duration, duration});
        // Si la duración sube es que el efecto se ha renovado.
        if (duration > data[1] || duration > data[0]) {
            data[0] = duration;
        }
        data[1] = duration;
        return data;
    }

    static void renderLayer(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) {
            return;
        }
        // En las pantallas con inventario se dibuja desde el evento de la pantalla, para que no quede oscurecido.
        if (mc.screen instanceof AbstractContainerScreen<?> && ClientConfig.POTION_IN_INVENTORY.get()) {
            return;
        }
        draw(graphics);
    }

    static void renderInContainer(GuiGraphics graphics, AbstractContainerScreen<?> screen) {
        if (!ClientConfig.POTION_IN_INVENTORY.get()) {
            return;
        }
        graphics.pose().pushPose();
        graphics.pose().translate(-screen.getGuiLeft(), -screen.getGuiTop(), 0);
        draw(graphics);
        graphics.pose().popPose();
    }

    /** Zonas ocupadas en coordenadas de GUI, para que JEI no las tape. */
    public static List<Rect2i> areas() {
        List<Rect2i> areas = new ArrayList<>();
        if (ClientConfig.SPEC.isLoaded() && ClientConfig.POTION_IN_INVENTORY.get()) {
            for (Slot slot : layout()) {
                areas.add(slot.area());
            }
        }
        return areas;
    }

    static boolean usesInventoryPosition() {
        if (editingInventory != null) {
            return editingInventory;
        }
        return Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> && ClientConfig.POTION_IN_INVENTORY.get()
                && ClientConfig.POTION_CENTER_WITH_JEI.get() && ModList.get().isLoaded("jei");
    }

    static List<Rect2i> slotAreas() {
        return layout().stream().map(Slot::area).toList();
    }

    private static List<Slot> layout() {
        Minecraft mc = Minecraft.getInstance();
        List<Slot> slots = new ArrayList<>();
        if (mc.player == null || !ClientConfig.POTION_ENABLED.get() || mc.player.getActiveEffects().isEmpty()) {
            return slots;
        }
        List<MobEffectInstance> good = new ArrayList<>();
        List<MobEffectInstance> bad = new ArrayList<>();
        for (MobEffectInstance effect : mc.player.getActiveEffects().stream().sorted().toList()) {
            if (effect.showIcon() && IClientMobEffectExtensions.of(effect).isVisibleInGui(effect)) {
                (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL ? bad : good).add(effect);
            }
        }
        int size = ClientConfig.POTION_BOX_SIZE.get();
        int perRow = ClientConfig.POTION_PER_ROW.get();
        int width = mc.getWindow().getGuiScaledWidth();
        // Con un inventario abierto y JEI, la esquina es de JEI: las filas van arriba, centradas.
        boolean centered = usesInventoryPosition();
        int right = MinimapArea.rightEdge(width) - ClientConfig.POTION_OFFSET_X.get();
        int y = centered ? ClientConfig.POTION_INVENTORY_OFFSET_Y.get() : ClientConfig.POTION_OFFSET_Y.get();
        int shift = ClientConfig.POTION_INVENTORY_OFFSET_X.get();
        for (List<MobEffectInstance> group : List.of(good, bad)) {
            for (int i = 0; i < group.size(); i++) {
                int inRow = Math.min(perRow, group.size() - (i / perRow) * perRow);
                int rowRight = centered ? (width + inRow * (size + GAP) - GAP) / 2 + shift : right;
                int x = rowRight - size - (i % perRow) * (size + GAP);
                int rowY = y + (i / perRow) * (size + GAP);
                slots.add(new Slot(group.get(i), new Rect2i(x, rowY, size, size)));
            }
            y += ((group.size() + perRow - 1) / perRow) * (size + GAP);
        }
        return slots;
    }

    static void draw(GuiGraphics graphics) {
        for (Slot slot : layout()) {
            drawSlot(graphics, slot);
        }
    }

    private static void drawSlot(GuiGraphics graphics, Slot slot) {
        Minecraft mc = Minecraft.getInstance();
        MobEffectInstance effect = slot.effect();
        int x = slot.area().getX();
        int y = slot.area().getY();
        int size = slot.area().getWidth();

        graphics.fill(x, y, x + size, y + size, BACKGROUND);
        graphics.renderOutline(x, y, size, size, effect.isAmbient() ? BORDER_AMBIENT : BORDER);

        int icon = size - 8;
        int iconX = x + (size - icon) / 2;
        int iconY = y + (size - icon) / 2;
        RenderSystem.enableBlend();
        if (!IClientMobEffectExtensions.of(effect).renderGuiIcon(effect, mc.gui, graphics, iconX - 3, iconY - 3, 0, 1.0F)) {
            TextureAtlasSprite sprite = mc.getMobEffectTextures().get(effect.getEffect());
            graphics.blit(iconX, iconY, 0, icon, icon, sprite);
        }

        int barWidth = size - 4;
        int filled = barWidth;
        if (!effect.isInfiniteDuration()) {
            int max = Math.max(1, track(effect)[0]);
            filled = Math.clamp(Math.round(barWidth * (float) effect.getDuration() / max), 0, barWidth);
        }
        int barY = y + size - 4;
        graphics.fill(x + 2, barY, x + 2 + barWidth, barY + 2, BAR_BACKGROUND);
        graphics.fill(x + 2, barY, x + 2 + filled, barY + 2, 0xFF000000 | effect.getEffect().value().getColor());

        drawSmall(graphics, mc.font, time(effect), x + 2, y + 2);
        if (ClientConfig.POTION_SHOW_LEVEL.get() && effect.getAmplifier() > 0) {
            String level = Integer.toString(effect.getAmplifier() + 1);
            drawSmall(graphics, mc.font, level, x + size - 2 - mc.font.width(level) * 0.65F, y + size - 11);
        }
    }

    private static void drawSmall(GuiGraphics graphics, Font font, String text, float x, float y) {
        graphics.pose().pushPose();
        // Z alto para que quede por delante del icono.
        graphics.pose().translate(x, y, 200);
        graphics.pose().scale(0.65F, 0.65F, 1);
        graphics.drawString(font, text, 0, 0, 0xFFFFFFFF, true);
        graphics.pose().popPose();
    }

    private static String time(MobEffectInstance effect) {
        if (effect.isInfiniteDuration()) {
            return "∞";
        }
        float tickRate = Minecraft.getInstance().level.tickRateManager().tickrate();
        int seconds = (int) (effect.getDuration() / tickRate);
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }
}
