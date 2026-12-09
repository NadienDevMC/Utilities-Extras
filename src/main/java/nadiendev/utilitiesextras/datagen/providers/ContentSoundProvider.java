package nadiendev.utilitiesextras.datagen.providers;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.registry.ContentSounds;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SoundDefinition;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ContentSoundProvider extends SoundDefinitionsProvider {

    private final ExistingFileHelper helper;

    public ContentSoundProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, UtilitiesExtras.MOD_ID, helper);
        this.helper = helper;
    }

    @Override
    public void registerSounds() {
        ContentSounds.DISCS.forEach((disc, event) -> add(event.get(),
                definition().with(sound(UtilitiesExtras.id("records/" + disc.id())).stream())));
        // Nautilus: sonidos de vanilla 1.21.1.
        vanilla(ContentSounds.NAUTILUS_AMBIENT, "nautilus.ambient", "entity.glow_squid.ambient");
        vanilla(ContentSounds.NAUTILUS_HURT, "nautilus.hurt", "entity.turtle.hurt");
        vanilla(ContentSounds.NAUTILUS_DEATH, "nautilus.death", "entity.turtle.death");
        vanilla(ContentSounds.NAUTILUS_SWIM, "nautilus.swim", "entity.turtle.swim");
        vanilla(ContentSounds.NAUTILUS_EAT, "nautilus.eat", "entity.dolphin.eat");
        vanilla(ContentSounds.NAUTILUS_DASH, "nautilus.dash", "item.trident.riptide_1");
        vanilla(ContentSounds.NAUTILUS_DASH_READY, "nautilus.dash_ready", "block.bubble_column.bubble_pop");
        vanilla(ContentSounds.NAUTILUS_SADDLE, "nautilus.saddle", "entity.horse.saddle");
        vanilla(ContentSounds.NAUTILUS_ARMOR, "nautilus.armor", "entity.horse.armor");
        vanilla(ContentSounds.ZOMBIE_NAUTILUS_AMBIENT, "zombie_nautilus.ambient", "entity.drowned.ambient_water");
        vanilla(ContentSounds.ZOMBIE_NAUTILUS_HURT, "zombie_nautilus.hurt", "entity.drowned.hurt_water");
        vanilla(ContentSounds.ZOMBIE_NAUTILUS_DEATH, "zombie_nautilus.death", "entity.drowned.death_water");
        // Solo se declara cuando ya existe sounds/uiia.ogg.
        if (helper.exists(UtilitiesExtras.id("uiia"), PackType.CLIENT_RESOURCES, ".ogg", "sounds")) {
            add(ContentSounds.UIIA.get(), definition()
                    .subtitle("subtitles.utilitiesextras.uiia")
                    .with(sound(UtilitiesExtras.id("uiia"))));
        }
    }

    private void vanilla(DeferredHolder<SoundEvent, SoundEvent> event, String subtitle, String vanillaEvent) {
        add(event.get(), definition()
                .subtitle("subtitles.utilitiesextras." + subtitle)
                .with(sound(ResourceLocation.withDefaultNamespace(vanillaEvent), SoundDefinition.SoundType.EVENT)));
    }
}
