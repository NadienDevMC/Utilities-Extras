package nadiendev.utilitiesextras.mixin.tweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Allthemodium Teleport Pad: lets the Twilight Forest use the pad to reach the Mining dimension,
 * and sends the player back to where they came from.
 */
@Pseudo
@Mixin(targets = "com.thevortex.allthemodium.blocks.TeleportPad", remap = false)
public abstract class AtmTeleportPadMixin {

    private static final ResourceKey<Level> UE_TWILIGHT = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath("twilightforest", "twilight_forest"));
    private static final ResourceKey<Level> UE_MINING = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath("allthemodium", "mining"));
    private static final String UE_ORIGIN_KEY = "utilitiesextras_atm_pad_origin";

    @WrapOperation(method = "transferPlayer",
            at = @At(value = "INVOKE", target = "Lcom/thevortex/allthemodium/blocks/TeleportPad;getPartner(Lnet/minecraft/resources/ResourceKey;I)Lnet/minecraft/resources/ResourceKey;"),
            require = 0)
    private ResourceKey<Level> utilitiesextras$twilightPartner(ResourceKey<Level> current, int mode,
                                                               Operation<ResourceKey<Level>> original,
                                                               @Local(argsOnly = true) ServerPlayer player) {
        ResourceKey<Level> result = original.call(current, mode);
        if (!TweaksConfig.isOn(TweaksConfig.ATM_TWILIGHT_TELEPORT_PAD)) {
            return result;
        }
        CompoundTag data = player.getPersistentData();
        if (current.equals(UE_TWILIGHT) && result == null) {
            data.putString(UE_ORIGIN_KEY, UE_TWILIGHT.location().toString());
            return UE_MINING;
        }
        if (current.equals(UE_MINING)) {
            boolean fromTwilight = UE_TWILIGHT.location().toString().equals(data.getString(UE_ORIGIN_KEY));
            data.remove(UE_ORIGIN_KEY);
            if (fromTwilight && result != null && player.server.getLevel(UE_TWILIGHT) != null) {
                return UE_TWILIGHT;
            }
        }
        return result;
    }

    @Inject(method = "appendHoverText", at = @At("TAIL"), require = 0)
    private void utilitiesextras$twilightTooltip(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                                 TooltipFlag flag, CallbackInfo ci) {
        if (TweaksConfig.isOn(TweaksConfig.ATM_TWILIGHT_TELEPORT_PAD)) {
            tooltip.add(Component.translatable("utilitiesextras.tooltip.atm_teleport_pad_twilight")
                    .withStyle(ChatFormatting.YELLOW));
        }
    }
}
