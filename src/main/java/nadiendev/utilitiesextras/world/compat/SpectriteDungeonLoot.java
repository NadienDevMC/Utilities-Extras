package nadiendev.utilitiesextras.world.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

/**
 * Re:Spectrite fills the dungeon chests with a loot table right after placing them, but it looks the chest up in a chunk that
 * is still being generated, where the container does not exist yet, so the chests stay empty. The plan of the dungeon keeps the
 * loot table of every chest by position (low, mid or high tier by floor and room), so once the chunk is a real chunk this applies
 * that table again and, with Lootr installed, turns the chest into a Lootr chest. Everything is reflective: no Spectrite classes
 * are linked.
 */
public final class SpectriteDungeonLoot {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static boolean resolved;
    private static boolean failed;
    private static Method isEnabled;
    private static Method getPlan;
    private static Field lootField;

    private SpectriteDungeonLoot() {
    }

    public static void onNewChunk(ServerLevel level, LevelChunk chunk) {
        if (failed || !LootrSupportConfig.enabled(LootrSupportConfig.SPECTRITE_DUNGEON) || !ModList.get().isLoaded("spectrite")) {
            return;
        }
        try {
            if (!resolve() || !(boolean) isEnabled.invoke(null, level)) {
                return;
            }
            Object plan = getPlan.invoke(null, level);
            if (plan == null) {
                return;
            }
            Object loot = lootField.get(plan);
            if (!(loot instanceof Map<?, ?> map) || map.isEmpty()) {
                return;
            }
            apply(chunk, map);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            failed = true;
            LOGGER.warn("Re:Spectrite dungeon loot support disabled: {}", exception.toString());
        }
    }

    private static void apply(LevelChunk chunk, Map<?, ?> map) {
        boolean lootr = LootrSupportConfig.enabled(LootrSupportConfig.ENABLED) && LootrConverter.lootrLoaded();
        boolean spectriteChests = LootrSupportConfig.SPECTRITE_CHESTS.get();
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!(entry.getKey() instanceof BlockPos pos) || !(entry.getValue() instanceof Pair<?, ?> pair)
                    || !(pair.getFirst() instanceof ResourceKey<?> key) || !(pair.getSecond() instanceof Long seed)) {
                continue;
            }
            if (pos.getX() < minX || pos.getX() > minX + 15 || pos.getZ() < minZ || pos.getZ() > minZ + 15) {
                continue;
            }
            @SuppressWarnings("unchecked")
            ResourceKey<LootTable> table = (ResourceKey<LootTable>) key;
            if (!(chunk.getBlockState(pos).getBlock() instanceof ChestBlock)) {
                continue;
            }
            boolean vanilla = chunk.getBlockState(pos).getBlock() == Blocks.CHEST;
            if (lootr && (vanilla || spectriteChests) && !LootrSupportConfig.EXCEPTIONS.get().contains("spectrite:dungeon")
                    && LootrConverter.convert(chunk, pos, table, seed, false)) {
                continue;
            }
            LootrConverter.setLoot(chunk, pos, table, seed);
        }
    }

    private static boolean resolve() throws ReflectiveOperationException {
        if (resolved) {
            return true;
        }
        ClassLoader loader = SpectriteDungeonLoot.class.getClassLoader();
        Class<?> manager = Class.forName("com.samuel.spectrite.world.SpectriteDungeonManager", true, loader);
        Class<?> plan = Class.forName("com.samuel.spectrite.world.SpectriteDungeonManager$Plan", true, loader);
        isEnabled = manager.getMethod("isEnabled", ServerLevel.class);
        getPlan = manager.getMethod("getPlan", ServerLevel.class);
        lootField = plan.getDeclaredField("loot");
        lootField.setAccessible(true);
        resolved = true;
        return true;
    }
}
