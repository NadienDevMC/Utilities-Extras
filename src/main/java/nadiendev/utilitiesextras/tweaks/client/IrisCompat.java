package nadiendev.utilitiesextras.tweaks.client;

import net.irisshaders.iris.api.v0.IrisApi;

/** Solo se carga con Iris u Oculus presentes. */
final class IrisCompat {

    private IrisCompat() {
    }

    static boolean shaderPackInUse() {
        return IrisApi.getInstance().isShaderPackInUse();
    }
}
