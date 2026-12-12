package nadiendev.utilitiesextras.tweaks;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import javax.annotation.Nullable;

/** Dimensiones bloqueadas o que exigen un ítem para entrar. */
public final class DimensionLock {

    private DimensionLock() {
    }

    private record Rule(@Nullable Item item, int count, boolean consume) {
    }

    static void register(IEventBus bus) {
        bus.addListener(DimensionLock::onTravel);
        bus.addListener(DimensionLock::onChanged);
    }

    private static void onTravel(EntityTravelToDimensionEvent event) {
        Entity entity = event.getEntity();
        if (!TweaksConfig.DIMENSION_LOCK.get() || entity.level().dimension() == event.getDimension()) {
            return;
        }
        Rule rule = ruleFor(event.getDimension().location());
        if (rule == null) {
            return;
        }
        // También se revisan los pasajeros para que no se pueda colar montado.
        if (entity instanceof ServerPlayer player && !canEnter(player, rule)) {
            deny(event, player, rule);
            return;
        }
        for (Entity passenger : entity.getIndirectPassengers()) {
            if (passenger instanceof ServerPlayer player && !canEnter(player, rule)) {
                deny(event, player, rule);
                return;
            }
        }
    }

    private static void onChanged(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!TweaksConfig.DIMENSION_LOCK.get() || !(event.getEntity() instanceof ServerPlayer player) || bypasses(player)) {
            return;
        }
        Rule rule = ruleFor(event.getTo().location());
        if (rule != null && rule.item() != null && rule.consume()) {
            player.getInventory().clearOrCountMatchingItems(stack -> stack.is(rule.item()), rule.count(),
                    player.inventoryMenu.getCraftSlots());
        }
    }

    /** Si el jugador podria entrar a esa dimension (para actuar a traves de un portal sin cruzarlo). */
    public static boolean canReach(ServerPlayer player, ResourceLocation dimension) {
        if (!TweaksConfig.DIMENSION_LOCK.get()) {
            return true;
        }
        Rule rule = ruleFor(dimension);
        return rule == null || canEnter(player, rule);
    }

    private static boolean bypasses(ServerPlayer player) {
        return player.isSpectator() || player.isCreative() && TweaksConfig.DIMENSION_LOCK_CREATIVE_BYPASS.get();
    }

    private static boolean canEnter(ServerPlayer player, Rule rule) {
        return bypasses(player) || rule.item() != null && player.getInventory().countItem(rule.item()) >= rule.count();
    }

    private static void deny(EntityTravelToDimensionEvent event, ServerPlayer player, Rule rule) {
        event.setCanceled(true);
        event.getEntity().setPortalCooldown();
        Component message = rule.item() == null
                ? Component.translatable("utilitiesextras.dimension_lock.blocked")
                : Component.translatable("utilitiesextras.dimension_lock.requires", rule.count(),
                        new ItemStack(rule.item()).getHoverName());
        player.displayClientMessage(message, true);
    }

    @Nullable
    private static Rule ruleFor(ResourceLocation dimension) {
        for (String entry : TweaksConfig.DIMENSION_RULES.get()) {
            String[] parts = entry.split(";");
            if (parts.length == 0 || !dimension.equals(ResourceLocation.tryParse(parts[0].trim()))) {
                continue;
            }
            if (parts.length == 1 || parts[1].isBlank()) {
                return new Rule(null, 0, false);
            }
            ResourceLocation itemId = ResourceLocation.tryParse(parts[1].trim());
            // Un ítem inexistente (mod ausente) anula la regla para no dejar la dimensión inaccesible.
            if (itemId == null || !BuiltInRegistries.ITEM.containsKey(itemId)) {
                continue;
            }
            int count = 1;
            if (parts.length > 2) {
                try {
                    count = Math.max(1, Integer.parseInt(parts[2].trim()));
                } catch (NumberFormatException ignored) {
                    count = 1;
                }
            }
            boolean consume = parts.length > 3 && Boolean.parseBoolean(parts[3].trim());
            return new Rule(BuiltInRegistries.ITEM.get(itemId), count, consume);
        }
        return null;
    }
}
