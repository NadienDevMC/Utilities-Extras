package nadiendev.utilitiesextras.extras.item;

import nadiendev.utilitiesextras.extras.ExtrasFeature;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** Bloque de una función desactivable: desactivada, no se puede colocar. */
public class ExtrasBlockItem extends BlockItem {

    private final ExtrasFeature feature;

    public ExtrasBlockItem(ExtrasFeature feature, Block block, Properties properties) {
        super(block, properties);
        this.feature = feature;
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        return feature.enabled() ? super.place(context) : InteractionResult.FAIL;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        ExtrasItem.describe(getDescriptionId(), feature, tooltip);
    }
}
