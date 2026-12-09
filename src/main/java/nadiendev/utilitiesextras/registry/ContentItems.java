package nadiendev.utilitiesextras.registry;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.content.item.BlazeSpearItem;
import nadiendev.utilitiesextras.content.item.CrystalSpearItem;
import nadiendev.utilitiesextras.content.item.InfinitySpearItem;
import nadiendev.utilitiesextras.content.item.NautilusArmorItem;
import nadiendev.utilitiesextras.content.item.TemporalBottleItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.spearcore.init.SpearSounds;
import net.minecraft.spearcore.init.SpearStats;
import net.minecraft.spearcore.util.SpearCondition;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.data.loading.DatagenModLoader;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

public final class ContentItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(UtilitiesExtras.MOD_ID);

    /** Las lanzas de Avaritia existen si está el mod (y en datagen, para generar sus datos). */
    public static final boolean AVARITIA = ModList.get().isLoaded("avaritia") || DatagenModLoader.isRunningDataGen();

    public static final DeferredItem<TemporalBottleItem> TEMPORAL_BOTTLE = ITEMS.register("temporal_bottle",
            () -> new TemporalBottleItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final DeferredItem<NautilusArmorItem> COPPER_NAUTILUS_ARMOR =
            nautilusArmor("copper", "copper", 4, 0.0D, 0.0D, new Item.Properties());
    public static final DeferredItem<NautilusArmorItem> IRON_NAUTILUS_ARMOR =
            nautilusArmor("iron", "iron", 5, 0.0D, 0.0D, new Item.Properties());
    public static final DeferredItem<NautilusArmorItem> GOLDEN_NAUTILUS_ARMOR =
            nautilusArmor("golden", "gold", 7, 0.0D, 0.0D, new Item.Properties());
    public static final DeferredItem<NautilusArmorItem> DIAMOND_NAUTILUS_ARMOR =
            nautilusArmor("diamond", "diamond", 11, 2.0D, 0.0D, new Item.Properties());
    public static final DeferredItem<NautilusArmorItem> NETHERITE_NAUTILUS_ARMOR =
            nautilusArmor("netherite", "netherite", 19, 3.0D, 0.1D, new Item.Properties().fireResistant());

    public static final DeferredItem<DeferredSpawnEggItem> NAUTILUS_SPAWN_EGG =
            ITEMS.register("nautilus_spawn_egg", () -> new DeferredSpawnEggItem(
                    ContentEntities.NAUTILUS, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ZOMBIE_NAUTILUS_SPAWN_EGG =
            ITEMS.register("zombie_nautilus_spawn_egg", () -> new DeferredSpawnEggItem(
                    ContentEntities.ZOMBIE_NAUTILUS, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));

    private static final List<DeferredItem<?>> DISCS = new ArrayList<>();
    private static final List<DeferredItem<?>> AVARITIA_SPEARS = new ArrayList<>();

    static {
        for (ContentDisc disc : ContentDisc.values()) {
            DISCS.add(ITEMS.register("music_disc_" + disc.id(), () -> new Item(
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(disc.song()))));
        }
    }

    static {
        if (AVARITIA) {
            AVARITIA_SPEARS.add(ITEMS.register("blaze_spear", () -> new BlazeSpearItem(
                    stats(7777, 0.5F, 26.0F, 25.0F, 77, "blaze_cube", 0.4F, 4.0F, 1.4F, 4.0F, 5.0F, 4.0F, 3.0F,
                            2.0F, 6.5F, 2.0F, 8.5F), epic(7777))));
            AVARITIA_SPEARS.add(ITEMS.register("crystal_spear", () -> new CrystalSpearItem(
                    stats(8888, 0.35F, 51.0F, 50.0F, 888, "crystal_matrix_ingot", 0.3F, 5.0F, 1.7F, 5.0F, 4.5F, 5.0F, 2.0F,
                            1.5F, 7.5F, 0.0F, 9.5F), epic(8888))));
            AVARITIA_SPEARS.add(ITEMS.register("infinity_spear", () -> new InfinitySpearItem(
                    stats(9999, 0.25F, 9999.0F, 100.0F, 9999, "infinity_ingot", 0.2F, 10.0F, 5.1F, 10.0F, 4.0F, 10.0F, 0.1F,
                            1.0F, 9.5F, 0.0F, 11.5F), epic(9999))));
        }
        // Las lanzas de materiales vanilla son ahora las de Spear Core.
        for (String material : List.of("wooden", "stone", "copper", "iron", "golden", "diamond", "netherite")) {
            ITEMS.addAlias(UtilitiesExtras.id(material + "_spear"),
                    ResourceLocation.fromNamespaceAndPath("spearcore", material + "_spear"));
        }
    }

    private ContentItems() {
    }

    public static List<DeferredItem<NautilusArmorItem>> nautilusArmors() {
        return List.of(COPPER_NAUTILUS_ARMOR, IRON_NAUTILUS_ARMOR, GOLDEN_NAUTILUS_ARMOR, DIAMOND_NAUTILUS_ARMOR,
                NETHERITE_NAUTILUS_ARMOR);
    }

    private static DeferredItem<NautilusArmorItem> nautilusArmor(String prefix, String material, int armor,
                                                                double toughness, double knockback,
                                                                Item.Properties properties) {
        return ITEMS.register(prefix + "_nautilus_armor",
                () -> new NautilusArmorItem(material, armor, toughness, knockback, properties));
    }

    public static List<DeferredItem<?>> discs() {
        return DISCS;
    }

    public static List<DeferredItem<?>> avaritiaSpears() {
        return AVARITIA_SPEARS;
    }

    private static Item.Properties epic(int durability) {
        return new Item.Properties().stacksTo(1).durability(durability).rarity(Rarity.EPIC).fireResistant();
    }

    /** Tiempos en segundos, velocidades en bloques por segundo y alcances en bloques. */
    private static SpearStats.Stats stats(int uses, float attackDuration, float multiplier, float damage,
                                          int enchantability, String repair, float delay,
                                          float dismountTime, float dismountSpeed,
                                          float knockbackTime, float knockbackSpeed,
                                          float damageTime, float damageSpeed,
                                          float minRange, float maxRange, float minCreative, float maxCreative) {
        return new SpearStats.Stats(uses, attackDuration, multiplier, damage, enchantability, Rarity.EPIC,
                Ingredient.EMPTY, true, repair, SpearSounds.ITEM_SPEAR_USE.get(), SpearSounds.ITEM_SPEAR_HIT.get(),
                SpearSounds.ITEM_SPEAR_ATTACK.get(), attackDuration, 0.25F, 10, ticks(delay),
                SpearCondition.ofAttackerSpeed(ticks(dismountTime), dismountSpeed),
                SpearCondition.ofAttackerSpeed(ticks(knockbackTime), knockbackSpeed),
                SpearCondition.ofRelativeSpeed(ticks(damageTime), damageSpeed),
                0.38F, minRange, maxRange, minCreative, maxCreative, 0.125F, 0.5F, true, true);
    }

    private static int ticks(float seconds) {
        return (int) (seconds * 20.0F);
    }
}
