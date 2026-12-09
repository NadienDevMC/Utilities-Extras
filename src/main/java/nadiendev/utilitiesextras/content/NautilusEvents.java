package nadiendev.utilitiesextras.content;

import nadiendev.utilitiesextras.content.entity.AbstractNautilus;
import nadiendev.utilitiesextras.content.entity.ZombieNautilusEntity;
import nadiendev.utilitiesextras.registry.ContentEffects;
import nadiendev.utilitiesextras.registry.ContentEntities;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;

/** Atributos, zonas de aparición y el efecto Aliento del nautilus. */
final class NautilusEvents {

    private NautilusEvents() {
    }

    static void register(IEventBus modBus, IEventBus gameBus) {
        modBus.addListener(NautilusEvents::attributes);
        modBus.addListener(NautilusEvents::spawnPlacements);
        gameBus.addListener(NautilusEvents::breathe);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(ContentEntities.NAUTILUS.get(), AbstractNautilus.createAttributes().build());
        event.put(ContentEntities.ZOMBIE_NAUTILUS.get(), ZombieNautilusEntity.createAttributes().build());
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(ContentEntities.NAUTILUS.get(), SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AbstractNautilus::checkSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    /** El aliento detiene el consumo de aire, pero no lo recupera (como en 26.1). */
    private static void breathe(LivingBreatheEvent event) {
        LivingEntity entity = event.getEntity();
        if (!entity.hasEffect(ContentEffects.BREATH_OF_THE_NAUTILUS) || MobEffectUtil.hasWaterBreathing(entity)) {
            return;
        }
        event.setCanBreathe(true);
        event.setRefillAirAmount(0);
    }
}
