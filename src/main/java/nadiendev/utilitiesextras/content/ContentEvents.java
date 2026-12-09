package nadiendev.utilitiesextras.content;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

final class ContentEvents {

    private ContentEvents() {
    }

    /** Cada disco lo suelta un mob concreto cuando lo mata un jugador. */
    static void onDrops(LivingDropsEvent event) {
        if (!(event.getSource().getEntity() instanceof Player)) {
            return;
        }
        LivingEntity mob = event.getEntity();
        for (DiscDrops.Drop drop : DiscDrops.ALL) {
            if (drop.matches(mob) && drop.enabled()
                    && mob.getRandom().nextDouble() < ContentConfig.MUSIC_DISC_DROP_CHANCE.get()) {
                event.getDrops().add(new ItemEntity(mob.level(), mob.getX(), mob.getY(), mob.getZ(),
                        new ItemStack(drop.disc())));
            }
        }
    }
}
