package nadiendev.utilitiesextras.mixin.content;

import nadiendev.utilitiesextras.content.ContentConfig;
import nadiendev.utilitiesextras.content.entity.ZombieNautilusEntity;
import nadiendev.utilitiesextras.registry.ContentEntities;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ahogados con tridente que aparecen montados en un nautilus zombi. */
@Mixin(Drowned.class)
public abstract class DrownedNautilusMixin {

    @Inject(method = "finalizeSpawn", at = @At("RETURN"))
    private void utilitiesextras$nautilusJockey(ServerLevelAccessor level, DifficultyInstance difficulty,
                                                MobSpawnType reason, SpawnGroupData data,
                                                CallbackInfoReturnable<SpawnGroupData> cir) {
        Drowned drowned = (Drowned) (Object) this;
        if (reason != MobSpawnType.NATURAL && reason != MobSpawnType.STRUCTURE
                || !ContentConfig.flag(ContentConfig.NAUTILUS) || !ContentConfig.SERVER_SPEC.isLoaded()
                || !drowned.getMainHandItem().is(Items.TRIDENT) || drowned.isBaby() || drowned.isPassenger()
                || level.getRandom().nextDouble() >= ContentConfig.ZOMBIE_NAUTILUS_JOCKEY_CHANCE.get()
                || level.getBiome(drowned.blockPosition()).is(BiomeTags.MORE_FREQUENT_DROWNED_SPAWNS)) {
            return;
        }
        ZombieNautilusEntity mount = ContentEntities.ZOMBIE_NAUTILUS.get().create(level.getLevel());
        if (mount == null) {
            return;
        }
        if (reason == MobSpawnType.STRUCTURE) {
            mount.setPersistenceRequired();
        }
        mount.moveTo(drowned.getX(), drowned.getY(), drowned.getZ(), drowned.getYRot(), 0.0F);
        mount.finalizeSpawn(level, difficulty, MobSpawnType.JOCKEY, null);
        drowned.startRiding(mount);
        level.addFreshEntity(mount);
    }
}
