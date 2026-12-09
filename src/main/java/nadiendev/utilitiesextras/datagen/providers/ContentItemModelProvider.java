package nadiendev.utilitiesextras.datagen.providers;

import com.google.gson.JsonObject;
import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.registry.ContentItems;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.generators.CustomLoaderBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder;
import net.neoforged.neoforge.client.model.generators.loaders.SeparateTransformsModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredItem;

public class ContentItemModelProvider extends ItemModelProvider {

    public ContentItemModelProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, UtilitiesExtras.MOD_ID, helper);
    }

    @Override
    protected void registerModels() {
        flat(ContentItems.TEMPORAL_BOTTLE);
        ContentItems.discs().forEach(this::flat);
        ContentItems.nautilusArmors().forEach(this::flat);
        flat(ContentItems.NAUTILUS_SPAWN_EGG);
        flat(ContentItems.ZOMBIE_NAUTILUS_SPAWN_EGG);
        ContentItems.avaritiaSpears().forEach(this::avaritiaSpear);
    }

    @Override
    public String getName() {
        return "Utilities Extras Content Item Models";
    }

    /** Las texturas se aprueban al final: se dan por existentes para que datagen no falle antes. */
    private ResourceLocation texture(String name) {
        ResourceLocation texture = UtilitiesExtras.id("item/" + name);
        existingFileHelper.trackGenerated(texture, PackType.CLIENT_RESOURCES, ".png", "textures");
        return texture;
    }

    private void flat(DeferredItem<?> item) {
        String name = item.getId().getPath();
        withExistingParent(name, mcLoc("item/generated")).texture("layer0", texture(name));
    }


    /** Lanzas de Avaritia: a plena luz; la de infinity usa además el efecto cósmico de Avaritia en el icono. */
    private void avaritiaSpear(DeferredItem<?> item) {
        String name = item.getId().getPath();
        ItemModelBuilder icon = item.getId().getPath().equals("infinity_spear")
                ? cosmic(name)
                : emissive("item/generated", name);
        spear(name, icon, emissive("item/handheld", name + "_in_hand"));
    }

    private ItemModelBuilder layer(String parent, String texture) {
        return nested()
                .parent(new ModelFile.UncheckedModelFile(mcLoc(parent)))
                .texture("layer0", texture(texture));
    }

    private ItemModelBuilder emissive(String parent, String texture) {
        return layer(parent, texture)
                .customLoader(ItemLayerModelBuilder::begin)
                .emissive(15, 15, 0)
                .end();
    }

    /** Usa en ejecución el cargador y la máscara que trae el mod Avaritia instalado. */
    private ItemModelBuilder cosmic(String texture) {
        return layer("item/generated", texture)
                .customLoader(CosmicLoaderBuilder::new)
                .end();
    }

    private void spear(String name, ItemModelBuilder icon, ItemModelBuilder inHand) {
        inHand.transforms()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                .rotation(5, 270, -40).translation(0, 2, 2).scale(1.7F, 1.7F, 0.85F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                .rotation(5, -270, 40).translation(0, 2, 2).scale(1.7F, 1.7F, 0.85F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                .rotation(-20, 90, -35).translation(3.13F, 2, 0.13F).scale(1.36F, 1.36F, 0.68F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                .rotation(-20, -90, 35).translation(3.13F, 2, 0.13F).scale(1.36F, 1.36F, 0.68F).end()
                .end();
        // Sin esto el icono se sombrea como un bloque y se ve apagado.
        getBuilder(name)
                .guiLight(BlockModel.GuiLight.FRONT)
                .customLoader(SeparateTransformsModelBuilder::begin)
                .base(inHand)
                .perspective(ItemDisplayContext.GUI, icon)
                .perspective(ItemDisplayContext.GROUND, icon)
                .perspective(ItemDisplayContext.FIXED, icon)
                .end();
    }

    private static final class CosmicLoaderBuilder extends CustomLoaderBuilder<ItemModelBuilder> {

        private CosmicLoaderBuilder(ItemModelBuilder parent, ExistingFileHelper helper) {
            super(ResourceLocation.fromNamespaceAndPath("avaritia", "cosmic"), parent, helper, false);
        }

        @Override
        public JsonObject toJson(JsonObject json) {
            JsonObject result = super.toJson(json);
            JsonObject cosmic = new JsonObject();
            cosmic.addProperty("mask", "avaritia:mask/item/infinity_sword_mask");
            result.add("cosmic", cosmic);
            return result;
        }
    }
}
