package nadiendev.utilitiesextras.mixin.tweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * The Jade overlay of the Allthemodium Teleport Pad asks the pad for its partner dimension, which does not know the Twilight
 * Forest, so it read "Unknown Dimension". It now shows the Mining dimension there, and in the Mining dimension it also mentions
 * the return to the Twilight Forest.
 */
@Pseudo
@Mixin(targets = "com.thevortex.allthemodium.compat.jade.ATMJadePlugin$TeleportPadComponentProvider", remap = false)
public abstract class AtmJadeTeleportPadMixin {

    private static final ResourceKey<Level> UE_TWILIGHT = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath("twilightforest", "twilight_forest"));
    private static final ResourceKey<Level> UE_MINING = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath("allthemodium", "mining"));

    @WrapOperation(method = "appendTooltip(Lsnownee/jade/api/ITooltip;Lsnownee/jade/api/BlockAccessor;Lsnownee/jade/api/config/IPluginConfig;)V",
            at = @At(value = "INVOKE", target = "Lcom/thevortex/allthemodium/blocks/TeleportPad;getPartner(Lnet/minecraft/resources/ResourceKey;I)Lnet/minecraft/resources/ResourceKey;"),
            require = 0)
    private ResourceKey<Level> utilitiesextras$twilightPartner(ResourceKey<Level> current, int mode,
            Operation<ResourceKey<Level>> original) {
        ResourceKey<Level> result = original.call(current, mode);
        return result == null && UE_TWILIGHT.equals(current) && TweaksConfig.isOn(TweaksConfig.ATM_TWILIGHT_TELEPORT_PAD)
                ? UE_MINING : result;
    }

    @Inject(method = "appendTooltip(Lsnownee/jade/api/ITooltip;Lsnownee/jade/api/BlockAccessor;Lsnownee/jade/api/config/IPluginConfig;)V",
            at = @At("TAIL"), require = 0)
    private void utilitiesextras$returnHint(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config, CallbackInfo ci) {
        if (UE_MINING.equals(accessor.getLevel().dimension()) && TweaksConfig.isOn(TweaksConfig.ATM_TWILIGHT_TELEPORT_PAD)) {
            tooltip.add(Component.translatable("utilitiesextras.jade.atm_teleport_pad_return").withStyle(ChatFormatting.YELLOW));
        }
    }
}
