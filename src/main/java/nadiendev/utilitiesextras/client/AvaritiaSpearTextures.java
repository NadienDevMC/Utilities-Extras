package nadiendev.utilitiesextras.client;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/** With the Avaritia Spear mod installed, our spears use its textures, read from its own jar. */
@EventBusSubscriber(modid = UtilitiesExtras.MOD_ID, value = Dist.CLIENT)
public final class AvaritiaSpearTextures {

    private AvaritiaSpearTextures() {
    }

    @SubscribeEvent
    public static void addPack(AddPackFindersEvent event) {
        if (ModList.get().isLoaded("avaritia_spear")) {
            event.addPackFinders(UtilitiesExtras.id("resourcepacks/avaritia_spear_textures"), PackType.CLIENT_RESOURCES,
                    Component.literal("Avaritia Spear textures"), PackSource.BUILT_IN, true, Pack.Position.TOP);
        }
    }
}
