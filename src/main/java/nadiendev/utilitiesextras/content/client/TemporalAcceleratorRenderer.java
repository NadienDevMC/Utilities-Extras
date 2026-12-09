package nadiendev.utilitiesextras.content.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import nadiendev.utilitiesextras.content.entity.TemporalAcceleratorEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Quaternionf;

/**
 * Escribe el multiplicador en las seis caras del bloque acelerado.
 * Adaptado de Time In A Bottle (MIT), ver META-INF/LICENSE-time-in-a-bottle.txt.
 */
public class TemporalAcceleratorRenderer extends EntityRenderer<TemporalAcceleratorEntity> {

    public TemporalAcceleratorRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(TemporalAcceleratorEntity entity, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        String text = "x" + 2 * entity.rate();
        // Media anchura del texto en bloques, para centrarlo en la cara.
        float half = getFont().width(text) * 0.01F;
        face(pose, buffers, text, -half, 0.064F, 0.51F, Axis.YP.rotationDegrees(0.0F));
        face(pose, buffers, text, half, 0.064F, -0.51F, Axis.YP.rotationDegrees(180.0F));
        face(pose, buffers, text, 0.51F, 0.064F, half, Axis.YP.rotationDegrees(90.0F));
        face(pose, buffers, text, -0.51F, 0.064F, -half, Axis.YP.rotationDegrees(-90.0F));
        face(pose, buffers, text, -half, 0.51F, -0.064F, Axis.XP.rotationDegrees(90.0F));
        face(pose, buffers, text, -half, -0.51F, 0.064F, Axis.XP.rotationDegrees(-90.0F));
    }

    private void face(PoseStack pose, MultiBufferSource buffers, String text, float x, float y, float z,
                      Quaternionf rotation) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.scale(0.02F, -0.02F, 0.02F);
        pose.mulPose(rotation);
        getFont().drawInBatch(text, 0.0F, 0.0F, 0xFFFFFFFF, false, pose.last().pose(), buffers,
                Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(TemporalAcceleratorEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
