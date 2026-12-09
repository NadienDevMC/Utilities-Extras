package nadiendev.utilitiesextras.content.entity;

import nadiendev.utilitiesextras.content.ContentConfig;
import nadiendev.utilitiesextras.content.inventory.NautilusInventoryMenu;
import nadiendev.utilitiesextras.content.item.NautilusArmorItem;
import nadiendev.utilitiesextras.registry.ContentEffects;
import nadiendev.utilitiesextras.registry.ContentSounds;
import nadiendev.utilitiesextras.registry.ContentTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

import javax.annotation.Nullable;
import java.util.UUID;

/** Base de los nautilus: domesticación, montura, impulso (dash), efecto de aliento e inventario. */
public abstract class AbstractNautilus extends TamableAnimal
        implements PlayerRideableJumping, HasCustomInventoryScreen, Saddleable {

    private static final EntityDataAccessor<Boolean> DASH =
            SynchedEntityData.defineId(AbstractNautilus.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<ItemStack> SADDLE =
            SynchedEntityData.defineId(AbstractNautilus.class, EntityDataSerializers.ITEM_STACK);

    private static final int DASH_COOLDOWN = 40;
    private static final int DASH_MINIMUM = 5;
    private static final int ANGER_TICKS = 400;

    private int dashCooldown;
    private float pendingDash;
    private int angerTicks;
    @Nullable
    private UUID angryAt;
    int chargeCooldown;
    int huntCooldown;

    protected AbstractNautilus(EntityType<? extends AbstractNautilus> type, Level level) {
        super(type, level);
        moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.011F, 0.0F, true);
        lookControl = new SmoothSwimmingLookControl(this, 10);
        setPathfindingMalus(PathType.WATER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 15.0D)
                .add(Attributes.MOVEMENT_SPEED, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D);
    }

    public static boolean checkSpawnRules(EntityType<? extends AbstractNautilus> type, LevelAccessor level,
                                          MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION) {
            if (!ContentConfig.flag(ContentConfig.NAUTILUS) || !ContentConfig.flag(ContentConfig.NAUTILUS_NATURAL_SPAWN)
                    || ContentConfig.SERVER_SPEC.isLoaded()
                    && random.nextDouble() >= ContentConfig.NAUTILUS_SPAWN_CHANCE.get()) {
                return false;
            }
        }
        int seaLevel = level.getSeaLevel();
        return pos.getY() >= seaLevel - 25 && pos.getY() <= seaLevel - 5
                && level.getFluidState(pos.below()).is(FluidTags.WATER)
                && level.getBlockState(pos.above()).is(Blocks.WATER);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new NautilusChargeGoal(this));
        goalSelector.addGoal(3, new TemptGoal(this, temptSpeed(), Ingredient.of(ContentTags.NAUTILUS_FOOD), false));
        goalSelector.addGoal(4, new RandomSwimmingGoal(this, 1.0D, 10));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
    }

    protected abstract double temptSpeed();

    protected abstract double chargeSpeed();

    protected abstract SoundEvent dashSound();

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DASH, false);
        builder.define(SADDLE, ItemStack.EMPTY);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (!firstTick && DASH.equals(key)) {
            dashCooldown = dashCooldown == 0 ? DASH_COOLDOWN : dashCooldown;
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!getSaddleItem().isEmpty()) {
            tag.put("SaddleItem", getSaddleItem().save(registryAccess()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("SaddleItem")) {
            setSaddleItem(ItemStack.parseOptional(registryAccess(), tag.getCompound("SaddleItem")));
        }
    }

    public ItemStack getSaddleItem() {
        return entityData.get(SADDLE);
    }

    public void setSaddleItem(ItemStack stack) {
        entityData.set(SADDLE, stack);
    }

    @Override
    public boolean isSaddled() {
        return !getSaddleItem().isEmpty();
    }

    @Override
    public boolean isSaddleable() {
        return canWearEquipment();
    }

    public boolean canWearEquipment() {
        return isAlive() && !isBaby() && isTame();
    }

    @Override
    public void equipSaddle(ItemStack stack, @Nullable SoundSource source) {
        setSaddleItem(stack.copyWithCount(1));
        if (source != null) {
            level().playSound(null, this, ContentSounds.NAUTILUS_SADDLE.get(), source, 0.5F, 1.0F);
        }
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        if (isSaddled()) {
            spawnAtLocation(getSaddleItem().copy());
            setSaddleItem(ItemStack.EMPTY);
        }
    }

    @Override
    public boolean isBodyArmorItem(ItemStack stack) {
        return stack.getItem() instanceof NautilusArmorItem;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(!isTame() && !isBaby() ? ContentTags.NAUTILUS_TAMING_ITEMS : ContentTags.NAUTILUS_FOOD);
    }

    @Override
    protected void usePlayerItem(Player player, InteractionHand hand, ItemStack stack) {
        if (stack.is(ContentTags.NAUTILUS_BUCKET_FOOD)) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
        } else {
            super.usePlayerItem(player, hand, stack);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isBaby()) {
            return super.mobInteract(player, hand);
        }
        boolean client = level().isClientSide();
        if (isTame() && player.isSecondaryUseActive() && !stack.is(Tags.Items.TOOLS_SHEAR)) {
            openCustomInventoryScreen(player);
            return InteractionResult.sidedSuccess(client);
        }
        if (!stack.isEmpty()) {
            if (!isTame() && isFood(stack)) {
                if (!client) {
                    usePlayerItem(player, hand, stack);
                    tryToTame(player);
                }
                return InteractionResult.sidedSuccess(client);
            }
            if (isFood(stack) && getHealth() < getMaxHealth()) {
                if (!client) {
                    FoodProperties food = stack.getFoodProperties(this);
                    heal(food != null ? 2.0F * food.nutrition() : 1.0F);
                    usePlayerItem(player, hand, stack);
                    playEatingSound();
                }
                return InteractionResult.sidedSuccess(client);
            }
            if (stack.is(Tags.Items.TOOLS_SHEAR) && isOwnedBy(player) && !isVehicle()
                    && (!getBodyArmorItem().isEmpty() || isSaddled())) {
                if (!client) {
                    shearEquipment(player, hand, stack);
                }
                return InteractionResult.sidedSuccess(client);
            }
            if (isBodyArmorItem(stack) && canWearEquipment() && getBodyArmorItem().isEmpty()) {
                if (!client) {
                    setBodyArmorItem(stack.copyWithCount(1));
                    stack.consume(1, player);
                    playSound(ContentSounds.NAUTILUS_ARMOR.get(), 1.0F, 1.0F);
                }
                return InteractionResult.sidedSuccess(client);
            }
            InteractionResult result = stack.interactLivingEntity(player, this, hand);
            if (result.consumesAction()) {
                return result;
            }
        }
        if (isTame() && !isFood(stack) && ContentConfig.flag(ContentConfig.NAUTILUS)) {
            if (!client && !isVehicle()) {
                clearRestriction();
                player.startRiding(this);
            }
            return InteractionResult.sidedSuccess(client);
        }
        return super.mobInteract(player, hand);
    }

    private void shearEquipment(Player player, InteractionHand hand, ItemStack shears) {
        if (!getBodyArmorItem().isEmpty()) {
            spawnAtLocation(getBodyArmorItem().copy());
            setBodyArmorItem(ItemStack.EMPTY);
        } else {
            spawnAtLocation(getSaddleItem().copy());
            setSaddleItem(ItemStack.EMPTY);
        }
        shears.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        playSound(ContentSounds.NAUTILUS_ARMOR.get(), 1.0F, 1.0F);
    }

    private void tryToTame(Player player) {
        setPersistenceRequired();
        if (random.nextInt(3) == 0) {
            tame(player);
            navigation.stop();
            level().broadcastEntityEvent(this, (byte) 7);
        } else {
            level().broadcastEntityEvent(this, (byte) 6);
        }
        playEatingSound();
    }

    private void playEatingSound() {
        playSound(ContentSounds.NAUTILUS_EAT.get(), getSoundVolume(), getVoicePitch());
    }

    @Override
    public void openCustomInventoryScreen(Player player) {
        if (player instanceof ServerPlayer serverPlayer && isTame() && (!isVehicle() || hasPassenger(player))) {
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (id, inventory, opener) -> new NautilusInventoryMenu(id, inventory, this), getDisplayName()),
                    buffer -> buffer.writeVarInt(getId()));
        }
    }

    // ---- Montura ----

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return isSaddled() && getFirstPassenger() instanceof Player player ? player : super.getControllingPassenger();
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travel) {
        float vertical = 0.0F;
        float forward = 0.0F;
        if (player.zza != 0.0F) {
            float cos = Mth.cos(player.getXRot() * Mth.DEG_TO_RAD);
            float sin = -Mth.sin(player.getXRot() * Mth.DEG_TO_RAD);
            if (player.zza < 0.0F) {
                cos *= -0.5F;
                sin *= -0.5F;
            }
            vertical = sin;
            forward = cos;
        }
        return new Vec3(player.xxa, vertical, forward);
    }

    @Override
    protected void tickRidden(Player player, Vec3 travel) {
        super.tickRidden(player, travel);
        float yaw = getYRot() + Mth.wrapDegrees(player.getYRot() - getYRot()) * 0.5F;
        setRot(yaw, player.getXRot() * 0.5F);
        yRotO = yBodyRot = yHeadRot = yaw;
        if (isControlledByLocalInstance() && pendingDash > 0.0F) {
            double momentum = (isInWater() ? 1.2F : 0.5F) * pendingDash
                    * getAttributeValue(Attributes.MOVEMENT_SPEED) * getBlockSpeedFactor();
            addDeltaMovement(player.getLookAngle().scale(momentum));
            dashCooldown = DASH_COOLDOWN;
            setDashing(true);
            hasImpulse = true;
            pendingDash = 0.0F;
        }
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return (isInWater() ? 0.0325F : 0.02F) * (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    @Override
    public void travel(Vec3 travel) {
        if (isControlledByLocalInstance() && isInWater()) {
            moveRelative(getSpeed(), travel);
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.9D));
            calculateEntityAnimation(false);
        } else {
            super.travel(travel);
        }
    }

    @Override
    public boolean canJump() {
        return isSaddled() && ContentConfig.flag(ContentConfig.NAUTILUS_DASH);
    }

    @Override
    public void onPlayerJump(int power) {
        if (canJump() && dashCooldown <= 0) {
            pendingDash = power >= 90 ? 1.0F : 0.4F + 0.4F * power / 90.0F;
        }
    }

    @Override
    public void handleStartJump(int power) {
        playSound(dashSound(), getSoundVolume(), getVoicePitch());
        gameEvent(GameEvent.ENTITY_ACTION);
        setDashing(true);
    }

    @Override
    public void handleStopJump() {
    }

    @Override
    public int getJumpCooldown() {
        return dashCooldown;
    }

    public boolean isDashing() {
        return entityData.get(DASH);
    }

    public void setDashing(boolean dashing) {
        entityData.set(DASH, dashing);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            applyBreathEffect();
        }
        if (isDashing() && dashCooldown < DASH_COOLDOWN - DASH_MINIMUM) {
            setDashing(false);
        }
        if (dashCooldown > 0 && --dashCooldown == 0) {
            playSound(ContentSounds.NAUTILUS_DASH_READY.get(), getSoundVolume(), getVoicePitch());
        }
        if (level().isClientSide() && isInWater()) {
            spawnBubbles();
        }
    }

    private void applyBreathEffect() {
        if (getFirstPassenger() instanceof Player player && ContentConfig.flag(ContentConfig.NAUTILUS_BREATH_EFFECT)
                && (!player.hasEffect(ContentEffects.BREATH_OF_THE_NAUTILUS) || level().getGameTime() % 40 == 0)) {
            player.addEffect(new MobEffectInstance(ContentEffects.BREATH_OF_THE_NAUTILUS, 60, 0, true, true, true));
        }
    }

    private void spawnBubbles() {
        double chance = Mth.clamp(getDeltaMovement().length() * 2.0D, 0.15D, 1.0D);
        if (random.nextFloat() < chance) {
            Vec3 view = calculateViewVector(Mth.clamp(getXRot(), -10.0F, 10.0F), getYRot()).scale(1.1D);
            level().addParticle(ParticleTypes.BUBBLE,
                    getX() - view.x + (random.nextFloat() - 0.5D) * 0.8D,
                    getY() - view.y + 0.25D + (random.nextFloat() - 0.5D) * 0.8D,
                    getZ() - view.z + (random.nextFloat() - 0.5D) * 0.8D, 0.0D, 0.0D, 0.0D);
        }
    }

    // ---- IA ----

    @Override
    protected void customServerAiStep() {
        updateRestriction();
        if (angerTicks > 0 && --angerTicks == 0) {
            angryAt = null;
        }
        if (chargeCooldown > 0) {
            chargeCooldown--;
        }
        if (huntCooldown > 0) {
            huntCooldown--;
        }
        super.customServerAiStep();
    }

    private void updateRestriction() {
        if (isLeashed() || isVehicle() || !isTame()) {
            return;
        }
        int radius = !isBaby() && isSaddled() ? 32 : 16;
        if (!hasRestriction() || !getRestrictCenter().closerThan(blockPosition(), radius + 8)
                || getRestrictRadius() != radius) {
            restrictTo(blockPosition(), radius);
        }
    }

    @Nullable
    UUID angryAt() {
        return angryAt;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !level().isClientSide() && source.getEntity() instanceof LivingEntity attacker
                && canAttack(attacker)) {
            angryAt = attacker.getUUID();
            angerTicks = ANGER_TICKS;
        }
        return hurt;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.is(MobEffects.POISON) && super.canBeAffected(effect);
    }

    @Override
    public boolean canBeLeashed() {
        return angryAt == null && !(getFirstPassenger() instanceof Mob);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, @Nullable SpawnGroupData data) {
        huntCooldown = 2400 + level.getRandom().nextInt(1201);
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0.0F;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return true;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || isTame();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Override
    protected SoundEvent getSwimSound() {
        return ContentSounds.NAUTILUS_SWIM.get();
    }
}
