package nadiendev.utilitiesextras.tweaks;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.feature.EndPlatformFeature;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingSwapItemsEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerSpawnPhantomsEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Reglas sueltas: vacío del End, phantoms, mano secundaria y combate antiguo. */
public final class GameplayTweaks {

    private static final ResourceLocation NO_COOLDOWN = UtilitiesExtras.id("legacy_pvp");
    private static final int VOID_MARGIN = 20;

    private GameplayTweaks() {
    }

    static void register(IEventBus bus) {
        bus.addListener(GameplayTweaks::onPlayerTick);
        bus.addListener(GameplayTweaks::onPhantoms);
        bus.addListener(GameplayTweaks::onSwapHands);
        bus.addListener(GameplayTweaks::onSweep);
        bus.addListener(GameplayTweaks::onCriticalHit);
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        updateAttackCooldown(player);
        if (player.isSpectator()) {
            return;
        }
        if (!TweaksConfig.ALLOW_OFFHAND.get()) {
            emptyOffhand(player);
        }
        if (TweaksConfig.END_VOID_RETURN.get() && player.isAlive()) {
            returnFromEndVoid(player);
        }
    }

    private static void returnFromEndVoid(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        if (level.dimension() != Level.END || player.getY() >= level.getMinBuildHeight() - VOID_MARGIN) {
            return;
        }
        Vec3 spawn = ServerLevel.END_SPAWN_POINT.getBottomCenter();
        EndPlatformFeature.createEndPlatform(level, BlockPos.containing(spawn).below(), true);
        player.stopRiding();
        player.stopFallFlying();
        player.teleportTo(level, spawn.x, spawn.y - 1, spawn.z, 90.0F, 0.0F);
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        player.resetFallDistance();
    }

    private static void emptyOffhand(ServerPlayer player) {
        ItemStack stack = player.getOffhandItem();
        if (stack.isEmpty()) {
            return;
        }
        // Se vacía antes de añadir para que el inventario no lo apile de vuelta en la mano secundaria.
        player.getInventory().offhand.set(0, ItemStack.EMPTY);
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    private static void updateAttackCooldown(ServerPlayer player) {
        AttributeInstance speed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (speed == null) {
            return;
        }
        boolean wanted = TweaksConfig.LEGACY_PVP.get();
        if (wanted && !speed.hasModifier(NO_COOLDOWN)) {
            speed.addTransientModifier(new AttributeModifier(NO_COOLDOWN, 1024.0, AttributeModifier.Operation.ADD_VALUE));
        } else if (!wanted && speed.hasModifier(NO_COOLDOWN)) {
            speed.removeModifier(NO_COOLDOWN);
        }
    }

    private static void onPhantoms(PlayerSpawnPhantomsEvent event) {
        if (TweaksConfig.DISABLE_PHANTOMS.get()) {
            event.setResult(PlayerSpawnPhantomsEvent.Result.DENY);
        }
    }

    private static void onSwapHands(LivingSwapItemsEvent.Hands event) {
        if (event.getEntity() instanceof Player && !TweaksConfig.ALLOW_OFFHAND.get()) {
            event.setCanceled(true);
        }
    }

    private static void onSweep(SweepAttackEvent event) {
        if (TweaksConfig.LEGACY_PVP.get() && TweaksConfig.LEGACY_NO_SWEEP.get()) {
            event.setCanceled(true);
        }
    }

    /** En 1.7.10 se podía hacer crítico corriendo. */
    private static void onCriticalHit(CriticalHitEvent event) {
        if (!TweaksConfig.LEGACY_PVP.get() || !TweaksConfig.LEGACY_SPRINT_CRITS.get()) {
            return;
        }
        Player player = event.getEntity();
        if (!event.isCriticalHit() && event.getTarget() instanceof LivingEntity
                && player.fallDistance > 0.0F && !player.onGround() && !player.onClimbable()
                && !player.isInWater() && !player.hasEffect(MobEffects.BLINDNESS) && !player.isPassenger()) {
            event.setCriticalHit(true);
            event.setDamageMultiplier(1.5F);
        }
    }
}
