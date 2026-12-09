package nadiendev.utilitiesextras.datagen.providers;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.registry.WorldBlocks;
import nadiendev.utilitiesextras.world.portal.EndFramePortalBlock;
import nadiendev.utilitiesextras.world.portal.VerticalEndFrames;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class WorldBlockStateProvider extends BlockStateProvider {

    public WorldBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, UtilitiesExtras.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        ModelFile northSouth = portalModel("end_frame_portal_ns", "block/nether_portal_ns");
        ModelFile eastWest = portalModel("end_frame_portal_ew", "block/nether_portal_ew");
        getVariantBuilder(WorldBlocks.END_FRAME_PORTAL.get())
                .partialState().with(EndFramePortalBlock.AXIS, Direction.Axis.X)
                .modelForState().modelFile(northSouth).addModel()
                .partialState().with(EndFramePortalBlock.AXIS, Direction.Axis.Z)
                .modelForState().modelFile(eastWest).addModel();
        standingEndFrames();
    }

    /** El marco del End vanilla, tumbado como siempre o de pie con el ojo hacia quien lo puso. */
    private void standingEndFrames() {
        ModelFile empty = models().getExistingFile(mcLoc("block/end_portal_frame"));
        ModelFile filled = models().getExistingFile(mcLoc("block/end_portal_frame_filled"));
        getVariantBuilder(Blocks.END_PORTAL_FRAME).forAllStates(state -> {
            boolean vertical = state.getValue(VerticalEndFrames.VERTICAL);
            // Tumbado, el modelo base mira al sur; de pie, la cara de arriba queda al norte.
            int turn = (int) state.getValue(EndPortalFrameBlock.FACING).toYRot();
            return ConfiguredModel.builder()
                    .modelFile(state.getValue(EndPortalFrameBlock.HAS_EYE) ? filled : empty)
                    .rotationX(vertical ? 90 : 0)
                    .rotationY(vertical ? (turn + 180) % 360 : turn)
                    .build();
        });
    }

    private ModelFile portalModel(String name, String parent) {
        // Only used for particles: the block itself is drawn by EndFramePortalRenderer.
        ResourceLocation texture = mcLoc("block/nether_portal");
        return models().withExistingParent(name, mcLoc(parent))
                .texture("portal", texture)
                .texture("particle", texture)
                .renderType("translucent");
    }

    @Override
    public String getName() {
        return "World block states";
    }
}
