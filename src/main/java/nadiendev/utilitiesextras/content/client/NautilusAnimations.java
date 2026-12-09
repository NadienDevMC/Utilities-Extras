package nadiendev.utilitiesextras.content.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import org.joml.Vector3f;

/** Animación de nado: el cuerpo se contrae y la boca se abre. */
final class NautilusAnimations {

    private static final float[] TIMES = {0.0F, 0.5F, 0.75F, 0.875F, 1.0F};

    static final AnimationDefinition SWIMMING = AnimationDefinition.Builder.withLength(1.0F).looping()
            .addAnimation("body", scale(1.0F, 1.0F, 1.2F))
            .addAnimation("upper_mouth", rotation(30.0F))
            .addAnimation("upper_mouth", scale(1.0F, 1.0F, 1.4F))
            .addAnimation("inner_mouth", scale(0.8F, 0.8F, 1.0F))
            .addAnimation("lower_mouth", rotation(-30.0F))
            .addAnimation("lower_mouth", scale(1.0F, 1.0F, 1.4F))
            .build();

    private NautilusAnimations() {
    }

    /** Escala en el pico (0.5 s) y en la vuelta (0.75 s, 0.9 de largo en todas las piezas). */
    private static AnimationChannel scale(float x, float y, float z) {
        Vector3f rest = KeyframeAnimations.scaleVec(1.0D, 1.0D, 1.0D);
        return channel(AnimationChannel.Targets.SCALE, new Vector3f[]{rest, KeyframeAnimations.scaleVec(x, y, z),
                KeyframeAnimations.scaleVec(1.0D, 1.0D, 0.9D), rest, rest});
    }

    private static AnimationChannel rotation(float degrees) {
        Vector3f rest = KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F);
        return channel(AnimationChannel.Targets.ROTATION, new Vector3f[]{
                rest, KeyframeAnimations.degreeVec(degrees, 0.0F, 0.0F), rest, rest, rest});
    }

    private static AnimationChannel channel(AnimationChannel.Target target, Vector3f[] values) {
        Keyframe[] frames = new Keyframe[TIMES.length];
        for (int i = 0; i < TIMES.length; i++) {
            frames[i] = new Keyframe(TIMES[i], values[i], AnimationChannel.Interpolations.LINEAR);
        }
        return new AnimationChannel(target, frames);
    }
}
