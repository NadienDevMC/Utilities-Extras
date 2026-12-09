package nadiendev.utilitiesextras.datagen.providers;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.registry.ContentEntities;
import nadiendev.utilitiesextras.registry.ContentTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class ContentEntityTagsProvider extends EntityTypeTagsProvider {

    public ContentEntityTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                     ExistingFileHelper helper) {
        super(output, registries, UtilitiesExtras.MOD_ID, helper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ContentTags.NAUTILUS_HOSTILES).add(EntityType.PUFFERFISH);
        tag(EntityTypeTags.CAN_BREATHE_UNDER_WATER)
                .add(ContentEntities.NAUTILUS.get(), ContentEntities.ZOMBIE_NAUTILUS.get());
        tag(EntityTypeTags.AQUATIC).add(ContentEntities.NAUTILUS.get(), ContentEntities.ZOMBIE_NAUTILUS.get());
        tag(EntityTypeTags.NOT_SCARY_FOR_PUFFERFISH)
                .add(ContentEntities.NAUTILUS.get(), ContentEntities.ZOMBIE_NAUTILUS.get());
        tag(EntityTypeTags.ZOMBIES).add(ContentEntities.ZOMBIE_NAUTILUS.get());
    }

    @Override
    public String getName() {
        return "Utilities Extras Content Entity Tags";
    }
}
