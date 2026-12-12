package nadiendev.utilitiesextras.tweaks.portal;

import nadiendev.utilitiesextras.tweaks.DimensionLock;
import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import net.minecraft.BlockUtil;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockChangedAckPacket;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundBlockEventPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/**
 * Deja actuar sobre los bloques que se ven a traves de un portal sin cruzarlo (romper, colocar, usar).
 *
 * <p>Funciona como una ventana: durante UN paquete el jugador "esta" en el nivel de destino, en la posicion y
 * con la rotacion que tendria si el portal fuese un cristal, y se ejecuta el camino normal de vanilla/NeoForge
 * (eventos, proteccion de spawn, durabilidad, hambre, estadisticas, logros). Al terminar se restaura todo en un
 * {@code finally}. No se cargan chunks nuevos ni se mueve al jugador de verdad.
 */
public final class PortalInteractionServer {

    /** Distancia maxima del jugador al portal. */
    private static final double MAX_PORTAL_DISTANCE = 8.0;
    /** Holgura sobre el alcance de bloques (vanilla ya suma 1.0 en canInteractWithBlock). */
    private static final double REACH_SLACK = 1.5;
    private static final int MAX_PACKETS_PER_TICK = 8;
    /** Una rotura que nunca se confirma ni se cancela caduca. */
    private static final int BREAK_TIMEOUT = 400;
    /** Una rotura "retrasada" (se soltó antes de terminar) debe completarse pronto. */
    private static final int DELAYED_TIMEOUT = 60;

    /** Jugador que esta ahora mismo dentro del cambio de contexto (solo hilo del servidor). */
    @Nullable
    private static ServerPlayer contextPlayer;
    private static final Map<ServerPlayer, int[]> RATE = new WeakHashMap<>();
    private static final Map<ServerPlayer, Breaking> BREAKING = new WeakHashMap<>();

    /** Rotura de varios ticks en curso; se sigue aqui porque el ServerPlayerGameMode ticaria el nivel equivocado. */
    private static final class Breaking {
        private final ServerLevel level;
        private final BlockPos pos;
        private final ServerLevel origin;
        private final Vec3 position;
        private final float yRot;
        private final float xRot;
        private final long startTick;
        private boolean delayed;
        private long delayedSince;

        private Breaking(ServerLevel level, BlockPos pos, ServerLevel origin, Vec3 position, float yRot, float xRot,
                long startTick) {
            this.level = level;
            this.pos = pos;
            this.origin = origin;
            this.position = position;
            this.yRot = yRot;
            this.xRot = xRot;
            this.startTick = startTick;
        }
    }

    /**
     * Ventana del portal: pasa puntos y giros del origen al destino.
     *
     * @param quarters cuartos de vuelta (como el yaw) del origen al destino
     */
    private record View(ServerLevel level, Vec3 base, Vec3 anchor, int quarters, AABB portalBox) {

        /** Giro de un vector del destino al origen (el que usa el cliente al dibujar la foto). */
        private Vec3 rotate(Vec3 v) {
            return switch (quarters) {
                case 1 -> new Vec3(v.z, v.y, -v.x);
                case 2 -> new Vec3(-v.x, v.y, -v.z);
                case 3 -> new Vec3(-v.z, v.y, v.x);
                default -> v;
            };
        }

        private Vec3 rotateBack(Vec3 v) {
            return switch (quarters) {
                case 1 -> new Vec3(-v.z, v.y, v.x);
                case 2 -> new Vec3(-v.x, v.y, -v.z);
                case 3 -> new Vec3(v.z, v.y, -v.x);
                default -> v;
            };
        }

        Vec3 toDestination(Vec3 origin) {
            return anchor.add(rotateBack(origin.subtract(base)));
        }

        Vec3 toOrigin(Vec3 destination) {
            return base.add(rotate(destination.subtract(anchor)));
        }

        float yaw(float originYaw) {
            return originYaw + 90.0F * quarters;
        }
    }

    private PortalInteractionServer() {
    }

    public static void register(IEventBus bus) {
        bus.addListener(PortalInteractionServer::onPlayerTick);
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                BREAKING.remove(player);
                RATE.remove(player);
            }
        });
        bus.addListener((ServerStoppedEvent event) -> {
            BREAKING.clear();
            RATE.clear();
            contextPlayer = null;
        });
    }

    // ------------------------------------------------------------------ paquetes filtrados

    /**
     * Mientras dura el cambio de contexto el jugador "esta" en el destino, asi que vanilla le mandaria paquetes con
     * coordenadas del destino que su cliente interpretaria en SU nivel real y corromperian el mundo. Se descartan los
     * que dependen del nivel del cliente: cambios de bloque (BlockUpdate, SectionBlocksUpdate, BlockEntityData),
     * animacion de rotura, eventos de bloque, eventos/sonidos/particulas/explosiones de nivel, el editor de carteles
     * y el punto de aparicion por defecto. No se tocan los menus (el contenedor abierto si le llega), el resto de
     * paquetes de entidad ni los payloads personalizados. Los cambios de bloque que si debe ver le llegan por la
     * vista en vivo del portal.
     */
    public static boolean shouldDrop(ServerGamePacketListenerImpl listener, Packet<?> packet) {
        return contextPlayer != null && listener.player == contextPlayer && dependsOnClientLevel(packet);
    }

    private static boolean dependsOnClientLevel(Packet<?> packet) {
        if (packet instanceof ClientboundBundlePacket bundle) {
            for (Packet<?> inner : bundle.subPackets()) {
                if (dependsOnClientLevel(inner)) {
                    return true;
                }
            }
            return false;
        }
        return packet instanceof ClientboundBlockUpdatePacket
                || packet instanceof ClientboundSectionBlocksUpdatePacket
                || packet instanceof ClientboundBlockEntityDataPacket
                || packet instanceof ClientboundBlockDestructionPacket
                || packet instanceof ClientboundBlockEventPacket
                || packet instanceof ClientboundLevelEventPacket
                || packet instanceof ClientboundSoundPacket
                || packet instanceof ClientboundSoundEntityPacket
                || packet instanceof ClientboundLevelParticlesPacket
                || packet instanceof ClientboundExplodePacket
                || packet instanceof ClientboundOpenSignEditorPacket
                || packet instanceof ClientboundSetDefaultSpawnPositionPacket;
    }

    // ------------------------------------------------------------------ peticion

    public static void onRequest(PortalInteractRequest request, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !TweaksConfig.isOn(TweaksConfig.PORTAL_INTERACT)) {
            return;
        }
        if (!player.isAlive() || player.isSpectator() || player.hasDisconnected() || contextPlayer != null
                || request.action() < PortalInteractRequest.START_DESTROY
                || request.action() > PortalInteractRequest.USE_ITEM_ON || !allowedRate(player)) {
            return;
        }
        Optional<View> found = view(player, request);
        if (found.isEmpty()) {
            return;
        }
        View view = found.get();
        Vec3 eye = player.getEyePosition();
        Vec3 hit = request.hit();
        BlockPos target = request.target();
        // El objetivo debe caer dentro de la foto del destino y en un chunk ya cargado
        BlockPos min = PortalViewData.minCorner(view.anchor());
        if (target.getX() < min.getX() || target.getX() >= min.getX() + PortalViewData.SIZE_X
                || target.getY() < min.getY() || target.getY() >= min.getY() + PortalViewData.SIZE_Y
                || target.getZ() < min.getZ() || target.getZ() >= min.getZ() + PortalViewData.SIZE_Z
                || !view.level().isLoaded(target) || !view.level().getWorldBorder().isWithinBounds(target)) {
            return;
        }
        // El punto de impacto debe estar sobre el bloque
        Vec3 offset = hit.subtract(Vec3.atCenterOf(target));
        if (Math.abs(offset.x) > 1.0 || Math.abs(offset.y) > 1.0 || Math.abs(offset.z) > 1.0) {
            return;
        }
        // Alcance a traves de la ventana: ojo -> portal + salida -> objetivo = distancia en linea recta del ojo
        // transformado al impacto, y la recta debe cruzar el portal
        double reach = player.blockInteractionRange() + REACH_SLACK;
        if (view.toDestination(eye).distanceToSqr(hit) > reach * reach) {
            return;
        }
        Vec3 hitOrigin = view.toOrigin(hit);
        AABB window = view.portalBox().inflate(0.75);
        if (!window.contains(eye) && window.clip(eye, hitOrigin).isEmpty()) {
            return;
        }
        execute(player, view, request);
    }

    private static boolean allowedRate(ServerPlayer player) {
        long now = player.server.getTickCount();
        int[] state = RATE.computeIfAbsent(player, key -> new int[] {0, 0});
        if (state[0] != (int) now) {
            state[0] = (int) now;
            state[1] = 0;
        }
        return ++state[1] <= MAX_PACKETS_PER_TICK;
    }

    /** Calcula en el servidor a donde da el portal (nunca fiandose del cliente) y cumple todas las condiciones. */
    private static Optional<View> view(ServerPlayer player, PortalInteractRequest request) {
        ServerLevel level = player.serverLevel();
        BlockPos pos = request.portal();
        if (!level.isLoaded(pos)) {
            return Optional.empty();
        }
        BlockState state = level.getBlockState(pos);
        if (!PortalDestinations.isPortal(state)) {
            return Optional.empty();
        }
        Optional<ModdedPortals.Shape> shape = shape(level, pos, state);
        if (shape.isEmpty()) {
            return Optional.empty();
        }
        Vec3 eye = player.getEyePosition();
        AABB box = shape.get().box();
        if (distanceTo(box, eye) > MAX_PORTAL_DISTANCE) {
            return Optional.empty();
        }
        Optional<PortalDestinations.Destination> found = PortalDestinations.find(player, pos, state);
        if (found.isEmpty() || !found.get().exists()) {
            return Optional.empty();
        }
        PortalDestinations.Destination destination = found.get();
        if (!DimensionLock.canReach(player, destination.level().dimension().location())) {
            return Optional.empty();
        }
        Vec3 base = shape.get().base();
        Direction.Axis axis = shape.get().axis();
        int quarters;
        if (axis == null) {
            // Portal horizontal: solo desde arriba y sin giro
            if (eye.y - base.y < 0.05) {
                return Optional.empty();
            }
            quarters = 0;
        } else {
            Direction normal = axis == Direction.Axis.X ? Direction.SOUTH : Direction.EAST;
            double side = axis == Direction.Axis.X ? eye.z - base.z : eye.x - base.x;
            if (Math.abs(side) < 0.1) {
                return Optional.empty();
            }
            Direction through = (side > 0 ? normal : normal.getOpposite()).getOpposite();
            int destinationAxis = destination.axis() == null ? -1 : destination.axis() == Direction.Axis.X ? 0 : 1;
            quarters = destinationAxis >= 0
                    ? ((destinationAxis == 0) == (axis == Direction.Axis.X) ? 0 : 1)
                    : Math.floorMod(destination.facing().get2DDataValue() - through.get2DDataValue(), 4);
        }
        return Optional.of(new View(destination.level(), base, destination.anchor(), quarters, box));
    }

    /** Misma forma de portal que calcula el cliente (ver PortalViewClient). */
    private static Optional<ModdedPortals.Shape> shape(ServerLevel level, BlockPos pos, BlockState state) {
        if (!PortalDestinations.isBuiltIn(state)) {
            return ModdedPortals.shape(level, pos, level::isLoaded);
        }
        Direction.Axis axis = state.getValue(BlockStateProperties.HORIZONTAL_AXIS);
        BlockUtil.FoundRectangle rectangle = PortalDestinations.rectangle(level, pos, state);
        List<BlockPos> blocks = new ArrayList<>();
        for (int a = 0; a < rectangle.axis1Size; a++) {
            for (int b = 0; b < rectangle.axis2Size; b++) {
                blocks.add(rectangle.minCorner.relative(axis, a).above(b));
            }
        }
        AABB box = new AABB(blocks.getFirst()).minmax(new AABB(blocks.getLast()));
        return Optional.of(new ModdedPortals.Shape(blocks, axis, PortalDestinations.bottomCenter(rectangle, axis), box));
    }

    private static double distanceTo(AABB box, Vec3 point) {
        double dx = Math.max(Math.max(box.minX - point.x, 0.0), point.x - box.maxX);
        double dy = Math.max(Math.max(box.minY - point.y, 0.0), point.y - box.maxY);
        double dz = Math.max(Math.max(box.minZ - point.z, 0.0), point.z - box.maxZ);
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    // ------------------------------------------------------------------ ejecucion

    private static void execute(ServerPlayer player, View view, PortalInteractRequest request) {
        ServerLevel origin = player.serverLevel();
        Vec3 position = view.toDestination(player.position());
        float yRot = view.yaw(player.getYRot());
        float xRot = player.getXRot();
        boolean swing = false;
        Context context = new Context(player);
        try {
            context.enter(view.level(), position, yRot, xRot);
            switch (request.action()) {
                case PortalInteractRequest.START_DESTROY -> start(player, view.level(), request, origin, position,
                        yRot, xRot);
                case PortalInteractRequest.STOP_DESTROY -> stop(player, view.level(), request);
                case PortalInteractRequest.ABORT_DESTROY -> {
                    Breaking breaking = BREAKING.get(player);
                    if (breaking != null && breaking.pos.equals(request.target())) {
                        BREAKING.remove(player);
                    }
                }
                default -> swing = use(player, view.level(), request);
            }
        } finally {
            context.exit();
        }
        // La animacion se emite en el nivel real, donde esta el jugador
        if (swing) {
            player.swing(request.hand(), true);
        }
        // Sin esto el cliente se quedaria esperando la confirmacion de su prediccion (el ack no lleva coordenadas)
        if (request.sequence() >= 0) {
            player.connection.send(new ClientboundBlockChangedAckPacket(request.sequence()));
        }
    }

    private static void start(ServerPlayer player, ServerLevel level, PortalInteractRequest request, ServerLevel origin,
            Vec3 position, float yRot, float xRot) {
        BlockPos pos = request.target();
        BREAKING.remove(player);
        PlayerInteractEvent.LeftClickBlock event = CommonHooks.onLeftClickBlock(player, pos, request.face(),
                ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
        if (event.isCanceled() || !player.canInteractWithBlock(pos, 1.0) || pos.getY() >= level.getMaxBuildHeight()
                || !level.mayInteract(player, pos)) {
            return;
        }
        if (player.gameMode.isCreative()) {
            destroy(player, level, pos, request.sequence());
            return;
        }
        GameType mode = player.gameMode.getGameModeForPlayer();
        if (player.blockActionRestricted(level, pos, mode)) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return;
        }
        EnchantmentHelper.onHitBlock(level, player.getMainHandItem(), player, player, EquipmentSlot.MAINHAND,
                Vec3.atCenterOf(pos), state, item -> player.onEquippedItemBroken(item, EquipmentSlot.MAINHAND));
        if (event.getUseBlock() != TriState.FALSE) {
            state.attack(level, pos, player);
        }
        if (state.getDestroyProgress(player, level, pos) >= 1.0F) {
            destroy(player, level, pos, request.sequence());
        } else {
            BREAKING.put(player, new Breaking(level, pos, origin, position, yRot, xRot, player.server.getTickCount()));
        }
    }

    private static void stop(ServerPlayer player, ServerLevel level, PortalInteractRequest request) {
        Breaking breaking = BREAKING.get(player);
        BlockPos pos = request.target();
        if (breaking == null || !breaking.pos.equals(pos) || breaking.level != level) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            BREAKING.remove(player);
            return;
        }
        long ticks = player.server.getTickCount() - breaking.startTick;
        float progress = state.getDestroyProgress(player, level, pos) * (ticks + 1);
        if (progress >= 0.7F) {
            BREAKING.remove(player);
            destroy(player, level, pos, request.sequence());
        } else if (!breaking.delayed) {
            // Como vanilla: se termina sola cuando el progreso llegue a 1 (ver onPlayerTick)
            breaking.delayed = true;
            breaking.delayedSince = player.server.getTickCount();
        }
    }

    /** Rompe por el camino normal (evento BreakEvent, herramienta, drops, estadisticas...). */
    private static void destroy(ServerPlayer player, ServerLevel level, BlockPos pos, int sequence) {
        player.gameMode.destroyAndAck(pos, sequence, "portal");
        if (TweaksConfig.isOn(TweaksConfig.PORTAL_INTERACT_DROPS_TO_PLAYER)) {
            for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1.5),
                    item -> item.tickCount == 0 && !item.isRemoved())) {
                ItemStack stack = entity.getItem();
                player.getInventory().add(stack);
                if (stack.isEmpty()) {
                    entity.discard();
                }
            }
        }
    }

    /** @return true si hay que animar el brazo */
    private static boolean use(ServerPlayer player, ServerLevel level, PortalInteractRequest request) {
        InteractionHand hand = request.hand();
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.isItemEnabled(level.enabledFeatures())) {
            return false;
        }
        BlockPos pos = request.target();
        BlockHitResult hit = new BlockHitResult(request.hit(), request.face(), pos, request.inside());
        if (!player.canInteractWithBlock(pos, 1.0) || pos.getY() >= level.getMaxBuildHeight()
                || !level.mayInteract(player, pos)) {
            return false;
        }
        player.resetLastActionTime();
        InteractionResult result = player.gameMode.useItemOn(player, level, stack, hand, hit);
        if (result.consumesAction()) {
            CriteriaTriggers.ANY_BLOCK_USE.trigger(player, pos, stack.copy());
        }
        return result.shouldSwing();
    }

    // ------------------------------------------------------------------ roturas largas

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || BREAKING.isEmpty()) {
            return;
        }
        Breaking breaking = BREAKING.get(player);
        if (breaking == null) {
            return;
        }
        long now = player.server.getTickCount();
        if (!player.isAlive() || player.serverLevel() != breaking.origin || now - breaking.startTick > BREAK_TIMEOUT
                || breaking.delayed && now - breaking.delayedSince > DELAYED_TIMEOUT
                || !TweaksConfig.isOn(TweaksConfig.PORTAL_INTERACT)) {
            BREAKING.remove(player);
            return;
        }
        if (!breaking.delayed || contextPlayer != null) {
            return;
        }
        BlockState state = breaking.level.getBlockState(breaking.pos);
        if (state.isAir()) {
            BREAKING.remove(player);
            return;
        }
        Context context = new Context(player);
        try {
            context.enter(breaking.level, breaking.position, breaking.yRot, breaking.xRot);
            float progress = state.getDestroyProgress(player, breaking.level, breaking.pos)
                    * (now - breaking.startTick + 1);
            if (progress >= 1.0F) {
                BREAKING.remove(player);
                destroy(player, breaking.level, breaking.pos, -1);
            }
        } finally {
            context.exit();
        }
    }

    // ------------------------------------------------------------------ cambio de contexto

    /** Mueve al jugador "al otro lado" durante una accion y lo devuelve siempre a donde estaba. */
    private static final class Context {
        private final ServerPlayer player;
        private final ServerLevel level;
        private final double x;
        private final double y;
        private final double z;
        private final float yRot;
        private final float xRot;
        private final AABB box;
        private boolean entered;

        private Context(ServerPlayer player) {
            this.player = player;
            this.level = player.serverLevel();
            this.x = player.getX();
            this.y = player.getY();
            this.z = player.getZ();
            this.yRot = player.getYRot();
            this.xRot = player.getXRot();
            this.box = player.getBoundingBox();
        }

        /**
         * setServerLevel cambia el nivel de la entidad y el del ServerPlayerGameMode a la vez. setPosRaw y
         * setBoundingBox no avisan al nivel (no mueven la entidad en sus secciones ni la rastrean).
         */
        private void enter(ServerLevel destination, Vec3 position, float newYRot, float newXRot) {
            contextPlayer = player;
            entered = true;
            player.setServerLevel(destination);
            player.setPosRaw(position.x, position.y, position.z);
            player.setBoundingBox(box.move(position.x - x, position.y - y, position.z - z));
            player.setYRot(newYRot);
            player.setXRot(newXRot);
        }

        private void exit() {
            if (!entered) {
                return;
            }
            try {
                player.setServerLevel(level);
                player.setPosRaw(x, y, z);
                player.setBoundingBox(box);
                player.setYRot(yRot);
                player.setXRot(xRot);
            } finally {
                contextPlayer = null;
            }
        }
    }
}
