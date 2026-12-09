package nadiendev.utilitiesextras.registry;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.content.entity.NautilusEntity;
import nadiendev.utilitiesextras.content.entity.TemporalAcceleratorEntity;
import nadiendev.utilitiesextras.content.entity.ZombieNautilusEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ContentEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, UtilitiesExtras.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<TemporalAcceleratorEntity>> TEMPORAL_ACCELERATOR =
            ENTITIES.register("temporal_accelerator", () -> EntityType.Builder
                    .<TemporalAcceleratorEntity>of(TemporalAcceleratorEntity::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .clientTrackingRange(8)
                    .updateInterval(20)
                    .build("temporal_accelerator"));

    public static final DeferredHolder<EntityType<?>, EntityType<NautilusEntity>> NAUTILUS =
            nautilus("nautilus", NautilusEntity::new, MobCategory.WATER_CREATURE);

    public static final DeferredHolder<EntityType<?>, EntityType<ZombieNautilusEntity>> ZOMBIE_NAUTILUS =
            nautilus("zombie_nautilus", ZombieNautilusEntity::new, MobCategory.MONSTER);

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> nautilus(
            String name, EntityType.EntityFactory<T> factory, MobCategory category) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, category)
                .sized(0.875F, 0.95F)
                .passengerAttachments(1.1375F)
                .eyeHeight(0.2751F)
                .clientTrackingRange(10)
                .build(name));
    }

    private ContentEntities() {
    }
}
