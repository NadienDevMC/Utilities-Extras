package nadiendev.utilitiesextras.extras.block;

import nadiendev.utilitiesextras.extras.ExtrasConfig;
import nadiendev.utilitiesextras.extras.ExtrasFeature;
import nadiendev.utilitiesextras.registry.ExtrasBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Guarda una poción y la reparte en la zona mientras le quede carga. */
public class VaporizerBlockEntity extends BlockEntity {

    private static final int INTERVAL = 40;
    /** Por encima de 200 ticks la visión nocturna no parpadea. */
    private static final int APPLIED = 260;
    private static final int MAX_CHARGE = 20 * 60 * 60;

    private PotionContents potion = PotionContents.EMPTY;
    private int charge;

    public VaporizerBlockEntity(BlockPos pos, BlockState state) {
        super(ExtrasBlocks.VAPORIZER_ENTITY.get(), pos, state);
    }

    public int charge() {
        return charge;
    }

    /** Admite la misma poción para sumar carga; las instantáneas no sirven. */
    public boolean load(PotionContents added) {
        int duration = 0;
        for (MobEffectInstance effect : added.getAllEffects()) {
            if (effect.getEffect().value().isInstantenous()) {
                return false;
            }
            duration = Math.max(duration, effect.getDuration());
        }
        if (duration <= 0 || charge > 0 && !potion.equals(added) || charge >= MAX_CHARGE) {
            return false;
        }
        potion = added;
        charge = Math.min(MAX_CHARGE, charge + duration);
        setChanged();
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, VaporizerBlockEntity vaporizer) {
        if (vaporizer.charge <= 0 || level.getGameTime() % INTERVAL != 0
                || !ExtrasFeature.POTION_VAPORIZER.enabled() || level.hasNeighborSignal(pos)) {
            return;
        }
        AABB area = new AABB(pos).inflate(ExtrasConfig.VAPORIZER_RADIUS.get());
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area)) {
            for (MobEffectInstance effect : vaporizer.potion.getAllEffects()) {
                entity.addEffect(new MobEffectInstance(effect.getEffect(), APPLIED, effect.getAmplifier(), true, true));
            }
        }
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.EFFECT, pos.getX() + 0.5D, pos.getY() + 1.1D, pos.getZ() + 0.5D,
                    12, 0.3D, 0.2D, 0.3D, 0.0D);
        }
        vaporizer.charge = Math.max(0, vaporizer.charge - INTERVAL);
        vaporizer.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("charge", charge);
        PotionContents.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), potion)
                .ifSuccess(encoded -> tag.put("potion", encoded));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        charge = tag.getInt("charge");
        Tag stored = tag.get("potion");
        if (stored != null) {
            PotionContents.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), stored)
                    .ifSuccess(decoded -> potion = decoded);
        }
    }
}
