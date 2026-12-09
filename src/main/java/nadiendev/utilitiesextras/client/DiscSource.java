package nadiendev.utilitiesextras.client;

import nadiendev.utilitiesextras.content.ContentConfig;
import nadiendev.utilitiesextras.content.DiscDrops;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Una página de la categoría de discos: el disco, quién lo suelta (si alguien) y la explicación. */
record DiscSource(ItemStack disc, @Nullable EntityType<?> mob, Component title, Supplier<Component> detail) {

    /** Todos los discos registrados, de vanilla y de cualquier mod. */
    static List<DiscSource> collect() {
        List<DiscSource> sources = new ArrayList<>();
        long creeperDiscs = BuiltInRegistries.ITEM.stream()
                .filter(item -> new ItemStack(item).is(ItemTags.CREEPER_DROP_MUSIC_DISCS))
                .count();
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = new ItemStack(item);
            if (!stack.has(DataComponents.JUKEBOX_PLAYABLE)) {
                continue;
            }
            boolean found = false;
            for (DiscDrops.Drop drop : DiscDrops.ALL) {
                if (drop.disc().asItem() == item) {
                    Component mob = drop.profession() == null ? drop.mob().getDescription()
                            : Component.translatable("entity.minecraft.villager." + drop.profession().name());
                    sources.add(new DiscSource(stack, drop.mob(), mob, () -> drop.enabled()
                            ? chance(ContentConfig.MUSIC_DISC_DROP_CHANCE.get())
                            : Component.translatable("utilitiesextras.jei.disc_drops.disabled")));
                    found = true;
                }
            }
            if (stack.is(ItemTags.CREEPER_DROP_MUSIC_DISCS)) {
                Component how = Component.translatable("utilitiesextras.jei.disc_drops.creeper");
                sources.add(new DiscSource(stack, EntityType.CREEPER, how, () -> chance(1.0 / creeperDiscs)));
                found = true;
            }
            if (!found) {
                Component name = stack.getHoverName();
                sources.add(new DiscSource(stack, null, name,
                        () -> Component.translatable("utilitiesextras.jei.disc_drops.other")));
            }
        }
        return sources;
    }

    private static Component chance(double value) {
        return Component.translatable("utilitiesextras.jei.disc_drops.chance",
                new DecimalFormat("0.##").format(value * 100));
    }
}
