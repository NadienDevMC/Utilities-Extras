package nadiendev.utilitiesextras.bosses;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.List;
import java.util.UUID;

/** Shared helpers: level and minion marks live in the persistent data of each entity. */
public final class Bosses {

    private static final String LEVEL = "utilitiesextras:boss_level";
    private static final String MASTER = "utilitiesextras:minion_of";

    private Bosses() {
    }

    public static boolean hasLevel(Entity entity) {
        return entity.getPersistentData().contains(LEVEL);
    }

    public static int level(Entity entity) {
        return entity.getPersistentData().getInt(LEVEL);
    }

    public static void setLevel(Entity entity, int level) {
        entity.getPersistentData().putInt(LEVEL, level);
    }

    public static void showLevel(Entity entity, int level) {
        if (level > 0 && !entity.hasCustomName() && BossesServerConfig.SHOW_LEVEL_IN_NAME.get()) {
            entity.setCustomName(Component.translatable("entity.utilitiesextras.boss_level",
                    entity.getType().getDescription(), level));
        }
    }

    /** Sets the base max health keeping the current health ratio. */
    public static void setBaseHealth(LivingEntity entity, double health) {
        AttributeInstance attribute = entity.getAttribute(Attributes.MAX_HEALTH);
        if (attribute == null) {
            return;
        }
        float ratio = entity.getHealth() / entity.getMaxHealth();
        attribute.setBaseValue(health);
        entity.setHealth(entity.getMaxHealth() * ratio);
    }

    public static void addBonus(LivingEntity entity, Holder<Attribute> attribute, String name, double amount) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance != null) {
            instance.addOrReplacePermanentModifier(new AttributeModifier(UtilitiesExtras.id(name), amount,
                    AttributeModifier.Operation.ADD_VALUE));
        }
    }

    public static boolean isMinion(Entity entity) {
        return entity.getPersistentData().hasUUID(MASTER);
    }

    public static <T extends Mob> List<T> minions(ServerLevel level, Entity master, Class<T> type, double range) {
        UUID id = master.getUUID();
        return level.getEntitiesOfClass(type, master.getBoundingBox().inflate(range),
                mob -> isMinion(mob) && mob.getPersistentData().getUUID(MASTER).equals(id));
    }

    public static <T extends Mob> void summonMinion(ServerLevel level, EntityType<T> type, BlockPos pos,
                                                    Entity master, LivingEntity target) {
        if (!level.isLoaded(pos)) {
            return;
        }
        T minion = type.spawn(level, pos, MobSpawnType.MOB_SUMMONED);
        if (minion != null) {
            minion.getPersistentData().putUUID(MASTER, master.getUUID());
            minion.setTarget(target);
        }
    }
}
