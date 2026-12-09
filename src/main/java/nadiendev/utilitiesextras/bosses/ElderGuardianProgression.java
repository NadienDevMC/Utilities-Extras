package nadiendev.utilitiesextras.bosses;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Killing an Elder Guardian strengthens the ones left around it. */
public final class ElderGuardianProgression {

    private static final int RANGE = 64;

    private ElderGuardianProgression() {
    }

    private static boolean active() {
        return BossesServerConfig.enabled(BossesServerConfig.ELDER_ENABLED);
    }

    /** Elder Guardians from spawners are not part of the progression. */
    private static boolean counts(ElderGuardian guardian) {
        return guardian.getSpawnType() != MobSpawnType.SPAWNER && guardian.getSpawnType() != MobSpawnType.TRIAL_SPAWNER;
    }

    static void onDeath(ServerLevel level, ElderGuardian dead) {
        if (!active() || !counts(dead)) {
            return;
        }
        Bosses.minions(level, dead, Guardian.class, RANGE).forEach(Guardian::discard);
        int max = BossesServerConfig.ELDER_MAX_LEVEL.get();
        for (ElderGuardian other : level.getEntitiesOfClass(ElderGuardian.class, dead.getBoundingBox().inflate(RANGE),
                guardian -> guardian != dead && guardian.isAlive() && counts(guardian))) {
            // Deaths in any order still add up.
            int bossLevel = Math.min(Math.max(Bosses.level(dead), Bosses.level(other)) + 1, max);
            apply(other, bossLevel);
            level.playSound(null, other.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 2.0F, 0.5F);
        }
    }

    private static void apply(ElderGuardian guardian, int bossLevel) {
        int previous = Bosses.level(guardian);
        if (bossLevel <= previous) {
            return;
        }
        Bosses.setLevel(guardian, bossLevel);
        float ratio = guardian.getHealth() / guardian.getMaxHealth();
        Bosses.addBonus(guardian, Attributes.MAX_HEALTH, "boss_health",
                bossLevel * BossesServerConfig.ELDER_HEALTH_PER_LEVEL.get());
        guardian.setHealth(guardian.getMaxHealth() * ratio);
        double absorption = bossLevel * BossesServerConfig.ELDER_ABSORPTION_PER_LEVEL.get();
        Bosses.addBonus(guardian, Attributes.MAX_ABSORPTION, "boss_absorption", absorption);
        guardian.setAbsorptionAmount((float) absorption);
        // An automatic name from the previous level is replaced.
        if (previous > 0 && BossesServerConfig.SHOW_LEVEL_IN_NAME.get()) {
            guardian.setCustomName(null);
        }
        Bosses.showLevel(guardian, bossLevel);
    }

    static void onTick(ServerLevel level, ElderGuardian guardian) {
        if (!active() || !BossesServerConfig.ELDER_MINIONS.get() || !guardian.isAlive() || guardian.isNoAi()
                || Bosses.level(guardian) < 1
                || guardian.tickCount % BossesServerConfig.ELDER_MINIONS_COOLDOWN.get() != 0) {
            return;
        }
        Player target = level.getNearestPlayer(guardian.getX(), guardian.getY(), guardian.getZ(), 24, true);
        if (target != null && !target.isSpectator() && Bosses.minions(level, guardian, Guardian.class, 32).size()
                < BossesServerConfig.ELDER_MINIONS_MAX.get()) {
            Bosses.summonMinion(level, EntityType.GUARDIAN, guardian.blockPosition(), guardian, target);
        }
    }

    static void onHurt(LivingIncomingDamageEvent event, ElderGuardian guardian) {
        if (active()) {
            double reduction = Math.min(0.8,
                    Bosses.level(guardian) * BossesServerConfig.ELDER_RESISTANCE_PER_LEVEL.get());
            event.setAmount((float) (event.getAmount() * (1 - reduction)));
        }
    }

    static void onAttack(LivingIncomingDamageEvent event, ElderGuardian guardian) {
        if (!active()) {
            return;
        }
        int bossLevel = Bosses.level(guardian);
        event.setAmount((float) (event.getAmount() * (1 + bossLevel * BossesServerConfig.ELDER_DAMAGE_PER_LEVEL.get())));
        guardian.heal((float) (bossLevel * BossesServerConfig.ELDER_HEAL_ON_ATTACK_PER_LEVEL.get()));
    }

    static float experienceMultiplier(ElderGuardian guardian) {
        return active() ? (float) (1 + Bosses.level(guardian) * BossesServerConfig.ELDER_XP_PER_LEVEL.get()) : 1;
    }

    private static boolean protectedArea(LivingEntity entity) {
        return active() && BossesServerConfig.ELDER_PROTECT_MONUMENT.get()
                && !entity.level().getEntitiesOfClass(ElderGuardian.class,
                entity.getBoundingBox().inflate(BossesServerConfig.ELDER_PROTECT_RANGE.get()),
                guardian -> guardian.isAlive() && counts(guardian)).isEmpty();
    }

    static void onBreak(BlockEvent.BreakEvent event) {
        if (!event.getPlayer().isCreative() && protectedArea(event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    static void onEffect(MobEffectEvent.Applicable event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide
                && event.getEffectInstance() != null && event.getEffectInstance().is(MobEffects.DIG_SLOWDOWN)
                && protectedArea(player)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }
}
