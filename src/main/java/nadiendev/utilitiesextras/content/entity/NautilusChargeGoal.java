package nadiendev.utilitiesextras.content.entity;

import nadiendev.utilitiesextras.registry.ContentTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;

/** Embestida de los nautilus salvajes: contra quien les pega y, de vez en cuando, contra peces globo. */
class NautilusChargeGoal extends Goal {

    private static final double MAX_CHARGE = 12.0D;
    private static final double MAX_TARGET = 11.0D;
    private static final int TIME_BETWEEN_CHARGES = 80;

    private final AbstractNautilus nautilus;
    @Nullable
    private LivingEntity target;
    private Vec3 start = Vec3.ZERO;
    private Vec3 velocity = Vec3.ZERO;
    private boolean done;

    NautilusChargeGoal(AbstractNautilus nautilus) {
        this.nautilus = nautilus;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (nautilus.chargeCooldown > 0 || nautilus.isTame() || nautilus.isBaby() || !nautilus.isInWater()
                || nautilus.isInLove() || nautilus.isVehicle()) {
            return false;
        }
        target = findTarget();
        return target != null && inRange(target);
    }

    @Nullable
    private LivingEntity findTarget() {
        ServerLevel level = (ServerLevel) nautilus.level();
        if (nautilus.angryAt() != null && level.getEntity(nautilus.angryAt()) instanceof LivingEntity angry
                && angry.isInWater() && nautilus.canAttack(angry)) {
            return angry;
        }
        if (nautilus.huntCooldown > 0) {
            return null;
        }
        nautilus.huntCooldown = 2400 + nautilus.getRandom().nextInt(1201);
        if (nautilus.getRandom().nextFloat() < 0.5F) {
            return null;
        }
        List<LivingEntity> prey = level.getEntitiesOfClass(LivingEntity.class,
                nautilus.getBoundingBox().inflate(MAX_TARGET),
                entity -> entity.getType().is(ContentTags.NAUTILUS_HOSTILES) && entity.isInWater());
        return level.getNearestEntity(prey, TargetingConditions.forCombat(), nautilus,
                nautilus.getX(), nautilus.getY(), nautilus.getZ());
    }

    private boolean inRange(LivingEntity entity) {
        return entity.isAlive() && !(entity instanceof TamableAnimal tamable && tamable.isTame())
                && nautilus.distanceToSqr(entity) < MAX_TARGET * MAX_TARGET && nautilus.hasLineOfSight(entity);
    }

    @Override
    public boolean canContinueToUse() {
        return !done && target != null && inRange(target)
                && nautilus.position().distanceToSqr(start) < MAX_CHARGE * MAX_CHARGE;
    }

    @Override
    public void start() {
        done = false;
        start = nautilus.position();
        velocity = target.position().subtract(start).normalize().scale(nautilus.chargeSpeed());
        nautilus.getNavigation().stop();
        nautilus.playSound(nautilus.dashSound(), 1.0F, 1.0F);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        nautilus.lookAt(target, 360.0F, 360.0F);
        nautilus.setDeltaMovement(velocity);
        if (nautilus.getBoundingBox().intersects(target.getBoundingBox())) {
            if (target.hurt(nautilus.damageSources().mobAttack(nautilus),
                    (float) nautilus.getAttributeValue(Attributes.ATTACK_DAMAGE))) {
                double strength = Mth.clamp(nautilus.chargeSpeed()
                        * nautilus.getAttributeValue(Attributes.MOVEMENT_SPEED), 0.2D, 2.0D) * 2.0D;
                target.knockback(strength * 0.5D, -velocity.x, -velocity.z);
            }
            done = true;
        }
    }

    @Override
    public void stop() {
        nautilus.chargeCooldown = TIME_BETWEEN_CHARGES;
        target = null;
    }
}
