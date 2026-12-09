package nadiendev.utilitiesextras.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.registry.WorldBlockEntities;
import nadiendev.utilitiesextras.world.portal.EndFramePortalBlock;
import nadiendev.utilitiesextras.world.portal.EndFramePortalBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = UtilitiesExtras.MOD_ID, value = Dist.CLIENT)
public class EndFramePortalRenderer implements BlockEntityRenderer<EndFramePortalBlockEntity> {

    private static final float NEAR = 0.375F;
    private static final float FAR = 0.625F;

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(WorldBlockEntities.END_FRAME_PORTAL.get(), context -> new EndFramePortalRenderer());
    }

    @Override
    public void render(EndFramePortalBlockEntity portal, float partialTick, PoseStack poseStack,
            MultiBufferSource buffers, int light, int overlay) {
        Matrix4f pose = poseStack.last().pose();
        VertexConsumer buffer = buffers.getBuffer(RenderType.endPortal());
        if (portal.getBlockState().getValue(EndFramePortalBlock.AXIS) == Direction.Axis.X) {
            quad(buffer, pose, 0, 0, FAR, 1, 0, FAR, 1, 1, FAR, 0, 1, FAR);
            quad(buffer, pose, 0, 1, NEAR, 1, 1, NEAR, 1, 0, NEAR, 0, 0, NEAR);
        } else {
            quad(buffer, pose, FAR, 1, 0, FAR, 1, 1, FAR, 0, 1, FAR, 0, 0);
            quad(buffer, pose, NEAR, 0, 0, NEAR, 0, 1, NEAR, 1, 1, NEAR, 1, 0);
        }
    }

    private static void quad(VertexConsumer buffer, Matrix4f pose,
            float x1, float y1, float z1, float x2, float y2, float z2,
            float x3, float y3, float z3, float x4, float y4, float z4) {
        buffer.addVertex(pose, x1, y1, z1);
        buffer.addVertex(pose, x2, y2, z2);
        buffer.addVertex(pose, x3, y3, z3);
        buffer.addVertex(pose, x4, y4, z4);
    }
}
