package nadiendev.utilitiesextras.mixin.tweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import nadiendev.utilitiesextras.tweaks.TweaksClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Cambiar de nivel pinta un fotograma de la pantalla de carga: se omite, salvo al entrar o tras morir. */
@Mixin(Minecraft.class)
public abstract class SeamlessLevelChangeMixin {

    @Shadow
    public ClientLevel level;
    @Shadow
    public LocalPlayer player;
    @Shadow
    public Entity cameraEntity;
    @Shadow
    @Final
    private SoundManager soundManager;

    @WrapOperation(method = "setLevel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;updateScreenAndTick(Lnet/minecraft/client/gui/screens/Screen;)V"))
    private void utilitiesextras$noLoadingFrame(Minecraft minecraft, Screen screen, Operation<Void> original) {
        if (level != null && player != null && !player.isDeadOrDying()
                && TweaksClientConfig.isOn(TweaksClientConfig.SEAMLESS_DIMENSION_CHANGE)) {
            soundManager.stop();
            cameraEntity = null;
            return;
        }
        original.call(minecraft, screen);
    }
}
