package nadiendev.utilitiesextras.mixin.world;

import nadiendev.utilitiesextras.world.portal.VerticalEndFrames;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.EnderEyeItem;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnderEyeItem.class)
public abstract class EnderEyeItemMixin {

    @Inject(method = "useOn", at = @At("RETURN"))
    private void utilitiesextras$openVertical(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (!context.getLevel().isClientSide && cir.getReturnValue().consumesAction()) {
            VerticalEndFrames.tryOpen(context.getLevel(), context.getClickedPos());
        }
    }
}
