package nadiendev.utilitiesextras.content;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import nadiendev.utilitiesextras.registry.ContentItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Armaduras de nautilus en cofres de tesoros, naufragios y ruinas submarinas, con los pesos de 26.1. */
public class NautilusArmorLootModifier extends LootModifier {

    public static final MapCodec<NautilusArmorLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            codecStart(instance).apply(instance, NautilusArmorLootModifier::new));

    private static final Set<ResourceLocation> TABLES = Stream.of("buried_treasure", "shipwreck_map",
                    "shipwreck_supply", "shipwreck_treasure", "underwater_ruin_big", "underwater_ruin_small")
            .map(name -> ResourceLocation.withDefaultNamespace("chests/" + name))
            .collect(Collectors.toUnmodifiableSet());

    public NautilusArmorLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!TABLES.contains(context.getQueriedLootTableId()) || !ContentConfig.flag(ContentConfig.NAUTILUS)
                || !ContentConfig.flag(ContentConfig.NAUTILUS_ARMOR_LOOT)) {
            return loot;
        }
        // Vacío 148, cobre 20, hierro 10, oro 5, diamante 2.
        int roll = context.getRandom().nextInt(185);
        if (roll < 20) {
            loot.add(new ItemStack(ContentItems.COPPER_NAUTILUS_ARMOR.get()));
        } else if (roll < 30) {
            loot.add(new ItemStack(ContentItems.IRON_NAUTILUS_ARMOR.get()));
        } else if (roll < 35) {
            loot.add(new ItemStack(ContentItems.GOLDEN_NAUTILUS_ARMOR.get()));
        } else if (roll < 37) {
            loot.add(new ItemStack(ContentItems.DIAMOND_NAUTILUS_ARMOR.get()));
        }
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
