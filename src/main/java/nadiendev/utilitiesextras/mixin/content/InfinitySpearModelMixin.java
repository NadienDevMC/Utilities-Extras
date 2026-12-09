package nadiendev.utilitiesextras.mixin.content;

import com.mojang.blaze3d.vertex.PoseStack;
import nadiendev.utilitiesextras.content.item.InfinitySpearItem;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Avaritia solo dibuja su efecto cósmico si el modelo que recibe ItemRenderer es el suyo; dentro de
 * separate_transforms hay que entregarle ya el modelo del icono.
 */
@Mixin(ItemRenderer.class)
public class InfinitySpearModelMixin {

    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
    private BakedModel utilitiesextras$infinityIcon(BakedModel model, ItemStack stack, ItemDisplayContext context) {
        boolean icon = context == ItemDisplayContext.GUI || context == ItemDisplayContext.GROUND
                || context == ItemDisplayContext.FIXED;
        return icon && stack.getItem() instanceof InfinitySpearItem
                ? model.applyTransform(context, new PoseStack(), false)
                : model;
    }
}
