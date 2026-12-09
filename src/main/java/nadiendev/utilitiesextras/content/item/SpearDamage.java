package nadiendev.utilitiesextras.content.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.player.Player;

/** Daño "infinity" del mod Avaritia, si existe. */
final class SpearDamage {

    private static final ResourceKey<DamageType> INFINITY = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath("avaritia", "infinity"));

    private SpearDamage() {
    }

    static DamageSource infinity(Player player) {
        return player.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolder(INFINITY)
                .map(type -> new DamageSource(type, player))
                .orElseGet(() -> player.damageSources().playerAttack(player));
    }
}
