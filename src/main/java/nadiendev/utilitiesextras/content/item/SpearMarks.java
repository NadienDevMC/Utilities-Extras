package nadiendev.utilitiesextras.content.item;

import nadiendev.utilitiesextras.registry.ContentAttachments;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Marca de 30 segundos que dejan las lanzas crystal e infinity. */
public final class SpearMarks {

    private static final int DURATION_TICKS = 30 * 20;

    private SpearMarks() {
    }

    static SpearMark apply(LivingEntity target, Player owner) {
        SpearMark mark = new SpearMark(owner.getUUID(), target.level().getGameTime() + DURATION_TICKS);
        target.setData(ContentAttachments.SPEAR_MARK, mark);
        return mark;
    }

    static SpearMark active(LivingEntity target) {
        SpearMark mark = target.getExistingData(ContentAttachments.SPEAR_MARK).orElse(null);
        return mark != null && mark.expiresAt() > target.level().getGameTime() ? mark : null;
    }

    static boolean isMarkedBy(LivingEntity target, Player owner) {
        SpearMark mark = active(target);
        return mark != null && mark.owner().equals(owner.getUUID());
    }

    /** Ticks que le quedan a la marca, o 0. */
    public static long remainingTicks(LivingEntity target) {
        SpearMark mark = active(target);
        return mark == null ? 0L : mark.expiresAt() - target.level().getGameTime();
    }

    /** Partículas sobre los marcados y limpieza de las marcas vencidas. */
    public static void tick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity target) || !(target.level() instanceof ServerLevel level)
                || target.tickCount % 4 != 0 || !target.hasData(ContentAttachments.SPEAR_MARK)) {
            return;
        }
        if (active(target) == null) {
            target.removeData(ContentAttachments.SPEAR_MARK);
            return;
        }
        RandomSource random = target.getRandom();
        for (int i = 0; i < 2; i++) {
            level.sendParticles(ParticleTypes.DAMAGE_INDICATOR,
                    target.getX() + (random.nextDouble() - 0.5D) * target.getBbWidth(),
                    target.getY() + random.nextDouble() * target.getBbHeight(),
                    target.getZ() + (random.nextDouble() - 0.5D) * target.getBbWidth(),
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }
}
