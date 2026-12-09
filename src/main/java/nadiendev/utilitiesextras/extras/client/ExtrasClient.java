package nadiendev.utilitiesextras.extras.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import nadiendev.utilitiesextras.extras.ExtrasConfig;
import nadiendev.utilitiesextras.extras.ExtrasFeature;
import nadiendev.utilitiesextras.registry.ExtrasBlocks;
import nadiendev.utilitiesextras.registry.ExtrasItems;
import nadiendev.utilitiesextras.registry.ExtrasMenus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

import java.util.ArrayList;
import java.util.List;

/** Pantalla del indexador, gafas sónar y silenciador de lluvia. */
public final class ExtrasClient {

    private static final int MAX_MARKS = 512;
    private static final List<BlockPos> MARKS = new ArrayList<>();

    private ExtrasClient() {
    }

    public static void init(IEventBus modBus, IEventBus bus) {
        modBus.addListener((RegisterMenuScreensEvent event) ->
                event.register(ExtrasMenus.INDEXER.get(), IndexerScreen::new));
        bus.addListener(ExtrasClient::onTick);
        bus.addListener(ExtrasClient::onRender);
        bus.addListener(ExtrasClient::onSound);
    }

    private static void onTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) {
            MARKS.clear();
            return;
        }
        if (player.tickCount % 10 != 0) {
            return;
        }
        MARKS.clear();
        if (!ExtrasFeature.SONAR_GOGGLES.enabled()
                || !player.getItemBySlot(EquipmentSlot.HEAD).is(ExtrasItems.SONAR_GOGGLES.get())) {
            return;
        }
        // Se busca el bloque de la mano secundaria; si no hay, el de la principal.
        Block wanted = null;
        if (player.getOffhandItem().getItem() instanceof BlockItem offhand) {
            wanted = offhand.getBlock();
        } else if (player.getMainHandItem().getItem() instanceof BlockItem mainHand) {
            wanted = mainHand.getBlock();
        }
        if (wanted == null) {
            return;
        }
        int radius = ExtrasConfig.intValue(ExtrasConfig.SONAR_RADIUS);
        BlockPos center = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius),
                center.offset(radius, radius, radius))) {
            if (minecraft.level.getBlockState(pos).is(wanted)) {
                MARKS.add(pos.immutable());
                if (MARKS.size() >= MAX_MARKS) {
                    return;
                }
            }
        }
    }

    private static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || MARKS.isEmpty()) {
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        BufferBuilder buffer = Tesselator.getInstance()
                .begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
        for (BlockPos pos : MARKS) {
            double x = pos.getX() - camera.x;
            double y = pos.getY() - camera.y;
            double z = pos.getZ() - camera.z;
            LevelRenderer.renderLineBox(pose, buffer, x, y, z, x + 1, y + 1, z + 1, 0.2F, 1.0F, 0.9F, 1.0F);
        }
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.enableDepthTest();
    }

    /** Resultado de buscar un silenciador cerca del jugador; se recalcula una vez por segundo. */
    private static long mufflerCheckedAt = Long.MIN_VALUE;
    private static boolean mufflerNearPlayer;

    private static void onSound(PlaySoundEvent event) {
        SoundInstance sound = event.getSound();
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (sound == null || level == null || minecraft.player == null || !ExtrasFeature.RAIN_MUFFLER.enabled()
                || !sound.getLocation().equals(SoundEvents.WEATHER_RAIN.getLocation())
                && !sound.getLocation().equals(SoundEvents.WEATHER_RAIN_ABOVE.getLocation())) {
            return;
        }
        // La lluvia suena en puntos al azar alrededor del jugador: cuenta el silenciador cercano a él
        if (level.getGameTime() - mufflerCheckedAt >= 20 || level.getGameTime() < mufflerCheckedAt) {
            mufflerCheckedAt = level.getGameTime();
            mufflerNearPlayer = mufflerAround(level, minecraft.player.blockPosition());
        }
        if (mufflerNearPlayer || mufflerAround(level, BlockPos.containing(sound.getX(), sound.getY(), sound.getZ()))) {
            event.setSound(null);
        }
    }

    private static boolean mufflerAround(Level level, BlockPos center) {
        int radius = ExtrasConfig.intValue(ExtrasConfig.RAIN_MUFFLER_RADIUS);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius),
                center.offset(radius, radius, radius))) {
            if (level.getBlockState(pos).is(ExtrasBlocks.RAIN_MUFFLER.get())) {
                return true;
            }
        }
        return false;
    }
}
