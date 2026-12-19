package nadiendev.utilitiesextras.content.client;

import com.mojang.blaze3d.platform.NativeImage;
import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.client.HudAnchor;
import nadiendev.utilitiesextras.client.HudEditScreen;
import nadiendev.utilitiesextras.content.ContentConfig;
import nadiendev.utilitiesextras.mixin.content.LevelRendererJukeboxAccessor;
import nadiendev.utilitiesextras.registry.ContentSounds;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.Cat;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Meme del gato que gira (uiia): los gatos giran mientras suene un disco en un tocadiscos cercano. Un gato
 * llamado "uiia" gira siempre. El giro al azar con sonido es opcional (catSpinRandom).
 * El sonido y la hoja de fotogramas son opcionales.
 */
public final class CatSpin {

    /** Solo se usa si no hay canción. */
    private static final int SPIN_TICKS = 60;
    private static final int OVERLAY_SIZE = 64;
    /** Fotogramas cuadrados apilados en vertical. */
    private static final ResourceLocation SHEET = UtilitiesExtras.id("textures/gui/uiia.png");

    private static long spinUntil;
    private static final List<SoundInstance> songs = new ArrayList<>();
    private static long nextSpin;
    private static Object cachedPack;
    private static int cachedFrames;

    private CatSpin() {
    }

    public static boolean isSpinning(Cat cat) {
        if (!ContentConfig.CAT_SPIN.get()) {
            return false;
        }
        if (cat.getCustomName() != null && cat.getCustomName().getString().equalsIgnoreCase("uiia")) {
            return true;
        }
        return nearJukebox(cat.blockPosition()) || spinning(cat.level().getGameTime());
    }

    private static boolean nearJukebox(BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        double radius = ContentConfig.CAT_SPIN_JUKEBOX_RADIUS.get();
        return ((LevelRendererJukeboxAccessor) minecraft.levelRenderer).utilitiesextras$jukeboxSongs()
                .entrySet().stream()
                .anyMatch(song -> song.getKey().closerThan(pos, radius)
                        && minecraft.getSoundManager().isActive(song.getValue()));
    }

    /** Gira mientras suene la canción. */
    private static boolean spinning(long now) {
        SoundManager sounds = Minecraft.getInstance().getSoundManager();
        songs.removeIf(song -> !sounds.isActive(song));
        return !songs.isEmpty() || now < spinUntil;
    }

    static void tick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || minecraft.isPaused()
                || !ContentConfig.CAT_SPIN.get() || !ContentConfig.CAT_SPIN_RANDOM.get()) {
            return;
        }
        long now = minecraft.level.getGameTime();
        long cooldown = ContentConfig.CAT_SPIN_COOLDOWN_SECONDS.get() * 20L;
        // Primer tick, otro mundo o espera recién bajada en la config.
        if (nextSpin == 0 || nextSpin - now > cooldown) {
            nextSpin = now + cooldown;
            spinUntil = 0;
        }
        if (spinning(now) || now < nextSpin || minecraft.level.random.nextFloat() >= 0.05F) {
            return;
        }
        List<Cat> cats = minecraft.level.getEntitiesOfClass(Cat.class,
                minecraft.player.getBoundingBox().inflate(24.0D));
        if (cats.isEmpty()) {
            return;
        }
        nextSpin = now + cooldown;
        if (minecraft.getSoundManager().getSoundEvent(ContentSounds.UIIA.getId()) == null) {
            spinUntil = now + SPIN_TICKS;
            return;
        }
        spinUntil = 0;
        for (Cat cat : cats) {
            SoundInstance song = new EntityBoundSoundInstance(ContentSounds.UIIA.get(), SoundSource.NEUTRAL, 1.0F, 1.0F,
                    cat, minecraft.level.random.nextLong());
            minecraft.getSoundManager().play(song);
            songs.add(song);
        }
    }

    static void renderOverlay(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.options.hideGui || minecraft.screen instanceof HudEditScreen
                || !ContentConfig.CAT_SPIN.get()
                || !ContentConfig.CAT_SPIN_OVERLAY.get() || !(spinning(minecraft.level.getGameTime())
                || minecraft.player != null && catDancingNear(minecraft))) {
            return;
        }
        draw(graphics, false);
    }

    /**
     * Dibuja la imagen en su sitio y devuelve la zona. Con {@code preview}, si no hay hoja de fotogramas
     * se marca el hueco con un texto para poder colocarlo en el editor de HUD.
     */
    public static Rect2i draw(GuiGraphics graphics, boolean preview) {
        Minecraft minecraft = Minecraft.getInstance();
        HudAnchor anchor = ContentConfig.CAT_SPIN_ANCHOR.get();
        int x = anchor.x(graphics.guiWidth(), OVERLAY_SIZE, ContentConfig.CAT_SPIN_OFFSET_X.get());
        int y = anchor.y(graphics.guiHeight(), OVERLAY_SIZE, ContentConfig.CAT_SPIN_OFFSET_Y.get());
        int frames = frames(minecraft);
        if (frames > 0) {
            int frame = (int) (minecraft.level.getGameTime() % frames);
            graphics.blit(SHEET, x, y, 0.0F, frame * OVERLAY_SIZE, OVERLAY_SIZE, OVERLAY_SIZE, OVERLAY_SIZE,
                    frames * OVERLAY_SIZE);
        } else if (preview) {
            graphics.fill(x, y, x + OVERLAY_SIZE, y + OVERLAY_SIZE, 0xA0151515);
            graphics.drawCenteredString(minecraft.font, "uiia", x + OVERLAY_SIZE / 2, y + OVERLAY_SIZE / 2 - 4,
                    0xFFFFFFFF);
        }
        return new Rect2i(x, y, OVERLAY_SIZE, OVERLAY_SIZE);
    }

    private static boolean catDancingNear(Minecraft minecraft) {
        return minecraft.level.getEntitiesOfClass(Cat.class, minecraft.player.getBoundingBox().inflate(24.0D))
                .stream().anyMatch(cat -> nearJukebox(cat.blockPosition()));
    }

    private static int frames(Minecraft minecraft) {
        Optional<Resource> resource = minecraft.getResourceManager().getResource(SHEET);
        if (resource.isEmpty()) {
            return 0;
        }
        // La fuente cambia al recargar recursos.
        if (cachedPack != resource.get().source()) {
            try (InputStream stream = resource.get().open(); NativeImage image = NativeImage.read(stream)) {
                cachedFrames = image.getHeight() / image.getWidth();
            } catch (IOException exception) {
                cachedFrames = 0;
            }
            cachedPack = resource.get().source();
        }
        return cachedFrames;
    }
}
