package nadiendev.utilitiesextras.tweaks.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.logging.LogUtils;
import nadiendev.utilitiesextras.registry.WorldBlocks;
import nadiendev.utilitiesextras.tweaks.TweaksClientConfig;
import nadiendev.utilitiesextras.tweaks.client.PortalViewClient.View;
import nadiendev.utilitiesextras.tweaks.portal.ModdedPortals;
import nadiendev.utilitiesextras.tweaks.portal.PortalDestinations;
import nadiendev.utilitiesextras.tweaks.portal.PortalInteractRequest;
import nadiendev.utilitiesextras.tweaks.portal.PortalViewData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Matrix4fStack;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Interacción con los bloques que se ven a través de un portal: el rayo de la mirada entra por la cara del portal,
 * sigue dentro de la foto del destino y las acciones se mandan al servidor con coordenadas del destino.
 */
public final class PortalInteractionClient {

    private static final Logger LOGGER = LogUtils.getLogger();
    /** Ticks entre bloques rotos al mantener el botón (como destroyDelay de vanilla). */
    private static final int BREAK_DELAY = 6;
    /** Ticks que un bloque roto "de golpe" se ignora en el rayo mientras llega el cambio real del servidor. */
    private static final int HIDE_TICKS = 20;

    /** Lo que se apunta al otro lado: todo en coordenadas del destino salvo {@code view}. */
    record Target(View view, BlockPos pos, BlockState state, VoxelShape shape, Direction face, Vec3 hit,
            boolean inside, double distance) {
    }

    /** Rotura en curso (supervivencia). */
    private static final class Breaking {
        private final Target target;
        private final ItemStack stack;
        private float progress;
        private int ticks;

        private Breaking(Target target, ItemStack stack) {
            this.target = target;
            this.stack = stack;
        }

        private boolean matches(Target other, ItemStack held) {
            return target.view.key.equals(other.view.key) && target.pos.equals(other.pos)
                    && ItemStack.isSameItemSameComponents(stack, held);
        }
    }

    private static final Map<BlockPos, Integer> HIDDEN = new HashMap<>();
    private static ClientLevel lastLevel;
    private static BlockState[] paletteCache;
    private static PortalViewData paletteOwner;
    private static int paletteHash;
    private static Breaking breaking;
    private static int tick;
    private static int handledTick = -1;
    private static int delay;
    private static int sequence;
    private static boolean wasDown;
    private static boolean broken;

    private PortalInteractionClient() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(PortalInteractionClient::onInteraction);
        gameBus.addListener(PortalInteractionClient::onTick);
        gameBus.addListener(PortalInteractionClient::onRender);
    }

    private static boolean ready() {
        Minecraft minecraft = Minecraft.getInstance();
        return !broken && TweaksClientConfig.isOn(TweaksClientConfig.PORTAL_INTERACT)
                && PortalViewClient.interactionAllowed()
                && minecraft.player != null && minecraft.gameMode != null && minecraft.getConnection() != null
                && minecraft.getConnection().hasChannel(PortalInteractRequest.TYPE);
    }

    private static boolean isPortalState(BlockState state) {
        return PortalDestinations.isBuiltIn(state) || state.is(Blocks.END_PORTAL)
                || state.is(WorldBlocks.END_FRAME_PORTAL.get()) || ModdedPortals.isModdedPortal(state);
    }

    // ---- Rayo ----

    /** Distancia al golpe local más cercano; los bloques de portal no cuentan (son la propia ventana). */
    private static double localDistance(Minecraft minecraft, Vec3 eye) {
        HitResult hit = minecraft.hitResult;
        if (hit == null || hit.getType() == HitResult.Type.MISS) {
            return Double.MAX_VALUE;
        }
        if (hit instanceof BlockHitResult block && minecraft.level != null
                && isPortalState(minecraft.level.getBlockState(block.getBlockPos()))) {
            return Double.MAX_VALUE;
        }
        return eye.distanceTo(hit.getLocation());
    }

    /** Objetivo del rayo (ojo + dirección unitaria) a través de un portal, o null si no hay o algo local queda antes. */
    static Target pick(Vec3 eye, Vec3 dir, double reach) {
        Minecraft minecraft = Minecraft.getInstance();
        List<View> views = PortalViewClient.views(eye);
        if (views.isEmpty()) {
            return null;
        }
        double local = localDistance(minecraft, eye);
        View best = null;
        double bestDistance = 0;
        for (View view : views) {
            double distance = view.faceDistance(eye, dir);
            if (!Double.isNaN(distance) && distance <= reach && distance < local
                    && (best == null || distance < bestDistance)) {
                best = view;
                bestDistance = distance;
            }
        }
        return best == null ? null : march(best, eye, dir, bestDistance, reach - bestDistance);
    }

    private static Target currentTarget(LocalPlayer player, float partial) {
        return pick(player.getEyePosition(partial), player.getViewVector(partial), player.blockInteractionRange());
    }

    private static BlockState[] palette(PortalViewData data) {
        if (paletteCache == null || paletteOwner != data || paletteHash != data.hash()) {
            int[] ids = data.palette();
            BlockState[] states = new BlockState[ids.length];
            for (int i = 0; i < ids.length; i++) {
                states[i] = Block.stateById(ids[i]);
            }
            paletteCache = states;
            paletteOwner = data;
            paletteHash = data.hash();
        }
        return paletteCache;
    }

    private static VoxelShape shapeOf(BlockState state) {
        try {
            return state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        } catch (RuntimeException exception) {
            return Shapes.block();
        }
    }

    /** Recorre con un DDA de vóxeles la foto desde la cara del portal. */
    private static Target march(View view, Vec3 eye, Vec3 dir, double faceDistance, double length) {
        if (length <= 0) {
            return null;
        }
        Vec3 start = view.toDestination(eye.add(dir.scale(faceDistance)));
        Vec3 direction = view.toDestinationRotation(dir);
        Vec3 end = start.add(direction.scale(length));
        BlockState[] palette = palette(view.data);
        int x = Mth.floor(start.x);
        int y = Mth.floor(start.y);
        int z = Mth.floor(start.z);
        int stepX = direction.x > 0 ? 1 : -1;
        int stepY = direction.y > 0 ? 1 : -1;
        int stepZ = direction.z > 0 ? 1 : -1;
        double deltaX = direction.x == 0 ? Double.MAX_VALUE : Math.abs(1.0 / direction.x);
        double deltaY = direction.y == 0 ? Double.MAX_VALUE : Math.abs(1.0 / direction.y);
        double deltaZ = direction.z == 0 ? Double.MAX_VALUE : Math.abs(1.0 / direction.z);
        double maxX = direction.x == 0 ? Double.MAX_VALUE
                : (stepX > 0 ? x + 1 - start.x : start.x - x) * deltaX;
        double maxY = direction.y == 0 ? Double.MAX_VALUE
                : (stepY > 0 ? y + 1 - start.y : start.y - y) * deltaY;
        double maxZ = direction.z == 0 ? Double.MAX_VALUE
                : (stepZ > 0 ? z + 1 - start.z : start.z - z) * deltaZ;
        for (int i = 0; i < 96; i++) {
            Target hit = test(view, palette, new BlockPos(x, y, z), start, end, faceDistance);
            if (hit != null) {
                return hit;
            }
            if (maxX <= maxY && maxX <= maxZ) {
                if (maxX > length) {
                    break;
                }
                x += stepX;
                maxX += deltaX;
            } else if (maxY <= maxZ) {
                if (maxY > length) {
                    break;
                }
                y += stepY;
                maxY += deltaY;
            } else {
                if (maxZ > length) {
                    break;
                }
                z += stepZ;
                maxZ += deltaZ;
            }
        }
        return null;
    }

    /** Lo que se ve en la malla: lo que queda delante del portal de destino no se dibuja (mismo corte que la malla). */
    private static boolean drawn(View view, BlockPos pos) {
        PortalViewData data = view.data;
        if (view.forward == Direction.DOWN) {
            return pos.getY() < BlockPos.containing(data.anchor()).getY() + PortalViewMesh.LIFT;
        }
        double ahead = (pos.getX() + 0.5 - data.anchor().x) * view.forward.getStepX()
                + (pos.getZ() + 0.5 - data.anchor().z) * view.forward.getStepZ();
        return ahead > 0.6;
    }

    private static Target test(View view, BlockState[] palette, BlockPos pos, Vec3 start, Vec3 end, double faceDistance) {
        int index = view.data.index(pos);
        if (index < 0 || !drawn(view, pos)) {
            return null;
        }
        int entry = view.data.blocks()[index];
        if (entry < 0 || entry >= palette.length) {
            return null;
        }
        BlockState state = palette[entry];
        if (state.isAir() || isPortalState(state) || isHidden(pos)) {
            return null;
        }
        VoxelShape shape = shapeOf(state);
        BlockHitResult result = shape.clip(start, end, pos);
        if (result == null) {
            return null;
        }
        return new Target(view, pos, state, shape, result.getDirection(), result.getLocation(), result.isInside(),
                faceDistance + start.distanceTo(result.getLocation()));
    }

    private static boolean isHidden(BlockPos pos) {
        Integer until = HIDDEN.get(pos);
        return until != null && until > tick;
    }

    private static void hide(BlockPos pos) {
        HIDDEN.values().removeIf(until -> until <= tick);
        HIDDEN.put(pos.immutable(), tick + HIDE_TICKS);
    }

    // ---- Acciones ----

    private static void send(int action, Target target, InteractionHand hand) {
        PacketDistributor.sendToServer(new PortalInteractRequest(target.view.key, action, target.pos, target.face,
                hand, target.hit, target.inside, ++sequence));
    }

    private static void playSound(Target target, boolean destroy) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        SoundType type = target.state.getSoundType();
        Vec3 at = target.view.toWorld(Vec3.atCenterOf(target.pos));
        if (destroy) {
            level.playLocalSound(at.x, at.y, at.z, type.getBreakSound(), SoundSource.BLOCKS,
                    (type.getVolume() + 1.0F) / 2.0F, type.getPitch() * 0.8F, false);
        } else {
            level.playLocalSound(at.x, at.y, at.z, type.getHitSound(), SoundSource.BLOCKS,
                    (type.getVolume() + 1.0F) / 8.0F, type.getPitch() * 0.5F, false);
        }
    }

    private static float progressOf(BlockState state, LocalPlayer player, BlockPos pos) {
        try {
            return state.getDestroyProgress(player, EmptyBlockGetter.INSTANCE, pos);
        } catch (RuntimeException exception) {
            return 0.0F;
        }
    }

    /** Un golpe de rotura por tick de juego como máximo; {@code fresh} es un clic nuevo (no mantener el botón). */
    private static void attack(LocalPlayer player, Target target, boolean fresh) {
        if (handledTick == tick) {
            return;
        }
        handledTick = tick;
        Minecraft minecraft = Minecraft.getInstance();
        ItemStack held = player.getMainHandItem();
        BlockState state = target.state;
        if (minecraft.gameMode.getPlayerMode() == GameType.CREATIVE) {
            if (!fresh && delay > 0) {
                return;
            }
            if (!held.getItem().canAttackBlock(state, minecraft.level, target.pos, player)) {
                return;
            }
            send(PortalInteractRequest.START_DESTROY, target, InteractionHand.MAIN_HAND);
            hide(target.pos);
            playSound(target, true);
            delay = BREAK_DELAY;
            player.swing(InteractionHand.MAIN_HAND);
            return;
        }
        if (breaking != null && breaking.matches(target, held)) {
            breaking.progress += progressOf(state, player, target.pos);
            breaking.ticks++;
            if (breaking.ticks % 4 == 0) {
                playSound(target, false);
            }
            player.swing(InteractionHand.MAIN_HAND);
            if (breaking.progress >= 1.0F) {
                send(PortalInteractRequest.STOP_DESTROY, target, InteractionHand.MAIN_HAND);
                hide(target.pos);
                playSound(target, true);
                breaking = null;
                delay = BREAK_DELAY;
            }
            return;
        }
        if (!fresh && delay > 0) {
            return;
        }
        if (breaking != null) {
            send(PortalInteractRequest.ABORT_DESTROY, breaking.target, InteractionHand.MAIN_HAND);
            breaking = null;
        }
        float speed = progressOf(state, player, target.pos);
        send(PortalInteractRequest.START_DESTROY, target, InteractionHand.MAIN_HAND);
        player.swing(InteractionHand.MAIN_HAND);
        if (speed >= 1.0F) {
            hide(target.pos);
            playSound(target, true);
        } else {
            breaking = new Breaking(target, held.copy());
        }
    }

    private static void abort() {
        if (breaking != null) {
            if (ready()) {
                send(PortalInteractRequest.ABORT_DESTROY, breaking.target, InteractionHand.MAIN_HAND);
            }
            breaking = null;
        }
    }

    /** Ítems que hacen algo propio al usarse "al aire" (comer, arco, cubo, caña...) se dejan a vanilla. */
    private static boolean takesUse(LocalPlayer player, ItemStack stack) {
        if (stack.isEmpty() || stack.getItem() instanceof BlockItem) {
            return true;
        }
        return stack.getUseDuration(player) == 0 && !(stack.getItem() instanceof ProjectileItem)
                && !(stack.getItem() instanceof BucketItem) && !(stack.getItem() instanceof FishingRodItem);
    }

    // ---- Eventos ----

    private static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        try {
            if ((!event.isAttack() && !event.isUseItem()) || !ready()) {
                return;
            }
            Minecraft minecraft = Minecraft.getInstance();
            GameType mode = minecraft.gameMode.getPlayerMode();
            LocalPlayer player = minecraft.player;
            if (mode == GameType.SPECTATOR || event.isAttack() && mode == GameType.ADVENTURE) {
                return;
            }
            if (event.isUseItem() && !takesUse(player, player.getItemInHand(event.getHand()))) {
                return;
            }
            Target target = currentTarget(player, 1.0F);
            if (target == null) {
                return;
            }
            event.setCanceled(true);
            event.setSwingHand(false);
            if (event.isAttack()) {
                attack(player, target, !wasDown);
            } else if (breaking == null) {
                send(PortalInteractRequest.USE_ITEM_ON, target, event.getHand());
                player.swing(event.getHand());
            }
        } catch (RuntimeException exception) {
            fail(exception);
        }
    }

    private static void onTick(ClientTickEvent.Post event) {
        try {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level != lastLevel) {
                lastLevel = minecraft.level;
                breaking = null;
                HIDDEN.clear();
                wasDown = false;
                delay = 0;
            }
            if (!ready()) {
                breaking = null;
                wasDown = false;
            } else {
                LocalPlayer player = minecraft.player;
                GameType mode = minecraft.gameMode.getPlayerMode();
                boolean allowed = mode != GameType.SPECTATOR && mode != GameType.ADVENTURE;
                boolean down = allowed && minecraft.screen == null && minecraft.mouseHandler.isMouseGrabbed()
                        && minecraft.options.keyAttack.isDown();
                if (down || breaking != null) {
                    Target target = currentTarget(player, 1.0F);
                    if (down && target != null) {
                        attack(player, target, !wasDown);
                    } else {
                        abort();
                    }
                }
                wasDown = down;
            }
            tick++;
            if (delay > 0) {
                delay--;
            }
        } catch (RuntimeException exception) {
            fail(exception);
        }
    }

    private static void fail(RuntimeException exception) {
        broken = true;
        breaking = null;
        LOGGER.error("La interaccion a traves de portales ha fallado y queda desactivada hasta reiniciar", exception);
    }

    // ---- Contorno ----

    private static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != PortalViewClient.drawStage() || !ready()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (minecraft.options.hideGui || minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR) {
            return;
        }
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Target target = currentTarget(player, partial);
        if (target == null) {
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
        Matrix4fStack stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        stack.set(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        try {
            drawOutline(target, camera);
        } catch (RuntimeException exception) {
            fail(exception);
        } finally {
            stack.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
            RenderSystem.lineWidth(1.0F);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            minecraft.getMainRenderTarget().bindWrite(true);
        }
    }

    private static void drawOutline(Target target, Vec3 camera) {
        // Un giro de cuartos deja cada caja alineada con los ejes: se convierte caja a caja
        VoxelShape world = Shapes.empty();
        Vec3 origin = Vec3.atLowerCornerOf(target.pos);
        List<AABB> boxes = new ArrayList<>(target.shape.toAabbs());
        for (AABB box : boxes) {
            Vec3 min = target.view.toWorld(origin.add(box.minX, box.minY, box.minZ));
            Vec3 max = target.view.toWorld(origin.add(box.maxX, box.maxY, box.maxZ));
            world = Shapes.or(world, Shapes.create(new AABB(min, max).move(-camera.x, -camera.y, -camera.z)));
        }
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.LINES,
                DefaultVertexFormat.POSITION_COLOR_NORMAL);
        world.forAllEdges((x1, y1, z1, x2, y2, z2) -> {
            float dx = (float) (x2 - x1);
            float dy = (float) (y2 - y1);
            float dz = (float) (z2 - z1);
            float length = Mth.sqrt(dx * dx + dy * dy + dz * dz);
            if (length == 0.0F) {
                return;
            }
            dx /= length;
            dy /= length;
            dz /= length;
            builder.addVertex((float) x1, (float) y1, (float) z1).setColor(0.0F, 0.0F, 0.0F, 0.4F).setNormal(dx, dy, dz);
            builder.addVertex((float) x2, (float) y2, (float) z2).setColor(0.0F, 0.0F, 0.0F, 0.4F).setNormal(dx, dy, dz);
        });
        MeshData mesh = builder.build();
        if (mesh == null) {
            return;
        }
        RenderSystem.setShader(GameRenderer::getRendertypeLinesShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.lineWidth(Math.max(2.5F, Minecraft.getInstance().getWindow().getWidth() / 1920.0F * 2.5F));
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        // La vista ya escribió profundidad en la cara del portal: el contorno va detrás de ella
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        BufferUploader.drawWithShader(mesh);
    }
}
