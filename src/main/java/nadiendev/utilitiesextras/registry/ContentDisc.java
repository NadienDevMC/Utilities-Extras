package nadiendev.utilitiesextras.registry;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.JukeboxSong;

import java.util.Locale;

/** Los discos del mod: duración del .ogg en segundos y señal del comparador. */
public enum ContentDisc {
    MANTECA(73.6F, 1),
    LA_MUJER_DEL_PELOTERO(199.1F, 2),
    PUCHO_LOCO(301.6F, 3),
    SOS_UN_BOTON(256.4F, 4),
    LA_MARCA_DE_LA_GORRA(220.3F, 5),
    QUIEREN_BAJARME(221.8F, 6),
    YO_USO_VISERA(222.8F, 7);

    private final float seconds;
    private final int comparator;

    ContentDisc(float seconds, int comparator) {
        this.seconds = seconds;
        this.comparator = comparator;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public float seconds() {
        return seconds;
    }

    public int comparator() {
        return comparator;
    }

    public ResourceKey<JukeboxSong> song() {
        return ResourceKey.create(Registries.JUKEBOX_SONG, UtilitiesExtras.id(id()));
    }
}
