package nadiendev.utilitiesextras.content;

import nadiendev.utilitiesextras.client.HudAnchor;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Config del módulo content. Los valores se leen en el momento: recargan solos. */
public final class ContentConfig {

    public static final ModConfigSpec SERVER_SPEC;
    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec STARTUP_SPEC;

    public static final ModConfigSpec.BooleanValue VANILLA_SPEAR_BEHAVIOR;
    public static final ModConfigSpec.BooleanValue VANILLA_SPEAR_DURABILITY;

    public static final ModConfigSpec.BooleanValue TEMPORAL_BOTTLE;
    public static final ModConfigSpec.IntValue TEMPORAL_BOTTLE_MAX_STORED_TIME;
    public static final ModConfigSpec.IntValue TEMPORAL_BOTTLE_MAX_RATE_POWER;
    public static final ModConfigSpec.IntValue TEMPORAL_BOTTLE_USE_SECONDS;
    public static final ModConfigSpec.IntValue TEMPORAL_BOTTLE_RANDOM_TICK;
    public static final ModConfigSpec.BooleanValue MUSIC_DISC_DROPS;
    public static final ModConfigSpec.BooleanValue VANILLA_DISC_DROPS;
    public static final ModConfigSpec.DoubleValue MUSIC_DISC_DROP_CHANCE;
    public static final ModConfigSpec.BooleanValue AVARITIA_SPEARS;
    public static final ModConfigSpec.BooleanValue INFINITY_SPEAR_KILLS;
    public static final ModConfigSpec.BooleanValue NAUTILUS;
    public static final ModConfigSpec.BooleanValue NAUTILUS_NATURAL_SPAWN;
    public static final ModConfigSpec.DoubleValue NAUTILUS_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue ZOMBIE_NAUTILUS_JOCKEY_CHANCE;
    public static final ModConfigSpec.BooleanValue NAUTILUS_ARMOR_LOOT;
    public static final ModConfigSpec.BooleanValue NAUTILUS_DASH;
    public static final ModConfigSpec.BooleanValue NAUTILUS_BREATH_EFFECT;

    public static final ModConfigSpec.BooleanValue MONO_MUSIC_DISCS;
    public static final ModConfigSpec.BooleanValue CAT_SPIN;
    public static final ModConfigSpec.IntValue CAT_SPIN_COOLDOWN_SECONDS;
    public static final ModConfigSpec.BooleanValue CAT_SPIN_OVERLAY;
    public static final ModConfigSpec.EnumValue<HudAnchor> CAT_SPIN_ANCHOR;
    public static final ModConfigSpec.IntValue CAT_SPIN_OFFSET_X;
    public static final ModConfigSpec.IntValue CAT_SPIN_OFFSET_Y;
    public static final ModConfigSpec.BooleanValue CAT_SPIN_RANDOM;
    public static final ModConfigSpec.IntValue CAT_SPIN_JUKEBOX_RADIUS;

    static {
        ModConfigSpec.Builder server = new ModConfigSpec.Builder();
        TEMPORAL_BOTTLE = server.define("temporalBottle", true);
        TEMPORAL_BOTTLE_MAX_STORED_TIME = server.comment("Maximum stored time, in ticks (20 ticks = 1 second)")
                .defineInRange("temporalBottleMaxStoredTime", 622_080_000, 600, 622_080_000);
        TEMPORAL_BOTTLE_MAX_RATE_POWER = server.comment("Maximum acceleration as a power of two (8 = x256)")
                .defineInRange("temporalBottleMaxTimeRatePower", 8, 1, 12);
        TEMPORAL_BOTTLE_USE_SECONDS = server.comment("Duration of each use, in seconds")
                .defineInRange("temporalBottleEachUseDuration", 30, 1, 60);
        TEMPORAL_BOTTLE_RANDOM_TICK = server.comment("Average ticks between random ticks of a block")
                .defineInRange("temporalBottleAverageRandomTick", 1365, 600, 2100);
        MUSIC_DISC_DROPS = server.define("musicDiscDrops", true);
        VANILLA_DISC_DROPS = server.define("vanillaDiscMobDrops", true);
        MUSIC_DISC_DROP_CHANCE = server.defineInRange("musicDiscDropChance", 0.1D, 0.0D, 1.0D);
        AVARITIA_SPEARS = server.define("avaritiaSpears", true);
        INFINITY_SPEAR_KILLS = server.define("infinitySpearKills", true);
        VANILLA_SPEAR_BEHAVIOR = server
                .comment("Make the Spear Core spears behave like the Minecraft 26.1.2 ones")
                .define("vanillaSpearBehavior", true);
        NAUTILUS = server.define("nautilus", true);
        NAUTILUS_NATURAL_SPAWN = server.define("nautilusNaturalSpawn", true);
        NAUTILUS_SPAWN_CHANCE = server.comment("Fraction of natural nautilus spawn attempts that are allowed")
                .defineInRange("nautilusSpawnChance", 1.0D, 0.0D, 1.0D);
        ZOMBIE_NAUTILUS_JOCKEY_CHANCE = server.comment("Chance of a drowned with a trident riding a zombie nautilus")
                .defineInRange("zombieNautilusJockeyChance", 0.5D, 0.0D, 1.0D);
        NAUTILUS_ARMOR_LOOT = server.define("nautilusArmorLoot", true);
        NAUTILUS_DASH = server.define("nautilusDash", true);
        NAUTILUS_BREATH_EFFECT = server.define("nautilusBreathEffect", true);
        SERVER_SPEC = server.build();

        ModConfigSpec.Builder client = new ModConfigSpec.Builder();
        MONO_MUSIC_DISCS = client.define("monoMusicDiscs", true);
        CAT_SPIN = client.define("catSpin", true);
        CAT_SPIN_COOLDOWN_SECONDS = client.defineInRange("catSpinCooldownSeconds", 60, 3, 3600);
        CAT_SPIN_OVERLAY = client.define("catSpinOverlay", true);
        CAT_SPIN_ANCHOR = client.defineEnum("catSpinAnchor", HudAnchor.BOTTOM_RIGHT);
        CAT_SPIN_OFFSET_X = client.defineInRange("catSpinOffsetX", 4, -4000, 4000);
        CAT_SPIN_OFFSET_Y = client.defineInRange("catSpinOffsetY", 4, -4000, 4000);
        CAT_SPIN_RANDOM = client.define("catSpinRandom", false);
        CAT_SPIN_JUKEBOX_RADIUS = client.defineInRange("catSpinJukeboxRadius", 16, 1, 64);
        CLIENT_SPEC = client.build();

        ModConfigSpec.Builder startup = new ModConfigSpec.Builder();
        VANILLA_SPEAR_DURABILITY = startup
                .comment("Vanilla durability for the copper (190) and golden (32) spears. Needs a restart")
                .define("vanillaSpearDurability", true);
        STARTUP_SPEC = startup.build();
    }

    private ContentConfig() {
    }

    /** Valor de la config SERVER, o el de por defecto si todavía no está cargada. */
    public static boolean flag(ModConfigSpec.BooleanValue value) {
        return SERVER_SPEC.isLoaded() ? value.get() : value.getDefault();
    }
}
