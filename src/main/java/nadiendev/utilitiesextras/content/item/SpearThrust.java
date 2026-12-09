package nadiendev.utilitiesextras.content.item;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.spearcore.event.SpearDamageEvent;
import net.minecraft.spearcore.item.SpearItem;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** Estocada a distancia de las lanzas crystal e infinity: elegir objetivo, saltar a él y clavar. */
public final class SpearThrust {

    private static final double RANGE = 128.0D;
    private static final int POOL = 5;
    private static final double GAP = 0.25D;

    /** Estocada en curso, para que el daño propio de la lanza use el mismo multiplicador. */
    private static float multiplier = 1.0F;
    private static LivingEntity current;
    private static ServerPlayer thruster;

    private SpearThrust() {
    }

    static float multiplier(LivingEntity target) {
        return target == current ? multiplier : 1.0F;
    }

    /** El golpe base de Spear Core también dobla contra un objetivo marcado. */
    public static void onSpearDamage(SpearDamageEvent event) {
        if (thruster != null && event.getAttacker() == thruster) {
            event.setMultiplier(event.getMultiplier() * multiplier);
        }
    }

    static boolean isEligible(Player player, LivingEntity target) {
        return target != player && target.isAlive() && !target.isRemoved() && !target.isSpectator()
                && !(target instanceof ArmorStand) && !player.isAlliedTo(target)
                && !(target instanceof Player other && (other.isCreative() || !player.canHarmPlayer(other)));
    }

    /** Uno al azar entre los cinco más cercanos, o null. */
    static LivingEntity randomTarget(ServerPlayer player) {
        List<LivingEntity> nearest = player.serverLevel().getEntitiesOfClass(LivingEntity.class,
                        player.getBoundingBox().inflate(RANGE), target -> isEligible(player, target))
                .stream()
                .sorted(Comparator.comparingDouble(player::distanceToSqr))
                .limit(POOL)
                .toList();
        return nearest.isEmpty() ? null : nearest.get(player.getRandom().nextInt(nearest.size()));
    }

    /** Se coloca fuera del alcance mínimo de la lanza, mirando al objetivo. */
    static boolean moveTo(ServerPlayer player, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        Vec3 direction = target.position().subtract(player.position()).multiply(1.0D, 0.0D, 1.0D);
        direction = direction.lengthSqr() < 1.0E-6D ? new Vec3(0.0D, 0.0D, 1.0D) : direction.normalize();
        double distance = (player.getBbWidth() + target.getBbWidth()) * 0.5D + GAP;
        if (player.getMainHandItem().getItem() instanceof SpearItem spear) {
            distance = Math.max(distance, spear.effectiveMinRange(player) + target.getBbWidth() * 0.5D + GAP);
        }
        EntityDimensions size = player.getDimensions(player.getPose());
        for (int turn = 0; turn < 4; turn++) {
            Vec3 to = target.position().subtract(direction.yRot(Mth.HALF_PI * turn).scale(distance));
            if (!level.noCollision(player, size.makeBoundingBox(to))) {
                continue;
            }
            player.stopRiding();
            if (!player.teleportTo(level, to.x, to.y, to.z, Set.of(), player.getYRot(), player.getXRot())) {
                continue;
            }
            player.setDeltaMovement(Vec3.ZERO);
            player.resetFallDistance();
            player.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
            return true;
        }
        return false;
    }

    /** Doble daño sobre un objetivo marcado por el mismo jugador. */
    static boolean stab(ServerPlayer player, InteractionHand hand, LivingEntity target) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof SpearItem spear)) {
            return false;
        }
        multiplier = SpearMarks.isMarkedBy(target, player) ? 2.0F : 1.0F;
        current = target;
        thruster = player;
        try {
            EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            boolean hit = spear.performStabAttack(player, stack, slot, true);
            if (hit) {
                player.resetAttackStrengthTicker();
                player.swing(hand, true);
            }
            return hit;
        } finally {
            current = null;
            thruster = null;
        }
    }
}
