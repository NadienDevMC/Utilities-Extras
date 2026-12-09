package nadiendev.utilitiesextras.datagen.providers;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.content.NautilusArmorLootModifier;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;

import java.util.concurrent.CompletableFuture;

public class ContentLootModifierProvider extends GlobalLootModifierProvider {

    public ContentLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, UtilitiesExtras.MOD_ID);
    }

    @Override
    protected void start() {
        add("nautilus_armor", new NautilusArmorLootModifier(new LootItemCondition[0]));
    }
}
