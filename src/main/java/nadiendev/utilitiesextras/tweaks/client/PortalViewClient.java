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
import nadiendev.utilitiesextras.tweaks.TweaksClientConfig;
import nadiendev.utilitiesextras.tweaks.portal.ModdedPortals;
import nadiendev.utilitiesextras.tweaks.portal.PortalDestinations;
import nadiendev.utilitiesextras.tweaks.portal.PortalViewData;
import nadiendev.utilitiesextras.tweaks.portal.PortalViewRequest;
import net.minecraft.BlockUtil;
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
    private static final int REFRESH_TICKS = 200;
    /** Medio grosor del portal (2/16) más un margen para no parpadear contra su cara. */
    private static final double FACE = 0.127;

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
        private Direction wanted;
        private int nextRequest;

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
                    UtilitiesExtras.id("portal_view"), DefaultVertexFormat.POSITION), loaded -> shader = loaded);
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

    /** Las mallas se montan fuera del renderizado del nivel: así Iris no les cambia el formato de vértice. */
    private static void buildMeshes() {
        try {
            for (Portal portal : PORTALS.values()) {
                if (portal.data != null && portal.wanted != null && !portal.meshes.containsKey(portal.wanted)) {
                    portal.meshes.put(portal.wanted, PortalViewMesh.build(portal.data, portal.wanted));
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

    public static void receive(PortalViewData data) {
        Portal portal = PORTALS.get(data.portal());
        if (portal != null) {
            portal.closeMeshes();
            portal.data = data;
            portal.nextRequest = ticks + REFRESH_TICKS;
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
        if (ticks % SCAN_INTERVAL == 0) {
            scan(player);
        }
        if (ticks % REQUEST_INTERVAL == 0) {
            PORTALS.values().stream()
                    .filter(portal -> ticks >= portal.nextRequest)
                    .min(Comparator.comparingDouble((Portal portal) -> portal.base.distanceToSqr(player.position())))
                    .ifPresent(portal -> {
                        portal.nextRequest = ticks + RETRY_TICKS;
                        PacketDistributor.sendToServer(new PortalViewRequest(portal.key));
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
                    draw(portal, camera, event.getModelViewMatrix(), event.getProjectionMatrix());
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

    private static void draw(Portal portal, Vec3 camera, Matrix4f modelView, Matrix4f projection) {
        PortalViewData data = portal.data;
        Direction viewerSide;
        Direction forward;
        int quarters;
        if (portal.axis == null) {
            // Portal horizontal: solo desde arriba y sin giro
            if (camera.y - portal.base.y < 0.05) {
                return;
            }
            viewerSide = Direction.UP;
            forward = Direction.DOWN;
            quarters = 0;
        } else {
            Direction normal = portal.axis == Direction.Axis.X ? Direction.SOUTH : Direction.EAST;
            double offset = portal.axis == Direction.Axis.X ? camera.z - portal.base.z : camera.x - portal.base.x;
            if (Math.abs(offset) < 0.3) {
                return;
            }
            viewerSide = offset > 0 ? normal : normal.getOpposite();
            Direction through = viewerSide.getOpposite();
            // Cuartos de vuelta horarios (como el yaw) del origen al destino
            quarters = data.axis() >= 0
                    ? ((data.axis() == 0) == (portal.axis == Direction.Axis.X) ? 0 : 1)
                    : Math.floorMod(data.facing() - through.get2DDataValue(), 4);
            forward = Direction.from2DDataValue(through.get2DDataValue() + quarters);
        }
        portal.wanted = forward;
        PortalViewMesh mesh = portal.meshes.get(forward);
        if (mesh == null) {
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
        float red = (color >> 16 & 255) / 255.0F;
        float green = (color >> 8 & 255) / 255.0F;
        float blue = (color & 255) / 255.0F;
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

        main.bindWrite(true);
        window(portal, camera, modelView, viewerSide);
    }

    /** Cara de cada bloque del portal que mira a la cámara, rellena con el búfer del destino. */
    private static void window(Portal portal, Vec3 camera, Matrix4f modelView, Direction side) {
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.depthMask(true);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderTexture(0, target.getColorTextureId());
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, TweaksClientConfig.PORTAL_VIEW_OPACITY.get() / 100.0F);

        // Los vértices ya van en espacio de vista
        Matrix4fStack stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        stack.identity();
        RenderSystem.applyModelViewMatrix();
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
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
        if (portal.axis == null) {
            double top = portal.base.y - camera.y + 0.006;
            corner(builder, modelView, x, top, z);
            corner(builder, modelView, x, top, z + 1);
            corner(builder, modelView, x + 1, top, z + 1);
            corner(builder, modelView, x + 1, top, z);
            return;
        }
        double depth = depth(pos, side);
        double halfX = portal.axis == Direction.Axis.X ? 0.5 : 0;
        double halfZ = portal.axis == Direction.Axis.Z ? 0.5 : 0;
        x += 0.5 + side.getStepX() * depth;
        z += 0.5 + side.getStepZ() * depth;
        corner(builder, modelView, x - halfX, y, z - halfZ);
        corner(builder, modelView, x + halfX, y, z + halfZ);
        corner(builder, modelView, x + halfX, y + 1, z + halfZ);
        corner(builder, modelView, x - halfX, y + 1, z - halfZ);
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

    private static void corner(BufferBuilder builder, Matrix4f modelView, double x, double y, double z) {
        Vector3f point = modelView.transformPosition(new Vector3f((float) x, (float) y, (float) z));
        builder.addVertex(point.x, point.y, point.z);
    }
}
