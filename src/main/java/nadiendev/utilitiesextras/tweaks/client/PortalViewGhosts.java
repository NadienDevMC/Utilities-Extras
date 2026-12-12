package nadiendev.utilitiesextras.tweaks.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import nadiendev.utilitiesextras.tweaks.portal.PortalViewData;
import nadiendev.utilitiesextras.tweaks.portal.PortalViewExtras;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Entidades y bloques con entidad del destino de un portal. Son copias que nunca se añaden al nivel: se crean desde
 * los datos que manda el servidor y solo se pintan dentro de la ventana. Todo lo que falle se descarta para siempre.
 */
final class PortalViewGhosts {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<EntityType<?>> BAD_ENTITIES = new HashSet<>();
    private static final Set<BlockEntityType<?>> BAD_BLOCKS = new HashSet<>();
    /** Un solo búfer propio, sin tipos fijos: así no se mezcla con lo que el juego tenga pendiente. */
    private static MultiBufferSource.BufferSource buffers;

    private static final class Live {
        private final Entity entity;
        private Vec3 from;
        private Vec3 to;
        private float yawFrom;
        private float yawTo;
        private float pitch;
        private float head;
        private long start;
        private int interval = 20;
        private Vec3 last;

        private Live(Entity entity, Vec3 pos, float yaw) {
            this.entity = entity;
            this.from = pos;
            this.to = pos;
            this.last = pos;
            this.yawFrom = yaw;
            this.yawTo = yaw;
        }

        private double progress(long tick, float partial) {
            return Mth.clamp((tick + partial - start) / interval, 0.0F, 1.0F);
        }

        private Vec3 position(long tick, float partial) {
            return from.lerp(to, progress(tick, partial));
        }

        private float yaw(long tick, float partial) {
            return Mth.rotLerp((float) progress(tick, partial), yawFrom, yawTo);
        }
    }

    private final Map<Integer, Live> entities = new HashMap<>();
    private final List<BlockEntity> blocks = new ArrayList<>();
    /** Huella de la foto a la que pertenecen los bloques que se tienen; 0 si no hay ninguno. */
    private int blocksHash;

    int blocksHash() {
        return blocksHash;
    }

    void clear() {
        entities.clear();
        blocks.clear();
        blocksHash = 0;
    }

    void update(PortalViewExtras extras, PortalViewData data, ClientLevel level, long tick, boolean wantEntities,
            boolean wantBlocks) {
        if (wantEntities) {
            updateEntities(extras, level, tick);
        } else {
            entities.clear();
        }
        if (wantBlocks && extras.hasBlocks() && extras.dataHash() == data.hash()) {
            updateBlocks(extras, data, level);
        }
    }

    private void updateEntities(PortalViewExtras extras, ClientLevel level, long tick) {
        Set<Integer> present = new HashSet<>();
        for (PortalViewExtras.Ghost ghost : extras.entities()) {
            present.add(ghost.id());
            Live live = entities.get(ghost.id());
            if (live == null) {
                live = create(ghost, level);
                if (live == null) {
                    continue;
                }
                live.start = tick;
                entities.put(ghost.id(), live);
            } else {
                live.interval = Mth.clamp((int) (tick - live.start), 8, 40);
                live.from = live.position(tick, 0.0F);
                live.yawFrom = live.yaw(tick, 0.0F);
                live.to = ghost.pos();
                live.yawTo = ghost.yaw();
                live.start = tick;
            }
            live.pitch = ghost.pitch();
            live.head = ghost.head();
        }
        entities.keySet().retainAll(present);
    }

    private static Live create(PortalViewExtras.Ghost ghost, ClientLevel level) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.byId(ghost.type());
        if (BAD_ENTITIES.contains(type)) {
            return null;
        }
        try {
            Entity entity = type.create(level);
            if (entity == null) {
                BAD_ENTITIES.add(type);
                return null;
            }
            entity.load(ghost.tag());
            if (entity instanceof LivingEntity living && living.isDeadOrDying()) {
                return null;
            }
            entity.setPos(ghost.pos());
            entity.setYRot(ghost.yaw());
            entity.setXRot(ghost.pitch());
            entity.yRotO = ghost.yaw();
            entity.xRotO = ghost.pitch();
            return new Live(entity, ghost.pos(), ghost.yaw());
        } catch (RuntimeException exception) {
            BAD_ENTITIES.add(type);
            LOGGER.warn("No se puede dibujar {} en la vista de portales", BuiltInRegistries.ENTITY_TYPE.getKey(type),
                    exception);
            return null;
        }
    }

    private void updateBlocks(PortalViewExtras extras, PortalViewData data, ClientLevel level) {
        blocks.clear();
        blocksHash = data.hash();
        for (PortalViewExtras.BlockGhost ghost : extras.blocks()) {
            BlockEntityType<?> type = BuiltInRegistries.BLOCK_ENTITY_TYPE.byId(ghost.type());
            if (BAD_BLOCKS.contains(type)) {
                continue;
            }
            int index = data.index(ghost.pos());
            if (index < 0) {
                continue;
            }
            try {
                BlockState state = Block.stateById(data.palette()[data.blocks()[index]]);
                BlockEntity entity = type.create(ghost.pos(), state);
                if (entity == null) {
                    continue;
                }
                entity.setLevel(level);
                entity.handleUpdateTag(ghost.tag(), level.registryAccess());
                blocks.add(entity);
            } catch (RuntimeException exception) {
                BAD_BLOCKS.add(type);
                LOGGER.warn("No se puede dibujar {} en la vista de portales", BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type),
                        exception);
            }
        }
    }

    /** Un tick: anima las entidades (paso de las patas, edad) a partir de lo que se han movido. */
    void tick(long tick) {
        for (Live live : entities.values()) {
            Vec3 now = live.position(tick, 0.0F);
            Entity entity = live.entity;
            entity.tickCount++;
            if (entity instanceof LivingEntity living) {
                double dx = now.x - live.last.x;
                double dz = now.z - live.last.z;
                living.walkAnimation.update(Math.min(4.0F * (float) Math.sqrt(dx * dx + dz * dz), 1.0F), 0.4F);
            }
            live.last = now;
        }
    }

    boolean isEmpty() {
        return entities.isEmpty() && blocks.isEmpty();
    }

    /**
     * Pinta lo que queda delante del plano del portal.
     *
     * @param matrix  vista del mundo real con el giro y el desplazamiento del portal, relativa a {@code origin}
     * @param origin  bloque del destino al que está anclada la malla
     * @param forward hacia dónde se mira en el destino
     */
    void render(PortalViewData data, Matrix4f matrix, BlockPos origin, Direction forward, long tick, float partial) {
        if (isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Matrix4fStack stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        stack.set(matrix);
        RenderSystem.applyModelViewMatrix();
        float fogStart = RenderSystem.getShaderFogStart();
        float fogEnd = RenderSystem.getShaderFogEnd();
        RenderSystem.setShaderFogStart(1.0E6F);
        RenderSystem.setShaderFogEnd(2.0E6F);
        MultiBufferSource.BufferSource source = buffers();
        PoseStack pose = new PoseStack();
        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();
        BlockEntityRenderDispatcher blockDispatcher = minecraft.getBlockEntityRenderDispatcher();
        try {
            for (BlockEntity entity : blocks) {
                BlockPos pos = entity.getBlockPos();
                if (!inFront(data, forward, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.6, origin)) {
                    continue;
                }
                try {
                    pose.pushPose();
                    pose.translate(pos.getX() - origin.getX(), pos.getY() - origin.getY(), pos.getZ() - origin.getZ());
                    renderBlock(blockDispatcher, entity, partial, pose, source, light(data, pos));
                    pose.popPose();
                } catch (RuntimeException exception) {
                    BAD_BLOCKS.add(entity.getType());
                    resetPose(pose);
                    LOGGER.warn("Falló el dibujo de {} en la vista de portales", entity.getType(), exception);
                }
            }
            dispatcher.setRenderShadow(false);
            for (Live live : entities.values()) {
                Vec3 pos = live.position(tick, partial);
                if (!inFront(data, forward, pos.x, pos.y, pos.z, 0.3, origin)) {
                    continue;
                }
                Entity entity = live.entity;
                float yaw = live.yaw(tick, partial);
                entity.setYRot(yaw);
                entity.yRotO = yaw;
                entity.setXRot(live.pitch);
                entity.xRotO = live.pitch;
                if (entity instanceof LivingEntity living) {
                    living.yBodyRot = yaw;
                    living.yBodyRotO = yaw;
                    living.yHeadRot = live.head;
                    living.yHeadRotO = live.head;
                }
                try {
                    dispatcher.render(entity, pos.x - origin.getX(), pos.y - origin.getY(), pos.z - origin.getZ(), yaw,
                            partial, pose, source, light(data, BlockPos.containing(pos)));
                } catch (RuntimeException exception) {
                    BAD_ENTITIES.add(entity.getType());
                    resetPose(pose);
                    LOGGER.warn("Falló el dibujo de {} en la vista de portales", entity.getType(), exception);
                }
            }
            source.endBatch();
        } finally {
            dispatcher.setRenderShadow(true);
            RenderSystem.setShaderFogStart(fogStart);
            RenderSystem.setShaderFogEnd(fogEnd);
            stack.popMatrix();
            RenderSystem.applyModelViewMatrix();
        }
    }

    private static void resetPose(PoseStack pose) {
        while (!pose.clear()) {
            pose.popPose();
        }
    }

    private static <T extends BlockEntity> void renderBlock(BlockEntityRenderDispatcher dispatcher, T entity,
            float partial, PoseStack pose, MultiBufferSource source, int light) {
        BlockEntityRenderer<T> renderer = dispatcher.getRenderer(entity);
        if (renderer != null) {
            renderer.render(entity, partial, pose, source, light, OverlayTexture.NO_OVERLAY);
        }
    }

    private static int light(PortalViewData data, BlockPos pos) {
        int index = data.index(pos);
        return LightTexture.pack(index < 0 ? 4 : data.light()[index], 0);
    }

    /** Lo que queda detrás del plano del portal en el destino no se dibuja: ahí está la pared del portal de salida. */
    private static boolean inFront(PortalViewData data, Direction forward, double x, double y, double z, double margin,
            BlockPos origin) {
        if (forward == Direction.DOWN) {
            return y < origin.getY() + PortalViewMesh.LIFT;
        }
        return (x - data.anchor().x) * forward.getStepX() + (z - data.anchor().z) * forward.getStepZ() > margin;
    }

    private static MultiBufferSource.BufferSource buffers() {
        if (buffers == null) {
            buffers = MultiBufferSource.immediate(new ByteBufferBuilder(1 << 18));
        }
        return buffers;
    }
}
