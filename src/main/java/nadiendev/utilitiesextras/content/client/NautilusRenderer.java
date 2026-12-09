package nadiendev.utilitiesextras.content.client;

import com.mojang.blaze3d.vertex.PoseStack;
import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.content.entity.AbstractNautilus;
import nadiendev.utilitiesextras.content.entity.ZombieNautilusEntity;
import nadiendev.utilitiesextras.content.item.NautilusArmorItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Renderiza los dos tipos de nautilus. */
class NautilusRenderer extends MobRenderer<AbstractNautilus, NautilusModel> {

    private static final ResourceLocation ADULT = texture("nautilus");
    private static final ResourceLocation BABY = texture("nautilus_baby");
    private static final ResourceLocation ZOMBIE = texture("zombie_nautilus");
    private static final ResourceLocation ZOMBIE_CORAL = texture("zombie_nautilus_coral");

    private final NautilusModel adult;
    private final NautilusModel baby;
    private final NautilusModel coral;

    NautilusRenderer(EntityRendererProvider.Context context) {
        super(context, new NautilusModel(context.bakeLayer(NautilusModel.ADULT)), 0.7F);
        adult = model;
        baby = new NautilusModel(context.bakeLayer(NautilusModel.BABY));
        coral = new NautilusModel(context.bakeLayer(NautilusModel.CORAL));
        addLayer(new EquipmentLayer(this, new NautilusModel(context.bakeLayer(NautilusModel.ARMOR)),
                new NautilusModel(context.bakeLayer(NautilusModel.SADDLE))));
    }

    private static ResourceLocation texture(String name) {
        return UtilitiesExtras.id("textures/entity/nautilus/" + name + ".png");
    }

    @Override
    public void render(AbstractNautilus entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        if (entity instanceof ZombieNautilusEntity zombie && zombie.isCoral()) {
            model = coral;
            coral.showCorals(entity.getBodyArmorItem().isEmpty());
        } else {
            model = entity.isBaby() ? baby : adult;
        }
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(AbstractNautilus entity) {
        if (entity instanceof ZombieNautilusEntity zombie) {
            return zombie.isCoral() ? ZOMBIE_CORAL : ZOMBIE;
        }
        return entity.isBaby() ? BABY : ADULT;
    }

    private static final class EquipmentLayer extends RenderLayer<AbstractNautilus, NautilusModel> {

        private static final ResourceLocation SADDLE =
                UtilitiesExtras.id("textures/entity/equipment/nautilus_saddle/saddle.png");

        private final NautilusModel armor;
        private final NautilusModel saddle;

        private EquipmentLayer(RenderLayerParent<AbstractNautilus, NautilusModel> parent, NautilusModel armor,
                               NautilusModel saddle) {
            super(parent);
            this.armor = armor;
            this.saddle = saddle;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractNautilus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw,
                           float headPitch) {
            if (entity.isInvisible()) {
                return;
            }
            if (entity.getBodyArmorItem().getItem() instanceof NautilusArmorItem item) {
                armor.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                draw(armor, item.texture(), pose, buffers, light);
            }
            if (entity.isSaddled()) {
                saddle.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                draw(saddle, SADDLE, pose, buffers, light);
            }
        }

        private static void draw(NautilusModel model, ResourceLocation texture, PoseStack pose,
                                 MultiBufferSource buffers, int light) {
            model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light,
                    OverlayTexture.NO_OVERLAY);
        }
    }
}
