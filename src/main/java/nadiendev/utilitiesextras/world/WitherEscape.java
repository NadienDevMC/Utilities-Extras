package nadiendev.utilitiesextras.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Un wither pegado a bloques irrompibles (bedrock...) salta a un hueco libre: no se puede atrapar. */
public final class WitherEscape {

    private static final int INTERVAL = 10;
    private static final int MAX_DISTANCE = 32;
    private static final int MIN_DISTANCE = 6;
    private static final int ATTEMPTS = 200;

    private WitherEscape() {
    }

    public static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof WitherBoss wither) || !(wither.level() instanceof ServerLevel level)
                || wither.tickCount % INTERVAL != 0 || wither.getInvulnerableTicks() > 0 || !wither.isAlive()
                || !WorldServerConfig.enabled(WorldServerConfig.WITHER_ESCAPES_UNBREAKABLE)
                || !touchesUnbreakable(level, wither.getBoundingBox().inflate(1.0D))) {
            return;
        }
        AABB box = wither.getBoundingBox();
        for (int i = 0; i < ATTEMPTS; i++) {
            int distance = MIN_DISTANCE + wither.getRandom().nextInt(MAX_DISTANCE - MIN_DISTANCE);
            double angle = wither.getRandom().nextDouble() * Math.PI * 2;
            double x = wither.getX() + Math.cos(angle) * distance;
            double z = wither.getZ() + Math.sin(angle) * distance;
            double y = wither.getY() + wither.getRandom().nextInt(21) - 10;
            AABB target = box.move(x - wither.getX(), y - wither.getY(), z - wither.getZ());
            BlockPos pos = BlockPos.containing(x, y, z);
            if (level.isOutsideBuildHeight(pos) || !level.isLoaded(pos) || !level.getWorldBorder().isWithinBounds(pos)
                    || !level.noCollision(wither, target) || touchesUnbreakable(level, target.inflate(2.0D))) {
                continue;
            }
            level.playSound(null, wither.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 0.6F);
            wither.teleportTo(x, y, z);
            level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 0.6F);
            return;
        }
    }

    /** Solo cuentan los sólidos: los portales tampoco se pueden romper, pero no encierran. */
    private static boolean touchesUnbreakable(ServerLevel level, AABB area) {
        return BlockPos.betweenClosedStream(area).anyMatch(pos -> {
            BlockState state = level.getBlockState(pos);
            return !state.isAir() && state.getDestroySpeed(level, pos) < 0
                    && !state.getCollisionShape(level, pos).isEmpty();
        });
    }
}
