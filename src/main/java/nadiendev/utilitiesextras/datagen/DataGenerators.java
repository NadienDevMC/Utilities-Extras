package nadiendev.utilitiesextras.datagen;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.datagen.providers.CompatStructureProvider;
import nadiendev.utilitiesextras.datagen.providers.ContentAvaritiaRecipeProvider;
import nadiendev.utilitiesextras.datagen.providers.ContentBiomeTagsProvider;
import nadiendev.utilitiesextras.datagen.providers.ContentBlockTagsProvider;
import nadiendev.utilitiesextras.datagen.providers.ContentEntityLootProvider;
import nadiendev.utilitiesextras.datagen.providers.ContentEntityTagsProvider;
import nadiendev.utilitiesextras.datagen.providers.ContentLootModifierProvider;
import nadiendev.utilitiesextras.datagen.providers.ContentDatapackProvider;
import nadiendev.utilitiesextras.datagen.providers.ContentItemModelProvider;
import nadiendev.utilitiesextras.datagen.providers.ContentItemTagsProvider;
import nadiendev.utilitiesextras.datagen.providers.ContentRecipeProvider;
import nadiendev.utilitiesextras.datagen.providers.ContentSoundProvider;
import nadiendev.utilitiesextras.datagen.providers.ExtrasBlockLootProvider;
import nadiendev.utilitiesextras.datagen.providers.ExtrasBlockStateProvider;
import nadiendev.utilitiesextras.datagen.providers.ExtrasBlockTagsProvider;
import nadiendev.utilitiesextras.datagen.providers.ExtrasItemTagsProvider;
import nadiendev.utilitiesextras.datagen.providers.ModLanguageProvider;
import nadiendev.utilitiesextras.datagen.providers.WorldBlockStateProvider;
import nadiendev.utilitiesextras.datagen.providers.WorldBlockTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = UtilitiesExtras.MOD_ID)
public final class DataGenerators {

    private DataGenerators() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();

        boolean client = event.includeClient();
        for (String locale : ModLanguageProvider.LOCALES) {
            generator.addProvider(client, new ModLanguageProvider(output, locale));
        }
        generator.addProvider(client, new ContentItemModelProvider(output, helper));
        generator.addProvider(client, new ContentSoundProvider(output, helper));
        generator.addProvider(client, new WorldBlockStateProvider(output, helper));
        generator.addProvider(client, new ExtrasBlockStateProvider(output, helper));

        boolean server = event.includeServer();
        ContentDatapackProvider datapack = generator.addProvider(server, new ContentDatapackProvider(output, lookup));
        ContentBlockTagsProvider blockTags = generator.addProvider(server, new ContentBlockTagsProvider(output, lookup, helper));
        generator.addProvider(server, new ContentItemTagsProvider(output, lookup, blockTags.contentsGetter(), helper));
        generator.addProvider(server, new ContentRecipeProvider(output, lookup));
        generator.addProvider(server, new ContentAvaritiaRecipeProvider(output));
        generator.addProvider(server, new CompatStructureProvider(output));
        generator.addProvider(server, new ContentEntityTagsProvider(output, lookup, helper));
        generator.addProvider(server, new ContentBiomeTagsProvider(output, lookup, helper));
        generator.addProvider(server, new ContentLootModifierProvider(output, lookup));
        generator.addProvider(server, new LootTableProvider(output, Set.of(), List.of(
                new LootTableProvider.SubProviderEntry(ContentEntityLootProvider::new, LootContextParamSets.ENTITY),
                new LootTableProvider.SubProviderEntry(ExtrasBlockLootProvider::new, LootContextParamSets.BLOCK)),
                lookup));
        generator.addProvider(server, new WorldBlockTagsProvider(output, lookup, helper));
        ExtrasBlockTagsProvider extrasTags = generator.addProvider(server, new ExtrasBlockTagsProvider(output, lookup, helper));
        generator.addProvider(server, new ExtrasItemTagsProvider(output, lookup, extrasTags.contentsGetter(), helper));
    }
}
