package nadiendev.utilitiesextras.content.client;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.content.entity.AbstractNautilus;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Modelo del nautilus (adulto, cría, silla, armadura y variante de coral). */
class NautilusModel extends HierarchicalModel<AbstractNautilus> {

    static final ModelLayerLocation ADULT = layer("main");
    static final ModelLayerLocation BABY = layer("baby");
    static final ModelLayerLocation SADDLE = layer("saddle");
    static final ModelLayerLocation ARMOR = layer("armor");
    static final ModelLayerLocation CORAL = layer("coral");

    private final ModelPart root;
    private final ModelPart body;

    NautilusModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("root").getChild("body");
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(UtilitiesExtras.id("nautilus"), name);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(AbstractNautilus entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        body.yRot = Mth.clamp(netHeadYaw, -10.0F, 10.0F) * Mth.DEG_TO_RAD;
        body.xRot = Mth.clamp(headPitch, -10.0F, 10.0F) * Mth.DEG_TO_RAD;
        animateWalk(NautilusAnimations.SWIMMING, limbSwing + ageInTicks / 5.0F, limbSwingAmount + 0.2F, 2.0F, 3.0F);
    }

    /** Los corales de la variante cálida se esconden bajo la armadura (solo en el modelo de coral). */
    void showCorals(boolean visible) {
        root.getChild("root").getChild("shell").getChild("corals").visible = visible;
    }

    static LayerDefinition adultLayer() {
        return LayerDefinition.create(adultMesh(), 128, 128);
    }

    private static MeshDefinition adultMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(),
                PartPose.offset(0.0F, 29.0F, -6.0F));
        shell(root, CubeDeformation.NONE);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 54).addBox(-5.0F, -4.51F, -3.0F, 10.0F, 8.0F, 14.0F)
                        .texOffs(0, 76).addBox(-5.0F, -4.51F, 7.0F, 10.0F, 8.0F, 0.0F),
                PartPose.offset(0.0F, -8.5F, 12.3F));
        body.addOrReplaceChild("upper_mouth", CubeListBuilder.create().texOffs(54, 54)
                        .addBox(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 4.0F, new CubeDeformation(-0.001F)),
                PartPose.offset(0.0F, -2.51F, 7.0F));
        body.addOrReplaceChild("inner_mouth", CubeListBuilder.create().texOffs(54, 70)
                        .addBox(-3.0F, -2.0F, -0.5F, 6.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, -0.51F, 7.5F));
        body.addOrReplaceChild("lower_mouth", CubeListBuilder.create().texOffs(54, 62)
                        .addBox(-5.0F, -1.98F, 0.0F, 10.0F, 4.0F, 4.0F, new CubeDeformation(-0.001F)),
                PartPose.offset(0.0F, 1.49F, 7.0F));
        return mesh;
    }

    private static void shell(PartDefinition root, CubeDeformation grow) {
        root.addOrReplaceChild("shell", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-7.0F, -10.0F, -7.0F, 14.0F, 10.0F, 16.0F, grow)
                        .texOffs(0, 26).addBox(-7.0F, 0.0F, -7.0F, 14.0F, 8.0F, 20.0F, grow)
                        .texOffs(48, 26).addBox(-7.0F, 0.0F, 6.0F, 14.0F, 8.0F, 0.0F),
                PartPose.offset(0.0F, -13.0F, 5.0F));
    }

    static LayerDefinition armorLayer() {
        MeshDefinition mesh = adultMesh();
        shell(mesh.getRoot().getChild("root"), new CubeDeformation(0.01F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition saddleLayer() {
        MeshDefinition mesh = adultMesh();
        mesh.getRoot().getChild("root").addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-7.0F, -10.0F, -7.0F, 14.0F, 10.0F, 16.0F, new CubeDeformation(0.2F)),
                PartPose.offset(0.0F, -13.0F, 5.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition babyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(),
                PartPose.offset(-0.5F, 28.0F, -0.5F));
        root.addOrReplaceChild("shell", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.0F, -4.0F, -1.0F, 7.0F, 4.0F, 7.0F)
                        .texOffs(0, 11).addBox(-6.0F, 0.0F, -1.0F, 7.0F, 4.0F, 9.0F)
                        .texOffs(23, 11).addBox(-6.0F, 0.0F, 5.0F, 7.0F, 4.0F, 0.0F),
                PartPose.offset(3.0F, -8.0F, -2.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 24).addBox(-2.5F, -3.01F, -1.0F, 5.0F, 4.0F, 7.0F)
                        .texOffs(0, 35).addBox(-2.5F, -3.01F, 4.1F, 5.0F, 4.0F, 0.0F),
                PartPose.offset(0.5F, -5.0F, 3.0F));
        body.addOrReplaceChild("upper_mouth", CubeListBuilder.create().texOffs(24, 24)
                        .addBox(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(-0.001F)),
                PartPose.offset(0.0F, -2.01F, 3.9F));
        body.addOrReplaceChild("inner_mouth", CubeListBuilder.create().texOffs(24, 32)
                        .addBox(-1.5F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, -1.01F, 4.9F));
        body.addOrReplaceChild("lower_mouth", CubeListBuilder.create().texOffs(24, 28)
                        .addBox(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(-0.001F)),
                PartPose.offset(0.0F, -0.01F, 3.9F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    static LayerDefinition coralLayer() {
        MeshDefinition mesh = adultMesh();
        PartDefinition corals = mesh.getRoot().getChild("root").getChild("shell")
                .addOrReplaceChild("corals", CubeListBuilder.create(), PartPose.offset(8.0F, 4.5F, -8.0F));

        PartDefinition yellow = corals.addOrReplaceChild("yellow_coral", CubeListBuilder.create(),
                PartPose.offset(0.0F, -11.0F, 11.0F));
        CubeListBuilder yellowPlane = CubeListBuilder.create().texOffs(0, 85)
                .addBox(-4.5F, -3.5F, 0.0F, 6.0F, 8.0F, 0.0F);
        yellow.addOrReplaceChild("yellow_coral_second", yellowPlane,
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, -0.7854F, 0.0F));
        yellow.addOrReplaceChild("yellow_coral_first", yellowPlane,
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

        PartDefinition pink = corals.addOrReplaceChild("pink_coral", CubeListBuilder.create().texOffs(-8, 94)
                .addBox(-4.5F, 4.5F, 0.0F, 6.0F, 0.0F, 8.0F), PartPose.offset(-12.5F, -18.0F, 11.0F));
        pink.addOrReplaceChild("pink_coral_second", CubeListBuilder.create().texOffs(-8, 94)
                        .addBox(-3.0F, 0.0F, -4.0F, 6.0F, 0.0F, 8.0F),
                PartPose.offsetAndRotation(-1.5F, 4.5F, 4.0F, 0.0F, 0.0F, 1.5708F));

        PartDefinition blue = corals.addOrReplaceChild("blue_coral", CubeListBuilder.create(),
                PartPose.offset(-14.0F, 0.0F, 5.5F));
        CubeListBuilder bluePlane = CubeListBuilder.create().texOffs(0, 102)
                .addBox(-3.5F, -5.5F, 0.0F, 5.0F, 10.0F, 0.0F);
        blue.addOrReplaceChild("blue_second", bluePlane,
                PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.7854F, 0.0F));
        blue.addOrReplaceChild("blue_first", bluePlane,
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

        PartDefinition red = corals.addOrReplaceChild("red_coral", CubeListBuilder.create(), PartPose.ZERO);
        red.addOrReplaceChild("red_coral_second", CubeListBuilder.create().texOffs(0, 112)
                        .addBox(-2.5F, -5.5F, 0.0F, 4.0F, 10.0F, 0.0F),
                PartPose.offsetAndRotation(-0.5F, -1.0F, 1.5F, 0.0F, -0.829F, 0.0F));
        red.addOrReplaceChild("red_coral_first", CubeListBuilder.create().texOffs(0, 112)
                        .addBox(-4.5F, -5.5F, 0.0F, 6.0F, 10.0F, 0.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
