package nadiendev.utilitiesextras.bosses;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import nadiendev.utilitiesextras.command.ModCommands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Boss progression: routes the events to each boss. */
public final class BossesModule {

    private BossesModule() {
    }

    public static void init(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, BossesServerConfig.SPEC, "utilitiesextras/bosses-server.toml");
        NeoForge.EVENT_BUS.addListener(BossesModule::onJoin);
        NeoForge.EVENT_BUS.addListener(BossesModule::onTick);
        NeoForge.EVENT_BUS.addListener(BossesModule::onDamage);
        NeoForge.EVENT_BUS.addListener(BossesModule::onDeath);
        NeoForge.EVENT_BUS.addListener(BossesModule::onDrops);
        NeoForge.EVENT_BUS.addListener(BossesModule::onExperience);
        NeoForge.EVENT_BUS.addListener(BossesModule::onInvulnerabilityCheck);
        NeoForge.EVENT_BUS.addListener(ElderGuardianProgression::onBreak);
        NeoForge.EVENT_BUS.addListener(ElderGuardianProgression::onEffect);
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                ModCommands.register(event.getDispatcher(), BossesModule::command));
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (event.getEntity() instanceof WitherBoss wither) {
            WitherProgression.onJoin(level, wither);
        } else if (event.getEntity() instanceof EnderDragon dragon) {
            DragonProgression.onJoin(level, dragon);
        }
    }

    private static void onTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }
        if (entity instanceof WitherBoss wither) {
            WitherProgression.onTick(level, wither);
        } else if (entity instanceof EnderDragon dragon) {
            DragonProgression.onTick(level, dragon);
        } else if (entity instanceof ElderGuardian guardian) {
            ElderGuardianProgression.onTick(level, guardian);
        }
    }

    private static void onDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }
        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof WitherBoss wither && event.getEntity() != wither) {
            event.setAmount(event.getAmount() * WitherProgression.damageMultiplier(wither));
        } else if (attacker instanceof EnderDragon dragon && event.getEntity() != dragon) {
            event.setAmount(event.getAmount() * DragonProgression.damageMultiplier(dragon));
        } else if (attacker instanceof ElderGuardian guardian && event.getEntity() != guardian) {
            ElderGuardianProgression.onAttack(event, guardian);
        }
        if (event.getEntity() instanceof WitherBoss wither) {
            WitherProgression.onHurt(event, wither);
        } else if (event.getEntity() instanceof EnderDragon dragon) {
            DragonProgression.onHurt(event, dragon);
        } else if (event.getEntity() instanceof ElderGuardian guardian) {
            ElderGuardianProgression.onHurt(event, guardian);
        }
    }

    private static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) {
            return;
        }
        if (event.getEntity() instanceof WitherBoss wither) {
            WitherProgression.onDeath(event, level, wither);
        } else if (event.getEntity() instanceof ElderGuardian guardian) {
            ElderGuardianProgression.onDeath(level, guardian);
        }
    }

    private static void onDrops(LivingDropsEvent event) {
        if (Bosses.isMinion(event.getEntity())) {
            event.setCanceled(true);
        } else if (event.getEntity() instanceof WitherBoss wither) {
            WitherProgression.onDrops(event, wither);
        }
    }

    private static void onExperience(LivingExperienceDropEvent event) {
        float multiplier = 1;
        if (Bosses.isMinion(event.getEntity())) {
            event.setCanceled(true);
        } else if (event.getEntity() instanceof WitherBoss wither) {
            multiplier = WitherProgression.experienceMultiplier(wither);
        } else if (event.getEntity() instanceof EnderDragon dragon) {
            multiplier = DragonProgression.experienceMultiplier(dragon);
        } else if (event.getEntity() instanceof ElderGuardian guardian) {
            multiplier = ElderGuardianProgression.experienceMultiplier(guardian);
        }
        if (multiplier != 1) {
            event.setDroppedExperience((int) (event.getDroppedExperience() * multiplier));
        }
    }

    private static void onInvulnerabilityCheck(EntityInvulnerabilityCheckEvent event) {
        if (event.getEntity() instanceof EndCrystal crystal
                && DragonProgression.protectsCrystal(crystal, event.getSource())) {
            event.setInvulnerable(true);
        }
    }

    /** {@code bosses level <boss> [value]}: reads or sets the level of the next boss. */
    private static LiteralArgumentBuilder<CommandSourceStack> command() {
        LiteralArgumentBuilder<CommandSourceStack> level = Commands.literal("level");
        for (String boss : new String[]{WitherProgression.ID, DragonProgression.ID}) {
            level.then(Commands.literal(boss)
                    .executes(context -> show(context.getSource(), boss))
                    .then(Commands.argument("value", IntegerArgumentType.integer(0, 100)).executes(context -> {
                        BossProgress.get(context.getSource().getServer())
                                .setKills(boss, IntegerArgumentType.getInteger(context, "value"));
                        return show(context.getSource(), boss);
                    })));
        }
        return Commands.literal("bosses").requires(source -> source.hasPermission(2)).then(level);
    }

    private static int show(CommandSourceStack source, String boss) {
        int value = BossProgress.get(source.getServer()).kills(boss);
        source.sendSuccess(() -> Component.translatable("commands.utilitiesextras.bosses.level",
                Component.translatable("entity.minecraft." + boss), value), true);
        return value;
    }
}
