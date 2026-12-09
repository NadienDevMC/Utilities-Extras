package nadiendev.utilitiesextras.tweaks;

import com.mojang.authlib.GameProfile;
import dev.ftb.mods.ftbchunks.api.ClaimedChunk;
import dev.ftb.mods.ftbchunks.api.FTBChunksAPI;
import dev.ftb.mods.ftblibrary.math.ChunkDimPos;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.Team;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Única clase que toca la API de FTB: no se debe cargar si el mod falta. */
final class FtbClaims {

    private FtbClaims() {
    }

    static boolean isClaimed(ResourceKey<Level> dimension, ChunkPos pos) {
        return FTBChunksAPI.api().isManagerLoaded()
                && FTBChunksAPI.api().getManager().getChunk(new ChunkDimPos(dimension, pos)) != null;
    }

    static int listAll(CommandSourceStack source) {
        if (!FTBChunksAPI.api().isManagerLoaded()) {
            return 0;
        }
        return report(source, FTBChunksAPI.api().getManager().getAllClaimedChunks());
    }

    static int listPlayer(CommandSourceStack source, GameProfile profile) {
        if (!FTBChunksAPI.api().isManagerLoaded() || !FTBTeamsAPI.api().isManagerLoaded()) {
            return 0;
        }
        Optional<Team> team = FTBTeamsAPI.api().getManager().getTeamForPlayerID(profile.getId());
        List<ClaimedChunk> claims = new ArrayList<>();
        if (team.isPresent()) {
            for (ClaimedChunk chunk : FTBChunksAPI.api().getManager().getAllClaimedChunks()) {
                if (chunk.getTeamData().getTeam().getId().equals(team.get().getId())) {
                    claims.add(chunk);
                }
            }
        }
        return report(source, claims);
    }

    /** Agrupa los chunks contiguos del mismo equipo y muestra el centro de cada zona. */
    private static int report(CommandSourceStack source, Collection<? extends ClaimedChunk> claims) {
        if (claims.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("utilitiesextras.claims.none"), false);
            return 0;
        }
        Map<Team, Map<ResourceKey<Level>, Set<ChunkPos>>> grouped = new LinkedHashMap<>();
        for (ClaimedChunk claim : claims) {
            grouped.computeIfAbsent(claim.getTeamData().getTeam(), team -> new LinkedHashMap<>())
                    .computeIfAbsent(claim.getPos().dimension(), dimension -> new HashSet<>())
                    .add(claim.getPos().chunkPos());
        }
        grouped.forEach((team, dimensions) -> {
            source.sendSuccess(() -> Component.empty().append(team.getName()).withStyle(ChatFormatting.GOLD), false);
            dimensions.forEach((dimension, chunks) -> reportAreas(source, dimension, chunks));
        });
        return claims.size();
    }

    private static void reportAreas(CommandSourceStack source, ResourceKey<Level> dimension, Set<ChunkPos> chunks) {
        Set<ChunkPos> pending = new HashSet<>(chunks);
        while (!pending.isEmpty()) {
            Deque<ChunkPos> queue = new ArrayDeque<>();
            ChunkPos first = pending.iterator().next();
            pending.remove(first);
            queue.add(first);
            List<ChunkPos> area = new ArrayList<>();
            while (!queue.isEmpty()) {
                ChunkPos current = queue.poll();
                area.add(current);
                for (ChunkPos next : new ChunkPos[]{
                        new ChunkPos(current.x + 1, current.z), new ChunkPos(current.x - 1, current.z),
                        new ChunkPos(current.x, current.z + 1), new ChunkPos(current.x, current.z - 1)}) {
                    if (pending.remove(next)) {
                        queue.add(next);
                    }
                }
            }
            int x = (int) Math.round(area.stream().mapToInt(ChunkPos::getMiddleBlockX).average().orElse(0));
            int z = (int) Math.round(area.stream().mapToInt(ChunkPos::getMiddleBlockZ).average().orElse(0));
            String command = "/execute in " + dimension.location() + " run tp @s " + x + " ~ " + z;
            source.sendSuccess(() -> Component.translatable("utilitiesextras.claims.area",
                            dimension.location().toString(), x, z, area.size())
                    .withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command))), false);
        }
    }
}
