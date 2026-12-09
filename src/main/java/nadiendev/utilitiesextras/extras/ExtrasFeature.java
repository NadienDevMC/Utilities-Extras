package nadiendev.utilitiesextras.extras;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

/** Cada función del módulo; su nombre es la clave de la config y de la condición de recetas. */
public enum ExtrasFeature implements StringRepresentable {

    PRECISION_SHEARS("precisionShears"),
    TRADING_POST("tradingPost"),
    SONAR_GOGGLES("sonarGoggles"),
    ADVANCED_REPEATER("advancedRepeater"),
    POTION_VAPORIZER("potionVaporizer"),
    RAIN_MUFFLER("rainMuffler"),
    FIRE_EXTINGUISHER("fireExtinguisher"),
    INDEXER("indexer"),
    INDEXER_REMOTE("indexerRemote");

    public static final Codec<ExtrasFeature> CODEC = StringRepresentable.fromEnum(ExtrasFeature::values);

    private final String key;

    ExtrasFeature(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }

    @Override
    public String getSerializedName() {
        return key;
    }

    public boolean enabled() {
        return ExtrasConfig.enabled(this);
    }
}
