package nadiendev.utilitiesextras.tweaks.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import nadiendev.utilitiesextras.tweaks.portal.PortalViewData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.HashMap;
import java.util.Map;

/** Malla de la mitad de la foto que queda detrás del portal, relativa al bloque del punto de llegada. */
final class PortalViewMesh {

    /** Altura sobre el punto de llegada que ocupa la superficie de un portal horizontal. */
    static final int LIFT = 12;

    private final Map<RenderType, VertexBuffer> layers = new HashMap<>();

    VertexBuffer layer(RenderType type) {
        return layers.get(type);
    }

    void close() {
        layers.values().forEach(VertexBuffer::close);
        layers.clear();
    }

    static PortalViewMesh build(PortalViewData data, Direction forward) {
        BlockRenderDispatcher renderer = Minecraft.getInstance().getBlockRenderer();
        Snapshot snapshot = new Snapshot(data, forward);
        BlockPos origin = BlockPos.containing(data.anchor());
        RandomSource random = RandomSource.create();
        PoseStack pose = new PoseStack();
        Map<RenderType, ByteBufferBuilder> memory = new HashMap<>();
        Map<RenderType, BufferBuilder> builders = new HashMap<>();
        PortalViewMesh mesh = new PortalViewMesh();
        try {
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            for (int y = 0; y < PortalViewData.SIZE_Y; y++) {
                for (int z = 0; z < PortalViewData.SIZE_Z; z++) {
                    for (int x = 0; x < PortalViewData.SIZE_X; x++) {
                        pos.setWithOffset(snapshot.min, x, y, z);
                        BlockState state = snapshot.getBlockState(pos);
                        if (state.isAir()) {
                            continue;
                        }
                        // Un modelo de otro mod puede esperar datos que la foto no tiene: se omite ese bloque
                        try {
                            FluidState fluid = state.getFluidState();
                            if (!fluid.isEmpty()) {
                                RenderType type = ItemBlockRenderTypes.getRenderLayer(fluid);
                                // El renderizador de fluidos escribe en coordenadas de sección
                                renderer.renderLiquid(pos, snapshot, new Offset(builder(type, memory, builders),
                                        (pos.getX() & ~15) - origin.getX(), (pos.getY() & ~15) - origin.getY(),
                                        (pos.getZ() & ~15) - origin.getZ()), state, fluid);
                            }
                            if (state.getRenderShape() == RenderShape.MODEL) {
                                BakedModel model = renderer.getBlockModel(state);
                                random.setSeed(state.getSeed(pos));
                                for (RenderType type : model.getRenderTypes(state, random, ModelData.EMPTY)) {
                                    pose.pushPose();
                                    pose.translate(pos.getX() - origin.getX(), pos.getY() - origin.getY(),
                                            pos.getZ() - origin.getZ());
                                    renderer.renderBatched(state, pos, snapshot, pose, builder(type, memory, builders),
                                            true, random, ModelData.EMPTY, type);
                                    pose.popPose();
                                }
                            }
                        } catch (RuntimeException exception) {
                            while (!pose.clear()) {
                                pose.popPose();
                            }
                        }
                    }
                }
            }
            builders.forEach((type, builder) -> {
                MeshData built = builder.build();
                if (built != null) {
                    if (type == RenderType.translucent()) {
                        // Los translúcidos se ordenan desde donde se mira: el punto de llegada, a la altura de los ojos
                        try {
                            built.sortQuads(memory.get(type), VertexSorting.byDistance(
                                    (float) (data.anchor().x - origin.getX()), (float) (data.anchor().y - origin.getY()) + 1.6F,
                                    (float) (data.anchor().z - origin.getZ())));
                        } catch (RuntimeException exception) {
                            // Sin ordenar se ve peor, pero se ve
                        }
                    }
                    VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
                    buffer.bind();
                    buffer.upload(built);
                    VertexBuffer.unbind();
                    mesh.layers.put(type, buffer);
                }
            });
        } finally {
            memory.values().forEach(ByteBufferBuilder::close);
        }
        return mesh;
    }

    private static BufferBuilder builder(RenderType type, Map<RenderType, ByteBufferBuilder> memory,
            Map<RenderType, BufferBuilder> builders) {
        return builders.computeIfAbsent(type, key -> new BufferBuilder(
                memory.computeIfAbsent(key, other -> new ByteBufferBuilder(1 << 16)),
                VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK));
    }

    private record Offset(VertexConsumer target, float x, float y, float z) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float px, float py, float pz) {
            target.addVertex(px + x, py + y, pz + z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            target.setColor(red, green, blue, alpha);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            target.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            target.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            target.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float nx, float ny, float nz) {
            target.setNormal(nx, ny, nz);
            return this;
        }
    }

    /** Mundo de solo lectura con la foto; lo que está delante del portal cuenta como aire. */
    private static final class Snapshot implements BlockAndTintGetter {
        private final PortalViewData data;
        private final Direction forward;
        private final BlockPos min;
        private final BlockState[] palette;
        private final Biome biome;

        private Snapshot(PortalViewData data, Direction forward) {
            this.data = data;
            this.forward = forward;
            this.min = PortalViewData.minCorner(data.anchor());
            this.palette = new BlockState[data.palette().length];
            for (int i = 0; i < palette.length; i++) {
                palette[i] = Block.stateById(data.palette()[i]);
            }
            this.biome = Minecraft.getInstance().level.registryAccess().registryOrThrow(Registries.BIOME)
                    .get(ResourceKey.create(Registries.BIOME, data.biome()));
        }

        private int index(BlockPos pos) {
            int x = pos.getX() - min.getX();
            int y = pos.getY() - min.getY();
            int z = pos.getZ() - min.getZ();
            if (x < 0 || y < 0 || z < 0 || x >= PortalViewData.SIZE_X || y >= PortalViewData.SIZE_Y
                    || z >= PortalViewData.SIZE_Z) {
                return -1;
            }
            return (y * PortalViewData.SIZE_Z + z) * PortalViewData.SIZE_X + x;
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            int index = index(pos);
            double ahead = (pos.getX() + 0.5 - data.anchor().x) * forward.getStepX()
                    + (pos.getZ() + 0.5 - data.anchor().z) * forward.getStepZ();
            // Portal horizontal (DOWN): se mira desde arriba, sobra lo que queda por encima de la ventana
            boolean cut = forward == Direction.DOWN
                    ? pos.getY() >= BlockPos.containing(data.anchor()).getY() + LIFT
                    : ahead <= 0.6;
            if (index < 0 || cut) {
                return Blocks.AIR.defaultBlockState();
            }
            int entry = data.blocks()[index];
            return entry >= 0 && entry < palette.length ? palette[entry] : Blocks.AIR.defaultBlockState();
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }

        @Override
        public BlockEntity getBlockEntity(BlockPos pos) {
            return null;
        }

        @Override
        public int getBrightness(LightLayer layer, BlockPos pos) {
            int index = index(pos);
            return layer == LightLayer.BLOCK && index >= 0 ? data.light()[index] : 0;
        }

        @Override
        public int getRawBrightness(BlockPos pos, int amount) {
            return getBrightness(LightLayer.BLOCK, pos);
        }

        @Override
        public float getShade(Direction direction, boolean shade) {
            if (!shade) {
                return 1.0F;
            }
            return switch (direction) {
                case DOWN -> 0.5F;
                case UP -> 1.0F;
                case NORTH, SOUTH -> 0.8F;
                case WEST, EAST -> 0.6F;
            };
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return Minecraft.getInstance().level.getLightEngine();
        }

        @Override
        public int getBlockTint(BlockPos pos, ColorResolver resolver) {
            return biome == null ? -1 : resolver.getColor(biome, pos.getX(), pos.getZ());
        }

        @Override
        public int getHeight() {
            return PortalViewData.SIZE_Y;
        }

        @Override
        public int getMinBuildHeight() {
            return min.getY();
        }
    }
}
