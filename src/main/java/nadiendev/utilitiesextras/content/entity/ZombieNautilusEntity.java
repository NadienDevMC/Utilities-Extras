package nadiendev.utilitiesextras.content.entity;

import nadiendev.utilitiesextras.registry.ContentSounds;
import nadiendev.utilitiesextras.registry.ContentTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

/** Nautilus zombi: no cría, arde al sol sin armadura y tiene una variante con corales. */
public class ZombieNautilusEntity extends AbstractNautilus {

    private static final EntityDataAccessor<Boolean> CORAL =
            SynchedEntityData.defineId(ZombieNautilusEntity.class, EntityDataSerializers.BOOLEAN);

    public ZombieNautilusEntity(EntityType<? extends ZombieNautilusEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractNautilus.createAttributes().add(Attributes.MOVEMENT_SPEED, 1.1D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CORAL, false);
    }

    public boolean isCoral() {
        return entityData.get(CORAL);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("variant", isCoral() ? "warm" : "temperate");
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(CORAL, "warm".equals(tag.getString("variant")));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, @Nullable SpawnGroupData data) {
        entityData.set(CORAL, level.getBiome(blockPosition()).is(ContentTags.CORAL_ZOMBIE_NAUTILUS));
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    public void aiStep() {
        if (isAlive() && isSunBurnTick() && getBodyArmorItem().isEmpty()) {
            igniteForSeconds(8.0F);
        }
        super.aiStep();
    }

    @Override
    public boolean isBaby() {
        return false;
    }

    @Override
    @Nullable
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return null;
    }

    @Override
    protected double temptSpeed() {
        return 0.9D;
    }

    @Override
    protected double chargeSpeed() {
        return 0.5D;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ContentSounds.ZOMBIE_NAUTILUS_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ContentSounds.ZOMBIE_NAUTILUS_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ContentSounds.ZOMBIE_NAUTILUS_DEATH.get();
    }

    @Override
    protected SoundEvent dashSound() {
        return ContentSounds.NAUTILUS_DASH.get();
    }
}
