package nadiendev.utilitiesextras.mixin.content;

import nadiendev.utilitiesextras.content.VanillaSpears;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.spearcore.item.BaseSpearItem;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** La lanza de madera no se podía reparar y la de piedra solo con roca. */
@Mixin(BaseSpearItem.class)
public abstract class SpearRepairMixin {

    @Inject(method = "isValidRepairItem", at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$vanillaRepair(ItemStack stack, ItemStack material,
                                               CallbackInfoReturnable<Boolean> cir) {
        Item item = (Item) (Object) this;
        if (!VanillaSpears.applies(item)) {
            return;
        }
        String path = BuiltInRegistries.ITEM.getKey(item).getPath();
        if (path.equals("wooden_spear")) {
            cir.setReturnValue(material.is(ItemTags.PLANKS));
        } else if (path.equals("stone_spear")) {
            cir.setReturnValue(material.is(ItemTags.STONE_TOOL_MATERIALS));
        }
    }
}
