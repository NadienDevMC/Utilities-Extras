package nadiendev.utilitiesextras.content.entity;

import nadiendev.utilitiesextras.registry.ContentEntities;
import nadiendev.utilitiesextras.registry.ContentSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public class NautilusEntity extends AbstractNautilus {

    public NautilusEntity(EntityType<? extends NautilusEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new PanicGoal(this, 1.6D));
        goalSelector.addGoal(2, new BreedGoal(this, 0.4D));
    }

    @Override
    protected double temptSpeed() {
        return 1.3D;
    }

    @Override
    protected double chargeSpeed() {
        return 0.6D;
    }

    @Override
    @Nullable
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        NautilusEntity child = ContentEntities.NAUTILUS.get().create(level);
        if (child != null && isTame()) {
            child.setOwnerUUID(getOwnerUUID());
            child.setTame(true, true);
        }
        return child;
    }

    @Override
    public int getMaxAirSupply() {
        return 300;
    }

    /** Fuera del agua se asfixia, como los demás animales marinos. */
    @Override
    public void baseTick() {
        int air = getAirSupply();
        super.baseTick();
        if (isNoAi() || level().isClientSide()) {
            return;
        }
        if (isAlive() && !isInWater()) {
            setAirSupply(air - 1);
            if (getAirSupply() <= -20) {
                setAirSupply(0);
                hurt(damageSources().dryOut(), 2.0F);
            }
        } else {
            setAirSupply(getMaxAirSupply());
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ContentSounds.NAUTILUS_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ContentSounds.NAUTILUS_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ContentSounds.NAUTILUS_DEATH.get();
    }

    @Override
    protected SoundEvent dashSound() {
        return ContentSounds.NAUTILUS_DASH.get();
    }
}
