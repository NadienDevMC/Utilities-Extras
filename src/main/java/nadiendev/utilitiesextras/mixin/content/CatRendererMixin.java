package nadiendev.utilitiesextras.mixin.content;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import nadiendev.utilitiesextras.content.client.CatSpin;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.world.entity.animal.Cat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CatRenderer.class)
public class CatRendererMixin {

    @Inject(method = "setupRotations(Lnet/minecraft/world/entity/animal/Cat;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V",
            at = @At("HEAD"))
    private void utilitiesextras$spin(Cat cat, PoseStack pose, float bob, float bodyYaw, float partialTick,
                                      float scale, CallbackInfo callback) {
        if (CatSpin.isSpinning(cat)) {
            pose.mulPose(Axis.YP.rotationDegrees((cat.level().getGameTime() % 360 + partialTick) * 40.0F));
        }
    }
}
