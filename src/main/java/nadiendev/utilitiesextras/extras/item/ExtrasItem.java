package nadiendev.utilitiesextras.extras.item;

import nadiendev.utilitiesextras.extras.ExtrasFeature;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Ítem de una función desactivable, con su descripción en el tooltip. */
public class ExtrasItem extends Item {

    protected final ExtrasFeature feature;

    public ExtrasItem(ExtrasFeature feature, Properties properties) {
        super(properties);
        this.feature = feature;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        describe(getDescriptionId(stack), feature, tooltip);
    }

    public static void describe(String descriptionId, ExtrasFeature feature, List<Component> tooltip) {
        tooltip.add(Component.translatable(descriptionId + ".desc").withStyle(ChatFormatting.GRAY));
        if (!feature.enabled()) {
            tooltip.add(Component.translatable("tooltip.utilitiesextras.disabled").withStyle(ChatFormatting.RED));
        }
    }
}
