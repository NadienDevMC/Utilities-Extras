package nadiendev.utilitiesextras.registry;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ContentSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, UtilitiesExtras.MOD_ID);

    public static final Map<ContentDisc, DeferredHolder<SoundEvent, SoundEvent>> DISCS = new LinkedHashMap<>();

    public static final DeferredHolder<SoundEvent, SoundEvent> UIIA = register("uiia");

    public static final DeferredHolder<SoundEvent, SoundEvent> NAUTILUS_AMBIENT = register("entity.nautilus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> NAUTILUS_HURT = register("entity.nautilus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> NAUTILUS_DEATH = register("entity.nautilus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> NAUTILUS_SWIM = register("entity.nautilus.swim");
    public static final DeferredHolder<SoundEvent, SoundEvent> NAUTILUS_EAT = register("entity.nautilus.eat");
    public static final DeferredHolder<SoundEvent, SoundEvent> NAUTILUS_DASH = register("entity.nautilus.dash");
    public static final DeferredHolder<SoundEvent, SoundEvent> NAUTILUS_DASH_READY = register("entity.nautilus.dash_ready");
    public static final DeferredHolder<SoundEvent, SoundEvent> NAUTILUS_SADDLE = register("entity.nautilus.saddle");
    public static final DeferredHolder<SoundEvent, SoundEvent> NAUTILUS_ARMOR = register("entity.nautilus.armor");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZOMBIE_NAUTILUS_AMBIENT = register("entity.zombie_nautilus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZOMBIE_NAUTILUS_HURT = register("entity.zombie_nautilus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZOMBIE_NAUTILUS_DEATH = register("entity.zombie_nautilus.death");


    static {
        for (ContentDisc disc : ContentDisc.values()) {
            DISCS.put(disc, register("music_disc." + disc.id()));
        }
    }

    private ContentSounds() {
    }

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(UtilitiesExtras.id(name)));
    }
}
