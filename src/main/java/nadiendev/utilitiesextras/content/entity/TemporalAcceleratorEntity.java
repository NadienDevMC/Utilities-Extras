package nadiendev.utilitiesextras.content.entity;

import nadiendev.utilitiesextras.content.ContentConfig;
import nadiendev.utilitiesextras.content.TimeBottleRules;
import nadiendev.utilitiesextras.registry.ContentEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Entidad invisible dentro del bloque acelerado; le da ticks extra.
 * Lógica adaptada de Time In A Bottle (MIT), ver META-INF/LICENSE-time-in-a-bottle.txt.
 */
public class TemporalAcceleratorEntity extends Entity {

    private static final EntityDataAccessor<Integer> RATE =
            SynchedEntityData.defineId(TemporalAcceleratorEntity.class, EntityDataSerializers.INT);

    private int remaining;

    public TemporalAcceleratorEntity(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public TemporalAcceleratorEntity(ServerLevel level, BlockPos pos, int duration) {
        this(ContentEntities.TEMPORAL_ACCELERATOR.get(), level);
        setPos(Vec3.atCenterOf(pos));
        remaining = duration;
    }

    /** Ticks extra por tick: 1, 2, 4... En pantalla se muestra el doble. */
    public int rate() {
        return entityData.get(RATE);
    }

    public void setRate(int rate) {
        entityData.set(RATE, rate);
    }

    public int remaining() {
        return remaining;
    }

    public void addTime(int ticks) {
        remaining += ticks;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            return;
        }
        if (!ContentConfig.flag(ContentConfig.TEMPORAL_BOTTLE)) {
            discard();
            return;
        }
        BlockPos pos = blockPosition();
        if (level.shouldTickBlocksAt(pos)) {
            int rate = rate();
            for (int i = 0; i < rate; i++) {
                BlockState state = level.getBlockState(pos);
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (!TimeBottleRules.allows(state)) {
                    discard();
                    return;
                }
                if (blockEntity != null) {
                    tickBlockEntity(level, pos, state, blockEntity);
                } else if (state.isRandomlyTicking()) {
                    if (random.nextInt(ContentConfig.TEMPORAL_BOTTLE_RANDOM_TICK.get()) == 0) {
                        state.randomTick(level, pos, random);
                    }
                } else {
                    discard();
                    return;
                }
            }
        }
        if (--remaining <= 0) {
            discard();
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends BlockEntity> void tickBlockEntity(Level level, BlockPos pos, BlockState state,
                                                                T blockEntity) {
        BlockEntityTicker<T> ticker = state.getTicker(level, (BlockEntityType<T>) blockEntity.getType());
        if (ticker != null) {
            ticker.tick(level, pos, state, blockEntity);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(RATE, 1);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setRate(Math.max(1, tag.getInt("rate")));
        remaining = tag.getInt("remaining");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("rate", rate());
        tag.putInt("remaining", remaining);
    }
}
