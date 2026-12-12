package nadiendev.utilitiesextras.tweaks.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.logging.LogUtils;
import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.registry.WorldBlocks;
import nadiendev.utilitiesextras.tweaks.TweaksClientConfig;
import nadiendev.utilitiesextras.tweaks.portal.ModdedPortals;
import nadiendev.utilitiesextras.tweaks.portal.PortalDestinations;
import nadiendev.utilitiesextras.tweaks.portal.PortalViewData;
import nadiendev.utilitiesextras.tweaks.portal.PortalViewDelta;
import nadiendev.utilitiesextras.tweaks.portal.PortalViewExtras;
import nadiendev.utilitiesextras.tweaks.portal.PortalViewRequest;
import nadiendev.utilitiesextras.tweaks.portal.PortalViewStatus;
import net.minecraft.BlockUtil;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Ventana al otro lado de un portal. No renderiza la otra dimensión: dibuja en un búfer aparte una foto de
 * los bloques del destino enviada por el servidor y la muestra sobre la cara del portal.
 */
public final class PortalViewClient {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int SCAN_INTERVAL = 20;
    private static final int REQUEST_INTERVAL = 10;
    private static final int RETRY_TICKS = 40;
    /** Cada cuÃ¡nto se comprueba si cambiÃ³ algo; la respuesta es corta si no cambiÃ³. */
    private static final int REFRESH_TICKS = 100;
    /** Con entidades hay que refrescar mÃ¡s a menudo para que se muevan. */
    private static final int LIVE_REFRESH_TICKS = 20;
    private static final int CLOSED_RETRY_TICKS = 60;
    /** Mínimo entre dos reconstrucciones de malla por cambios en vivo. */
    private static final int REBUILD_TICKS = 4;
    /** Ticks que tarda en aparecer la vista la primera vez. */
    private static final float APPEAR_TICKS = 10.0F;
    /** Ancho del borde suave, en bloques. */
    private static final float EDGE_WIDTH = 0.16F;
    /** Medio grosor del portal (2/16) más un margen para no parpadear contra su cara. */
    private static final double FACE = 0.127;
    private static final ResourceLocation END_EFFECTS = ResourceLocation.withDefaultNamespace("the_end");

    private static final Map<BlockPos, Portal> PORTALS = new HashMap<>();
    private static ClientLevel level;
    private static ShaderInstance shader;
    private static RenderTarget target;
    private static int ticks;
    /** Se activa si algo falla al dibujar, para no repetir el fallo cada fotograma. */
    private static boolean broken;

    private static final class Portal {
        private final BlockPos key;
        /** Eje de un portal vertical, o null si es horizontal. */
        private final Direction.Axis axis;
        private final List<BlockPos> blocks;
        private final Vec3 base;
        private final AABB box;
        private final Map<Direction, PortalViewMesh> meshes = new HashMap<>();
        private PortalViewData data;
        /** Foto nueva a la espera de tener su malla lista: mientras tanto se sigue viendo la anterior. */
        private PortalViewData pending;
        private float time;
        private long shownSince = -1;
        private final PortalViewGhosts ghosts = new PortalViewGhosts();
        private Direction wanted;
        private int nextRequest;
        /** Cambios en vivo aplicados a los datos que la malla mostrada todavía no refleja. */
        private boolean dirty;
        private int lastRebuild;
        /** El servidor avisó de demasiados cambios: la próxima petición pide la foto entera. */
        private boolean forceFull;

        private Portal(ModdedPortals.Shape shape) {
            this.key = shape.key();
            this.axis = shape.axis();
            this.blocks = shape.blocks();
            this.base = shape.base();
            this.box = shape.box();
        }

        private void closeMeshes() {
            meshes.values().forEach(PortalViewMesh::close);
            meshes.clear();
        }
    }

    private PortalViewClient() {
    }

    public static void register(IEventBus modBus, IEventBus gameBus) {
        modBus.addListener(PortalViewClient::onShaders);
        gameBus.addListener(PortalViewClient::onTick);
        gameBus.addListener(PortalViewClient::onRender);
    }

    private static void onShaders(RegisterShadersEvent event) {
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    UtilitiesExtras.id("portal_view"), DefaultVertexFormat.POSITION_TEX), loaded -> shader = loaded);
        } catch (IOException exception) {
            // Sin shader solo se pierde la vista de portales
            LOGGER.error("No se pudo cargar el shader de la vista de portales", exception);
        }
    }

    private static boolean active() {
        return !broken && TweaksClientConfig.isOn(TweaksClientConfig.PORTAL_VIEW);
    }

    private static boolean shaderPackInUse() {
        ModList mods = ModList.get();
        return (mods.isLoaded("iris") || mods.isLoaded("oculus")) && IrisCompat.shaderPackInUse();
    }

    /** Las mallas se montan fuera del renderizado del nivel: asÃ­ Iris no les cambia el formato de vÃ©rtice. */
    private static void buildMeshes() {
        try {
            for (Portal portal : PORTALS.values()) {
                if (portal.pending != null) {
                    // La malla nueva se monta antes de soltar la vieja: la ventana no desaparece al refrescar
                    PortalViewMesh mesh = portal.wanted == null ? null : PortalViewMesh.build(portal.pending, portal.wanted);
                    portal.closeMeshes();
                    if (mesh != null) {
                        portal.meshes.put(portal.wanted, mesh);
                    }
                    portal.data = portal.pending;
                    portal.pending = null;
                    portal.dirty = false;
                    portal.lastRebuild = ticks;
                } else if (portal.data != null && portal.wanted != null && !portal.meshes.containsKey(portal.wanted)) {
                    portal.meshes.put(portal.wanted, PortalViewMesh.build(portal.data, portal.wanted));
                    portal.dirty = false;
                    portal.lastRebuild = ticks;
                } else if (portal.dirty && portal.data != null && portal.wanted != null
                        && ticks - portal.lastRebuild >= REBUILD_TICKS) {
                    // Cambios en vivo: se monta la malla nueva antes de soltar la vieja, sin hueco
                    portal.dirty = false;
                    portal.lastRebuild = ticks;
                    PortalViewMesh mesh = PortalViewMesh.build(portal.data, portal.wanted);
                    portal.closeMeshes();
                    portal.meshes.put(portal.wanted, mesh);
                }
            }
        } catch (RuntimeException exception) {
            fail(exception);
        }
    }

    private static void fail(RuntimeException exception) {
        broken = true;
        LOGGER.error("La vista de portales ha fallado y queda desactivada hasta reiniciar", exception);
    }

    private static boolean liveExtras() {
        return TweaksClientConfig.isOn(TweaksClientConfig.PORTAL_VIEW_ENTITIES);
    }

    /** Entidades y bloques con entidad usan el bÃºfer principal de Minecraft: no con grÃ¡ficos Fabulosos ni shaders. */
    private static boolean extrasAllowed() {
        return (liveExtras() || TweaksClientConfig.isOn(TweaksClientConfig.PORTAL_VIEW_BLOCK_ENTITIES))
                && !Minecraft.useShaderTransparency() && !shaderPackInUse();
    }

    private static int refreshTicks() {
        return liveExtras() && extrasAllowed() ? LIVE_REFRESH_TICKS : REFRESH_TICKS;
    }

    private static PortalViewData newest(Portal portal) {
        return portal.pending != null ? portal.pending : portal.data;
    }

    private static int extraFlags(Portal portal) {
        if (!extrasAllowed()) {
            return 0;
        }
        int flags = 0;
        if (liveExtras()) {
            flags |= PortalViewRequest.ENTITIES;
        }
        PortalViewData data = newest(portal);
        if (TweaksClientConfig.isOn(TweaksClientConfig.PORTAL_VIEW_BLOCK_ENTITIES)
                && (data == null || portal.ghosts.blocksHash() != data.hash())) {
            flags |= PortalViewRequest.BLOCK_ENTITIES;
        }
        return flags;
    }

    /** Cambios sueltos del destino: se aplican sobre la foto de ese portal y la malla se rehace en unos ticks. */
    public static void receive(PortalViewDelta delta) {
        Portal portal = PORTALS.get(delta.portal());
        if (portal == null || !TweaksClientConfig.isOn(TweaksClientConfig.PORTAL_VIEW_LIVE)) {
            return;
        }
        if (delta.resync()) {
            portal.forceFull = true;
            portal.nextRequest = ticks;
            return;
        }
        if (portal.pending != null) {
            portal.pending = portal.pending.applied(delta);
        } else if (portal.data != null) {
            portal.data = portal.data.applied(delta);
            portal.dirty = true;
        }
    }

    public static void receive(PortalViewData data) {
        Portal portal = PORTALS.get(data.portal());
        if (portal != null) {
            portal.forceFull = false;
            portal.time = data.time();
            portal.nextRequest = ticks + refreshTicks();
            if (portal.data == null) {
                portal.closeMeshes();
                portal.data = data;
                portal.pending = null;
            } else {
                portal.pending = data;
            }
        }
    }

    public static void receive(PortalViewStatus status) {
        Portal portal = PORTALS.get(status.portal());
        if (portal == null) {
            return;
        }
        if (status.state() == PortalViewStatus.UNCHANGED) {
            portal.time = status.time();
            portal.nextRequest = ticks + refreshTicks();
        } else {
            // Sin destino: se deja el portal normal y se vuelve a preguntar de vez en cuando
            portal.nextRequest = ticks + CLOSED_RETRY_TICKS;
            portal.closeMeshes();
            portal.data = null;
            portal.pending = null;
            portal.shownSince = -1;
            portal.ghosts.clear();
        }
    }

    public static void receive(PortalViewExtras extras) {
        Portal portal = PORTALS.get(extras.portal());
        PortalViewData data = portal == null ? null : newest(portal);
        if (portal == null || data == null || level == null || !extrasAllowed()) {
            return;
        }
        try {
            portal.ghosts.update(extras, data, level, ticks, liveExtras(),
                    TweaksClientConfig.isOn(TweaksClientConfig.PORTAL_VIEW_BLOCK_ENTITIES));
        } catch (RuntimeException exception) {
            LOGGER.warn("No se pudieron preparar las entidades de la vista de portales", exception);
            portal.ghosts.clear();
        }
    }

    private static void clear() {
        PORTALS.values().forEach(Portal::closeMeshes);
        PORTALS.clear();
        if (target != null) {
            target.destroyBuffers();
            target = null;
        }
    }

    private static void onTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != level || !active()) {
            level = minecraft.level;
            clear();
        }
        LocalPlayer player = minecraft.player;
        ClientPacketListener connection = minecraft.getConnection();
        if (level == null || player == null || connection == null || !active()
                || !connection.hasChannel(PortalViewRequest.TYPE)) {
            return;
        }
        ticks++;
        buildMeshes();
        PORTALS.values().forEach(portal -> portal.ghosts.tick(ticks));
        if (ticks % SCAN_INTERVAL == 0) {
            scan(player);
        }
        if (ticks % REQUEST_INTERVAL == 0) {
            PORTALS.values().stream()
                    .filter(portal -> ticks >= portal.nextRequest)
                    .min(Comparator.comparingDouble((Portal portal) -> portal.base.distanceToSqr(player.position())))
                    .ifPresent(portal -> {
                        portal.nextRequest = ticks + RETRY_TICKS;
                        PortalViewData known = newest(portal);
                        int flags = extraFlags(portal);
                        if (TweaksClientConfig.isOn(TweaksClientConfig.PORTAL_VIEW_LIVE)) {
                            flags |= PortalViewRequest.LIVE;
                        }
                        int hash = known == null || portal.forceFull ? 0 : known.hash();
                        PacketDistributor.sendToServer(new PortalViewRequest(portal.key, hash, flags));
                    });
        }
    }

    private static boolean visible(BlockState state) {
        return PortalDestinations.isBuiltIn(state)
                || TweaksClientConfig.isOn(TweaksClientConfig.PORTAL_VIEW_END_PORTALS) && state.is(Blocks.END_PORTAL)
                || TweaksClientConfig.isOn(TweaksClientConfig.PORTAL_VIEW_OTHER_MODS) && ModdedPortals.isModdedPortal(state);
    }

    private static Optional<ModdedPortals.Shape> shape(BlockPos pos, BlockState state) {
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
        return Optional.of(new ModdedPortals.Shape(blocks, axis,
                PortalDestinations.bottomCenter(rectangle, axis), box));
    }

    /** Busca los portales cercanos y se queda con los más próximos. */
    private static void scan(LocalPlayer player) {
        int range = TweaksClientConfig.PORTAL_VIEW_DISTANCE.get();
        BlockPos center = player.blockPosition();
        List<Portal> found = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int chunkX = (center.getX() - range) >> 4; chunkX <= (center.getX() + range) >> 4; chunkX++) {
            for (int chunkZ = (center.getZ() - range) >> 4; chunkZ <= (center.getZ() + range) >> 4; chunkZ++) {
                if (!level.hasChunk(chunkX, chunkZ)) {
                    continue;
                }
                LevelChunk chunk = level.getChunk(chunkX, chunkZ);
                for (int sectionY = (center.getY() - range) >> 4; sectionY <= (center.getY() + range) >> 4; sectionY++) {
                    int index = chunk.getSectionIndexFromSectionY(sectionY);
                    if (index < 0 || index >= chunk.getSectionsCount()) {
                        continue;
                    }
                    LevelChunkSection section = chunk.getSection(index);
                    if (!section.maybeHas(PortalViewClient::visible)) {
                        continue;
                    }
                    for (int i = 0; i < 4096; i++) {
                        BlockState state = section.getBlockState(i & 15, i >> 8, (i >> 4) & 15);
                        if (!visible(state)) {
                            continue;
                        }
                        pos.set((chunkX << 4) + (i & 15), (sectionY << 4) + (i >> 8), (chunkZ << 4) + ((i >> 4) & 15));
                        if (seen.contains(pos) || !pos.closerThan(center, range)) {
                            continue;
                        }
                        shape(pos.immutable(), state).ifPresent(shape -> {
                            seen.addAll(shape.blocks());
                            found.add(new Portal(shape));
                        });
                    }
                }
            }
        }
        found.sort(Comparator.comparingDouble((Portal portal) -> portal.base.distanceToSqr(player.position())));
        Map<BlockPos, Portal> kept = new HashMap<>();
        for (Portal portal : found.subList(0, Math.min(found.size(), TweaksClientConfig.PORTAL_VIEW_MAX.get()))) {
            Portal old = PORTALS.get(portal.key);
            if (old != null && old.axis == portal.axis && old.blocks.equals(portal.blocks)) {
                PORTALS.remove(portal.key);
                kept.put(portal.key, old);
            } else {
                kept.put(portal.key, portal);
            }
        }
        PORTALS.values().forEach(Portal::closeMeshes);
        PORTALS.clear();
        PORTALS.putAll(kept);
    }

    private static void onRender(RenderLevelStageEvent event) {
        if (PORTALS.isEmpty() || shader == null || !active() || Minecraft.getInstance().level != level) {
            return;
        }
        // Con un shaderpack se dibuja cuando Iris ya ha compuesto el mundo; si no, antes de que
        // los gráficos Fabulosos mezclen sus capas (y borren la profundidad)
        RenderLevelStageEvent.Stage stage = shaderPackInUse()
                ? RenderLevelStageEvent.Stage.AFTER_LEVEL
                : RenderLevelStageEvent.Stage.AFTER_PARTICLES;
        if (event.getStage() != stage) {
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float fogStart = RenderSystem.getShaderFogStart();
        float fogEnd = RenderSystem.getShaderFogEnd();
        FogShape fogShape = RenderSystem.getShaderFogShape();
        float[] fogColor = RenderSystem.getShaderFogColor().clone();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
        try {
            for (Portal portal : PORTALS.values()) {
                // El bloque puede haber desaparecido desde el último rastreo
                if (portal.data != null && visible(level.getBlockState(portal.key))
                        && event.getFrustum().isVisible(portal.box)) {
                    draw(portal, camera, partial, event.getModelViewMatrix(), event.getProjectionMatrix());
                }
            }
        } catch (RuntimeException exception) {
            fail(exception);
        } finally {
            RenderSystem.restoreProjectionMatrix();
            RenderSystem.setShaderFogStart(fogStart);
            RenderSystem.setShaderFogEnd(fogEnd);
            RenderSystem.setShaderFogShape(fogShape);
            RenderSystem.setShaderFogColor(fogColor[0], fogColor[1], fogColor[2], fogColor[3]);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
        }
    }

    /** Suaviza de 0 a 1 entre dos valores. */
    private static float smooth(float value, float from, float to) {
        float t = Mth.clamp((value - from) / (to - from), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private static void draw(Portal portal, Vec3 camera, float partial, Matrix4f modelView, Matrix4f projection) {
        PortalViewData data = portal.data;
        Direction viewerSide;
        Direction forward;
        int quarters;
        // Distancia de la cámara al plano del portal: al acercarse la vista se funde con el portal normal
        // en vez de cortarse de golpe, y así tampoco parpadea al atravesarlo
        float fade;
        if (portal.axis == null) {
            // Portal horizontal: solo desde arriba y sin giro
            double height = camera.y - portal.base.y;
            if (height < 0.05) {
                return;
            }
            viewerSide = Direction.UP;
            forward = Direction.DOWN;
            quarters = 0;
            fade = smooth((float) height, 0.15F, 0.6F);
        } else {
            Direction normal = portal.axis == Direction.Axis.X ? Direction.SOUTH : Direction.EAST;
            double offset = portal.axis == Direction.Axis.X ? camera.z - portal.base.z : camera.x - portal.base.x;
            viewerSide = offset > 0 ? normal : normal.getOpposite();
            Direction through = viewerSide.getOpposite();
            // Cuartos de vuelta horarios (como el yaw) del origen al destino
            quarters = data.axis() >= 0
                    ? ((data.axis() == 0) == (portal.axis == Direction.Axis.X) ? 0 : 1)
                    : Math.floorMod(data.facing() - through.get2DDataValue(), 4);
            forward = Direction.from2DDataValue(through.get2DDataValue() + quarters);
            fade = smooth((float) Math.abs(offset), 0.3F, 0.75F);
        }
        portal.wanted = forward;
        PortalViewMesh mesh = portal.meshes.get(forward);
        if (mesh == null) {
            return;
        }
        // Al borde del alcance la vista se desvanece en vez de aparecer de golpe
        float range = TweaksClientConfig.PORTAL_VIEW_DISTANCE.get();
        fade *= smooth((float) (range - camera.distanceTo(portal.base)), 0.0F, range * 0.25F);
        if (portal.shownSince < 0) {
            portal.shownSince = ticks;
        }
        // La primera vez entra poco a poco: no hay salto cuando llegan los datos
        fade *= smooth(ticks + partial - portal.shownSince, 0.0F, APPEAR_TICKS);
        if (fade < 0.02F) {
            return;
        }

        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        int scale = TweaksClientConfig.PORTAL_VIEW_RESOLUTION.get();
        int width = Math.max(1, main.width * scale / 100);
        int height = Math.max(1, main.height * scale / 100);
        if (target == null) {
            target = new TextureTarget(width, height, true, Minecraft.ON_OSX);
        } else if (target.width != width || target.height != height) {
            target.resize(width, height, Minecraft.ON_OSX);
        }

        Biome biome = level.registryAccess().registryOrThrow(Registries.BIOME)
                .get(ResourceKey.create(Registries.BIOME, data.biome()));
        int color = biome == null ? 0 : data.sky() ? biome.getSkyColor() : biome.getFogColor();
        // Como el cielo vanilla: se oscurece de noche; la niebla del End es casi negra
        float tint = data.sky()
                ? Mth.clamp(Mth.cos(portal.time * (float) (Math.PI * 2.0)) * 2.0F + 0.5F, 0.0F, 1.0F)
                : data.effects().equals(END_EFFECTS) ? 0.15F : 1.0F;
        float red = (color >> 16 & 255) / 255.0F * tint;
        float green = (color >> 8 & 255) / 255.0F * tint;
        float blue = (color & 255) / 255.0F * tint;
        RenderSystem.colorMask(true, true, true, true);
        RenderSystem.depthMask(true);
        target.setClearColor(red, green, blue, 1.0F);
        target.clear(Minecraft.ON_OSX);
        target.bindWrite(true);

        // La niebla se mide desde el origen de la malla (el destino): difumina los bordes de la foto
        RenderSystem.setShaderFogStart(PortalViewData.RADIUS * 0.6F);
        RenderSystem.setShaderFogEnd(PortalViewData.RADIUS);
        RenderSystem.setShaderFogShape(FogShape.CYLINDER);
        RenderSystem.setShaderFogColor(red, green, blue, 1.0F);
        BlockPos origin = BlockPos.containing(data.anchor());
        Matrix4f matrix = new Matrix4f(modelView)
                .translate((float) (portal.base.x - camera.x), (float) (portal.base.y - camera.y),
                        (float) (portal.base.z - camera.z))
                .translate(0.0F, portal.axis == null ? -PortalViewMesh.LIFT : 0.0F, 0.0F)
                // Deshace el giro origen -> destino
                .rotateY((float) (quarters * Math.PI / 2))
                .translate((float) (origin.getX() - data.anchor().x), (float) (origin.getY() - data.anchor().y),
                        (float) (origin.getZ() - data.anchor().z));
        for (RenderType type : RenderType.chunkBufferLayers()) {
            VertexBuffer buffer = mesh.layer(type);
            if (buffer == null) {
                continue;
            }
            type.setupRenderState();
            // Con gráficos Fabulosos algunas capas cambian de búfer al prepararse
            target.bindWrite(true);
            ShaderInstance terrain = RenderSystem.getShader();
            if (terrain != null) {
                if (terrain.CHUNK_OFFSET != null) {
                    terrain.CHUNK_OFFSET.set(0.0F, 0.0F, 0.0F);
                }
                buffer.bind();
                buffer.drawWithShader(matrix, projection, terrain);
                VertexBuffer.unbind();
            }
            type.clearRenderState();
        }

        if (extrasAllowed() && !portal.ghosts.isEmpty()) {
            target.bindWrite(true);
            try {
                // Un modelo ajeno que falle no debe llevarse por delante toda la vista
                portal.ghosts.render(data, matrix, origin, forward, ticks, partial);
            } catch (RuntimeException exception) {
                LOGGER.warn("Fallaron las entidades de la vista de portales; se desactivan en este portal", exception);
                portal.ghosts.clear();
            }
        }

        main.bindWrite(true);
        window(portal, camera, modelView, viewerSide, fade);
    }

    /** Color y fuerza del brillo del borde según el tipo de portal. */
    private static float[] glow(BlockState state) {
        if (state.is(Blocks.NETHER_PORTAL)) {
            return new float[] {0.62F, 0.25F, 0.95F, 0.7F};
        }
        if (state.is(Blocks.END_PORTAL) || state.is(WorldBlocks.END_FRAME_PORTAL.get())) {
            return new float[] {0.2F, 0.75F, 0.65F, 0.6F};
        }
        return new float[] {0.75F, 0.8F, 1.0F, 0.35F};
    }

    /** Cara de cada bloque del portal que mira a la cámara, rellena con el búfer del destino. */
    private static void window(Portal portal, Vec3 camera, Matrix4f modelView, Direction side, float fade) {
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.depthMask(true);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderTexture(0, target.getColorTextureId());
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, TweaksClientConfig.PORTAL_VIEW_OPACITY.get() / 100.0F * fade);

        boolean soft = TweaksClientConfig.isOn(TweaksClientConfig.PORTAL_VIEW_SOFT_EDGE);
        float[] glow = glow(level.getBlockState(portal.key));
        float width = (float) (portal.axis == Direction.Axis.Z ? portal.box.getZsize()
                : portal.box.getXsize());
        float depth = (float) (portal.axis == null ? portal.box.getZsize() : portal.box.getYsize());
        shader.safeGetUniform("PortalSize").set(width, depth);
        shader.safeGetUniform("EdgeParams").set(soft ? EDGE_WIDTH : 0.0F, soft ? glow[3] : 0.0F,
                (Util.getMillis() % 1_000_000L) / 1000.0F, 0.0F);
        shader.safeGetUniform("GlowColor").set(glow[0], glow[1], glow[2]);

        // Los vértices ya van en espacio de vista
        Matrix4fStack stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        stack.identity();
        RenderSystem.applyModelViewMatrix();
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        for (BlockPos pos : portal.blocks) {
            face(builder, modelView, camera, portal, pos, side);
        }
        BufferUploader.drawWithShader(builder.buildOrThrow());
        stack.popMatrix();
        RenderSystem.applyModelViewMatrix();

        RenderSystem.disableBlend();
        RenderSystem.enableCull();
    }

    private static void face(BufferBuilder builder, Matrix4f modelView, Vec3 camera, Portal portal, BlockPos pos,
            Direction side) {
        double x = pos.getX() - camera.x;
        double y = pos.getY() - camera.y;
        double z = pos.getZ() - camera.z;
        // Posición dentro del portal, en bloques, para el borde suave
        float u = (float) ((portal.axis == Direction.Axis.Z ? pos.getZ() - portal.box.minZ : pos.getX() - portal.box.minX));
        if (portal.axis == null) {
            float v = (float) (pos.getZ() - portal.box.minZ);
            double top = portal.base.y - camera.y + 0.006;
            corner(builder, modelView, x, top, z, u, v);
            corner(builder, modelView, x, top, z + 1, u, v + 1);
            corner(builder, modelView, x + 1, top, z + 1, u + 1, v + 1);
            corner(builder, modelView, x + 1, top, z, u + 1, v);
            return;
        }
        float v = (float) (pos.getY() - portal.box.minY);
        double depth = depth(pos, side);
        double halfX = portal.axis == Direction.Axis.X ? 0.5 : 0;
        double halfZ = portal.axis == Direction.Axis.Z ? 0.5 : 0;
        x += 0.5 + side.getStepX() * depth;
        z += 0.5 + side.getStepZ() * depth;
        corner(builder, modelView, x - halfX, y, z - halfZ, u, v);
        corner(builder, modelView, x + halfX, y, z + halfZ, u + 1, v);
        corner(builder, modelView, x + halfX, y + 1, z + halfZ, u + 1, v + 1);
        corner(builder, modelView, x - halfX, y + 1, z - halfZ, u, v + 1);
    }

    /** Distancia del centro del bloque a la cara visible del portal. */
    private static double depth(BlockPos pos, Direction side) {
        BlockState state = level.getBlockState(pos);
        if (PortalDestinations.isBuiltIn(state)) {
            return FACE;
        }
        VoxelShape shape = state.getShape(level, pos);
        if (shape.isEmpty()) {
            return FACE;
        }
        double edge = side.getAxisDirection() == Direction.AxisDirection.POSITIVE
                ? shape.max(side.getAxis()) - 0.5
                : 0.5 - shape.min(side.getAxis());
        return edge + 0.002;
    }

    private static void corner(BufferBuilder builder, Matrix4f modelView, double x, double y, double z, float u, float v) {
        Vector3f point = modelView.transformPosition(new Vector3f((float) x, (float) y, (float) z));
        builder.addVertex(point.x, point.y, point.z).setUv(u, v);
    }

    /** Estado actual de la foto de ese portal (con los cambios en vivo ya aplicados), si hay. */
    public static Optional<PortalViewData> dataFor(BlockPos portalKey) {
        Portal portal = PORTALS.get(portalKey);
        return portal == null ? Optional.empty() : Optional.ofNullable(newest(portal));
    }

    // ---- Interacción a través de la vista (PortalInteractionClient) ----

    /** La vista de portales está activa (config y sin fallos). */
    static boolean interactionAllowed() {
        return active() && level != null && Minecraft.getInstance().level == level;
    }

    /** Etapa en la que se dibuja la vista; lo que se dibuje encima de ella va en la misma. */
    static RenderLevelStageEvent.Stage drawStage() {
        return shaderPackInUse() ? RenderLevelStageEvent.Stage.AFTER_LEVEL : RenderLevelStageEvent.Stage.AFTER_PARTICLES;
    }

    /** Portales que se están dibujando ahora mismo, con la transformación usada en {@code draw}. */
    static List<View> views(Vec3 camera) {
        List<View> views = new ArrayList<>();
        if (!interactionAllowed()) {
            return views;
        }
        for (Portal portal : PORTALS.values()) {
            PortalViewData data = portal.data;
            if (data == null || portal.shownSince < 0 || !visible(level.getBlockState(portal.key))) {
                continue;
            }
            Direction viewerSide;
            Direction forward;
            int quarters;
            if (portal.axis == null) {
                if (camera.y - portal.base.y < 0.05) {
                    continue;
                }
                viewerSide = Direction.UP;
                forward = Direction.DOWN;
                quarters = 0;
            } else {
                Direction normal = portal.axis == Direction.Axis.X ? Direction.SOUTH : Direction.EAST;
                double offset = portal.axis == Direction.Axis.X ? camera.z - portal.base.z : camera.x - portal.base.x;
                viewerSide = offset > 0 ? normal : normal.getOpposite();
                Direction through = viewerSide.getOpposite();
                quarters = data.axis() >= 0
                        ? ((data.axis() == 0) == (portal.axis == Direction.Axis.X) ? 0 : 1)
                        : Math.floorMod(data.facing() - through.get2DDataValue(), 4);
                forward = Direction.from2DDataValue(through.get2DDataValue() + quarters);
            }
            if (portal.meshes.get(forward) == null) {
                continue;
            }
            views.add(new View(portal.key, data, portal.axis, portal.base, portal.blocks, viewerSide, forward, quarters));
        }
        return views;
    }

    /**
     * Un portal dibujado y el paso entre el mundo de origen y la foto del destino. Es la misma transformación
     * de {@code draw}: mundo = base + (0, -LIFT si es horizontal, 0) + giro(quarters) * (destino - anchor).
     */
    static final class View {
        final BlockPos key;
        final PortalViewData data;
        /** Eje de un portal vertical, o null si es horizontal. */
        final Direction.Axis axis;
        final Vec3 base;
        final List<BlockPos> blocks;
        final Direction viewerSide;
        final Direction forward;
        final int quarters;

        private View(BlockPos key, PortalViewData data, Direction.Axis axis, Vec3 base, List<BlockPos> blocks,
                Direction viewerSide, Direction forward, int quarters) {
            this.key = key;
            this.data = data;
            this.axis = axis;
            this.base = base;
            this.blocks = blocks;
            this.viewerSide = viewerSide;
            this.forward = forward;
            this.quarters = quarters;
        }

        private double lift() {
            return axis == null ? PortalViewMesh.LIFT : 0.0;
        }

        /** Giro del destino al origen (rotateY de JOML): (x, z) -> (z, -x). */
        private Vec3 toWorldRotation(Vec3 v) {
            double x = v.x;
            double z = v.z;
            for (int i = 0; i < quarters; i++) {
                double next = z;
                z = -x;
                x = next;
            }
            return new Vec3(x, v.y, z);
        }

        /** Giro del origen al destino: (x, z) -> (-z, x). */
        Vec3 toDestinationRotation(Vec3 v) {
            double x = v.x;
            double z = v.z;
            for (int i = 0; i < quarters; i++) {
                double next = -z;
                z = x;
                x = next;
            }
            return new Vec3(x, v.y, z);
        }

        Vec3 toDestination(Vec3 world) {
            Vec3 rotated = toDestinationRotation(new Vec3(world.x - base.x, world.y - base.y + lift(), world.z - base.z));
            return data.anchor().add(rotated);
        }

        Vec3 toWorld(Vec3 destination) {
            Vec3 rotated = toWorldRotation(destination.subtract(data.anchor()));
            return new Vec3(base.x + rotated.x, base.y - lift() + rotated.y, base.z + rotated.z);
        }

        Direction toDestinationDirection(Direction direction) {
            Direction result = direction;
            if (direction.getAxis().isHorizontal()) {
                for (int i = 0; i < quarters; i++) {
                    result = result.getClockWise();
                }
            }
            return result;
        }

        /** Distancia a lo largo del rayo hasta la cara visible del portal, o NaN si no la cruza. */
        double faceDistance(Vec3 eye, Vec3 dir) {
            double best = Double.NaN;
            for (BlockPos pos : blocks) {
                double t;
                if (axis == null) {
                    if (dir.y >= -1.0E-6) {
                        continue;
                    }
                    t = (base.y + 0.006 - eye.y) / dir.y;
                    if (t < 0) {
                        continue;
                    }
                    double x = eye.x + dir.x * t;
                    double z = eye.z + dir.z * t;
                    if (x < pos.getX() || x > pos.getX() + 1 || z < pos.getZ() || z > pos.getZ() + 1) {
                        continue;
                    }
                } else {
                    double depth = depth(pos, viewerSide);
                    boolean alongX = viewerSide.getAxis() == Direction.Axis.X;
                    double step = alongX ? viewerSide.getStepX() : viewerSide.getStepZ();
                    double component = alongX ? dir.x : dir.z;
                    if (component * step >= -1.0E-6) {
                        continue;
                    }
                    double plane = (alongX ? pos.getX() : pos.getZ()) + 0.5 + step * depth;
                    t = (plane - (alongX ? eye.x : eye.z)) / component;
                    if (t < 0) {
                        continue;
                    }
                    double across = alongX ? eye.z + dir.z * t : eye.x + dir.x * t;
                    double acrossMin = alongX ? pos.getZ() : pos.getX();
                    double y = eye.y + dir.y * t;
                    if (across < acrossMin || across > acrossMin + 1 || y < pos.getY() || y > pos.getY() + 1) {
                        continue;
                    }
                }
                if (Double.isNaN(best) || t < best) {
                    best = t;
                }
            }
            return best;
        }
    }
}
