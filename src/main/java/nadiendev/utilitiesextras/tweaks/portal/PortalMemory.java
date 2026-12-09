package nadiendev.utilitiesextras.tweaks.portal;

import nadiendev.utilitiesextras.tweaks.TweaksConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import javax.annotation.Nullable;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/**
 * Aprende a dónde llevan los portales de otros mods cuando un jugador los cruza. Preguntárselo al propio
 * portal no sirve: muchos construyen la salida al calcularla.
 */
public final class PortalMemory extends SavedData {

    private static final String NAME = "utilitiesextras_portal_views";
    private static final int MAX_LINKS = 4096;
    /** Tiempo entre tocar el portal y aparecer en otra dimensión. */
    private static final int PENDING_TICKS = 40;
    private static final Map<ServerPlayer, Pending> PENDING = new WeakHashMap<>();

    private record Pending(GlobalPos portal, long tick) {
    }

    public record Link(ResourceKey<Level> dimension, Vec3 anchor, @Nullable Direction.Axis axis, Direction facing) {
    }

    private final Map<GlobalPos, Link> links = new LinkedHashMap<>();

    public static void register(IEventBus gameBus) {
        gameBus.addListener(PortalMemory::onTick);
        gameBus.addListener(PortalMemory::onUse);
        gameBus.addListener(PortalMemory::onChangedDimension);
    }

    private static boolean enabled() {
        return TweaksConfig.isOn(TweaksConfig.PORTAL_VIEW_SERVER) && TweaksConfig.isOn(TweaksConfig.PORTAL_VIEW_MODDED);
    }

    private static void onTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && !player.isSpectator() && enabled()) {
            touch(player, player.blockPosition());
        }
    }

    /** Hay portales que se usan con clic en vez de pisarlos. */
    private static void onUse(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity() instanceof ServerPlayer player && enabled()) {
            touch(player, event.getPos());
        }
    }

    private static void touch(ServerPlayer player, BlockPos pos) {
        if (ModdedPortals.isModdedPortal(player.serverLevel().getBlockState(pos))) {
            PENDING.put(player, new Pending(GlobalPos.of(player.level().dimension(), pos.immutable()),
                    player.server.getTickCount()));
        }
    }

    private static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !enabled()) {
            return;
        }
        Pending pending = PENDING.remove(player);
        if (pending == null || player.server.getTickCount() - pending.tick() > PENDING_TICKS
                || !pending.portal().dimension().equals(event.getFrom())) {
            return;
        }
        ServerLevel from = player.server.getLevel(event.getFrom());
        ServerLevel to = player.serverLevel();
        if (from == null || !from.isLoaded(pending.portal().pos())) {
            return;
        }
        Optional<ModdedPortals.Shape> source = ModdedPortals.isModdedPortal(from.getBlockState(pending.portal().pos()))
                ? ModdedPortals.shape(from, pending.portal().pos(), from::isLoaded)
                : Optional.empty();
        if (source.isEmpty()) {
            return;
        }
        Optional<ModdedPortals.Shape> exit = nearby(to, player.blockPosition());
        Link there = new Link(to.dimension(), exit.map(ModdedPortals.Shape::base).orElse(player.position()),
                exit.map(ModdedPortals.Shape::axis).orElse(null), player.getDirection());
        PortalMemory memory = get(player.server);
        for (BlockPos pos : source.get().blocks()) {
            memory.put(GlobalPos.of(from.dimension(), pos), there);
        }
        // La vuelta: el portal de llegada lleva al de salida
        if (exit.isPresent()) {
            Link back = new Link(from.dimension(), source.get().base(), source.get().axis(),
                    player.getDirection().getOpposite());
            for (BlockPos pos : exit.get().blocks()) {
                memory.put(GlobalPos.of(to.dimension(), pos), back);
            }
        }
    }

    /** Portal de otro mod junto al punto de llegada (muchos dejan al jugador al lado, no dentro). */
    private static Optional<ModdedPortals.Shape> nearby(ServerLevel level, BlockPos center) {
        for (BlockPos pos : BlockPos.withinManhattan(center, 3, 3, 3)) {
            if (level.isLoaded(pos) && ModdedPortals.isModdedPortal(level.getBlockState(pos))) {
                return ModdedPortals.shape(level, pos.immutable(), level::isLoaded);
            }
        }
        return Optional.empty();
    }

    public static PortalMemory get(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(PortalMemory::new, PortalMemory::load), NAME);
    }

    public Optional<Link> find(GlobalPos portal) {
        return Optional.ofNullable(links.get(portal));
    }

    private void put(GlobalPos portal, Link link) {
        links.remove(portal);
        links.put(portal, link);
        Iterator<GlobalPos> oldest = links.keySet().iterator();
        while (links.size() > MAX_LINKS) {
            oldest.next();
            oldest.remove();
        }
        setDirty();
    }

    private static ResourceKey<Level> dimension(String id) {
        return ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(id));
    }

    private static PortalMemory load(CompoundTag tag, HolderLookup.Provider registries) {
        PortalMemory memory = new PortalMemory();
        for (Tag element : tag.getList("links", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) element;
            String axis = entry.getString("axis");
            memory.links.put(GlobalPos.of(dimension(entry.getString("from")), BlockPos.of(entry.getLong("pos"))),
                    new Link(dimension(entry.getString("to")),
                            new Vec3(entry.getDouble("x"), entry.getDouble("y"), entry.getDouble("z")),
                            axis.isEmpty() ? null : Direction.Axis.byName(axis),
                            Direction.from2DDataValue(entry.getInt("facing"))));
        }
        return memory;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        links.forEach((portal, link) -> {
            CompoundTag entry = new CompoundTag();
            entry.putString("from", portal.dimension().location().toString());
            entry.putLong("pos", portal.pos().asLong());
            entry.putString("to", link.dimension().location().toString());
            entry.putDouble("x", link.anchor().x);
            entry.putDouble("y", link.anchor().y);
            entry.putDouble("z", link.anchor().z);
            entry.putString("axis", link.axis() == null ? "" : link.axis().getName());
            entry.putInt("facing", link.facing().get2DDataValue());
            list.add(entry);
        });
        tag.put("links", list);
        return tag;
    }
}
