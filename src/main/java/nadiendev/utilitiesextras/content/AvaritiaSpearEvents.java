package nadiendev.utilitiesextras.content;

import nadiendev.utilitiesextras.content.item.InfinitySpearItem;
import nadiendev.utilitiesextras.content.item.SpearMarks;
import nadiendev.utilitiesextras.content.item.SpearThrust;
import net.neoforged.bus.api.IEventBus;

/** Marcas, estocadas pendientes y multiplicador de las lanzas de Avaritia. */
final class AvaritiaSpearEvents {

    private AvaritiaSpearEvents() {
    }

    static void register(IEventBus bus) {
        bus.addListener(SpearMarks::tick);
        bus.addListener(InfinitySpearItem::serverTick);
        bus.addListener(SpearThrust::onSpearDamage);
    }
}
