package nadiendev.utilitiesextras.registry;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

public final class ContentTags {

    /** Si tiene algo, la Temporal Bottle solo acelera estos bloques. */
    public static final TagKey<Block> TEMPORAL_WHITELIST =
            TagKey.create(Registries.BLOCK, UtilitiesExtras.id("timebottle-whitelist"));

    /** Bloques que la Temporal Bottle nunca acelera. */
    public static final TagKey<Block> TEMPORAL_BLACKLIST =
            TagKey.create(Registries.BLOCK, UtilitiesExtras.id("timebottle-blacklist"));

    public static final TagKey<Item> NAUTILUS_FOOD = item("nautilus_food");
    public static final TagKey<Item> NAUTILUS_TAMING_ITEMS = item("nautilus_taming_items");
    public static final TagKey<Item> NAUTILUS_BUCKET_FOOD = item("nautilus_bucket_food");

    /** Biomas (de vanilla o de mods) que también se generan en el Bosque Crepuscular. */
    public static final TagKey<Biome> TWILIGHT_BIOMES_WHITELIST =
            TagKey.create(Registries.BIOME, UtilitiesExtras.id("biomegentw-whitelist"));
    /** Nunca se añaden, aunque entren por la whitelist. */
    public static final TagKey<Biome> TWILIGHT_BIOMES_BLACKLIST =
            TagKey.create(Registries.BIOME, UtilitiesExtras.id("biomegentw-blacklist"));

    public static final TagKey<EntityType<?>> NAUTILUS_HOSTILES =
            TagKey.create(Registries.ENTITY_TYPE, UtilitiesExtras.id("nautilus_hostiles"));

    public static final TagKey<Biome> CORAL_ZOMBIE_NAUTILUS =
            TagKey.create(Registries.BIOME, UtilitiesExtras.id("spawns_coral_variant_zombie_nautilus"));

    private ContentTags() {
    }

    private static TagKey<Item> item(String name) {
        return TagKey.create(Registries.ITEM, UtilitiesExtras.id(name));
    }
}
