package nadiendev.utilitiesextras.datagen.providers;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.registry.ContentItems;
import nadiendev.utilitiesextras.registry.ContentTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class ContentItemTagsProvider extends ItemTagsProvider {

    public ContentItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                   CompletableFuture<TagLookup<Block>> blockTags, ExistingFileHelper helper) {
        super(output, registries, blockTags, UtilitiesExtras.MOD_ID, helper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Opcionales: sin Avaritia esos ítems no existen. Spear Core pone el resto de etiquetas.
        IntrinsicTagAppender<Item> spears = tag(TagKey.create(Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath("spearcore", "spears")));
        ContentItems.avaritiaSpears().forEach(spear -> spears.addOptional(spear.getId()));
        IntrinsicTagAppender<Item> melee = tag(Tags.Items.MELEE_WEAPON_TOOLS);
        ContentItems.avaritiaSpears().forEach(spear -> melee.addOptional(spear.getId()));
        tag(ContentTags.NAUTILUS_TAMING_ITEMS).add(Items.PUFFERFISH, Items.PUFFERFISH_BUCKET);
        tag(ContentTags.NAUTILUS_BUCKET_FOOD).add(Items.PUFFERFISH_BUCKET, Items.COD_BUCKET, Items.SALMON_BUCKET,
                Items.TROPICAL_FISH_BUCKET);
        tag(ContentTags.NAUTILUS_FOOD).addTag(ItemTags.FISHES).addTag(ContentTags.NAUTILUS_BUCKET_FOOD);
        tag(ItemTags.PIGLIN_LOVED).add(ContentItems.GOLDEN_NAUTILUS_ARMOR.get());
        IntrinsicTagAppender<Item> discs = tag(Tags.Items.MUSIC_DISCS);
        ContentItems.discs().forEach(disc -> discs.add(disc.get()));
    }

    @Override
    public String getName() {
        return "Utilities Extras Content Item Tags";
    }
}
