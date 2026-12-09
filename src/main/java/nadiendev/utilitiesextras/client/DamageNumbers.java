package nadiendev.utilitiesextras.client;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.Int2FloatMap;
import it.unimi.dsi.fastutil.ints.Int2FloatOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Números de daño y cura, calculados en el cliente comparando la vida sincronizada de cada entidad. */
public final class DamageNumbers {

    private static final int LIFETIME = 30;
    private static final int MAX_NUMBERS = 200;

    private static final Int2FloatMap HEALTH = new Int2FloatOpenHashMap();
    private static final List<Popup> POPUPS = new ArrayList<>();

    private static final class Popup {
        private final String text;
        private final int color;
        private Vec3 previous;
        private Vec3 position;
        private Vec3 velocity;
        private int age;

        private Popup(String text, int color, Vec3 position, Vec3 velocity) {
            this.text = text;
            this.color = color;
            this.previous = position;
            this.position = position;
            this.velocity = velocity;
        }
    }

    private DamageNumbers() {
    }

    static void clear() {
        HEALTH.clear();
        POPUPS.clear();
    }

    static void tick(ClientLevel level, LocalPlayer player) {
        if (!ClientConfig.NUMBERS_ENABLED.get()) {
            clear();
            return;
        }
        POPUPS.removeIf(popup -> ++popup.age >= LIFETIME);
        for (Popup popup : POPUPS) {
            popup.previous = popup.position;
            popup.position = popup.position.add(popup.velocity);
            popup.velocity = popup.velocity.scale(0.9).add(0, -0.006, 0);
        }

        double range = ClientConfig.NUMBERS_RANGE.get();
        IntSet seen = new IntOpenHashSet();
        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living) || living instanceof ArmorStand || living.distanceToSqr(player) > range * range) {
                continue;
            }
            int id = living.getId();
            seen.add(id);
            float health = living.getHealth() + living.getAbsorptionAmount();
            boolean known = HEALTH.containsKey(id);
            float before = HEALTH.get(id);
            HEALTH.put(id, health);
            // Los primeros ticks la vida aún puede estar sin sincronizar.
            if (!known || living.tickCount < 5 || living.isInvisible()
                    || living == player && !ClientConfig.NUMBERS_OWN_PLAYER.get()) {
                continue;
            }
            float change = health - before;
            if (Math.abs(change) < 0.05F || change > 0 && !ClientConfig.NUMBERS_HEALING.get() || POPUPS.size() >= MAX_NUMBERS) {
                continue;
            }
            spawn(living, change);
        }
        HEALTH.keySet().removeIf((int id) -> !seen.contains(id));
    }

    private static void spawn(LivingEntity living, float change) {
        RandomSource random = living.getRandom();
        Vec3 position = living.position().add(
                (random.nextDouble() - 0.5) * living.getBbWidth(),
                living.getBbHeight() + 0.1,
                (random.nextDouble() - 0.5) * living.getBbWidth());
        Vec3 velocity = new Vec3((random.nextDouble() - 0.5) * 0.06, 0.09, (random.nextDouble() - 0.5) * 0.06);
        int color = ClientConfig.rgb(change < 0 ? ClientConfig.NUMBERS_COLOR_DAMAGE : ClientConfig.NUMBERS_COLOR_HEAL);
        String text = (change > 0 ? "+" : "-") + format(Math.abs(change));
        POPUPS.add(new Popup(text, color, position, velocity));
    }

    static String format(float value) {
        float rounded = Math.round(value * 10) / 10.0F;
        return rounded == (int) rounded ? Integer.toString((int) rounded) : Float.toString(rounded);
    }

    static void render(PoseStack pose, Camera camera, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (POPUPS.isEmpty() || !ClientConfig.NUMBERS_ENABLED.get() || mc.options.hideGui) {
            return;
        }
        Font font = mc.font;
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        Font.DisplayMode mode = ClientConfig.NUMBERS_SEE_THROUGH.get() ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL;
        float scale = 0.025F * ClientConfig.NUMBERS_SCALE.get().floatValue();
        Vec3 view = camera.getPosition();

        for (Popup popup : POPUPS) {
            Vec3 at = popup.previous.lerp(popup.position, partialTick).subtract(view);
            pose.pushPose();
            pose.translate(at.x, at.y, at.z);
            pose.mulPose(camera.rotation());
            pose.scale(scale, -scale, scale);
            font.drawInBatch(popup.text, -font.width(popup.text) / 2.0F, 0, 0xFF000000 | popup.color, true,
                    pose.last().pose(), buffers, mode, 0, LightTexture.FULL_BRIGHT);
            pose.popPose();
        }
        buffers.endBatch();
    }
}
