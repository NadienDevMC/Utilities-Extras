package nadiendev.utilitiesextras.bosses;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Bosses killed in this world: the level of the next one. */
public final class BossProgress extends SavedData {

    private static final String NAME = "utilitiesextras_bosses";
    private static final Factory<BossProgress> FACTORY = new Factory<>(BossProgress::new, BossProgress::load);

    private final CompoundTag kills;

    private BossProgress() {
        this(new CompoundTag());
    }

    private BossProgress(CompoundTag kills) {
        this.kills = kills;
    }

    public static BossProgress get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    private static BossProgress load(CompoundTag tag, HolderLookup.Provider registries) {
        return new BossProgress(tag.getCompound("kills"));
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("kills", kills.copy());
        return tag;
    }

    public int kills(String boss) {
        return kills.getInt(boss);
    }

    public void setKills(String boss, int value) {
        kills.putInt(boss, value);
        setDirty();
    }
}
