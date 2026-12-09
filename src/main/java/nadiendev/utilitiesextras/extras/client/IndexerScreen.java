package nadiendev.utilitiesextras.extras.client;

import nadiendev.utilitiesextras.extras.ExtrasClientConfig;
import nadiendev.utilitiesextras.extras.ExtrasClientConfig.IndexerSort;
import nadiendev.utilitiesextras.extras.indexer.IndexerEntry;
import nadiendev.utilitiesextras.extras.indexer.IndexerMenu;
import nadiendev.utilitiesextras.extras.indexer.IndexerOrder;
import nadiendev.utilitiesextras.extras.indexer.IndexerRequestPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Disposición del indexador de Extra Utilities 2: panel de crafteo a un lado; en la ventana,
 * índice de 9x4 con buscador, búfer de recuperación, búfer de transferencia e inventario.
 * Clic pide un ítem; con mayúsculas, un montón.
 */
public class IndexerScreen extends AbstractContainerScreen<IndexerMenu> {

    private static final int COLUMNS = 9;
    private static final int ROWS = 4;
    private static final int GRID_X = IndexerMenu.MAIN_X + 4;
    private static final int GRID_Y = IndexerMenu.GRID_Y;
    private static final int MAIN_WIDTH = 186;
    private static final int PANEL_WIDTH = 108;
    private static final int SEARCH_WIDTH = 90;
    private static final int SCROLL_X = IndexerMenu.MAIN_X + 170;

    /** El buscador de JEI, si está; la última búsqueda se recuerda durante la partida. */
    private static Supplier<String> sharedSearch;
    private static Consumer<String> shareSearch;
    private static String lastSearch = "";

    public static void shareSearch(Supplier<String> get, Consumer<String> set) {
        sharedSearch = get;
        shareSearch = set;
    }

    private static boolean synced() {
        return sharedSearch != null && ExtrasClientConfig.INDEXER_SYNC_JEI.get();
    }

    /** Ordenada según la preferencia del jugador. */
    private final List<IndexerEntry> index = new ArrayList<>();
    private final List<IndexerEntry> shown = new ArrayList<>();
    private EditBox search;
    private int seenVersion;
    private int scroll;

    public IndexerScreen(IndexerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = IndexerMenu.MAIN_X + MAIN_WIDTH;
        imageHeight = IndexerMenu.INVENTORY_Y + 80;
        titleLabelX = IndexerMenu.MAIN_X + 5;
        titleLabelY = 5;
    }

    @Override
    protected void init() {
        super.init();
        search = new EditBox(font, leftPos + IndexerMenu.MAIN_X + MAIN_WIDTH - SEARCH_WIDTH - 4, topPos + 3,
                SEARCH_WIDTH, 12, Component.translatable("gui.utilitiesextras.search"));
        search.setHint(Component.translatable("gui.utilitiesextras.search"));
        if (synced()) {
            lastSearch = sharedSearch.get();
        }
        search.setValue(lastSearch);
        search.setResponder(text -> {
            lastSearch = text;
            if (synced()) {
                shareSearch.accept(text);
            }
            scroll = 0;
            filter();
        });
        addRenderableWidget(search);
        addButtons();
        sort();
    }

    /** Columna de botones junto a la ventana, debajo del panel de crafteo. */
    private void addButtons() {
        int x = leftPos + IndexerMenu.MAIN_X - IndexerButton.SIZE - 2;
        int y = topPos + IndexerMenu.CRAFT_Y + 68;
        if (sharedSearch != null) {
            addRenderableWidget(new IndexerButton(x, y,
                    () -> synced() ? IndexerIcons.SYNC_ON : IndexerIcons.SYNC_OFF,
                    () -> Component.translatable(
                            synced() ? "gui.utilitiesextras.indexer_sync_on" : "gui.utilitiesextras.indexer_sync_off"),
                    () -> {
                        save(ExtrasClientConfig.INDEXER_SYNC_JEI, !ExtrasClientConfig.INDEXER_SYNC_JEI.get());
                        if (synced()) {
                            shareSearch.accept(lastSearch);
                        }
                    }));
            y += IndexerButton.SIZE + 2;
        }
        addRenderableWidget(new IndexerButton(x, y,
                () -> switch (ExtrasClientConfig.INDEXER_SORT.get()) {
                    case NAME -> IndexerIcons.SORT_NAME;
                    case AMOUNT -> IndexerIcons.SORT_AMOUNT;
                    case MOD -> IndexerIcons.SORT_MOD;
                },
                () -> Component.translatable("gui.utilitiesextras.indexer_sort_"
                        + ExtrasClientConfig.INDEXER_SORT.get().name().toLowerCase(Locale.ROOT)),
                () -> {
                    IndexerSort[] values = IndexerSort.values();
                    save(ExtrasClientConfig.INDEXER_SORT,
                            values[(ExtrasClientConfig.INDEXER_SORT.get().ordinal() + 1) % values.length]);
                    scroll = 0;
                    sort();
                }));
        addRenderableWidget(new IndexerButton(x, y + IndexerButton.SIZE + 2,
                () -> ExtrasClientConfig.INDEXER_SORT_DESCENDING.get() ? IndexerIcons.DESCENDING
                        : IndexerIcons.ASCENDING,
                () -> Component.translatable(ExtrasClientConfig.INDEXER_SORT_DESCENDING.get()
                        ? "gui.utilitiesextras.indexer_descending" : "gui.utilitiesextras.indexer_ascending"),
                () -> {
                    save(ExtrasClientConfig.INDEXER_SORT_DESCENDING,
                            !ExtrasClientConfig.INDEXER_SORT_DESCENDING.get());
                    scroll = 0;
                    sort();
                }));
    }

    private static <T> void save(ModConfigSpec.ConfigValue<T> option, T value) {
        option.set(value);
        option.save();
    }

    /** Lo que se escriba en JEI con la pantalla abierta pasa al buscador. */
    @Override
    protected void containerTick() {
        super.containerTick();
        if (synced() && !sharedSearch.get().equals(lastSearch)) {
            search.setValue(sharedSearch.get());
        }
    }

    private void sort() {
        Comparator<IndexerEntry> byName = Comparator.comparing(entry -> entry.stack().getHoverName().getString(),
                String.CASE_INSENSITIVE_ORDER);
        Comparator<IndexerEntry> order = switch (ExtrasClientConfig.INDEXER_SORT.get()) {
            case NAME -> byName;
            case AMOUNT -> Comparator.comparingLong(IndexerEntry::count).thenComparing(byName);
            case MOD -> Comparator.<IndexerEntry, String>comparing(
                            entry -> BuiltInRegistries.ITEM.getKey(entry.stack().getItem()).getNamespace())
                    .thenComparing(byName);
        };
        index.sort(ExtrasClientConfig.INDEXER_SORT_DESCENDING.get() ? order.reversed() : order);
        filter();
    }

    private void update() {
        seenVersion = menu.version();
        index.clear();
        index.addAll(menu.entries());
        sort();
    }

    private void filter() {
        String[] words = lastSearch.toLowerCase(Locale.ROOT).trim().split("\\s+");
        shown.clear();
        for (IndexerEntry entry : index) {
            if (words[0].isEmpty() || matches(entry.stack(), words)) {
                shown.add(entry);
            }
        }
        scroll = Math.min(scroll, maxScroll());
    }

    /** Como en el original, cada palabra puede estar en cualquier línea de la descripción; "@mod" filtra por mod. */
    private boolean matches(ItemStack stack, String[] words) {
        String namespace = BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace();
        List<String> lines = Screen.getTooltipFromItem(minecraft, stack).stream()
                .map(line -> line.getString().toLowerCase(Locale.ROOT))
                .toList();
        for (String word : words) {
            if (word.startsWith("@") ? !namespace.contains(word.substring(1))
                    : lines.stream().noneMatch(line -> line.contains(word))) {
                return false;
            }
        }
        return true;
    }

    private int maxScroll() {
        return Math.max(0, (shown.size() + COLUMNS - 1) / COLUMNS - ROWS);
    }

    private IndexerEntry entryAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - GRID_X;
        double y = mouseY - topPos - GRID_Y;
        if (!menu.powered() || x < 0 || y < 0 || x >= COLUMNS * 18 || y >= ROWS * 18) {
            return null;
        }
        int position = (scroll + (int) y / 18) * COLUMNS + (int) x / 18;
        return position < shown.size() ? shown.get(position) : null;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (seenVersion != menu.version()) {
            update();
        }
        super.render(graphics, mouseX, mouseY, partialTick);
        IndexerEntry hovered = entryAt(mouseX, mouseY);
        if (hovered != null && menu.getCarried().isEmpty()) {
            graphics.renderComponentTooltip(font, Screen.getTooltipFromItem(minecraft, hovered.stack()), mouseX, mouseY);
        } else if (mouseX >= leftPos + titleLabelX && mouseX < leftPos + titleLabelX + font.width(title)
                && mouseY >= topPos + titleLabelY && mouseY < topPos + titleLabelY + font.lineHeight) {
            graphics.renderTooltip(font,
                    Component.translatable("gui.utilitiesextras.indexer_inventories", menu.inventories()),
                    mouseX, mouseY);
        } else {
            renderTooltip(graphics, mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0x404040, false);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        window(graphics, leftPos, topPos + IndexerMenu.CRAFT_Y - 6, PANEL_WIDTH, 66);
        window(graphics, leftPos + IndexerMenu.MAIN_X, topPos, MAIN_WIDTH, imageHeight);
        for (Slot slot : menu.slots) {
            cell(graphics, leftPos + slot.x - 1, topPos + slot.y - 1);
        }
        // Flecha hacia el resultado.
        int arrowX = leftPos + 63;
        int arrowY = topPos + IndexerMenu.CRAFT_Y + 27;
        graphics.fill(arrowX, arrowY - 2, arrowX + 12, arrowY + 1, 0xFF8B8B8B);
        for (int i = 0; i < 7; i++) {
            graphics.fill(arrowX + 12 + i, arrowY - 7 + i, arrowX + 13 + i, arrowY + 6 - i, 0xFF8B8B8B);
        }

        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                int x = leftPos + GRID_X + column * 18;
                int y = topPos + GRID_Y + row * 18;
                cell(graphics, x, y);
                int position = (scroll + row) * COLUMNS + column;
                if (!menu.powered()) {
                    // Como en el original: sin energía las casillas quedan tapadas.
                    graphics.fill(x, y, x + 18, y + 18, 0x80000000);
                } else if (position < shown.size()) {
                    IndexerEntry entry = shown.get(position);
                    graphics.renderItem(entry.stack(), x + 1, y + 1);
                    graphics.renderItemDecorations(font, entry.stack(), x + 1, y + 1, "");
                    clock(graphics, entry.stack(), x + 1, y + 1);
                    count(graphics, Long.toString(entry.count()), x + 17, y + 17);
                }
            }
        }

        int scrollX = leftPos + SCROLL_X;
        int scrollY = topPos + GRID_Y;
        int height = ROWS * 18;
        graphics.fill(scrollX, scrollY, scrollX + 12, scrollY + height, 0xFF373737);
        graphics.fill(scrollX + 1, scrollY + 1, scrollX + 11, scrollY + height - 1, 0xFF8B8B8B);
        int knob = maxScroll() == 0 ? 0 : (height - 17) * scroll / maxScroll();
        window(graphics, scrollX + 1, scrollY + 1 + knob, 10, 15);
    }

    private static void window(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, 0xFF000000);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xFF555555);
        graphics.fill(x + 1, y + 1, x + width - 3, y + height - 3, 0xFFFFFFFF);
        graphics.fill(x + 3, y + 3, x + width - 3, y + height - 3, 0xFFC6C6C6);
    }

    private static void cell(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 18, y + 18, 0xFF373737);
        graphics.fill(x + 1, y + 1, x + 18, y + 18, 0xFFFFFFFF);
        graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
    }

    /** Reloj sobre el ítem pedido: se va cerrando hasta que llega. */
    private void clock(GuiGraphics graphics, ItemStack stack, int x, int y) {
        for (IndexerOrder order : menu.orders()) {
            if (!ItemStack.isSameItemSameComponents(order.stack(), stack)) {
                continue;
            }
            double left = Math.PI * 2 * order.countdown() / Math.max(1, order.total());
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 180.0F);
            for (int px = 0; px < 18; px++) {
                for (int py = 0; py < 18; py++) {
                    // Ángulo desde las doce, en el sentido del reloj.
                    double angle = Math.atan2(px - 8.5D, 8.5D - py);
                    if ((angle < 0 ? angle + Math.PI * 2 : angle) >= Math.PI * 2 - left) {
                        graphics.fill(x + px - 1, y + py - 1, x + px, y + py, 0x80000000);
                    }
                }
            }
            graphics.pose().popPose();
            return;
        }
    }

    /** Cantidad en letra pequeña, por encima del ítem. */
    private void count(GuiGraphics graphics, String text, int right, int bottom) {
        graphics.pose().pushPose();
        graphics.pose().translate(right, bottom, 200.0F);
        graphics.pose().scale(0.5F, 0.5F, 1.0F);
        graphics.drawString(font, text, -font.width(text), -font.lineHeight + 1, 0xFFFFFF, true);
        graphics.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        IndexerEntry entry = entryAt(mouseX, mouseY);
        if (entry != null && button == 0 && menu.getCarried().isEmpty()) {
            PacketDistributor.sendToServer(
                    new IndexerRequestPayload(menu.containerId, entry.stack(), hasShiftDown()));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int button) {
        // El hueco entre el panel y la ventana cuenta como fuera.
        boolean inMain = mouseX >= guiLeft + IndexerMenu.MAIN_X && mouseX < guiLeft + imageWidth
                && mouseY >= guiTop && mouseY < guiTop + imageHeight;
        boolean inPanel = mouseX >= guiLeft && mouseX < guiLeft + PANEL_WIDTH
                && mouseY >= guiTop + IndexerMenu.CRAFT_Y - 6 && mouseY < guiTop + IndexerMenu.CRAFT_Y + 60;
        return !inMain && !inPanel;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(scrollY)));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Con el buscador activo, la tecla del inventario no cierra la pantalla.
        if (search.isFocused() && keyCode != GLFW.GLFW_KEY_ESCAPE) {
            return search.keyPressed(keyCode, scanCode, modifiers) || search.canConsumeInput();
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
