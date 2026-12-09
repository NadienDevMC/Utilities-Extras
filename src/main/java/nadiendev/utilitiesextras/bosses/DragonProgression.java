package nadiendev.utilitiesextras.bosses;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.SpikeFeature;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Ender Dragon levels: one more for each dragon killed in the world. */
public final class DragonProgression {

    public static final String ID = "ender_dragon";

    private static final String CRYSTALS_RESTORED = "utilitiesextras:crystals_restored";

    private static final Map<EnderDragon, State> STATES = new WeakHashMap<>();

    private static final class State {
        private int fireballCooldown = 200;
        private int minionCooldown = 200;
    }

    private DragonProgression() {
    }

    private static boolean active() {
        return BossesServerConfig.enabled(BossesServerConfig.DRAGON_ENABLED);
    }

    static void onJoin(ServerLevel level, EnderDragon dragon) {
        if (!active() || Bosses.hasLevel(dragon)) {
            return;
        }
        int bossLevel = BossesServerConfig.DRAGON_PROGRESSION.get()
                ? Math.min(BossProgress.get(level.getServer()).kills(ID), BossesServerConfig.DRAGON_MAX_LEVEL.get())
                : 0;
        Bosses.setLevel(dragon, bossLevel);
        Bosses.setBaseHealth(dragon, BossesServerConfig.DRAGON_BASE_HEALTH.get()
                + bossLevel * BossesServerConfig.DRAGON_HEALTH_PER_LEVEL.get());
        Bosses.showLevel(dragon, bossLevel);
    }

    static void onTick(ServerLevel level, EnderDragon dragon) {
        if (!active() || !Bosses.hasLevel(dragon) || dragon.isDeadOrDying() || dragon.isNoAi()) {
            return;
        }
        DragonPhaseInstance phase = dragon.getPhaseManager().getCurrentPhase();
        // HOVERING is the idle phase of a dragon summoned by command.
        if (phase.getPhase() == EnderDragonPhase.DYING || phase.getPhase() == EnderDragonPhase.HOVERING) {
            return;
        }
        int bossLevel = Bosses.level(dragon);
        if (dragon.tickCount % 20 == 0 && bossLevel > 0 && dragon.getHealth() < dragon.getMaxHealth()) {
            dragon.heal((float) (bossLevel * BossesServerConfig.DRAGON_REGEN_PER_LEVEL.get()));
        }
        List<ServerPlayer> players = level.getPlayers(player -> player.isAlive() && !player.isCreative()
                && !player.isSpectator() && player.distanceToSqr(dragon) < 150 * 150);
        if (players.isEmpty()) {
            return;
        }
        ServerPlayer target = players.get(dragon.getRandom().nextInt(players.size()));
        State state = STATES.computeIfAbsent(dragon, key -> new State());

        if (phase.isSitting()) {
            sittingBlast(level, dragon, players, bossLevel);
        } else {
            fireball(level, dragon, target, bossLevel, state);
            if (BossesServerConfig.DRAGON_CHARGE.get() && bossLevel >= BossesServerConfig.DRAGON_CHARGE_MIN_LEVEL.get()
                    && dragon.tickCount % 100 == 0 && phase.getPhase() == EnderDragonPhase.HOLDING_PATTERN
                    && dragon.getRandom().nextDouble() < bossLevel * BossesServerConfig.DRAGON_CHARGE_CHANCE.get()) {
                dragon.getPhaseManager().setPhase(EnderDragonPhase.CHARGING_PLAYER);
                dragon.getPhaseManager().getPhase(EnderDragonPhase.CHARGING_PLAYER).setTarget(target.position());
            }
        }
        if (dragon.getDragonFight() != null) {
            minions(level, dragon, target, bossLevel, state);
            restoreCrystals(level, dragon, bossLevel);
        }
    }

    private static void fireball(ServerLevel level, EnderDragon dragon, ServerPlayer target, int bossLevel, State state) {
        if (!BossesServerConfig.DRAGON_FIREBALLS.get() || bossLevel < BossesServerConfig.DRAGON_FIREBALLS_MIN_LEVEL.get()
                || --state.fireballCooldown > 0) {
            return;
        }
        state.fireballCooldown = Math.max(20, BossesServerConfig.DRAGON_FIREBALLS_COOLDOWN.get() * 10 / (10 + bossLevel));
        if (!dragon.hasLineOfSight(target)) {
            return;
        }
        Vec3 origin = dragon.head.position();
        DragonFireball fireball = new DragonFireball(level, dragon, target.position().subtract(origin).normalize());
        fireball.setPos(origin);
        level.addFreshEntity(fireball);
        level.levelEvent(null, 1017, dragon.blockPosition(), 0);
    }

    private static void sittingBlast(ServerLevel level, EnderDragon dragon, List<ServerPlayer> players, int bossLevel) {
        if (!BossesServerConfig.DRAGON_SITTING_BLAST.get()
                || bossLevel < BossesServerConfig.DRAGON_SITTING_BLAST_MIN_LEVEL.get() || dragon.tickCount % 100 != 0) {
            return;
        }
        level.playSound(null, dragon.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 4.0F, 0.7F);
        for (ServerPlayer player : players) {
            if (player.distanceToSqr(dragon) < 12 * 12) {
                player.hurt(level.damageSources().mobAttack(dragon),
                        BossesServerConfig.DRAGON_SITTING_BLAST_DAMAGE.get().floatValue());
                player.knockback(2.5, dragon.getX() - player.getX(), dragon.getZ() - player.getZ());
                player.hurtMarked = true;
            }
        }
    }

    private static void minions(ServerLevel level, EnderDragon dragon, ServerPlayer target, int bossLevel, State state) {
        if (!BossesServerConfig.DRAGON_MINIONS.get() || bossLevel < BossesServerConfig.DRAGON_MINIONS_MIN_LEVEL.get()
                || --state.minionCooldown > 0) {
            return;
        }
        state.minionCooldown = BossesServerConfig.DRAGON_MINIONS_COOLDOWN.get();
        if (Bosses.minions(level, dragon, Shulker.class, 256).size() >= BossesServerConfig.DRAGON_MINIONS_MAX.get()) {
            return;
        }
        double angle = dragon.getRandom().nextDouble() * Math.PI * 2;
        int distance = 12 + dragon.getRandom().nextInt(25);
        BlockPos column = BlockPos.containing(Math.cos(angle) * distance, 0, Math.sin(angle) * distance);
        if (!level.isLoaded(column)) {
            return;
        }
        BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
        if (pos.getY() > level.getMinBuildHeight()) {
            Bosses.summonMinion(level, EntityType.SHULKER, pos, dragon, target);
        }
    }

    private static void restoreCrystals(ServerLevel level, EnderDragon dragon, int bossLevel) {
        int minLevel = BossesServerConfig.DRAGON_CRYSTAL_RESPAWN_MIN_LEVEL.get();
        if (!BossesServerConfig.DRAGON_CRYSTAL_RESPAWN.get() || bossLevel < minLevel
                || dragon.getHealth() > dragon.getMaxHealth() / 2
                || dragon.getPersistentData().getBoolean(CRYSTALS_RESTORED)) {
            return;
        }
        dragon.getPersistentData().putBoolean(CRYSTALS_RESTORED, true);
        int remaining = 1 + (bossLevel - minLevel) / 2;
        for (SpikeFeature.EndSpike spike : SpikeFeature.getSpikesForLevel(level)) {
            BlockPos top = new BlockPos(spike.getCenterX(), spike.getHeight(), spike.getCenterZ());
            if (remaining <= 0 || !level.isLoaded(top)
                    || !level.getEntitiesOfClass(EndCrystal.class, spike.getTopBoundingBox()).isEmpty()) {
                continue;
            }
            level.addFreshEntity(new EndCrystal(level, spike.getCenterX() + 0.5, spike.getHeight() + 1,
                    spike.getCenterZ() + 0.5));
            level.playSound(null, top, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 1.0F, 1.5F);
            remaining--;
        }
    }

    static void onHurt(LivingIncomingDamageEvent event, EnderDragon dragon) {
        if (!active() || !event.getSource().is(DamageTypeTags.IS_EXPLOSION)) {
            return;
        }
        double reduction = Math.min(0.8,
                Bosses.level(dragon) * BossesServerConfig.DRAGON_EXPLOSION_RESISTANCE_PER_LEVEL.get());
        event.setAmount((float) (event.getAmount() * (1 - reduction)));
    }

    static boolean protectsCrystal(EndCrystal crystal, DamageSource source) {
        return active() && BossesServerConfig.DRAGON_CRYSTALS_NO_CHAIN.get()
                && source.is(DamageTypeTags.IS_EXPLOSION) && source.getDirectEntity() instanceof EndCrystal
                && source.getDirectEntity() != crystal;
    }

    static float damageMultiplier(EnderDragon dragon) {
        return active() ? (float) (1 + Bosses.level(dragon) * BossesServerConfig.DRAGON_DAMAGE_PER_LEVEL.get()) : 1;
    }

    static float experienceMultiplier(EnderDragon dragon) {
        return active() ? (float) (1 + Bosses.level(dragon) * BossesServerConfig.DRAGON_XP_PER_LEVEL.get()) : 1;
    }

    /** Called from the mixin: a slain dragon never goes through the death event. */
    public static void onKilled(ServerLevel level, EnderDragon dragon) {
        if (!active() || !Bosses.hasLevel(dragon)) {
            return;
        }
        Bosses.minions(level, dragon, Shulker.class, 256).forEach(Shulker::discard);
        if (BossesServerConfig.DRAGON_PROGRESSION.get()) {
            BossProgress progress = BossProgress.get(level.getServer());
            progress.setKills(ID, Math.max(progress.kills(ID), Bosses.level(dragon) + 1));
        }
    }
}
