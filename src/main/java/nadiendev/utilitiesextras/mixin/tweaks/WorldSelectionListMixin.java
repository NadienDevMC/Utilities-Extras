package nadiendev.utilitiesextras.mixin.tweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import nadiendev.utilitiesextras.tweaks.TweaksClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WorldSelectionList.class)
public abstract class WorldSelectionListMixin {

    @WrapOperation(method = "loadLevels", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/worldselection/CreateWorldScreen;openFresh(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/screens/Screen;)V"))
    private void utilitiesextras$keepEmptyList(Minecraft minecraft, Screen lastScreen, Operation<Void> original) {
        if (!TweaksClientConfig.isOn(TweaksClientConfig.EMPTY_WORLD_LIST)) {
            original.call(minecraft, lastScreen);
        }
    }
}
