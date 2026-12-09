package nadiendev.utilitiesextras.mixin.content;

import nadiendev.utilitiesextras.content.VanillaSpears;
import net.minecraft.spearcore.item.SpearItem;
import net.minecraft.spearcore.util.SpearCondition;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/** Alcance, estocada, carga y Lunge de las lanzas de material como en Minecraft 26.1.2. */
@Mixin(SpearItem.class)
public abstract class SpearVanillaBehaviorMixin {

    /** Spear Core suma además su propio bono de alcance de interacción: llegaba a 6 (10 en creativo). */
    @Inject(method = "effectiveMaxRange", at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$vanillaReach(Entity entity, CallbackInfoReturnable<Float> cir) {
        SpearItem spear = (SpearItem) (Object) this;
        if (!VanillaSpears.applies(spear)) {
            return;
        }
        if (entity instanceof Player player) {
            cir.setReturnValue(player.isCreative() ? spear.getMaxCreativeRange() : spear.getMaxRange());
        } else {
            cir.setReturnValue(spear.getMaxRange() * spear.getMobFactor());
        }
    }

    /** La estocada no suma daño por velocidad; eso es solo de la carga. */
    @Redirect(method = "performStabAttack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/spearcore/item/SpearItem;getMotion(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 utilitiesextras$noSpeedBonusOnStab(Entity entity) {
        return VanillaSpears.applies((Item) (Object) this) ? Vec3.ZERO : SpearItem.getMotion(entity);
    }

    /** Spear Core nunca desmonta al cargar con estas lanzas. */
    @Redirect(method = "onUseTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/spearcore/item/SpearItem;dismounts()Z"))
    private boolean utilitiesextras$chargeDismounts(SpearItem spear) {
        return VanillaSpears.applies(spear) || spear.dismounts();
    }

    @Redirect(method = "onUseTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/spearcore/item/SpearItem;getDismountConditions()Ljava/util/Optional;"))
    private Optional<SpearCondition> utilitiesextras$dismountSpeed(SpearItem spear) {
        Optional<SpearCondition> original = spear.getDismountConditions();
        return VanillaSpears.applies(spear) ? VanillaSpears.dismountConditions(spear, original) : original;
    }

    /** La lanza no se baja sola al acabar la carga: si no, con el botón pulsado volvía a empezar. */
    @Redirect(method = "onUseTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;stopUsingItem()V"))
    private void utilitiesextras$keepSpearRaised(LivingEntity user) {
        if (!(user instanceof Player) || !VanillaSpears.applies((Item) (Object) this)) {
            user.stopUsingItem();
        }
    }

    /** Lunge se activa con 7 de comida, no con 8. */
    @Redirect(method = "jerotesLungeForwardMaybe", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/food/FoodData;getFoodLevel()I"))
    private static int utilitiesextras$lungeFood(FoodData food) {
        int level = food.getFoodLevel();
        return level == 7 ? 8 : level;
    }

    /** Impulso de Lunge: 0,458 por nivel en vez de 0,65. */
    @ModifyArg(method = "jerotesLungeForwardMaybe", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/spearcore/item/SpearItem;rushAttack(Lnet/minecraft/world/entity/LivingEntity;F)Z"),
            index = 1)
    private static float utilitiesextras$lungeStrength(LivingEntity user, float strength) {
        return VanillaSpears.applies(user.getMainHandItem().getItem()) ? strength * (0.458F / 0.65F) : strength;
    }
}
