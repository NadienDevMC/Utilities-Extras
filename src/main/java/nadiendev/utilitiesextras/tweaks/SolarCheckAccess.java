package nadiendev.utilitiesextras.tweaks;

/** Lo implementa el chequeo de sol de Mekanism More Machine mediante mixin. */
public interface SolarCheckAccess {

    /** Aplica la whitelist y la blacklist del activador solar al resultado de este chequeo. */
    void utilitiesextras$applyDimensionLists();
}
