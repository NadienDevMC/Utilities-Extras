package nadiendev.utilitiesextras.bosses;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Boss progression. Read the values live, never copy them into static fields. */
public final class BossesServerConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final String KEY = "utilitiesextras.configuration.bosses.";

    public static final ModConfigSpec.BooleanValue SHOW_LEVEL_IN_NAME;

    public static final ModConfigSpec.BooleanValue WITHER_ENABLED;
    public static final ModConfigSpec.DoubleValue WITHER_BASE_HEALTH;
    public static final ModConfigSpec.BooleanValue WITHER_PROGRESSION;
    public static final ModConfigSpec.IntValue WITHER_MAX_LEVEL;
    public static final ModConfigSpec.DoubleValue WITHER_HEALTH_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue WITHER_DAMAGE_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue WITHER_ARMOR_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue WITHER_TOUGHNESS_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue WITHER_REGEN_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue WITHER_REGEN_WHEN_HIT;
    public static final ModConfigSpec.DoubleValue WITHER_XP_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue WITHER_STAR_CHANCE_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue WITHER_DEATH_EXPLOSION_PER_LEVEL;
    public static final ModConfigSpec.BooleanValue WITHER_MINIONS;
    public static final ModConfigSpec.IntValue WITHER_MINIONS_MIN_LEVEL;
    public static final ModConfigSpec.IntValue WITHER_MINIONS_COOLDOWN;
    public static final ModConfigSpec.IntValue WITHER_MINIONS_MAX;
    public static final ModConfigSpec.BooleanValue WITHER_BARRAGE;
    public static final ModConfigSpec.IntValue WITHER_BARRAGE_MIN_LEVEL;
    public static final ModConfigSpec.DoubleValue WITHER_BARRAGE_CHANCE;
    public static final ModConfigSpec.IntValue WITHER_BARRAGE_DURATION;
    public static final ModConfigSpec.BooleanValue WITHER_CHARGE;
    public static final ModConfigSpec.IntValue WITHER_CHARGE_MIN_LEVEL;
    public static final ModConfigSpec.IntValue WITHER_CHARGE_COOLDOWN;
    public static final ModConfigSpec.DoubleValue WITHER_CHARGE_DAMAGE;

    public static final ModConfigSpec.BooleanValue DRAGON_ENABLED;
    public static final ModConfigSpec.DoubleValue DRAGON_BASE_HEALTH;
    public static final ModConfigSpec.BooleanValue DRAGON_PROGRESSION;
    public static final ModConfigSpec.IntValue DRAGON_MAX_LEVEL;
    public static final ModConfigSpec.DoubleValue DRAGON_HEALTH_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue DRAGON_DAMAGE_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue DRAGON_EXPLOSION_RESISTANCE_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue DRAGON_REGEN_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue DRAGON_XP_PER_LEVEL;
    public static final ModConfigSpec.BooleanValue DRAGON_CRYSTALS_NO_CHAIN;
    public static final ModConfigSpec.BooleanValue DRAGON_FIREBALLS;
    public static final ModConfigSpec.IntValue DRAGON_FIREBALLS_MIN_LEVEL;
    public static final ModConfigSpec.IntValue DRAGON_FIREBALLS_COOLDOWN;
    public static final ModConfigSpec.BooleanValue DRAGON_CHARGE;
    public static final ModConfigSpec.IntValue DRAGON_CHARGE_MIN_LEVEL;
    public static final ModConfigSpec.DoubleValue DRAGON_CHARGE_CHANCE;
    public static final ModConfigSpec.BooleanValue DRAGON_MINIONS;
    public static final ModConfigSpec.IntValue DRAGON_MINIONS_MIN_LEVEL;
    public static final ModConfigSpec.IntValue DRAGON_MINIONS_COOLDOWN;
    public static final ModConfigSpec.IntValue DRAGON_MINIONS_MAX;
    public static final ModConfigSpec.BooleanValue DRAGON_CRYSTAL_RESPAWN;
    public static final ModConfigSpec.IntValue DRAGON_CRYSTAL_RESPAWN_MIN_LEVEL;
    public static final ModConfigSpec.BooleanValue DRAGON_SITTING_BLAST;
    public static final ModConfigSpec.IntValue DRAGON_SITTING_BLAST_MIN_LEVEL;
    public static final ModConfigSpec.DoubleValue DRAGON_SITTING_BLAST_DAMAGE;

    public static final ModConfigSpec.BooleanValue ELDER_ENABLED;
    public static final ModConfigSpec.IntValue ELDER_MAX_LEVEL;
    public static final ModConfigSpec.DoubleValue ELDER_HEALTH_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue ELDER_ABSORPTION_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue ELDER_DAMAGE_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue ELDER_RESISTANCE_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue ELDER_HEAL_ON_ATTACK_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue ELDER_XP_PER_LEVEL;
    public static final ModConfigSpec.BooleanValue ELDER_MINIONS;
    public static final ModConfigSpec.IntValue ELDER_MINIONS_COOLDOWN;
    public static final ModConfigSpec.IntValue ELDER_MINIONS_MAX;
    public static final ModConfigSpec.BooleanValue ELDER_PROTECT_MONUMENT;
    public static final ModConfigSpec.IntValue ELDER_PROTECT_RANGE;

    public static final ModConfigSpec SPEC;

    static {
        SHOW_LEVEL_IN_NAME = bool("showLevelInName", true, "Show the level of a boss next to its name.");

        section("wither");
        WITHER_ENABLED = bool("enabled", true, "Change the Wither. Disabled: fully vanilla.");
        WITHER_BASE_HEALTH = number("baseHealth", 600, 1, 1_000_000,
                "Health of a level 0 Wither (vanilla 300). Vanilla caps max health at 1024.");
        WITHER_PROGRESSION = bool("progression", true, "Each Wither killed by a player makes the next one stronger.");
        WITHER_MAX_LEVEL = whole("maxLevel", 8, 0, 100, "Highest Wither level.");
        WITHER_HEALTH_PER_LEVEL = number("healthPerLevel", 50, 0, 10_000, "Extra health per level.");
        WITHER_DAMAGE_PER_LEVEL = number("damagePerLevel", 0.05, 0, 10, "Extra damage dealt per level (0.05 = 5%).");
        WITHER_ARMOR_PER_LEVEL = number("armorPerLevel", 1, 0, 30, "Extra armor per level.");
        WITHER_TOUGHNESS_PER_LEVEL = number("toughnessPerLevel", 0.5, 0, 20, "Extra armor toughness per level.");
        WITHER_REGEN_PER_LEVEL = number("regenPerLevel", 0.25, 0, 100, "Extra health regenerated per second per level.");
        WITHER_REGEN_WHEN_HIT = number("regenWhenHitFactor", 0.25, 0, 1, "Factor of the extra regeneration shortly after being hit.");
        WITHER_XP_PER_LEVEL = number("xpPerLevel", 0.25, 0, 100, "Extra experience per level (0.25 = 25%).");
        WITHER_STAR_CHANCE_PER_LEVEL = number("extraStarChancePerLevel", 0.1, 0, 10,
                "Chance per level of an extra Nether Star. Above 1 guarantees stars.");
        WITHER_DEATH_EXPLOSION_PER_LEVEL = number("deathExplosionPerLevel", 0.5, 0, 10,
                "Explosion power per level when the Wither dies. 0 disables it.");
        WITHER_MINIONS = bool("minions", true, "The Wither summons Wither Skeletons without drops.");
        WITHER_MINIONS_MIN_LEVEL = whole("minionsMinLevel", 1, 0, 100, "Level needed to summon minions.");
        WITHER_MINIONS_COOLDOWN = whole("minionsCooldown", 400, 20, 72_000, "Ticks between summons.");
        WITHER_MINIONS_MAX = whole("minionsMax", 4, 1, 32, "Maximum minions alive.");
        WITHER_BARRAGE = bool("barrage", true, "A hurt Wither may fire a burst of skulls.");
        WITHER_BARRAGE_MIN_LEVEL = whole("barrageMinLevel", 2, 0, 100, "Level needed for the barrage.");
        WITHER_BARRAGE_CHANCE = number("barrageChance", 0.08, 0, 1, "Chance to start a barrage when hurt.");
        WITHER_BARRAGE_DURATION = whole("barrageDuration", 60, 10, 1200, "Barrage duration in ticks.");
        WITHER_CHARGE = bool("charge", true, "The Wither charges at its target, breaking blocks if mob griefing is on.");
        WITHER_CHARGE_MIN_LEVEL = whole("chargeMinLevel", 3, 0, 100, "Level needed to charge.");
        WITHER_CHARGE_COOLDOWN = whole("chargeCooldown", 300, 40, 72_000, "Ticks between charges.");
        WITHER_CHARGE_DAMAGE = number("chargeDamage", 12, 0, 1000, "Damage of a charge hit.");
        BUILDER.pop();

        section("dragon");
        DRAGON_ENABLED = bool("enabled", true, "Change the Ender Dragon. Disabled: fully vanilla.");
        DRAGON_BASE_HEALTH = number("baseHealth", 200, 1, 1_000_000,
                "Health of a level 0 Ender Dragon (vanilla 200). Vanilla caps max health at 1024.");
        DRAGON_PROGRESSION = bool("progression", true, "Each Ender Dragon killed makes the next one stronger.");
        DRAGON_MAX_LEVEL = whole("maxLevel", 8, 0, 100, "Highest Ender Dragon level.");
        DRAGON_HEALTH_PER_LEVEL = number("healthPerLevel", 100, 0, 10_000, "Extra health per level.");
        DRAGON_DAMAGE_PER_LEVEL = number("damagePerLevel", 0.08, 0, 10, "Extra damage dealt per level (0.08 = 8%).");
        DRAGON_EXPLOSION_RESISTANCE_PER_LEVEL = number("explosionResistancePerLevel", 0.07, 0, 1,
                "Explosion damage reduction per level (capped at 80%).");
        DRAGON_REGEN_PER_LEVEL = number("regenPerLevel", 0.25, 0, 100, "Health regenerated per second per level.");
        DRAGON_XP_PER_LEVEL = number("xpPerLevel", 0.25, 0, 100, "Extra experience per level (0.25 = 25%).");
        DRAGON_CRYSTALS_NO_CHAIN = bool("crystalsNoChainExplosion", true, "An exploding End Crystal does not destroy other crystals.");
        DRAGON_FIREBALLS = bool("fireballs", true, "The flying dragon shoots extra fireballs at players.");
        DRAGON_FIREBALLS_MIN_LEVEL = whole("fireballsMinLevel", 1, 0, 100, "Level needed for extra fireballs.");
        DRAGON_FIREBALLS_COOLDOWN = whole("fireballsCooldown", 240, 20, 72_000, "Ticks between extra fireballs (shorter at higher levels).");
        DRAGON_CHARGE = bool("charge", true, "The dragon charges at players more often.");
        DRAGON_CHARGE_MIN_LEVEL = whole("chargeMinLevel", 2, 0, 100, "Level needed for extra charges.");
        DRAGON_CHARGE_CHANCE = number("chargeChancePerLevel", 0.03, 0, 1, "Chance per level, checked every 5 seconds, to charge.");
        DRAGON_MINIONS = bool("minions", true, "Shulkers without drops appear on the island during the fight.");
        DRAGON_MINIONS_MIN_LEVEL = whole("minionsMinLevel", 3, 0, 100, "Level needed for Shulker minions.");
        DRAGON_MINIONS_COOLDOWN = whole("minionsCooldown", 600, 20, 72_000, "Ticks between summons.");
        DRAGON_MINIONS_MAX = whole("minionsMax", 6, 1, 32, "Maximum minions alive.");
        DRAGON_CRYSTAL_RESPAWN = bool("crystalRespawn", true, "Once per fight, below half health, the dragon restores End Crystals.");
        DRAGON_CRYSTAL_RESPAWN_MIN_LEVEL = whole("crystalRespawnMinLevel", 4, 0, 100, "Level needed to restore crystals.");
        DRAGON_SITTING_BLAST = bool("sittingBlast", true, "The perched dragon periodically blows nearby players away.");
        DRAGON_SITTING_BLAST_MIN_LEVEL = whole("sittingBlastMinLevel", 5, 0, 100, "Level needed for the blast.");
        DRAGON_SITTING_BLAST_DAMAGE = number("sittingBlastDamage", 8, 0, 1000, "Damage of the blast.");
        BUILDER.pop();

        section("elderGuardian");
        ELDER_ENABLED = bool("enabled", true, "Each Elder Guardian killed strengthens the others of its monument.");
        ELDER_MAX_LEVEL = whole("maxLevel", 2, 0, 20, "Highest Elder Guardian level.");
        ELDER_HEALTH_PER_LEVEL = number("healthPerLevel", 40, 0, 900, "Extra health per level (base 80).");
        ELDER_ABSORPTION_PER_LEVEL = number("absorptionPerLevel", 10, 0, 1000, "Absorption points per level.");
        ELDER_DAMAGE_PER_LEVEL = number("damagePerLevel", 0.25, 0, 10, "Extra damage dealt per level (0.25 = 25%).");
        ELDER_RESISTANCE_PER_LEVEL = number("resistancePerLevel", 0.1, 0, 1, "Damage reduction per level (capped at 80%).");
        ELDER_HEAL_ON_ATTACK_PER_LEVEL = number("healOnAttackPerLevel", 4, 0, 1000, "Health recovered when it hurts someone, per level.");
        ELDER_XP_PER_LEVEL = number("xpPerLevel", 0.5, 0, 100, "Extra experience per level (0.5 = 50%).");
        ELDER_MINIONS = bool("minions", true, "Levelled Elder Guardians call Guardians without drops.");
        ELDER_MINIONS_COOLDOWN = whole("minionsCooldown", 400, 20, 72_000, "Ticks between summons.");
        ELDER_MINIONS_MAX = whole("minionsMax", 4, 1, 32, "Maximum minions alive.");
        ELDER_PROTECT_MONUMENT = bool("protectMonument", false,
                "Players cannot break blocks near an Elder Guardian, and it stops giving Mining Fatigue.");
        ELDER_PROTECT_RANGE = whole("protectRange", 48, 8, 128, "Range of the monument protection.");
        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    private BossesServerConfig() {
    }

    private static void section(String name) {
        BUILDER.translation(KEY + name).push(name);
    }

    private static ModConfigSpec.BooleanValue bool(String name, boolean value, String comment) {
        return BUILDER.comment(comment).translation(KEY + name).define(name, value);
    }

    private static ModConfigSpec.IntValue whole(String name, int value, int min, int max, String comment) {
        return BUILDER.comment(comment).translation(KEY + name).defineInRange(name, value, min, max);
    }

    private static ModConfigSpec.DoubleValue number(String name, double value, double min, double max, String comment) {
        return BUILDER.comment(comment).translation(KEY + name).defineInRange(name, value, min, max);
    }

    /** False while the config is not loaded, so every feature stays vanilla. */
    public static boolean enabled(ModConfigSpec.BooleanValue value) {
        return SPEC.isLoaded() && value.get();
    }
}
