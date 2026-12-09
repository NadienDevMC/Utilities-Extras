package nadiendev.utilitiesextras.client;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.registry.ContentItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;


/** Categoría de JEI: qué mob suelta cada disco y con qué probabilidad. */
final class DiscDropCategory implements IRecipeCategory<DiscSource> {

    static final RecipeType<DiscSource> TYPE =
            RecipeType.create(UtilitiesExtras.MOD_ID, "disc_drops", DiscSource.class);

    private final IDrawable icon;
    private final IDrawable slot;
    private final IDrawable arrow;

    DiscDropCategory(IGuiHelper gui) {
        icon = gui.createDrawableItemStack(new ItemStack(ContentItems.discs().getFirst().get()));
        slot = gui.getSlotDrawable();
        arrow = gui.createAnimatedRecipeArrow(40);
    }

    @Override
    public RecipeType<DiscSource> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("utilitiesextras.jei.disc_drops");
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return 150;
    }

    @Override
    public int getHeight() {
        return 44;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, DiscSource source, IFocusGroup focuses) {
        SpawnEggItem egg = source.mob() == null ? null : SpawnEggItem.byId(source.mob());
        if (egg != null) {
            builder.addInputSlot(36, 2).setBackground(slot, -1, -1).addItemStack(new ItemStack(egg));
        }
        builder.addOutputSlot(98, 2).setBackground(slot, -1, -1).addItemStack(source.disc());
    }

    @Override
    public void draw(DiscSource source, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        if (source.mob() != null) {
            arrow.draw(graphics, 63, 2);
        }
        Font font = Minecraft.getInstance().font;
        centered(graphics, font, source.title(), 22);
        centered(graphics, font, source.detail().get(), 33);
    }

    private void centered(GuiGraphics graphics, Font font, Component text, int y) {
        graphics.drawString(font, text, (getWidth() - font.width(text)) / 2, y, 0xFF404040, false);
    }
}
