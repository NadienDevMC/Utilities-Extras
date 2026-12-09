package nadiendev.utilitiesextras.tweaks;

import javax.annotation.Nullable;

/** Apoyo para los mixins a mods que no están en el classpath de compilación. */
public final class TweaksCompat {

    private TweaksCompat() {
    }

    @Nullable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object aeChannelMode(ClassLoader loader) {
        if (!TweaksConfig.isOn(TweaksConfig.AE_FORCE_CHANNEL_MODE)) {
            return null;
        }
        try {
            Class<?> type = Class.forName("appeng.api.networking.pathing.ChannelMode", false, loader);
            return Enum.valueOf((Class) type, TweaksConfig.AE_CHANNEL_MODE.get());
        } catch (ClassNotFoundException | IllegalArgumentException e) {
            return null;
        }
    }
}
