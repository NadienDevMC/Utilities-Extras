package nadiendev.utilitiesextras.content;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.spearcore.util.KnownMovementAccessor;
import net.minecraft.spearcore.util.SpearCondition;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/** Ajustes para que las lanzas de materiales de Spear Core se comporten como las de Minecraft 26.1.2. */
public final class VanillaSpears {

    /** Velocidad (bloques/s) que hay que llevar para desmontar cargando. */
    private static final Map<String, Float> DISMOUNT_SPEED = Map.of(
            "wooden_spear", 14.0F, "stone_spear", 13.0F, "copper_spear", 12.0F, "iron_spear", 11.0F,
            "golden_spear", 13.0F, "diamond_spear", 10.0F, "netherite_spear", 9.0F);

    private static final Map<ServerPlayer, Still> STILL = new WeakHashMap<>();

    private VanillaSpears() {
    }

    /** True si la lanza es una de las de material de Spear Core y el ajuste está activo. */
    public static boolean applies(Item item) {
        return ContentConfig.flag(ContentConfig.VANILLA_SPEAR_BEHAVIOR) && isMaterialSpear(item);
    }

    public static boolean isMaterialSpear(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        return id.getNamespace().equals("spearcore") && DISMOUNT_SPEED.containsKey(id.getPath());
    }

    public static Optional<SpearCondition> dismountConditions(Item item, Optional<SpearCondition> original) {
        float speed = DISMOUNT_SPEED.get(BuiltInRegistries.ITEM.getKey(item).getPath());
        return original.map(condition -> new SpearCondition(condition.maxDurationTicks(), speed, 0.0F));
    }

    static void modifyComponents(ModifyDefaultComponentsEvent event) {
        if (!ContentConfig.VANILLA_SPEAR_DURABILITY.get()) {
            return;
        }
        setDurability(event, "copper_spear", Items.COPPER_INGOT, 190);
        setDurability(event, "golden_spear", Items.GOLD_INGOT, 32);
    }

    private static void setDurability(ModifyDefaultComponentsEvent event, String path, Item fallback, int uses) {
        Item spear = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("spearcore", path));
        if (spear != Items.AIR && spear != fallback) {
            event.modify(spear, builder -> builder.set(DataComponents.MAX_DAMAGE, uses));
        }
    }

    /**
     * Spear Core solo guarda el movimiento cuando el jugador se mueve, así que al frenar en seco la carga
     * seguía contando la velocidad anterior. Tras dos ticks quieto se pone a cero.
     */
    static void onPlayerTick(PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(player instanceof KnownMovementAccessor movement)) {
            return;
        }
        Entity moved = player.getVehicle() != null ? player.getVehicle() : player;
        Still still = STILL.computeIfAbsent(player, key -> new Still());
        if (moved.position().equals(still.position)) {
            if (++still.ticks >= 2) {
                movement.SetKnownMovement(Vec3.ZERO);
            }
        } else {
            still.position = moved.position();
            still.ticks = 0;
        }
    }

    private static final class Still {
        private Vec3 position;
        private int ticks;
    }
}
