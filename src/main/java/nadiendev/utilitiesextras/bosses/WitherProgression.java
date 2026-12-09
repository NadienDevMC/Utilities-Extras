package nadiendev.utilitiesextras.bosses;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.Map;
import java.util.WeakHashMap;

/** Wither health, levels and the abilities unlocked by them. */
public final class WitherProgression {

    public static final String ID = "wither";

    /** Length of the vanilla summoning phase. */
    private static final int SPAWN_TICKS = 220;
    private static final int CHARGE_WINDUP = 20;
    private static final int CHARGE_TICKS = 25;

    /** Ability timers; losing them on reload is harmless. */
    private static final Map<WitherBoss, State> STATES = new WeakHashMap<>();

    private static final class State {
        private int minionCooldown = 100;
        private int chargeCooldown = 200;
        private int chargeTicks;
        private int barrageTicks;
        private Vec3 chargeDirection = Vec3.ZERO;
    }

    private WitherProgression() {
    }

    private static boolean active() {
        return BossesServerConfig.enabled(BossesServerConfig.WITHER_ENABLED);
    }

    static void onJoin(ServerLevel level, WitherBoss wither) {
        if (!active() || Bosses.hasLevel(wither)) {
            return;
        }
        int bossLevel = BossesServerConfig.WITHER_PROGRESSION.get()
                ? Math.min(BossProgress.get(level.getServer()).kills(ID), BossesServerConfig.WITHER_MAX_LEVEL.get())
                : 0;
        Bosses.setLevel(wither, bossLevel);
        Bosses.setBaseHealth(wither, BossesServerConfig.WITHER_BASE_HEALTH.get()
                + bossLevel * BossesServerConfig.WITHER_HEALTH_PER_LEVEL.get());
        Bosses.addBonus(wither, Attributes.ARMOR, "boss_armor", bossLevel * BossesServerConfig.WITHER_ARMOR_PER_LEVEL.get());
        Bosses.addBonus(wither, Attributes.ARMOR_TOUGHNESS, "boss_toughness",
                bossLevel * BossesServerConfig.WITHER_TOUGHNESS_PER_LEVEL.get());
        Bosses.showLevel(wither, bossLevel);
    }

    static void onTick(ServerLevel level, WitherBoss wither) {
        if (!active() || !wither.isAlive() || !Bosses.hasLevel(wither)) {
            return;
        }
        int spawning = wither.getInvulnerableTicks();
        if (spawning > 0) {
            // Vanilla only heals 220 points while spawning, not enough to fill a bigger health bar.
            float max = wither.getMaxHealth();
            float expected = max / 3 + max * 2 / 3 * (SPAWN_TICKS - spawning + 1) / SPAWN_TICKS;
            if (wither.getHealth() < expected) {
                wither.setHealth(expected);
            }
            return;
        }
        if (wither.isNoAi()) {
            return;
        }
        int bossLevel = Bosses.level(wither);
        if (wither.tickCount % 20 == 0) {
            regenerate(wither, bossLevel);
        }
        State state = STATES.computeIfAbsent(wither, key -> new State());
        LivingEntity target = wither.getTarget();
        if (target == null || !target.isAlive()) {
            state.chargeTicks = 0;
            state.barrageTicks = 0;
            return;
        }
        tickMinions(level, wither, target, bossLevel, state);
        tickCharge(level, wither, target, bossLevel, state);
        tickBarrage(level, wither, target, state);
    }

    private static void regenerate(WitherBoss wither, int bossLevel) {
        double amount = bossLevel * BossesServerConfig.WITHER_REGEN_PER_LEVEL.get();
        if (wither.getLastHurtByMob() != null && wither.tickCount - wither.getLastHurtByMobTimestamp() < 60) {
            amount *= BossesServerConfig.WITHER_REGEN_WHEN_HIT.get();
        }
        if (amount > 0) {
            wither.heal((float) amount);
        }
    }

    private static void tickMinions(ServerLevel level, WitherBoss wither, LivingEntity target, int bossLevel, State state) {
        if (!BossesServerConfig.WITHER_MINIONS.get() || bossLevel < BossesServerConfig.WITHER_MINIONS_MIN_LEVEL.get()
                || --state.minionCooldown > 0) {
            return;
        }
        state.minionCooldown = BossesServerConfig.WITHER_MINIONS_COOLDOWN.get();
        int missing = BossesServerConfig.WITHER_MINIONS_MAX.get()
                - Bosses.minions(level, wither, WitherSkeleton.class, 64).size();
        for (int i = 0; i < Math.min(2, missing); i++) {
            BlockPos start = wither.blockPosition().offset(wither.getRandom().nextInt(7) - 3, 0,
                    wither.getRandom().nextInt(7) - 3);
            for (int down = 0; down < 12; down++) {
                BlockPos pos = start.below(down);
                if (level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)
                        && level.noCollision(EntityType.WITHER_SKELETON.getSpawnAABB(
                        pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5))) {
                    Bosses.summonMinion(level, EntityType.WITHER_SKELETON, pos, wither, target);
                    break;
                }
            }
        }
    }

    private static void tickCharge(ServerLevel level, WitherBoss wither, LivingEntity target, int bossLevel, State state) {
        if (state.chargeTicks > 0) {
            state.chargeTicks--;
            if (state.chargeTicks > CHARGE_TICKS) {
                wither.setDeltaMovement(Vec3.ZERO);
                state.chargeDirection = target.position().subtract(wither.position()).normalize();
                return;
            }
            wither.setDeltaMovement(state.chargeDirection.scale(1.2));
            wither.hurtMarked = true;
            AABB area = wither.getBoundingBox().inflate(0.5);
            for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, area,
                    entity -> entity != wither && !Bosses.isMinion(entity))) {
                if (hit.hurt(level.damageSources().mobAttack(wither), BossesServerConfig.WITHER_CHARGE_DAMAGE.get().floatValue())) {
                    hit.knockback(2.0, -state.chargeDirection.x, -state.chargeDirection.z);
                }
            }
            breakBlocks(level, wither, area);
            return;
        }
        if (!BossesServerConfig.WITHER_CHARGE.get() || bossLevel < BossesServerConfig.WITHER_CHARGE_MIN_LEVEL.get()
                || state.barrageTicks > 0 || --state.chargeCooldown > 0) {
            return;
        }
        state.chargeCooldown = BossesServerConfig.WITHER_CHARGE_COOLDOWN.get();
        state.chargeTicks = CHARGE_WINDUP + CHARGE_TICKS;
        level.playSound(null, wither.blockPosition(), SoundEvents.WITHER_AMBIENT, SoundSource.HOSTILE, 3.0F, 0.5F);
    }

    private static void breakBlocks(ServerLevel level, WitherBoss wither, AABB area) {
        if (!EventHooks.canEntityGrief(level, wither)) {
            return;
        }
        BlockPos.betweenClosedStream(area).forEach(pos -> {
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && WitherBoss.canDestroy(state) && state.canEntityDestroy(level, pos, wither)
                    && EventHooks.onEntityDestroyBlock(wither, pos, state)) {
                level.destroyBlock(pos, true, wither);
            }
        });
    }

    private static void tickBarrage(ServerLevel level, WitherBoss wither, LivingEntity target, State state) {
        if (state.barrageTicks <= 0 || --state.barrageTicks % 4 != 0) {
            return;
        }
        Vec3 origin = wither.position().add(0, 3, 0);
        Vec3 direction = target.getEyePosition().subtract(origin).normalize().add(
                wither.getRandom().triangle(0, 0.15), wither.getRandom().triangle(0, 0.1),
                wither.getRandom().triangle(0, 0.15));
        WitherSkull skull = new WitherSkull(level, wither, direction.normalize());
        skull.setPos(origin);
        level.addFreshEntity(skull);
        level.levelEvent(null, 1024, wither.blockPosition(), 0);
    }

    static void onHurt(LivingIncomingDamageEvent event, WitherBoss wither) {
        if (!active() || !BossesServerConfig.WITHER_BARRAGE.get() || wither.getInvulnerableTicks() > 0
                || !(event.getSource().getEntity() instanceof Player)
                || Bosses.level(wither) < BossesServerConfig.WITHER_BARRAGE_MIN_LEVEL.get()
                || wither.getRandom().nextDouble() >= BossesServerConfig.WITHER_BARRAGE_CHANCE.get()) {
            return;
        }
        State state = STATES.computeIfAbsent(wither, key -> new State());
        if (state.barrageTicks <= 0 && state.chargeTicks <= 0) {
            state.barrageTicks = BossesServerConfig.WITHER_BARRAGE_DURATION.get();
        }
    }

    static float damageMultiplier(WitherBoss wither) {
        return active() ? (float) (1 + Bosses.level(wither) * BossesServerConfig.WITHER_DAMAGE_PER_LEVEL.get()) : 1;
    }

    static float experienceMultiplier(WitherBoss wither) {
        return active() ? (float) (1 + Bosses.level(wither) * BossesServerConfig.WITHER_XP_PER_LEVEL.get()) : 1;
    }

    static void onDeath(LivingDeathEvent event, ServerLevel level, WitherBoss wither) {
        if (!active() || !Bosses.hasLevel(wither)) {
            return;
        }
        Bosses.minions(level, wither, WitherSkeleton.class, 128).forEach(WitherSkeleton::discard);
        int bossLevel = Bosses.level(wither);
        float power = (float) (bossLevel * BossesServerConfig.WITHER_DEATH_EXPLOSION_PER_LEVEL.get());
        if (power > 0) {
            level.explode(wither, wither.getX(), wither.getEyeY(), wither.getZ(), power, Level.ExplosionInteraction.MOB);
        }
        if (BossesServerConfig.WITHER_PROGRESSION.get() && (event.getSource().getEntity() instanceof ServerPlayer
                || wither.getKillCredit() instanceof ServerPlayer)) {
            BossProgress progress = BossProgress.get(level.getServer());
            progress.setKills(ID, Math.max(progress.kills(ID), bossLevel + 1));
        }
    }

    static void onDrops(LivingDropsEvent event, WitherBoss wither) {
        if (!active()) {
            return;
        }
        double chance = Bosses.level(wither) * BossesServerConfig.WITHER_STAR_CHANCE_PER_LEVEL.get();
        int stars = (int) chance + (wither.getRandom().nextDouble() < chance % 1 ? 1 : 0);
        if (stars > 0) {
            ItemEntity item = new ItemEntity(wither.level(), wither.getX(), wither.getY(), wither.getZ(),
                    new ItemStack(Items.NETHER_STAR, stars));
            item.setExtendedLifetime();
            event.getDrops().add(item);
        }
    }
}
