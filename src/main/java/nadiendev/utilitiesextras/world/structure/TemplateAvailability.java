package nadiendev.utilitiesextras.world.structure;

import java.io.IOException;
import java.io.Reader;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Las plantillas (.nbt) de las estructuras de compatibilidad pueden no venir en el jar. Una estructura
 * propia solo se genera si todas las plantillas de su primera piscina existen.
 */
public final class TemplateAvailability {

    private static final Map<ResourceLocation, Boolean> CACHE = new ConcurrentHashMap<>();

    private TemplateAvailability() {
    }

    public static void clear() {
        CACHE.clear();
    }

    public static boolean isAvailable(MinecraftServer server, ResourceLocation structure) {
        if (!structure.getNamespace().equals(UtilitiesExtras.MOD_ID)) {
            return true;
        }
        return CACHE.computeIfAbsent(structure, id -> check(server.getResourceManager(), id));
    }

    private static boolean check(ResourceManager manager, ResourceLocation id) {
        Optional<Resource> pool = manager.getResource(id.withPath("worldgen/template_pool/" + id.getPath() + ".json"));
        if (pool.isEmpty()) {
            return true;
        }
        try (Reader reader = pool.get().openAsReader()) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            for (JsonElement entry : json.getAsJsonArray("elements")) {
                JsonObject element = entry.getAsJsonObject().getAsJsonObject("element");
                JsonElement location = element.get("location");
                if (location == null) {
                    continue;
                }
                ResourceLocation template = ResourceLocation.parse(location.getAsString());
                if (manager.getResource(template.withPath("structure/" + template.getPath() + ".nbt")).isEmpty()) {
                    return false;
                }
            }
            return true;
        } catch (IOException | RuntimeException exception) {
            return true;
        }
    }
}
