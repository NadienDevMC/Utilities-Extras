package nadiendev.utilitiesextras.datagen.providers;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

import java.util.List;

/** Every translation of the mod; one instance per locale. Order: en_us, es_es, es_ar, es_mx. */
public class ModLanguageProvider extends LanguageProvider {

    public static final List<String> LOCALES = List.of("en_us", "es_es", "es_ar", "es_mx");

    private final int index;

    public ModLanguageProvider(PackOutput output, String locale) {
        super(output, UtilitiesExtras.MOD_ID, locale);
        this.index = LOCALES.indexOf(locale);
    }

    @Override
    protected void addTranslations() {
        add("utilitiesextras.configuration.title", "Utilities Extras");
        addWorld();
        addStructures();
        addTwilightOres();
        addBosses();
        addTweaks();
        addClient();
        addContent();
        addExtras();
        addMap();
    }

    private void text(String key, String enUs, String esEs, String esAr, String esMx) {
        add(key, switch (index) {
            case 1 -> esEs;
            case 2 -> esAr;
            case 3 -> esMx;
            default -> enUs;
        });
    }

    private void addMap() {
        text("utilitiesextras.configuration.section.utilitiesextras.map.client.toml",
                "FTB Chunks map",
                "Mapa de FTB Chunks",
                "Mapa de FTB Chunks",
                "Mapa de FTB Chunks");
        text("utilitiesextras.configuration.section.utilitiesextras.map.client.toml.title",
                "FTB Chunks map",
                "Mapa de FTB Chunks",
                "Mapa de FTB Chunks",
                "Mapa de FTB Chunks");
        text("utilitiesextras.configuration.section.utilitiesextras.map.server.toml",
                "FTB Chunks map (server)",
                "Mapa de FTB Chunks (servidor)",
                "Mapa de FTB Chunks (servidor)",
                "Mapa de FTB Chunks (servidor)");
        text("utilitiesextras.configuration.section.utilitiesextras.map.server.toml.title",
                "FTB Chunks map (server)",
                "Mapa de FTB Chunks (servidor)",
                "Mapa de FTB Chunks (servidor)",
                "Mapa de FTB Chunks (servidor)");
        text("utilitiesextras.configuration.caveMode",
                "Cave layers",
                "Capas de cuevas",
                "Capas de cuevas",
                "Capas de cuevas");
        text("utilitiesextras.configuration.caveMode.tooltip",
                "Off, automatic (only underground) or always.",
                "Desactivado, automático (solo bajo tierra) o siempre.",
                "Desactivado, automático (solo bajo tierra) o siempre.",
                "Desactivado, automático (solo bajo tierra) o siempre.");
        text("utilitiesextras.configuration.layerHeight",
                "Layer height",
                "Altura de capa",
                "Altura de capa",
                "Altura de capa");
        text("utilitiesextras.configuration.layerHeight.tooltip",
                "Height in blocks of each cave layer.",
                "Altura en bloques de cada capa de cueva.",
                "Altura en bloques de cada capa de cueva.",
                "Altura en bloques de cada capa de cueva.");
        text("utilitiesextras.configuration.scanRadius",
                "Cave scan radius",
                "Radio de lectura de cuevas",
                "Radio de lectura de cuevas",
                "Radio de lectura de cuevas");
        text("utilitiesextras.configuration.scanRadius.tooltip",
                "Radius in chunks around the player.",
                "Radio en chunks alrededor del jugador.",
                "Radio en chunks alrededor del jugador.",
                "Radio en chunks alrededor del jugador.");
        text("utilitiesextras.configuration.chunksPerTick",
                "Chunks per tick",
                "Chunks por tick",
                "Chunks por tick",
                "Chunks por tick");
        text("utilitiesextras.configuration.chunksPerTick.tooltip",
                "Chunks read per tick by the cave map.",
                "Chunks que lee el mapa de cuevas en cada tick.",
                "Chunks que lee el mapa de cuevas en cada tick.",
                "Chunks que lee el mapa de cuevas en cada tick.");
        text("utilitiesextras.configuration.lightShading",
                "Light shading",
                "Sombreado por luz",
                "Sombreado por luz",
                "Sombreado por luz");
        text("utilitiesextras.configuration.lightShading.tooltip",
                "Brighten lit places on the cave map.",
                "Aclara los lugares iluminados en el mapa de cuevas.",
                "Aclara los lugares iluminados en el mapa de cuevas.",
                "Aclara los lugares iluminados en el mapa de cuevas.");
        text("utilitiesextras.configuration.entitiesFollowLayer",
                "Entity icons follow the layer",
                "Iconos de entidades según la capa",
                "Iconos de entidades según la capa",
                "Iconos de entidades según la capa");
        text("utilitiesextras.configuration.entitiesFollowLayer.tooltip",
                "Only show entities of the same cave layer.",
                "Muestra solo las entidades de la misma capa.",
                "Muestra solo las entidades de la misma capa.",
                "Muestra solo las entidades de la misma capa.");
        text("utilitiesextras.configuration.allowCaveMap",
                "Allow cave map",
                "Permitir mapa de cuevas",
                "Permitir mapa de cuevas",
                "Permitir mapa de cuevas");
        text("utilitiesextras.configuration.allowCaveMap.tooltip",
                "Whether players may use the cave layers.",
                "Si los jugadores pueden usar las capas de cuevas.",
                "Si los jugadores pueden usar las capas de cuevas.",
                "Si los jugadores pueden usar las capas de cuevas.");
        text("key.categories.utilitiesextras.map",
                "Utilities Extras: Map",
                "Utilities Extras: Mapa",
                "Utilities Extras: Mapa",
                "Utilities Extras: Mapa");
        text("key.utilitiesextras.cave_mode",
                "Cycle cave map mode",
                "Cambiar modo del mapa de cuevas",
                "Cambiar modo del mapa de cuevas",
                "Cambiar modo del mapa de cuevas");
        text("key.utilitiesextras.cave_layer_up",
                "Cave layer up",
                "Subir capa de cueva",
                "Subir capa de cueva",
                "Subir capa de cueva");
        text("key.utilitiesextras.cave_layer_down",
                "Cave layer down",
                "Bajar capa de cueva",
                "Bajar capa de cueva",
                "Bajar capa de cueva");
        text("message.utilitiesextras.cave_mode.off",
                "Cave map: off",
                "Mapa de cuevas: desactivado",
                "Mapa de cuevas: desactivado",
                "Mapa de cuevas: desactivado");
        text("message.utilitiesextras.cave_mode.auto",
                "Cave map: automatic",
                "Mapa de cuevas: automático",
                "Mapa de cuevas: automático",
                "Mapa de cuevas: automático");
        text("message.utilitiesextras.cave_mode.always",
                "Cave map: always",
                "Mapa de cuevas: siempre",
                "Mapa de cuevas: siempre",
                "Mapa de cuevas: siempre");
        text("message.utilitiesextras.cave_layer",
                "Cave layer: Y %s",
                "Capa de cueva: Y %s",
                "Capa de cueva: Y %s",
                "Capa de cueva: Y %s");
        text("message.utilitiesextras.cave_forbidden",
                "The server does not allow the cave map",
                "El servidor no permite el mapa de cuevas",
                "El servidor no permite el mapa de cuevas",
                "El servidor no permite el mapa de cuevas");
    }

    private void addExtras() {
        text("utilitiesextras.configuration.indexerTicksPerItem",
                "Indexer ticks per item",
                "Ticks por ítem del indexador",
                "Ticks por ítem del indexador",
                "Ticks por ítem del indexador");
        text("utilitiesextras.configuration.indexerAutoReturn",
                "Indexer returns items by itself",
                "El indexador devuelve ítems solo",
                "El indexador devuelve ítems solo",
                "El indexador devuelve ítems solo");
        text("utilitiesextras.configuration.indexerGridPower",
                "Indexer Grid Power use",
                "Consumo de energía GP del indexador",
                "Consumo de energía GP del indexador",
                "Consumo de energía GP del indexador");
        text("gui.utilitiesextras.indexer_gp",
                "%s GP at %s, %s, %s",
                "%s GP en %s, %s, %s",
                "%s GP en %s, %s, %s",
                "%s GP en %s, %s, %s");
        text("gui.utilitiesextras.indexer_sync_on",
                "Search synced with JEI",
                "Buscador sincronizado con JEI",
                "Buscador sincronizado con JEI",
                "Buscador sincronizado con JEI");
        text("gui.utilitiesextras.indexer_sync_off",
                "Search not synced with JEI",
                "Buscador sin sincronizar con JEI",
                "Buscador sin sincronizar con JEI",
                "Buscador sin sincronizar con JEI");
        text("gui.utilitiesextras.indexer_sort_name",
                "Sort by: name",
                "Ordenar por: nombre",
                "Ordenar por: nombre",
                "Ordenar por: nombre");
        text("gui.utilitiesextras.indexer_sort_amount",
                "Sort by: amount",
                "Ordenar por: cantidad",
                "Ordenar por: cantidad",
                "Ordenar por: cantidad");
        text("gui.utilitiesextras.indexer_sort_mod",
                "Sort by: mod",
                "Ordenar por: mod",
                "Ordenar por: mod",
                "Ordenar por: mod");
        text("gui.utilitiesextras.indexer_ascending",
                "Order: ascending",
                "Dirección: ascendente",
                "Dirección: ascendente",
                "Dirección: ascendente");
        text("gui.utilitiesextras.indexer_descending",
                "Order: descending",
                "Dirección: descendente",
                "Dirección: descendente",
                "Dirección: descendente");
        text("utilitiesextras.configuration.section.utilitiesextras.extras.client.toml",
                "Extras (client)",
                "Extras (cliente)",
                "Extras (cliente)",
                "Extras (cliente)");
        text("utilitiesextras.configuration.section.utilitiesextras.extras.client.toml.title",
                "Extras (client)",
                "Extras (cliente)",
                "Extras (cliente)",
                "Extras (cliente)");
        text("utilitiesextras.configuration.indexerSyncJei",
                "Indexer search synced with JEI",
                "Buscador del indexador sincronizado con JEI",
                "Buscador del indexador sincronizado con JEI",
                "Buscador del indexador sincronizado con JEI");
        text("utilitiesextras.configuration.indexerSort",
                "Indexer sort by",
                "Orden del indexador",
                "Orden del indexador",
                "Orden del indexador");
        text("utilitiesextras.configuration.indexerSortDescending",
                "Indexer descending order",
                "Orden descendente del indexador",
                "Orden descendente del indexador",
                "Orden descendente del indexador");
        text("gui.utilitiesextras.indexer_inventories",
                "Connected inventories: %s",
                "Inventarios conectados: %s",
                "Inventarios conectados: %s",
                "Inventarios conectados: %s");
        text("utilitiesextras.configuration.indexer",
                "Indexer",
                "Indexador",
                "Indexador",
                "Indexador");
        text("utilitiesextras.configuration.indexerRemote",
                "Indexer Remote",
                "Mando del indexador",
                "Control del indexador",
                "Control del indexador");
        text("utilitiesextras.configuration.indexerMaxBlocks",
                "Indexer max blocks",
                "Máximo de bloques del indexador",
                "Máximo de bloques del indexador",
                "Máximo de bloques del indexador");
        text("utilitiesextras.configuration.indexerRange",
                "Indexer range",
                "Alcance del indexador",
                "Alcance del indexador",
                "Alcance del indexador");
        text("utilitiesextras.configuration.indexerChainInventories",
                "Indexer follows touching inventories",
                "El indexador sigue inventarios pegados",
                "El indexador sigue inventarios pegados",
                "El indexador sigue inventarios pegados");
        text("utilitiesextras.configuration.indexerRemoteCrossDimension",
                "Remote works across dimensions",
                "El mando funciona entre dimensiones",
                "El control funciona entre dimensiones",
                "El control funciona entre dimensiones");
        text("message.utilitiesextras.indexer_linked",
                "Indexer linked",
                "Indexador vinculado",
                "Indexador vinculado",
                "Indexador vinculado");
        text("message.utilitiesextras.indexer_unreachable",
                "Unable to reach the Indexer",
                "No se puede contactar con el indexador",
                "No se puede contactar con el indexador",
                "No se puede contactar con el indexador");
        text("message.utilitiesextras.indexer_no_ingredients",
                "Unable to find any ingredients",
                "No se encontró ningún ingrediente",
                "No se encontró ningún ingrediente",
                "No se encontró ningún ingrediente");
        text("gui.utilitiesextras.search",
                "Search (@mod)",
                "Buscar (@mod)",
                "Buscar (@mod)",
                "Buscar (@mod)");
        text("itemGroup.utilitiesextras.extras",
                "Utilities Extras: Tools",
                "Utilities Extras: Herramientas",
                "Utilities Extras: Herramientas",
                "Utilities Extras: Herramientas");
        text("utilitiesextras.configuration.section.utilitiesextras.extras.server.toml",
                "Extras (tools and blocks)",
                "Extras (herramientas y bloques)",
                "Extras (herramientas y bloques)",
                "Extras (herramientas y bloques)");
        text("utilitiesextras.configuration.section.utilitiesextras.extras.server.toml.title",
                "Extras (tools and blocks)",
                "Extras (herramientas y bloques)",
                "Extras (herramientas y bloques)",
                "Extras (herramientas y bloques)");
        text("utilitiesextras.configuration.features",
                "Features",
                "Funciones",
                "Funciones",
                "Funciones");
        text("utilitiesextras.configuration.settings",
                "Settings",
                "Ajustes",
                "Ajustes",
                "Ajustes");
        text("utilitiesextras.configuration.precisionShears",
                "Precision Shears",
                "Tijeras de precisión",
                "Tijeras de precisión",
                "Tijeras de precisión");
        text("utilitiesextras.configuration.tradingPost",
                "Trading Post",
                "Puesto de comercio",
                "Puesto de comercio",
                "Puesto de comercio");
        text("utilitiesextras.configuration.sonarGoggles",
                "Sonar Goggles",
                "Gafas sónar",
                "Anteojos sónar",
                "Lentes sónar");
        text("utilitiesextras.configuration.advancedRepeater",
                "Advanced Repeater",
                "Repetidor avanzado",
                "Repetidor avanzado",
                "Repetidor avanzado");
        text("utilitiesextras.configuration.potionVaporizer",
                "Potion Vaporizer",
                "Vaporizador de pociones",
                "Vaporizador de pociones",
                "Vaporizador de pociones");
        text("utilitiesextras.configuration.rainMuffler",
                "Rain Muffler",
                "Silenciador de lluvia",
                "Silenciador de lluvia",
                "Silenciador de lluvia");
        text("utilitiesextras.configuration.fireExtinguisher",
                "Fire Extinguisher",
                "Extintor",
                "Matafuegos",
                "Extintor");
        text("utilitiesextras.configuration.precisionShearsMaxHardness",
                "Shears max block hardness",
                "Dureza máxima para las tijeras",
                "Dureza máxima para las tijeras",
                "Dureza máxima para las tijeras");
        text("utilitiesextras.configuration.precisionShearsCooldown",
                "Shears cooldown (ticks)",
                "Espera de las tijeras (ticks)",
                "Espera de las tijeras (ticks)",
                "Espera de las tijeras (ticks)");
        text("utilitiesextras.configuration.tradingPostRadius",
                "Trading Post radius",
                "Radio del puesto de comercio",
                "Radio del puesto de comercio",
                "Radio del puesto de comercio");
        text("utilitiesextras.configuration.sonarGogglesRadius",
                "Sonar Goggles radius",
                "Radio de las gafas sónar",
                "Radio de los anteojos sónar",
                "Radio de los lentes sónar");
        text("utilitiesextras.configuration.potionVaporizerRadius",
                "Vaporizer radius",
                "Radio del vaporizador",
                "Radio del vaporizador",
                "Radio del vaporizador");
        text("utilitiesextras.configuration.rainMufflerRadius",
                "Rain Muffler radius",
                "Radio del silenciador de lluvia",
                "Radio del silenciador de lluvia",
                "Radio del silenciador de lluvia");
        text("utilitiesextras.configuration.fireExtinguisherRadius",
                "Extinguisher radius",
                "Radio del extintor",
                "Radio del matafuegos",
                "Radio del extintor");
        text("item.utilitiesextras.precision_shears",
                "Precision Shears",
                "Tijeras de precisión",
                "Tijeras de precisión",
                "Tijeras de precisión");
        text("item.utilitiesextras.precision_shears.desc",
                "Right-click a block to pick it up whole",
                "Clic derecho en un bloque para recogerlo entero",
                "Clic derecho en un bloque para recogerlo entero",
                "Clic derecho en un bloque para recogerlo entero");
        text("item.utilitiesextras.sonar_goggles",
                "Sonar Goggles",
                "Gafas sónar",
                "Anteojos sónar",
                "Lentes sónar");
        text("item.utilitiesextras.sonar_goggles.desc",
                "Wear them and hold a block to see it through walls",
                "Póntelas y sostén un bloque para verlo a través de las paredes",
                "Ponételos y sostené un bloque para verlo a través de las paredes",
                "Póntelos y sostén un bloque para verlo a través de las paredes");
        text("item.utilitiesextras.fire_extinguisher",
                "Fire Extinguisher",
                "Extintor",
                "Matafuegos",
                "Extintor");
        text("item.utilitiesextras.fire_extinguisher.desc",
                "Puts out fire where you look",
                "Apaga el fuego donde mires",
                "Apaga el fuego donde mirés",
                "Apaga el fuego donde mires");
        text("block.utilitiesextras.trading_post",
                "Trading Post",
                "Puesto de comercio",
                "Puesto de comercio",
                "Puesto de comercio");
        text("block.utilitiesextras.trading_post.desc",
                "Trade with nearby villagers; sneak-click to switch villager",
                "Comercia con aldeanos cercanos; clic agachado para cambiar",
                "Comerciá con aldeanos cercanos; clic agachado para cambiar",
                "Comercia con aldeanos cercanos; clic agachado para cambiar");
        text("block.utilitiesextras.advanced_repeater",
                "Advanced Repeater",
                "Repetidor avanzado",
                "Repetidor avanzado",
                "Repetidor avanzado");
        text("block.utilitiesextras.advanced_repeater.desc",
                "Click: on delay. Sneak-click: off delay",
                "Clic: retardo de encendido. Agachado: de apagado",
                "Clic: retardo de encendido. Agachado: de apagado",
                "Clic: retardo de encendido. Agachado: de apagado");
        text("block.utilitiesextras.potion_vaporizer",
                "Potion Vaporizer",
                "Vaporizador de pociones",
                "Vaporizador de pociones",
                "Vaporizador de pociones");
        text("block.utilitiesextras.potion_vaporizer.desc",
                "Insert potions to apply them to everyone nearby",
                "Mete pociones para aplicarlas a todos los cercanos",
                "Meté pociones para aplicarlas a todos los cercanos",
                "Mete pociones para aplicarlas a todos los cercanos");
        text("block.utilitiesextras.rain_muffler",
                "Rain Muffler",
                "Silenciador de lluvia",
                "Silenciador de lluvia",
                "Silenciador de lluvia");
        text("block.utilitiesextras.rain_muffler.desc",
                "Silences the sound of rain nearby",
                "Silencia el sonido de la lluvia cercana",
                "Silencia el sonido de la lluvia cercana",
                "Silencia el sonido de la lluvia cercana");
        text("tooltip.utilitiesextras.disabled",
                "Disabled in the config",
                "Desactivado en la configuración",
                "Desactivado en la configuración",
                "Desactivado en la configuración");
        text("message.utilitiesextras.no_villagers",
                "No villagers with trades nearby",
                "No hay aldeanos con ofertas cerca",
                "No hay aldeanos con ofertas cerca",
                "No hay aldeanos con ofertas cerca");
        text("message.utilitiesextras.villager_selected",
                "Villager %s of %s: %s",
                "Aldeano %s de %s: %s",
                "Aldeano %s de %s: %s",
                "Aldeano %s de %s: %s");
        text("message.utilitiesextras.villager_busy",
                "That villager is busy",
                "Ese aldeano está ocupado",
                "Ese aldeano está ocupado",
                "Ese aldeano está ocupado");
        text("message.utilitiesextras.repeater_delay",
                "On: %s ticks, off: %s ticks",
                "Encendido: %s ticks, apagado: %s ticks",
                "Encendido: %s ticks, apagado: %s ticks",
                "Encendido: %s ticks, apagado: %s ticks");
        text("message.utilitiesextras.vaporizer_rejected",
                "It cannot take that potion",
                "No admite esa poción",
                "No admite esa poción",
                "No admite esa poción");
        text("message.utilitiesextras.vaporizer_charge",
                "Remaining charge: %s s",
                "Carga restante: %s s",
                "Carga restante: %s s",
                "Carga restante: %s s");
    }

    private void addWorld() {
        text("block.utilitiesextras.end_frame_portal",
                "End Portal",
                "Portal del End",
                "Portal del End",
                "Portal del End");
        text("message.utilitiesextras.end_portal_eyes",
                "You need %s Eyes of Ender to light this portal",
                "Necesitas %s ojos de ender para encender este portal",
                "Necesitás %s ojos de ender para encender este portal",
                "Necesitas %s ojos de ender para encender este portal");
        text("utilitiesextras.configuration.section.utilitiesextras.world.server.toml",
                "World (gameplay)",
                "Mundo (jugabilidad)",
                "Mundo (jugabilidad)",
                "Mundo (jugabilidad)");
        text("utilitiesextras.configuration.section.utilitiesextras.world.server.toml.title",
                "World (gameplay)",
                "Mundo (jugabilidad)",
                "Mundo (jugabilidad)",
                "Mundo (jugabilidad)");
        text("utilitiesextras.configuration.section.utilitiesextras.world.common.toml",
                "World (dimension depth)",
                "Mundo (profundidad de dimensiones)",
                "Mundo (profundidad de dimensiones)",
                "Mundo (profundidad de dimensiones)");
        text("utilitiesextras.configuration.section.utilitiesextras.world.common.toml.title",
                "World (dimension depth)",
                "Mundo (profundidad de dimensiones)",
                "Mundo (profundidad de dimensiones)",
                "Mundo (profundidad de dimensiones)");
        text("utilitiesextras.configuration.structures",
                "Structures",
                "Estructuras",
                "Estructuras",
                "Estructuras");
        text("utilitiesextras.configuration.anvil",
                "Anvil",
                "Yunque",
                "Yunque",
                "Yunque");
        text("utilitiesextras.configuration.portals",
                "Portals",
                "Portales",
                "Portales",
                "Portales");
        text("utilitiesextras.configuration.depth",
                "Depth",
                "Profundidad",
                "Profundidad",
                "Profundidad");
        text("utilitiesextras.configuration.twilightStructures",
                "Structures in the Twilight Forest",
                "Estructuras en el Bosque Crepuscular",
                "Estructuras en el Bosque Crepuscular",
                "Estructuras en el Bosque Crepuscular");
        text("utilitiesextras.configuration.twilightBiomes",
                "Twilight biomes with structures",
                "Biomas crepusculares con estructuras",
                "Biomas crepusculares con estructuras",
                "Biomas crepusculares con estructuras");
        text("utilitiesextras.configuration.twilightBlacklist",
                "Twilight blacklist",
                "Lista negra del Bosque Crepuscular",
                "Lista negra del Bosque Crepuscular",
                "Lista negra del Bosque Crepuscular");
        text("utilitiesextras.configuration.twilightExcludedSourceBiomes",
                "Excluded source biomes",
                "Biomas de origen excluidos",
                "Biomas de origen excluidos",
                "Biomas de origen excluidos");
        text("utilitiesextras.configuration.twilightLandmarkMargin",
                "Distance to Twilight landmarks",
                "Distancia a los hitos crepusculares",
                "Distancia a los hitos crepusculares",
                "Distancia a los hitos crepusculares");
        text("utilitiesextras.configuration.dimensionRules",
                "Dimension rules",
                "Reglas por dimensión",
                "Reglas por dimensión",
                "Reglas por dimensión");
        text("utilitiesextras.configuration.disableRuinedPortals",
                "Disable ruined portals",
                "Desactivar portales en ruinas",
                "Desactivar portales en ruinas",
                "Desactivar portales en ruinas");
        text("utilitiesextras.configuration.anvilDisenchanting",
                "Anvil disenchanting",
                "Desencantar con yunque",
                "Desencantar con yunque",
                "Desencantar con yunque");
        text("utilitiesextras.configuration.cryingObsidianPortals",
                "Crying obsidian portals",
                "Portales de obsidiana llorosa",
                "Portales de obsidiana llorosa",
                "Portales de obsidiana llorosa");
        text("utilitiesextras.configuration.persistentNetherPortals",
                "Persistent Nether portals",
                "Portales del Nether persistentes",
                "Portales del Nether persistentes",
                "Portales del Nether persistentes");
        text("utilitiesextras.configuration.endFramePortals",
                "Framed End portals",
                "Portales del End con marco",
                "Portales del End con marco",
                "Portales del End con marco");
        text("utilitiesextras.configuration.endFramePortalEyes",
                "Eyes needed",
                "Ojos necesarios",
                "Ojos necesarios",
                "Ojos necesarios");
        text("utilitiesextras.configuration.netherPortalLinkFix",
                "Nether portal linking fix",
                "Arreglo de enlace de portales del Nether",
                "Arreglo de enlace de portales del Nether",
                "Arreglo de enlace de portales del Nether");
        text("utilitiesextras.configuration.netherPortalsEverywhere",
                "Nether portals in every dimension",
                "Portal del Nether en cualquier dimensión",
                "Portal del Nether en cualquier dimensión",
                "Portal del Nether en cualquier dimensión");

        text("utilitiesextras.configuration.endPortalsEverywhere",
                "End portals in every dimension",
                "Portal al End en cualquier dimensión",
                "Portal al End en cualquier dimensión",
                "Portal al End en cualquier dimensión");
        text("utilitiesextras.configuration.bedsInAllDimensions",
                "Beds work in every dimension",
                "Camas en cualquier dimensión",
                "Camas en cualquier dimensión",
                "Camas en cualquier dimensión");

        text("utilitiesextras.configuration.waterInAllDimensions",
                "Water in every dimension",
                "Agua en cualquier dimensión",
                "Agua en cualquier dimensión",
                "Agua en cualquier dimensión");

        text("utilitiesextras.configuration.twilightExtraBiomeChance",
                "Extra Twilight biome share",
                "Proporción de biomas extra en Twilight",
                "Proporción de biomas extra en Twilight",
                "Proporción de biomas extra en Twilight");
        text("utilitiesextras.configuration.twilightExtraBiomeSize",
                "Extra Twilight biome size",
                "Tamaño de los biomas extra en Twilight",
                "Tamaño de los biomas extra en Twilight",
                "Tamaño de los biomas extra en Twilight");
        text("utilitiesextras.configuration.dragonEggEveryKill",
                "Dragon egg on every kill",
                "Huevo de dragón en cada muerte",
                "Huevo de dragón en cada muerte",
                "Huevo de dragón en cada muerte");
        text("utilitiesextras.configuration.witherEscapesUnbreakable",
                "Wither cannot be trapped",
                "El wither no se puede atrapar",
                "El wither no se puede atrapar",
                "El wither no se puede atrapar");
        text("utilitiesextras.configuration.endPortalLinkFix",
                "End portal linking fix",
                "Arreglo de enlace de portales del End",
                "Arreglo de enlace de portales del End",
                "Arreglo de enlace de portales del End");
        text("utilitiesextras.configuration.twilightBotaniaFlora",
                "Botania flora in the Twilight Forest",
                "Flora de Botania en el Bosque Crepuscular",
                "Flora de Botania en el Bosque Crepuscular",
                "Flora de Botania en el Bosque Crepuscular");
        text("utilitiesextras.configuration.twilightBotaniaFlora.tooltip",
                "Botania mystical flowers and mushrooms also generate in the Twilight Forest. Applies when the world is loaded again.",
                "Las flores y setas misticas de Botania tambien se generan en el Bosque Crepuscular. Se aplica al volver a cargar el mundo.",
                "Las flores y setas misticas de Botania tambien se generan en el Bosque Crepuscular. Se aplica al volver a cargar el mundo.",
                "Las flores y setas misticas de Botania tambien se generan en el Bosque Crepuscular. Se aplica al volver a cargar el mundo.");
        text("utilitiesextras.configuration.deepNether",
                "Deep Nether (Y -64)",
                "Nether profundo (Y -64)",
                "Nether profundo (Y -64)",
                "Nether profundo (Y -64)");
        text("utilitiesextras.configuration.deepTwilightForest",
                "Deep Twilight Forest (Y -64)",
                "Bosque Crepuscular profundo (Y -64)",
                "Bosque Crepuscular profundo (Y -64)",
                "Bosque Crepuscular profundo (Y -64)");
    }

    private void addBosses() {
        text("utilitiesextras.configuration.section.utilitiesextras.bosses.server.toml",
                "Bosses (progression)",
                "Jefes (progresión)",
                "Jefes (progresión)",
                "Jefes (progresión)");
        text("utilitiesextras.configuration.section.utilitiesextras.bosses.server.toml.title",
                "Bosses (progression)",
                "Jefes (progresión)",
                "Jefes (progresión)",
                "Jefes (progresión)");
        text("entity.utilitiesextras.boss_level",
                "%s (level %s)",
                "%s (nivel %s)",
                "%s (nivel %s)",
                "%s (nivel %s)");
        text("commands.utilitiesextras.bosses.level",
                "%s: the next one will be level %s (capped by the config)",
                "%s: el próximo será de nivel %s (con el tope de la config)",
                "%s: el próximo será de nivel %s (con el tope de la config)",
                "%s: el próximo será de nivel %s (con el tope de la config)");
        text("utilitiesextras.configuration.bosses.showLevelInName",
                "Show level in name",
                "Mostrar el nivel en el nombre",
                "Mostrar el nivel en el nombre",
                "Mostrar el nivel en el nombre");
        text("utilitiesextras.configuration.bosses.wither",
                "Wither",
                "Wither",
                "Wither",
                "Wither");
        text("utilitiesextras.configuration.bosses.wither.tooltip",
                "Wither settings",
                "Opciones: Wither",
                "Opciones: Wither",
                "Opciones: Wither");
        text("utilitiesextras.configuration.bosses.wither.button",
                "Edit",
                "Editar",
                "Editar",
                "Editar");
        text("utilitiesextras.configuration.bosses.dragon",
                "Ender Dragon",
                "Dragón del End",
                "Dragón del End",
                "Dragón del End");
        text("utilitiesextras.configuration.bosses.dragon.tooltip",
                "Ender Dragon settings",
                "Opciones: Dragón del End",
                "Opciones: Dragón del End",
                "Opciones: Dragón del End");
        text("utilitiesextras.configuration.bosses.dragon.button",
                "Edit",
                "Editar",
                "Editar",
                "Editar");
        text("utilitiesextras.configuration.bosses.elderGuardian",
                "Elder Guardian",
                "Guardián anciano",
                "Guardián anciano",
                "Guardián anciano");
        text("utilitiesextras.configuration.bosses.elderGuardian.tooltip",
                "Elder Guardian settings",
                "Opciones: Guardián anciano",
                "Opciones: Guardián anciano",
                "Opciones: Guardián anciano");
        text("utilitiesextras.configuration.bosses.elderGuardian.button",
                "Edit",
                "Editar",
                "Editar",
                "Editar");
        text("utilitiesextras.configuration.bosses.enabled",
                "Enabled",
                "Activado",
                "Activado",
                "Activado");
        text("utilitiesextras.configuration.bosses.baseHealth",
                "Base health",
                "Vida base",
                "Vida base",
                "Vida base");
        text("utilitiesextras.configuration.bosses.progression",
                "Level progression",
                "Progresión por niveles",
                "Progresión por niveles",
                "Progresión por niveles");
        text("utilitiesextras.configuration.bosses.maxLevel",
                "Maximum level",
                "Nivel máximo",
                "Nivel máximo",
                "Nivel máximo");
        text("utilitiesextras.configuration.bosses.healthPerLevel",
                "Health per level",
                "Vida por nivel",
                "Vida por nivel",
                "Vida por nivel");
        text("utilitiesextras.configuration.bosses.damagePerLevel",
                "Damage per level",
                "Daño por nivel",
                "Daño por nivel",
                "Daño por nivel");
        text("utilitiesextras.configuration.bosses.armorPerLevel",
                "Armor per level",
                "Armadura por nivel",
                "Armadura por nivel",
                "Armadura por nivel");
        text("utilitiesextras.configuration.bosses.toughnessPerLevel",
                "Toughness per level",
                "Dureza de armadura por nivel",
                "Dureza de armadura por nivel",
                "Dureza de armadura por nivel");
        text("utilitiesextras.configuration.bosses.regenPerLevel",
                "Regeneration per level",
                "Regeneración por nivel",
                "Regeneración por nivel",
                "Regeneración por nivel");
        text("utilitiesextras.configuration.bosses.regenWhenHitFactor",
                "Regeneration factor when hit",
                "Factor de regeneración al ser golpeado",
                "Factor de regeneración al ser golpeado",
                "Factor de regeneración al ser golpeado");
        text("utilitiesextras.configuration.bosses.xpPerLevel",
                "Experience per level",
                "Experiencia por nivel",
                "Experiencia por nivel",
                "Experiencia por nivel");
        text("utilitiesextras.configuration.bosses.extraStarChancePerLevel",
                "Extra Nether Star chance per level",
                "Probabilidad de estrella extra por nivel",
                "Probabilidad de estrella extra por nivel",
                "Probabilidad de estrella extra por nivel");
        text("utilitiesextras.configuration.bosses.deathExplosionPerLevel",
                "Death explosion per level",
                "Explosión al morir por nivel",
                "Explosión al morir por nivel",
                "Explosión al morir por nivel");
        text("utilitiesextras.configuration.bosses.minions",
                "Minions",
                "Esbirros",
                "Esbirros",
                "Esbirros");
        text("utilitiesextras.configuration.bosses.minionsMinLevel",
                "Minions: minimum level",
                "Esbirros: nivel mínimo",
                "Esbirros: nivel mínimo",
                "Esbirros: nivel mínimo");
        text("utilitiesextras.configuration.bosses.minionsCooldown",
                "Minions: cooldown (ticks)",
                "Esbirros: espera (ticks)",
                "Esbirros: espera (ticks)",
                "Esbirros: espera (ticks)");
        text("utilitiesextras.configuration.bosses.minionsMax",
                "Minions: maximum",
                "Esbirros: máximo",
                "Esbirros: máximo",
                "Esbirros: máximo");
        text("utilitiesextras.configuration.bosses.barrage",
                "Skull barrage",
                "Ráfaga de calaveras",
                "Ráfaga de calaveras",
                "Ráfaga de calaveras");
        text("utilitiesextras.configuration.bosses.barrageMinLevel",
                "Barrage: minimum level",
                "Ráfaga: nivel mínimo",
                "Ráfaga: nivel mínimo",
                "Ráfaga: nivel mínimo");
        text("utilitiesextras.configuration.bosses.barrageChance",
                "Barrage: chance when hurt",
                "Ráfaga: probabilidad al ser herido",
                "Ráfaga: probabilidad al ser herido",
                "Ráfaga: probabilidad al ser herido");
        text("utilitiesextras.configuration.bosses.barrageDuration",
                "Barrage: duration (ticks)",
                "Ráfaga: duración (ticks)",
                "Ráfaga: duración (ticks)",
                "Ráfaga: duración (ticks)");
        text("utilitiesextras.configuration.bosses.charge",
                "Charge attack",
                "Embestida",
                "Embestida",
                "Embestida");
        text("utilitiesextras.configuration.bosses.chargeMinLevel",
                "Charge: minimum level",
                "Embestida: nivel mínimo",
                "Embestida: nivel mínimo",
                "Embestida: nivel mínimo");
        text("utilitiesextras.configuration.bosses.chargeCooldown",
                "Charge: cooldown (ticks)",
                "Embestida: espera (ticks)",
                "Embestida: espera (ticks)",
                "Embestida: espera (ticks)");
        text("utilitiesextras.configuration.bosses.chargeDamage",
                "Charge: damage",
                "Embestida: daño",
                "Embestida: daño",
                "Embestida: daño");
        text("utilitiesextras.configuration.bosses.chargeChancePerLevel",
                "Charge: chance per level",
                "Embestida: probabilidad por nivel",
                "Embestida: probabilidad por nivel",
                "Embestida: probabilidad por nivel");
        text("utilitiesextras.configuration.bosses.explosionResistancePerLevel",
                "Explosion resistance per level",
                "Resistencia a explosiones por nivel",
                "Resistencia a explosiones por nivel",
                "Resistencia a explosiones por nivel");
        text("utilitiesextras.configuration.bosses.crystalsNoChainExplosion",
                "Crystals survive other crystals",
                "Los cristales resisten a otros cristales",
                "Los cristales resisten a otros cristales",
                "Los cristales resisten a otros cristales");
        text("utilitiesextras.configuration.bosses.fireballs",
                "Extra fireballs",
                "Bolas de fuego extra",
                "Bolas de fuego extra",
                "Bolas de fuego extra");
        text("utilitiesextras.configuration.bosses.fireballsMinLevel",
                "Fireballs: minimum level",
                "Bolas de fuego: nivel mínimo",
                "Bolas de fuego: nivel mínimo",
                "Bolas de fuego: nivel mínimo");
        text("utilitiesextras.configuration.bosses.fireballsCooldown",
                "Fireballs: cooldown (ticks)",
                "Bolas de fuego: espera (ticks)",
                "Bolas de fuego: espera (ticks)",
                "Bolas de fuego: espera (ticks)");
        text("utilitiesextras.configuration.bosses.crystalRespawn",
                "Restore End Crystals",
                "Restaurar cristales del End",
                "Restaurar cristales del End",
                "Restaurar cristales del End");
        text("utilitiesextras.configuration.bosses.crystalRespawnMinLevel",
                "Restore crystals: minimum level",
                "Restaurar cristales: nivel mínimo",
                "Restaurar cristales: nivel mínimo",
                "Restaurar cristales: nivel mínimo");
        text("utilitiesextras.configuration.bosses.sittingBlast",
                "Perched shockwave",
                "Onda expansiva al posarse",
                "Onda expansiva al posarse",
                "Onda expansiva al posarse");
        text("utilitiesextras.configuration.bosses.sittingBlastMinLevel",
                "Shockwave: minimum level",
                "Onda expansiva: nivel mínimo",
                "Onda expansiva: nivel mínimo",
                "Onda expansiva: nivel mínimo");
        text("utilitiesextras.configuration.bosses.sittingBlastDamage",
                "Shockwave: damage",
                "Onda expansiva: daño",
                "Onda expansiva: daño",
                "Onda expansiva: daño");
        text("utilitiesextras.configuration.bosses.absorptionPerLevel",
                "Absorption per level",
                "Absorción por nivel",
                "Absorción por nivel",
                "Absorción por nivel");
        text("utilitiesextras.configuration.bosses.resistancePerLevel",
                "Damage resistance per level",
                "Resistencia al daño por nivel",
                "Resistencia al daño por nivel",
                "Resistencia al daño por nivel");
        text("utilitiesextras.configuration.bosses.healOnAttackPerLevel",
                "Healing on attack per level",
                "Curación al atacar por nivel",
                "Curación al atacar por nivel",
                "Curación al atacar por nivel");
        text("utilitiesextras.configuration.bosses.protectMonument",
                "Protect the monument",
                "Proteger el monumento",
                "Proteger el monumento",
                "Proteger el monumento");
        text("utilitiesextras.configuration.bosses.protectRange",
                "Protection range",
                "Alcance de la protección",
                "Alcance de la protección",
                "Alcance de la protección");
    }

    private void addTweaks() {
        text("utilitiesextras.configuration.section.utilitiesextras.tweaks.server.toml",
                "Tweaks (server)",
                "Ajustes (servidor)",
                "Ajustes (servidor)",
                "Ajustes (servidor)");
        text("utilitiesextras.configuration.section.utilitiesextras.tweaks.server.toml.title",
                "Tweaks (server)",
                "Ajustes (servidor)",
                "Ajustes (servidor)",
                "Ajustes (servidor)");
        text("utilitiesextras.configuration.section.utilitiesextras.tweaks.common.toml",
                "Tweaks (common)",
                "Ajustes (cliente y servidor)",
                "Ajustes (cliente y servidor)",
                "Ajustes (cliente y servidor)");
        text("utilitiesextras.configuration.section.utilitiesextras.tweaks.common.toml.title",
                "Tweaks (common)",
                "Ajustes (cliente y servidor)",
                "Ajustes (cliente y servidor)",
                "Ajustes (cliente y servidor)");
        text("utilitiesextras.configuration.section.utilitiesextras.tweaks.client.toml",
                "Tweaks (client)",
                "Ajustes (cliente)",
                "Ajustes (cliente)",
                "Ajustes (cliente)");
        text("utilitiesextras.configuration.section.utilitiesextras.tweaks.client.toml.title",
                "Tweaks (client)",
                "Ajustes (cliente)",
                "Ajustes (cliente)",
                "Ajustes (cliente)");
        text("utilitiesextras.configuration.tweaks.gameplay",
                "Gameplay",
                "Jugabilidad",
                "Jugabilidad",
                "Jugabilidad");
        text("utilitiesextras.configuration.tweaks.gameplay.tooltip",
                "Gameplay",
                "Jugabilidad",
                "Jugabilidad",
                "Jugabilidad");
        text("utilitiesextras.configuration.tweaks.gameplay.button",
                "Gameplay",
                "Jugabilidad",
                "Jugabilidad",
                "Jugabilidad");
        text("utilitiesextras.configuration.tweaks.legacyPvp",
                "1.7.10 style combat",
                "Combate estilo 1.7.10",
                "Combate estilo 1.7.10",
                "Combate estilo 1.7.10");
        text("utilitiesextras.configuration.tweaks.legacyPvp.tooltip",
                "Removes the attack cooldown (affects players and mobs alike).",
                "Quita el tiempo de recarga del ataque (contra jugadores y mobs).",
                "Quita el tiempo de recarga del ataque (contra jugadores y mobs).",
                "Quita el tiempo de recarga del ataque (contra jugadores y mobs).");
        text("utilitiesextras.configuration.tweaks.legacyPvp.button",
                "1.7.10 combat",
                "Combate 1.7.10",
                "Combate 1.7.10",
                "Combate 1.7.10");
        text("utilitiesextras.configuration.tweaks.dimensionLock",
                "Enable dimension locks",
                "Activar bloqueo de dimensiones",
                "Activar bloqueo de dimensiones",
                "Activar bloqueo de dimensiones");
        text("utilitiesextras.configuration.tweaks.dimensionLock.tooltip",
                "Applies the dimension rules below.",
                "Aplica las reglas de dimensiones de abajo.",
                "Aplica las reglas de dimensiones de abajo.",
                "Aplica las reglas de dimensiones de abajo.");
        text("utilitiesextras.configuration.tweaks.dimensionLock.button",
                "Dimension locks",
                "Bloqueo de dimensiones",
                "Bloqueo de dimensiones",
                "Bloqueo de dimensiones");
        text("utilitiesextras.configuration.tweaks.rtp",
                "Random teleport",
                "Teletransporte aleatorio",
                "Teletransporte aleatorio",
                "Teletransporte aleatorio");
        text("utilitiesextras.configuration.tweaks.rtp.tooltip",
                "Random teleport",
                "Teletransporte aleatorio",
                "Teletransporte aleatorio",
                "Teletransporte aleatorio");
        text("utilitiesextras.configuration.tweaks.rtp.button",
                "Random teleport",
                "Teletransporte aleatorio",
                "Teletransporte aleatorio",
                "Teletransporte aleatorio");
        text("utilitiesextras.configuration.tweaks.claims",
                "Claim finder",
                "Buscador de protecciones",
                "Buscador de protecciones",
                "Buscador de protecciones");
        text("utilitiesextras.configuration.tweaks.claims.tooltip",
                "Claim finder",
                "Buscador de protecciones",
                "Buscador de protecciones",
                "Buscador de protecciones");
        text("utilitiesextras.configuration.tweaks.claims.button",
                "Claim finder",
                "Buscador de protecciones",
                "Buscador de protecciones",
                "Buscador de protecciones");
        text("utilitiesextras.configuration.tweaks.boneMeal",
                "Bone meal",
                "Polvo de hueso",
                "Polvo de hueso",
                "Polvo de hueso");
        text("utilitiesextras.configuration.tweaks.boneMeal.tooltip",
                "Bone meal",
                "Polvo de hueso",
                "Polvo de hueso",
                "Polvo de hueso");
        text("utilitiesextras.configuration.tweaks.boneMeal.button",
                "Bone meal",
                "Polvo de hueso",
                "Polvo de hueso",
                "Polvo de hueso");
        text("utilitiesextras.configuration.tweaks.mods",
                "Other mods",
                "Otros mods",
                "Otros mods",
                "Otros mods");
        text("utilitiesextras.configuration.tweaks.mods.tooltip",
                "Other mods",
                "Otros mods",
                "Otros mods",
                "Otros mods");
        text("utilitiesextras.configuration.tweaks.mods.button",
                "Other mods",
                "Otros mods",
                "Otros mods",
                "Otros mods");
        text("utilitiesextras.configuration.tweaks.endVoidReturn",
                "End void return",
                "Regreso del vacío del End",
                "Regreso del vacío del End",
                "Regreso del vacío del End");
        text("utilitiesextras.configuration.tweaks.endVoidReturn.tooltip",
                "Falling into the End void sends you to the End spawn platform.",
                "Caer al vacío del End te lleva a la plataforma de aparición del End.",
                "Caer al vacío del End te lleva a la plataforma de aparición del End.",
                "Caer al vacío del End te lleva a la plataforma de aparición del End.");
        text("utilitiesextras.configuration.tweaks.disableWanderingTrader",
                "No wandering traders",
                "Sin vendedores ambulantes",
                "Sin vendedores ambulantes",
                "Sin vendedores ambulantes");
        text("utilitiesextras.configuration.tweaks.disableWanderingTrader.tooltip",
                "Wandering traders never spawn.",
                "Los vendedores ambulantes no aparecen.",
                "Los vendedores ambulantes no aparecen.",
                "Los vendedores ambulantes no aparecen.");
        text("utilitiesextras.configuration.tweaks.disablePhantoms",
                "No phantoms",
                "Sin phantoms",
                "Sin phantoms",
                "Sin phantoms");
        text("utilitiesextras.configuration.tweaks.disablePhantoms.tooltip",
                "Phantoms never spawn from lack of sleep.",
                "Los phantoms no aparecen por no dormir.",
                "Los phantoms no aparecen por no dormir.",
                "Los phantoms no aparecen por no dormir.");
        text("utilitiesextras.configuration.tweaks.allowOffhand",
                "Allow offhand",
                "Permitir mano secundaria",
                "Permitir mano secundaria",
                "Permitir mano secundaria");
        text("utilitiesextras.configuration.tweaks.allowOffhand.tooltip",
                "When off, offhand items are moved back to the inventory.",
                "Si se desactiva, lo que esté en la mano secundaria vuelve al inventario.",
                "Si se desactiva, lo que esté en la mano secundaria vuelve al inventario.",
                "Si se desactiva, lo que esté en la mano secundaria vuelve al inventario.");
        text("utilitiesextras.configuration.tweaks.keepInventoryDimensions",
                "Keep inventory dimensions",
                "Dimensiones con inventario conservado",
                "Dimensiones con inventario conservado",
                "Dimensiones con inventario conservado");
        text("utilitiesextras.configuration.tweaks.keepInventoryDimensions.tooltip",
                "Dimension ids. \"id\" keeps inventory there, \"id;false\" drops it. Others follow the keepInventory game rule.",
                "Ids de dimensión. \"id\" conserva el inventario ahí, \"id;false\" lo suelta. Las demás siguen la gamerule keepInventory.",
                "Ids de dimensión. \"id\" conserva el inventario ahí, \"id;false\" lo suelta. Las demás siguen la gamerule keepInventory.",
                "Ids de dimensión. \"id\" conserva el inventario ahí, \"id;false\" lo suelta. Las demás siguen la gamerule keepInventory.");
        text("utilitiesextras.configuration.tweaks.legacyNoSweep",
                "No sweep attack",
                "Sin ataque de barrido",
                "Sin ataque de barrido",
                "Sin ataque de barrido");
        text("utilitiesextras.configuration.tweaks.legacyNoSweep.tooltip",
                "Disables sweep attacks while 1.7.10 combat is on.",
                "Desactiva el barrido con el combate 1.7.10.",
                "Desactiva el barrido con el combate 1.7.10.",
                "Desactiva el barrido con el combate 1.7.10.");
        text("utilitiesextras.configuration.tweaks.legacySprintCrits",
                "Sprint criticals",
                "Críticos corriendo",
                "Críticos corriendo",
                "Críticos corriendo");
        text("utilitiesextras.configuration.tweaks.legacySprintCrits.tooltip",
                "Allows critical hits while sprinting with 1.7.10 combat.",
                "Permite críticos mientras corres con el combate 1.7.10.",
                "Permite críticos mientras corrés con el combate 1.7.10.",
                "Permite críticos mientras corres con el combate 1.7.10.");
        text("utilitiesextras.configuration.tweaks.dimensionLockCreativeBypass",
                "Creative bypass",
                "El modo creativo lo ignora",
                "El modo creativo lo ignora",
                "El modo creativo lo ignora");
        text("utilitiesextras.configuration.tweaks.dimensionLockCreativeBypass.tooltip",
                "Creative players ignore the locks.",
                "Los jugadores en creativo ignoran los bloqueos.",
                "Los jugadores en creativo ignoran los bloqueos.",
                "Los jugadores en creativo ignoran los bloqueos.");
        text("utilitiesextras.configuration.tweaks.dimensionRules",
                "Dimension rules",
                "Reglas de dimensiones",
                "Reglas de dimensiones",
                "Reglas de dimensiones");
        text("utilitiesextras.configuration.tweaks.dimensionRules.tooltip",
                "'dimension' blocks it; 'dimension;item;count;consume' requires an item.",
                "'dimension' la bloquea; 'dimension;ítem;cantidad;consumir' exige un ítem.",
                "'dimension' la bloquea; 'dimension;ítem;cantidad;consumir' exige un ítem.",
                "'dimension' la bloquea; 'dimension;ítem;cantidad;consumir' exige un ítem.");
        text("utilitiesextras.configuration.tweaks.rtpEnabled",
                "Enable /rtp",
                "Activar /rtp",
                "Activar /rtp",
                "Activar /rtp");
        text("utilitiesextras.configuration.tweaks.rtpEnabled.tooltip",
                "Random teleport command.",
                "Comando de teletransporte aleatorio.",
                "Comando de teletransporte aleatorio.",
                "Comando de teletransporte aleatorio.");
        text("utilitiesextras.configuration.tweaks.rtpCooldown",
                "Cooldown (seconds)",
                "Espera (segundos)",
                "Espera (segundos)",
                "Espera (segundos)");
        text("utilitiesextras.configuration.tweaks.rtpCooldown.tooltip",
                "Time between uses. Operators ignore it.",
                "Tiempo entre usos. Los operadores lo ignoran.",
                "Tiempo entre usos. Los operadores lo ignoran.",
                "Tiempo entre usos. Los operadores lo ignoran.");
        text("utilitiesextras.configuration.tweaks.rtpMinRadius",
                "Minimum radius",
                "Radio mínimo",
                "Radio mínimo",
                "Radio mínimo");
        text("utilitiesextras.configuration.tweaks.rtpMinRadius.tooltip",
                "Measured from the world border center.",
                "Medido desde el centro del borde del mundo.",
                "Medido desde el centro del borde del mundo.",
                "Medido desde el centro del borde del mundo.");
        text("utilitiesextras.configuration.tweaks.rtpMaxRadius",
                "Maximum radius",
                "Radio máximo",
                "Radio máximo",
                "Radio máximo");
        text("utilitiesextras.configuration.tweaks.rtpMaxRadius.tooltip",
                "Measured from the world border center.",
                "Medido desde el centro del borde del mundo.",
                "Medido desde el centro del borde del mundo.",
                "Medido desde el centro del borde del mundo.");
        text("utilitiesextras.configuration.tweaks.rtpAttempts",
                "Attempts",
                "Intentos",
                "Intentos",
                "Intentos");
        text("utilitiesextras.configuration.tweaks.rtpAttempts.tooltip",
                "Locations tried before giving up.",
                "Lugares que se prueban antes de rendirse.",
                "Lugares que se prueban antes de rendirse.",
                "Lugares que se prueban antes de rendirse.");
        text("utilitiesextras.configuration.tweaks.rtpAvoidClaims",
                "Avoid claims",
                "Evitar protecciones",
                "Evitar protecciones",
                "Evitar protecciones");
        text("utilitiesextras.configuration.tweaks.rtpAvoidClaims.tooltip",
                "Never land inside an FTB Chunks claim.",
                "Nunca caer dentro de una protección de FTB Chunks.",
                "Nunca caer dentro de una protección de FTB Chunks.",
                "Nunca caer dentro de una protección de FTB Chunks.");
        text("utilitiesextras.configuration.tweaks.rtpBlockedDimensions",
                "Blocked dimensions",
                "Dimensiones sin /rtp",
                "Dimensiones sin /rtp",
                "Dimensiones sin /rtp");
        text("utilitiesextras.configuration.tweaks.rtpBlockedDimensions.tooltip",
                "/rtp cannot be used in these dimensions.",
                "No se puede usar /rtp en estas dimensiones.",
                "No se puede usar /rtp en estas dimensiones.",
                "No se puede usar /rtp en estas dimensiones.");
        text("utilitiesextras.configuration.tweaks.claimsCommand",
                "Enable claim finder",
                "Activar buscador de protecciones",
                "Activar buscador de protecciones",
                "Activar buscador de protecciones");
        text("utilitiesextras.configuration.tweaks.claimsCommand.tooltip",
                "/ue claims [player] (needs FTB Chunks).",
                "/ue claims [jugador] (requiere FTB Chunks).",
                "/ue claims [jugador] (requiere FTB Chunks).",
                "/ue claims [jugador] (requiere FTB Chunks).");
        text("utilitiesextras.configuration.tweaks.claimsPermission",
                "Permission level",
                "Nivel de permiso",
                "Nivel de permiso",
                "Nivel de permiso");
        text("utilitiesextras.configuration.tweaks.claimsPermission.tooltip",
                "Level needed to use /ue claims.",
                "Nivel necesario para usar /ue claims.",
                "Nivel necesario para usar /ue claims.",
                "Nivel necesario para usar /ue claims.");
        text("utilitiesextras.configuration.tweaks.boneMealEnabled",
                "Extra bone meal uses",
                "Más usos del polvo de hueso",
                "Más usos del polvo de hueso",
                "Más usos del polvo de hueso");
        text("utilitiesextras.configuration.tweaks.boneMealEnabled.tooltip",
                "Bone meal works on more plants.",
                "El polvo de hueso funciona en más plantas.",
                "El polvo de hueso funciona en más plantas.",
                "El polvo de hueso funciona en más plantas.");
        text("utilitiesextras.configuration.tweaks.boneMealSugarCane",
                "Sugar cane",
                "Caña de azúcar",
                "Caña de azúcar",
                "Caña de azúcar");
        text("utilitiesextras.configuration.tweaks.boneMealSugarCane.tooltip",
                "Grows sugar cane.",
                "Hace crecer la caña de azúcar.",
                "Hace crecer la caña de azúcar.",
                "Hace crecer la caña de azúcar.");
        text("utilitiesextras.configuration.tweaks.boneMealCactus",
                "Cactus",
                "Cactus",
                "Cactus",
                "Cactus");
        text("utilitiesextras.configuration.tweaks.boneMealCactus.tooltip",
                "Grows cactus.",
                "Hace crecer el cactus.",
                "Hace crecer el cactus.",
                "Hace crecer el cactus.");
        text("utilitiesextras.configuration.tweaks.boneMealNetherWart",
                "Nether wart",
                "Verruga del Nether",
                "Verruga del Nether",
                "Verruga del Nether");
        text("utilitiesextras.configuration.tweaks.boneMealNetherWart.tooltip",
                "Grows nether wart.",
                "Hace crecer la verruga del Nether.",
                "Hace crecer la verruga del Nether.",
                "Hace crecer la verruga del Nether.");
        text("utilitiesextras.configuration.tweaks.boneMealVines",
                "Vines",
                "Enredaderas",
                "Enredaderas",
                "Enredaderas");
        text("utilitiesextras.configuration.tweaks.boneMealVines.tooltip",
                "Extends vines downwards.",
                "Alarga las enredaderas hacia abajo.",
                "Alarga las enredaderas hacia abajo.",
                "Alarga las enredaderas hacia abajo.");
        text("utilitiesextras.configuration.tweaks.boneMealLilyPad",
                "Lily pads",
                "Nenúfares",
                "Nenúfares",
                "Nenúfares");
        text("utilitiesextras.configuration.tweaks.boneMealLilyPad.tooltip",
                "Drops an extra lily pad.",
                "Suelta un nenúfar extra.",
                "Suelta un nenúfar extra.",
                "Suelta un nenúfar extra.");
        text("utilitiesextras.configuration.tweaks.boneMealChorus",
                "Chorus flowers",
                "Flores de chorus",
                "Flores de chorus",
                "Flores de chorus");
        text("utilitiesextras.configuration.tweaks.boneMealChorus.tooltip",
                "Grows chorus flowers.",
                "Hace crecer las flores de chorus.",
                "Hace crecer las flores de chorus.",
                "Hace crecer las flores de chorus.");
        text("utilitiesextras.configuration.tweaks.boneMealExtraBlocks",
                "Extra blocks",
                "Bloques extra",
                "Bloques extra",
                "Bloques extra");
        text("utilitiesextras.configuration.tweaks.boneMealExtraBlocks.tooltip",
                "Block ids that get extra random ticks from bone meal.",
                "Ids de bloques que reciben ticks aleatorios extra con polvo de hueso.",
                "Ids de bloques que reciben ticks aleatorios extra con polvo de hueso.",
                "Ids de bloques que reciben ticks aleatorios extra con polvo de hueso.");
        text("utilitiesextras.configuration.tweaks.aeForceChannelMode",
                "Force AE2 channel mode",
                "Forzar modo de canales de AE2",
                "Forzar modo de canales de AE2",
                "Forzar modo de canales de AE2");
        text("utilitiesextras.configuration.tweaks.aeForceChannelMode.tooltip",
                "Overrides the AE2 channel setting.",
                "Sustituye la opción de canales de AE2.",
                "Sustituye la opción de canales de AE2.",
                "Sustituye la opción de canales de AE2.");
        text("utilitiesextras.configuration.tweaks.aeChannelMode",
                "AE2 channel mode",
                "Modo de canales de AE2",
                "Modo de canales de AE2",
                "Modo de canales de AE2");
        text("utilitiesextras.configuration.tweaks.aeChannelMode.tooltip",
                "Channel mode used when forced.",
                "Modo de canales que se usa al forzarlo.",
                "Modo de canales que se usa al forzarlo.",
                "Modo de canales que se usa al forzarlo.");
        text("utilitiesextras.configuration.tweaks.fluxDefaultWireless",
                "Flux wireless slots preselected",
                "Casillas inalámbricas de Flux marcadas",
                "Casillas inalámbricas de Flux marcadas",
                "Casillas inalámbricas de Flux marcadas");
        text("utilitiesextras.configuration.tweaks.fluxDefaultWireless.tooltip",
                "New players have every slot checked. Wireless charging must be turned on from the Flux Controller.",
                "Los jugadores nuevos tienen todas las casillas marcadas. La carga inalámbrica se activa desde el controlador de Flux.",
                "Los jugadores nuevos tienen todas las casillas marcadas. La carga inalámbrica se activa desde el controlador de Flux.",
                "Los jugadores nuevos tienen todas las casillas marcadas. La carga inalámbrica se activa desde el controlador de Flux.");
        text("utilitiesextras.flux.main_inventory",
                "Main Inventory",
                "Inventario principal",
                "Inventario principal",
                "Inventario principal");
        text("utilitiesextras.configuration.tweaks.fluxChargeInventory",
                "Flux charges whole inventory",
                "Flux carga todo el inventario",
                "Flux carga todo el inventario",
                "Flux carga todo el inventario");
        text("utilitiesextras.configuration.tweaks.fluxChargeInventory.tooltip",
                "Enables the Main Inventory slot in Flux wireless charging.",
                "Habilita la casilla de inventario principal en la carga inalámbrica de Flux.",
                "Habilita la casilla de inventario principal en la carga inalámbrica de Flux.",
                "Habilita la casilla de inventario principal en la carga inalámbrica de Flux.");
        text("utilitiesextras.jade.atm_teleport_pad_return",
                "Returns to the Twilight Forest if you came from there",
                "Vuelve al Twilight Forest si vienes de ahí",
                "Vuelve al Twilight Forest si venís de ahí",
                "Vuelve al Twilight Forest si vienes de ahí");
        text("utilitiesextras.tooltip.atm_teleport_pad_twilight",
                "Twilight Forest \u21C4 Mining Dimension",
                "Twilight Forest \u21C4 Dimension Mining",
                "Twilight Forest \u21C4 Dimension Mining",
                "Twilight Forest \u21C4 Dimension Mining");
        text("utilitiesextras.configuration.tweaks.fluxDisableChunkLoading",
                "Disable Flux chunk loading",
                "Desactivar chunkloading de Flux",
                "Desactivar chunkloading de Flux",
                "Desactivar chunkloading de Flux");
        text("utilitiesextras.configuration.tweaks.fluxDisableChunkLoading.tooltip",
                "Flux devices cannot load chunks.",
                "Los dispositivos de Flux no pueden cargar chunks.",
                "Los dispositivos de Flux no pueden cargar chunks.",
                "Los dispositivos de Flux no pueden cargar chunks.");
        text("utilitiesextras.configuration.tweaks.atmTwilightTeleportPad",
                "ATM Teleport Pad in Twilight Forest",
                "Teleport Pad de ATM en Twilight Forest",
                "Teleport Pad de ATM en Twilight Forest",
                "Teleport Pad de ATM en Twilight Forest");
        text("utilitiesextras.configuration.tweaks.atmTwilightTeleportPad.tooltip",
                "The Allthemodium Teleport Pad takes you from the Twilight Forest to the Mining dimension, and back.",
                "El Teleport Pad de Allthemodium lleva del Twilight Forest a la dimension Mining y de vuelta.",
                "El Teleport Pad de Allthemodium lleva del Twilight Forest a la dimension Mining y de vuelta.",
                "El Teleport Pad de Allthemodium lleva del Twilight Forest a la dimension Mining y de vuelta.");
        text("utilitiesextras.configuration.tweaks.enderioGrainsAnyDimension",
                "Grains of Infinity in any dimension",
                "Grains of Infinity en cualquier dimension",
                "Grains of Infinity en cualquier dimension",
                "Grains of Infinity en cualquier dimension");
        text("utilitiesextras.configuration.tweaks.enderioGrainsAnyDimension.tooltip",
                "Ender IO fire crafting on bedrock or deepslate gives Grains of Infinity in every dimension, not only the Overworld.",
                "El fire crafting de Ender IO sobre bedrock o deepslate da Grains of Infinity en cualquier dimension, no solo el Overworld.",
                "El fire crafting de Ender IO sobre bedrock o deepslate da Grains of Infinity en cualquier dimension, no solo el Overworld.",
                "El fire crafting de Ender IO sobre bedrock o deepslate da Grains of Infinity en cualquier dimension, no solo el Overworld.");
        text("utilitiesextras.configuration.tweaks.adAstraLaunchFromTwilight",
                "Ad Astra: launch from Twilight Forest",
                "Ad Astra: despegar desde Twilight Forest",
                "Ad Astra: despegar desde Twilight Forest",
                "Ad Astra: despegar desde Twilight Forest");
        text("utilitiesextras.configuration.tweaks.adAstraLaunchFromTwilight.tooltip",
                "Rockets of Ad Astra and its addons can take off from the Twilight Forest to travel to the planets.",
                "Los cohetes de Ad Astra y sus addons pueden despegar desde Twilight Forest para viajar a los planetas.",
                "Los cohetes de Ad Astra y sus addons pueden despegar desde Twilight Forest para viajar a los planetas.",
                "Los cohetes de Ad Astra y sus addons pueden despegar desde Twilight Forest para viajar a los planetas.");
        text("utilitiesextras.configuration.tweaks.adAstraLaunchFromAllthemodium",
                "Ad Astra: launch from Allthemodium dimensions",
                "Ad Astra: despegar desde las dimensiones de Allthemodium",
                "Ad Astra: despegar desde las dimensiones de Allthemodium",
                "Ad Astra: despegar desde las dimensiones de Allthemodium");
        text("utilitiesextras.configuration.tweaks.adAstraLaunchFromAllthemodium.tooltip",
                "Rockets of Ad Astra and its addons can take off from the Mining, The Other and The Beyond dimensions.",
                "Los cohetes de Ad Astra y sus addons pueden despegar desde las dimensiones Mining, The Other y The Beyond.",
                "Los cohetes de Ad Astra y sus addons pueden despegar desde las dimensiones Mining, The Other y The Beyond.",
                "Los cohetes de Ad Astra y sus addons pueden despegar desde las dimensiones Mining, The Other y The Beyond.");
        text("utilitiesextras.configuration.tweaks.solarActivatorWhitelist",
                "Solar Neutron Activator: whitelist",
                "Activador solar de neutrones: lista blanca",
                "Activador solar de neutrones: lista blanca",
                "Activador solar de neutrones: lista blanca");
        text("utilitiesextras.configuration.tweaks.solarActivatorWhitelist.tooltip",
                "Dimensions where the Mekanism Solar Neutron Activator always works at full sun, even without daylight.",
                "Dimensiones donde el Activador Solar de Neutrones de Mekanism funciona siempre a pleno sol, aunque no haya luz de dia.",
                "Dimensiones donde el Activador Solar de Neutrones de Mekanism funciona siempre a pleno sol, aunque no haya luz de dia.",
                "Dimensiones donde el Activador Solar de Neutrones de Mekanism funciona siempre a pleno sol, aunque no haya luz de dia.");
        text("utilitiesextras.configuration.tweaks.solarActivatorBlacklist",
                "Solar Neutron Activator: blacklist",
                "Activador solar de neutrones: lista negra",
                "Activador solar de neutrones: lista negra",
                "Activador solar de neutrones: lista negra");
        text("utilitiesextras.configuration.tweaks.solarActivatorBlacklist.tooltip",
                "Dimensions where the Solar Neutron Activator never works. It has priority over the whitelist.",
                "Dimensiones donde el Activador Solar de Neutrones nunca funciona. Tiene prioridad sobre la lista blanca.",
                "Dimensiones donde el Activador Solar de Neutrones nunca funciona. Tiene prioridad sobre la lista blanca.",
                "Dimensiones donde el Activador Solar de Neutrones nunca funciona. Tiene prioridad sobre la lista blanca.");
        text("utilitiesextras.configuration.tweaks.disableRecipeBook",
                "Disable recipe book",
                "Desactivar libro de recetas",
                "Desactivar libro de recetas",
                "Desactivar libro de recetas");
        text("utilitiesextras.configuration.tweaks.disableRecipeBook.tooltip",
                "Hides the vanilla recipe book and its button.",
                "Oculta el libro de recetas vanilla y su botón.",
                "Oculta el libro de recetas vanilla y su botón.",
                "Oculta el libro de recetas vanilla y su botón.");
        text("utilitiesextras.configuration.tweaks.hideAdvancementToasts",
                "Hide advancement popups",
                "Ocultar avisos de logros",
                "Ocultar avisos de logros",
                "Ocultar avisos de logros");
        text("utilitiesextras.configuration.tweaks.hideAdvancementToasts.tooltip",
                "No advancement toasts.",
                "Sin avisos de logros.",
                "Sin avisos de logros.",
                "Sin avisos de logros.");
        text("utilitiesextras.configuration.tweaks.hideRecipeToasts",
                "Hide recipe popups",
                "Ocultar avisos de recetas",
                "Ocultar avisos de recetas",
                "Ocultar avisos de recetas");
        text("utilitiesextras.configuration.tweaks.hideRecipeToasts.tooltip",
                "No unlocked recipe toasts.",
                "Sin avisos de recetas desbloqueadas.",
                "Sin avisos de recetas desbloqueadas.",
                "Sin avisos de recetas desbloqueadas.");
        text("utilitiesextras.configuration.tweaks.hideTutorial",
                "Skip tutorial",
                "Omitir tutorial",
                "Omitir tutorial",
                "Omitir tutorial");
        text("utilitiesextras.configuration.tweaks.hideTutorial.tooltip",
                "Ends the vanilla tutorial and hides its popups.",
                "Termina el tutorial vanilla y oculta sus avisos.",
                "Termina el tutorial vanilla y oculta sus avisos.",
                "Termina el tutorial vanilla y oculta sus avisos.");
        text("utilitiesextras.configuration.tweaks.hideSystemToasts",
                "Hide system popups",
                "Ocultar avisos del sistema",
                "Ocultar avisos del sistema",
                "Ocultar avisos del sistema");
        text("utilitiesextras.configuration.tweaks.hideSystemToasts.tooltip",
                "No vanilla system toasts.",
                "Sin avisos del sistema vanilla.",
                "Sin avisos del sistema vanilla.",
                "Sin avisos del sistema vanilla.");
        text("utilitiesextras.configuration.tweaks.hideOtherVanillaToasts",
                "Hide other vanilla popups",
                "Ocultar otros avisos vanilla",
                "Ocultar otros avisos vanilla",
                "Ocultar otros avisos vanilla");
        text("utilitiesextras.configuration.tweaks.hideOtherVanillaToasts.tooltip",
                "Any other vanilla toast.",
                "Cualquier otro aviso vanilla.",
                "Cualquier otro aviso vanilla.",
                "Cualquier otro aviso vanilla.");
        text("utilitiesextras.configuration.tweaks.hideModToasts",
                "Hide mod popups",
                "Ocultar avisos de mods",
                "Ocultar avisos de mods",
                "Ocultar avisos de mods");
        text("utilitiesextras.configuration.tweaks.hideModToasts.tooltip",
                "Also hide toasts added by mods.",
                "Ocultar también los avisos de otros mods.",
                "Ocultar también los avisos de otros mods.",
                "Ocultar también los avisos de otros mods.");
        text("utilitiesextras.configuration.tweaks.emptyWorldList",
                "Show empty world list",
                "Mostrar lista de mundos vacía",
                "Mostrar lista de mundos vacía",
                "Mostrar lista de mundos vacía");
        text("utilitiesextras.configuration.tweaks.emptyWorldList.tooltip",
                "Singleplayer without worlds does not open Create World.",
                "Un jugador sin mundos no abre Crear mundo.",
                "Un jugador sin mundos no abre Crear mundo.",
                "Un jugador sin mundos no abre Crear mundo.");
        text("utilitiesextras.configuration.tweaks.hidePreparingWorldScreen",
                "Hide world preparation message",
                "Ocultar el aviso de preparación del mundo",
                "Ocultar el aviso de preparación del mundo",
                "Ocultar el aviso de preparación del mundo");
        text("utilitiesextras.configuration.tweaks.hidePreparingWorldScreen.tooltip",
                "Does not show Preparing for world creation.",
                "No muestra la ventana de preparación al crear un mundo.",
                "No muestra la ventana de preparación al crear un mundo.",
                "No muestra la ventana de preparación al crear un mundo.");
        text("utilitiesextras.configuration.tweaks.instantPortals",
                "Instant portals",
                "Portales instantáneos",
                "Portales instantáneos",
                "Portales instantáneos");
        text("utilitiesextras.configuration.tweaks.instantPortals.tooltip",
                "Portals teleport the moment you step in, with no waiting time.",
                "Los portales teletransportan al instante, sin tiempo de espera.",
                "Los portales teletransportan al instante, sin tiempo de espera.",
                "Los portales teletransportan al instante, sin tiempo de espera.");
        text("utilitiesextras.configuration.tweaks.noPortalAnimation",
                "No portal animation",
                "Sin animación de portal",
                "Sin animación de portal",
                "Sin animación de portal");
        text("utilitiesextras.configuration.tweaks.noPortalAnimation.tooltip",
                "Removes the swirl, screen distortion and sound while standing in a portal.",
                "Quita el remolino, la distorsión de pantalla y el sonido dentro de un portal.",
                "Quita el remolino, la distorsión de pantalla y el sonido dentro de un portal.",
                "Quita el remolino, la distorsión de pantalla y el sonido dentro de un portal.");
        text("utilitiesextras.configuration.tweaks.seamlessDimensionChange",
                "No loading screen between dimensions",
                "Sin pantalla de carga entre dimensiones",
                "Sin pantalla de carga entre dimensiones",
                "Sin pantalla de carga entre dimensiones");
        text("utilitiesextras.configuration.tweaks.seamlessDimensionChange.tooltip",
                "Keeps the game on screen while the new dimension loads.",
                "Sigues viendo el juego mientras carga la nueva dimensión.",
                "Seguís viendo el juego mientras carga la nueva dimensión.",
                "Sigues viendo el juego mientras carga la nueva dimensión.");
        text("utilitiesextras.configuration.tweaks.portalView",
                "See through portals",
                "Ver a través de los portales",
                "Ver a través de los portales",
                "Ver a través de los portales");
        text("utilitiesextras.configuration.tweaks.portalView.tooltip",
                "Shows the blocks on the other side. Entities are optional.",
                "Muestra los bloques del otro lado. Las entidades son opcionales.",
                "Muestra los bloques del otro lado. Las entidades son opcionales.",
                "Muestra los bloques del otro lado. Las entidades son opcionales.");
        text("utilitiesextras.configuration.tweaks.portalViewDistance",
                "Portal view distance",
                "Distancia de la vista de portales",
                "Distancia de la vista de portales",
                "Distancia de la vista de portales");
        text("utilitiesextras.configuration.tweaks.portalViewDistance.tooltip",
                "Blocks from the portal at which the view appears.",
                "A cuántos bloques del portal aparece la vista.",
                "A cuántos bloques del portal aparece la vista.",
                "A cuántos bloques del portal aparece la vista.");
        text("utilitiesextras.configuration.tweaks.portalViewResolution",
                "Portal view resolution (%)",
                "Resolución de la vista de portales (%)",
                "Resolución de la vista de portales (%)",
                "Resolución de la vista de portales (%)");
        text("utilitiesextras.configuration.tweaks.portalViewResolution.tooltip",
                "Lower values run faster and look blurrier.",
                "Menos va más fluido y se ve más borroso.",
                "Menos va más fluido y se ve más borroso.",
                "Menos va más fluido y se ve más borroso.");
        text("utilitiesextras.configuration.tweaks.portalViewMaxPortals",
                "Portals shown at once",
                "Portales visibles a la vez",
                "Portales visibles a la vez",
                "Portales visibles a la vez");
        text("utilitiesextras.configuration.tweaks.portalViewMaxPortals.tooltip",
                "Only the closest portals show the other side.",
                "Solo los portales más cercanos muestran el otro lado.",
                "Solo los portales más cercanos muestran el otro lado.",
                "Solo los portales más cercanos muestran el otro lado.");
        text("utilitiesextras.configuration.tweaks.portalViewOpacity",
                "Portal view opacity (%)",
                "Opacidad de la vista (%)",
                "Opacidad de la vista (%)",
                "Opacidad de la vista (%)");
        text("utilitiesextras.configuration.tweaks.portalViewOpacity.tooltip",
                "Below 100 the portal swirl shows through.",
                "Por debajo de 100 se transparenta el remolino del portal.",
                "Por debajo de 100 se transparenta el remolino del portal.",
                "Por debajo de 100 se transparenta el remolino del portal.");
        text("utilitiesextras.configuration.tweaks.portalViewOtherMods",
                "See through other mods' portals",
                "Ver a través de portales de otros mods",
                "Ver a través de portales de otros mods",
                "Ver a través de portales de otros mods");
        text("utilitiesextras.configuration.tweaks.portalViewOtherMods.tooltip",
                "Twilight Forest and other modded portals, upright or in the floor.",
                "Twilight Forest y otros portales de mods, verticales o en el suelo.",
                "Twilight Forest y otros portales de mods, verticales o en el suelo.",
                "Twilight Forest y otros portales de mods, verticales o en el suelo.");
        text("utilitiesextras.configuration.tweaks.portalViewModded",
                "Portal view for other mods",
                "Vista de portales de otros mods",
                "Vista de portales de otros mods",
                "Vista de portales de otros mods");
        text("utilitiesextras.configuration.tweaks.portalViewModded.tooltip",
                "Remembers where modded portals lead when a player crosses them. Never creates portals.",
                "Recuerda a dónde llevan los portales de mods cuando un jugador los cruza. Nunca crea portales.",
                "Recuerda a dónde llevan los portales de mods cuando un jugador los cruza. Nunca crea portales.",
                "Recuerda a dónde llevan los portales de mods cuando un jugador los cruza. Nunca crea portales.");
        text("utilitiesextras.configuration.tweaks.portalViewEndPortals",
                "See through End portals",
                "Ver a través de los portales del End",
                "Ver a través de los portales del End",
                "Ver a través de los portales del End");
        text("utilitiesextras.configuration.tweaks.portalViewEndPortals.tooltip",
                "Shows the other side on top of the starry surface.",
                "Muestra el otro lado por encima del efecto de estrellas.",
                "Muestra el otro lado por encima del efecto de estrellas.",
                "Muestra el otro lado por encima del efecto de estrellas.");
        text("utilitiesextras.configuration.tweaks.portalViewSoftEdge",
                "Soft portal edges",
                "Bordes suaves en la vista del portal",
                "Bordes suaves en la vista del portal",
                "Bordes suaves en la vista del portal");
        text("utilitiesextras.configuration.tweaks.portalViewSoftEdge.tooltip",
                "Blends the view into the portal frame with a faint glow instead of a hard cut.",
                "Funde la vista con el marco del portal con un brillo tenue en vez de un corte seco.",
                "Funde la vista con el marco del portal con un brillo tenue en vez de un corte seco.",
                "Funde la vista con el marco del portal con un brillo tenue en vez de un corte seco.");
        text("utilitiesextras.configuration.tweaks.portalViewEntities",
                "Show entities through portals (experimental)",
                "Mostrar entidades a travÃ©s de los portales (experimental)",
                "Mostrar entidades a travÃ©s de los portales (experimental)",
                "Mostrar entidades a travÃ©s de los portales (experimental)");
        text("utilitiesextras.configuration.tweaks.portalViewEntities.tooltip",
                "Draws mobs and items near the other side, refreshed about once a second. Needs fancy graphics and no shader pack.",
                "Dibuja mobs y objetos cerca del otro lado, refrescados cada segundo aproximadamente. Necesita grÃ¡ficos normales y sin shaders.",
                "Dibuja mobs y objetos cerca del otro lado, refrescados cada segundo aproximadamente. Necesita grÃ¡ficos normales y sin shaders.",
                "Dibuja mobs y objetos cerca del otro lado, refrescados cada segundo aproximadamente. Necesita grÃ¡ficos normales y sin shaders.");
        text("utilitiesextras.configuration.tweaks.portalViewBlockEntities",
                "Show signs, chests and heads through portals (experimental)",
                "Mostrar carteles, cofres y cabezas a travÃ©s de los portales (experimental)",
                "Mostrar carteles, cofres y cabezas a travÃ©s de los portales (experimental)",
                "Mostrar carteles, cofres y cabezas a travÃ©s de los portales (experimental)");
        text("utilitiesextras.configuration.tweaks.portalViewBlockEntities.tooltip",
                "Draws blocks that need a special renderer. Needs fancy graphics and no shader pack.",
                "Dibuja los bloques que necesitan un renderizador propio. Necesita grÃ¡ficos normales y sin shaders.",
                "Dibuja los bloques que necesitan un renderizador propio. Necesita grÃ¡ficos normales y sin shaders.",
                "Dibuja los bloques que necesitan un renderizador propio. Necesita grÃ¡ficos normales y sin shaders.");
        text("utilitiesextras.configuration.tweaks.portalInteractClient",
                "Interact through portals (client)",
                "Interactuar a traves de los portales (cliente)",
                "Interactuar a traves de los portales (cliente)",
                "Interactuar a traves de los portales (cliente)");
        text("utilitiesextras.configuration.tweaks.portalInteractClient.tooltip",
                "Break, place and use blocks you see through a portal. Needs the portal view enabled.",
                "Rompe, coloca y usa los bloques que ves a traves de un portal. Necesita la vista de portales activada.",
                "Rompe, coloca y usa los bloques que ves a traves de un portal. Necesita la vista de portales activada.",
                "Rompe, coloca y usa los bloques que ves a traves de un portal. Necesita la vista de portales activada.");
        text("utilitiesextras.configuration.tweaks.portalViewEnd",
                "Portal view for End portals",
                "Vista de los portales del End",
                "Vista de los portales del End",
                "Vista de los portales del End");
        text("utilitiesextras.configuration.tweaks.portalViewEnd.tooltip",
                "Sends the other side of vanilla End portals. Never creates the platform or unexplored End terrain.",
                "Envía el otro lado de los portales del End. Nunca crea la plataforma ni terreno sin explorar del End.",
                "Envía el otro lado de los portales del End. Nunca crea la plataforma ni terreno sin explorar del End.",
                "Envía el otro lado de los portales del End. Nunca crea la plataforma ni terreno sin explorar del End.");
        text("utilitiesextras.configuration.tweaks.portalViewExtras",
                "Allow entities in portal view",
                "Permitir entidades en la vista de portales",
                "Permitir entidades en la vista de portales",
                "Permitir entidades en la vista de portales");
        text("utilitiesextras.configuration.tweaks.portalViewExtras.tooltip",
                "Sends nearby entities and signs/chests of the destination to players who ask for them.",
                "EnvÃ­a las entidades cercanas y los carteles y cofres del destino a quien los pida.",
                "EnvÃ­a las entidades cercanas y los carteles y cofres del destino a quien los pida.",
                "EnvÃ­a las entidades cercanas y los carteles y cofres del destino a quien los pida.");
        text("utilitiesextras.configuration.tweaks.portalViewLive",
                "Live portal view",
                "Vista de portales en vivo",
                "Vista de portales en vivo",
                "Vista de portales en vivo");
        text("utilitiesextras.configuration.tweaks.portalViewLive.tooltip",
                "Applies block changes on the other side to the portal view almost instantly, and lets you interact with it.",
                "Aplica al instante los cambios de bloques del otro lado en la vista del portal y permite interactuar con ella.",
                "Aplica al instante los cambios de bloques del otro lado en la vista del portal y permite interactuar con ella.",
                "Aplica al instante los cambios de bloques del otro lado en la vista del portal y permite interactuar con ella.");
        text("utilitiesextras.configuration.tweaks.portals",
                "Portals",
                "Portales",
                "Portales",
                "Portales");
        text("utilitiesextras.configuration.tweaks.portals.tooltip",
                "Preloading and portal view.",
                "Precarga y vista de portales.",
                "Precarga y vista de portales.",
                "Precarga y vista de portales.");
        text("utilitiesextras.configuration.tweaks.portalInteract",
                "Interact through portals",
                "Interactuar a traves de portales",
                "Interactuar a traves de portales",
                "Interactuar a traves de portales");
        text("utilitiesextras.configuration.tweaks.portalInteract.tooltip",
                "Lets players break, place and use blocks seen through a portal without crossing it. Checked on the server.",
                "Permite romper, colocar y usar los bloques que se ven por un portal sin cruzarlo. Se comprueba en el servidor.",
                "Permite romper, colocar y usar los bloques que se ven por un portal sin cruzarlo. Se comprueba en el servidor.",
                "Permite romper, colocar y usar los bloques que se ven por un portal sin cruzarlo. Se comprueba en el servidor.");
        text("utilitiesextras.configuration.tweaks.portalInteractDropsToPlayer",
                "Portal drops go to the player",
                "Los drops de portal van al jugador",
                "Los drops de portal van al jugador",
                "Los drops de portal van al jugador");
        text("utilitiesextras.configuration.tweaks.portalInteractDropsToPlayer.tooltip",
                "Blocks broken through a portal put their drops straight into the player's inventory instead of the other side.",
                "Los bloques rotos a traves de un portal meten sus drops directo en el inventario del jugador en vez de dejarlos al otro lado.",
                "Los bloques rotos a traves de un portal meten sus drops directo en el inventario del jugador en vez de dejarlos al otro lado.",
                "Los bloques rotos a traves de un portal meten sus drops directo en el inventario del jugador en vez de dejarlos al otro lado.");
        text("utilitiesextras.configuration.tweaks.portalPreload",
                "Preload portal destination",
                "Precargar el destino del portal",
                "Precargar el destino del portal",
                "Precargar el destino del portal");
        text("utilitiesextras.configuration.tweaks.portalPreload.tooltip",
                "Loads the destination chunks while you stand in a Nether or framed End portal.",
                "Carga los chunks del destino mientras estás dentro de un portal del Nether o del End con marco.",
                "Carga los chunks del destino mientras estás dentro de un portal del Nether o del End con marco.",
                "Carga los chunks del destino mientras estás dentro de un portal del Nether o del End con marco.");
        text("utilitiesextras.configuration.tweaks.portalPreloadRadius",
                "Preload radius (chunks)",
                "Radio de precarga (chunks)",
                "Radio de precarga (chunks)",
                "Radio de precarga (chunks)");
        text("utilitiesextras.configuration.tweaks.portalPreloadRadius.tooltip",
                "Higher values use more server memory.",
                "Más radio usa más memoria del servidor.",
                "Más radio usa más memoria del servidor.",
                "Más radio usa más memoria del servidor.");
        text("utilitiesextras.configuration.tweaks.portalViewServer",
                "Allow portal view",
                "Permitir la vista de portales",
                "Permitir la vista de portales",
                "Permitir la vista de portales");
        text("utilitiesextras.configuration.tweaks.portalViewServer.tooltip",
                "Sends destination blocks to players who enable the view.",
                "Envía los bloques del destino a quien active la vista.",
                "Envía los bloques del destino a quien active la vista.",
                "Envía los bloques del destino a quien active la vista.");
        text("utilitiesextras.configuration.tweaks.portals.button",
                "Edit",
                "Editar",
                "Editar",
                "Editar");
        text("utilitiesextras.configuration.tweaks.hideFireOverlay",
                "Hide fire overlay",
                "Ocultar fuego en pantalla",
                "Ocultar fuego en pantalla",
                "Ocultar fuego en pantalla");
        text("utilitiesextras.configuration.tweaks.hideFireOverlay.tooltip",
                "No fire on screen while burning.",
                "Sin fuego en pantalla al quemarte.",
                "Sin fuego en pantalla al quemarte.",
                "Sin fuego en pantalla al quemarte.");
        text("utilitiesextras.configuration.tweaks.clearLavaVision",
                "Clear lava vision",
                "Ver bien en la lava",
                "Ver bien en la lava",
                "Ver bien en la lava");
        text("utilitiesextras.configuration.tweaks.clearLavaVision.tooltip",
                "See normally while swimming in lava.",
                "Ves con normalidad al nadar en lava.",
                "Ves con normalidad al nadar en lava.",
                "Ves con normalidad al nadar en lava.");
        text("utilitiesextras.dimension_lock.blocked",
                "This dimension is locked",
                "Esta dimensión está bloqueada",
                "Esta dimensión está bloqueada",
                "Esta dimensión está bloqueada");
        text("utilitiesextras.dimension_lock.requires",
                "You need %1$s x %2$s to enter",
                "Necesitas %1$s x %2$s para entrar",
                "Necesitás %1$s x %2$s para entrar",
                "Necesitas %1$s x %2$s para entrar");
        text("utilitiesextras.rtp.blocked_dimension",
                "You cannot use /rtp in this dimension",
                "No puedes usar /rtp en esta dimensión",
                "No podés usar /rtp en esta dimensión",
                "No puedes usar /rtp en esta dimensión");
        text("utilitiesextras.rtp.already_searching",
                "Already searching for a location",
                "Ya se está buscando un lugar",
                "Ya se está buscando un lugar",
                "Ya se está buscando un lugar");
        text("utilitiesextras.rtp.cooldown",
                "Wait %s seconds before using /rtp again",
                "Espera %s segundos para volver a usar /rtp",
                "Esperá %s segundos para volver a usar /rtp",
                "Espera %s segundos para volver a usar /rtp");
        text("utilitiesextras.rtp.searching",
                "Searching for a safe location...",
                "Buscando un lugar seguro...",
                "Buscando un lugar seguro...",
                "Buscando un lugar seguro...");
        text("utilitiesextras.rtp.failed",
                "No safe location found, try again",
                "No se encontró un lugar seguro, inténtalo de nuevo",
                "No se encontró un lugar seguro, probá de nuevo",
                "No se encontró un lugar seguro, inténtalo de nuevo");
        text("utilitiesextras.rtp.success",
                "Teleported to %s, %s, %s",
                "Teletransportado a %s, %s, %s",
                "Teletransportado a %s, %s, %s",
                "Teletransportado a %s, %s, %s");
        text("utilitiesextras.claims.none",
                "No claims found",
                "No se encontraron protecciones",
                "No se encontraron protecciones",
                "No se encontraron protecciones");
        text("utilitiesextras.claims.area",
                "  %1$s  x=%2$s z=%3$s  (%4$s chunks)",
                "  %1$s  x=%2$s z=%3$s  (%4$s chunks)",
                "  %1$s  x=%2$s z=%3$s  (%4$s chunks)",
                "  %1$s  x=%2$s z=%3$s  (%4$s chunks)");
    }

    private void addClient() {
        text("utilitiesextras.configuration.section.utilitiesextras.client.client.toml",
                "Client HUDs",
                "HUD del cliente",
                "HUD del cliente",
                "HUD del cliente");
        text("utilitiesextras.configuration.section.utilitiesextras.client.client.toml.title",
                "Client HUDs",
                "HUD del cliente",
                "HUD del cliente",
                "HUD del cliente");
        text("utilitiesextras.client.armor",
                "Armor: %s",
                "Armadura: %s",
                "Armadura: %s",
                "Armadura: %s");
        text("utilitiesextras.configuration.client.potionHud",
                "Potion HUD",
                "HUD de pociones",
                "HUD de pociones",
                "HUD de pociones");
        text("utilitiesextras.configuration.client.potionHud.button",
                "Edit",
                "Editar",
                "Editar",
                "Editar");
        text("utilitiesextras.configuration.client.potionEnabled",
                "Potion HUD",
                "HUD de pociones",
                "HUD de pociones",
                "HUD de pociones");
        text("key.categories.utilitiesextras",
                "Utilities Extras",
                "Utilities Extras",
                "Utilities Extras",
                "Utilities Extras");
        text("key.utilitiesextras.move_potion_hud",
                "Edit HUDs",
                "Editar los HUD",
                "Editar los HUD",
                "Editar los HUD");
        text("utilitiesextras.hudEdit.title",
                "Edit HUDs",
                "Editar los HUD",
                "Editar los HUD",
                "Editar los HUD");
        text("utilitiesextras.hudEdit.help",
                "Drag to move, gear or right click for options, Esc to save",
                "Arrastra para mover, engranaje o clic derecho para opciones, Esc para guardar",
                "Arrastra para mover, engranaje o clic derecho para opciones, Esc para guardar",
                "Arrastra para mover, engranaje o clic derecho para opciones, Esc para guardar");
        text("utilitiesextras.hudEdit.potion",
                "Potions",
                "Pociones",
                "Pociones",
                "Pociones");
        text("utilitiesextras.hudEdit.armor",
                "Armor and items",
                "Armadura y objetos",
                "Armadura y objetos",
                "Armadura y objetos");
        text("utilitiesextras.hudEdit.target",
                "Target panel",
                "Panel del objetivo",
                "Panel del objetivo",
                "Panel del objetivo");
        text("utilitiesextras.hudEdit.cat",
                "Spinning cat (uiia)",
                "Gato que gira (uiia)",
                "Gato que gira (uiia)",
                "Gato que gira (uiia)");
        text("utilitiesextras.hudEdit.numbers",
                "Damage numbers",
                "Números de daño",
                "Números de daño",
                "Números de daño");
        text("utilitiesextras.hudEdit.disabled",
                "%s (off)",
                "%s (desactivado)",
                "%s (desactivado)",
                "%s (desactivado)");
        text("utilitiesextras.hudEdit.reset",
                "Reset position",
                "Restablecer posición",
                "Restablecer posición",
                "Restablecer posición");
        text("utilitiesextras.configuration.client.potionInventoryOffsetX",
                "Inventory offset X",
                "Desplazamiento X en inventario",
                "Desplazamiento X en inventario",
                "Desplazamiento X en inventario");
        text("utilitiesextras.configuration.client.potionInventoryOffsetX.tooltip",
                "Horizontal offset from the centre.",
                "Desplazamiento horizontal desde el centro.",
                "Desplazamiento horizontal desde el centro.",
                "Desplazamiento horizontal desde el centro.");
        text("utilitiesextras.configuration.client.potionInventoryOffsetY",
                "Inventory offset Y",
                "Desplazamiento Y en inventario",
                "Desplazamiento Y en inventario",
                "Desplazamiento Y en inventario");
        text("utilitiesextras.configuration.client.potionInventoryOffsetY.tooltip",
                "Distance from the top.",
                "Distancia desde arriba.",
                "Distancia desde arriba.",
                "Distancia desde arriba.");
        text("utilitiesextras.configuration.twilightDeepslate",
                "Twilight deepslate",
                "Pizarra profunda en el Bosque Crepuscular",
                "Pizarra profunda en el Bosque Crepuscular",
                "Pizarra profunda en el Bosque Crepuscular");
        text("utilitiesextras.configuration.twilightDeepslateTop",
                "Deepslate start height",
                "Altura donde empieza la pizarra profunda",
                "Altura donde empieza la pizarra profunda",
                "Altura donde empieza la pizarra profunda");
        text("utilitiesextras.configuration.twilightAncientCity",
                "Ancient cities in the Twilight Forest",
                "Ciudades antiguas en el Bosque Crepuscular",
                "Ciudades antiguas en el Bosque Crepuscular",
                "Ciudades antiguas en el Bosque Crepuscular");
        text("utilitiesextras.configuration.buryUndergroundStructures",
                "Bury underground structures",
                "Enterrar estructuras subterráneas",
                "Enterrar estructuras subterráneas",
                "Enterrar estructuras subterráneas");
        text("utilitiesextras.configuration.meteoriteLakeFix",
                "AE2 meteorite lake fix",
                "Arreglo de lagos de meteoritos de AE2",
                "Arreglo de lagos de meteoritos de AE2",
                "Arreglo de lagos de meteoritos de AE2");
        text("utilitiesextras.configuration.lootr",
                "Lootr support",
                "Soporte de Lootr",
                "Soporte de Lootr",
                "Soporte de Lootr");
        text("utilitiesextras.configuration.lootrSupport",
                "Lootr support",
                "Soporte de Lootr",
                "Soporte de Lootr",
                "Soporte de Lootr");
        text("utilitiesextras.configuration.lootrSpectriteDungeon",
                "Re:Spectrite dungeon loot",
                "Botín de la mazmorra de Re:Spectrite",
                "Botín de la mazmorra de Re:Spectrite",
                "Botín de la mazmorra de Re:Spectrite");
        text("utilitiesextras.configuration.lootrSpectriteChests",
                "Lootr for Spectrite chests",
                "Lootr en los cofres de Spectrite",
                "Lootr en los cofres de Spectrite",
                "Lootr en los cofres de Spectrite");
        text("utilitiesextras.configuration.lootrOtherMods",
                "Lootr for other mods' structures",
                "Lootr en estructuras de otros mods",
                "Lootr en estructuras de otros mods",
                "Lootr en estructuras de otros mods");
        text("utilitiesextras.configuration.lootrExtraMods",
                "Extra Lootr mods",
                "Mods extra para Lootr",
                "Mods extra para Lootr",
                "Mods extra para Lootr");
        text("utilitiesextras.configuration.lootrExtraBlocks",
                "Extra Lootr blocks",
                "Bloques extra para Lootr",
                "Bloques extra para Lootr",
                "Bloques extra para Lootr");
        text("utilitiesextras.configuration.lootrExceptions",
                "Lootr exceptions",
                "Excepciones de Lootr",
                "Excepciones de Lootr",
                "Excepciones de Lootr");
        text("utilitiesextras.configuration.client.potionCenterWithJei",
                "Centre in inventory with JEI",
                "Centrar en el inventario con JEI",
                "Centrar en el inventario con JEI",
                "Centrar en el inventario con JEI");
        text("utilitiesextras.configuration.client.potionCenterWithJei.tooltip",
                "With JEI installed, effects go to the top centre while an inventory is open.",
                "Con JEI, los efectos van arriba al centro mientras hay un inventario abierto.",
                "Con JEI, los efectos van arriba al centro mientras hay un inventario abierto.",
                "Con JEI, los efectos van arriba al centro mientras hay un inventario abierto.");
        text("utilitiesextras.configuration.client.potionInInventory",
                "Show in inventories",
                "Mostrar en inventarios",
                "Mostrar en inventarios",
                "Mostrar en inventarios");
        text("utilitiesextras.configuration.client.potionOffsetX",
                "Offset from right",
                "Separación derecha",
                "Separación derecha",
                "Separación derecha");
        text("utilitiesextras.configuration.client.potionOffsetY",
                "Offset from top",
                "Separación superior",
                "Separación superior",
                "Separación superior");
        text("utilitiesextras.configuration.client.potionBoxSize",
                "Box size",
                "Tamaño de casilla",
                "Tamaño de casilla",
                "Tamaño de casilla");
        text("utilitiesextras.configuration.client.potionPerRow",
                "Effects per row",
                "Efectos por fila",
                "Efectos por fila",
                "Efectos por fila");
        text("utilitiesextras.configuration.client.potionShowLevel",
                "Show effect level",
                "Mostrar nivel del efecto",
                "Mostrar nivel del efecto",
                "Mostrar nivel del efecto");
        text("utilitiesextras.configuration.client.armorHud",
                "Armor Status HUD",
                "HUD de armadura",
                "HUD de armadura",
                "HUD de armadura");
        text("utilitiesextras.configuration.client.armorHud.button",
                "Edit",
                "Editar",
                "Editar",
                "Editar");
        text("utilitiesextras.configuration.client.armorEnabled",
                "Armor Status HUD",
                "HUD de armadura",
                "HUD de armadura",
                "HUD de armadura");
        text("utilitiesextras.configuration.client.armorAnchor",
                "Alignment",
                "Alineación",
                "Alineación",
                "Alineación");
        text("utilitiesextras.configuration.client.armorOrientation",
                "Orientation",
                "Orientación",
                "Orientación",
                "Orientación");
        text("utilitiesextras.configuration.client.armorOffsetX",
                "X offset",
                "Desplazamiento X",
                "Desplazamiento X",
                "Desplazamiento X");
        text("utilitiesextras.configuration.client.armorOffsetY",
                "Y offset",
                "Desplazamiento Y",
                "Desplazamiento Y",
                "Desplazamiento Y");
        text("utilitiesextras.configuration.client.armorShowArmor",
                "Show worn armor",
                "Mostrar armadura equipada",
                "Mostrar armadura equipada",
                "Mostrar armadura equipada");
        text("utilitiesextras.configuration.client.armorShowHeld",
                "Show held items",
                "Mostrar objetos en la mano",
                "Mostrar objetos en la mano",
                "Mostrar objetos en la mano");
        text("utilitiesextras.configuration.client.armorShowArrows",
                "Show remaining arrows",
                "Mostrar flechas restantes",
                "Mostrar flechas restantes",
                "Mostrar flechas restantes");
        text("utilitiesextras.configuration.client.armorShowText",
                "Show text",
                "Mostrar texto",
                "Mostrar texto",
                "Mostrar texto");
        text("utilitiesextras.configuration.client.armorDurabilityMode",
                "Durability format",
                "Formato de durabilidad",
                "Formato de durabilidad",
                "Formato de durabilidad");
        text("utilitiesextras.configuration.client.armorShowMax",
                "Show maximum durability",
                "Mostrar durabilidad máxima",
                "Mostrar durabilidad máxima",
                "Mostrar durabilidad máxima");
        text("utilitiesextras.configuration.client.armorShowNames",
                "Show item names",
                "Mostrar nombres",
                "Mostrar nombres",
                "Mostrar nombres");
        text("utilitiesextras.configuration.client.armorShowBar",
                "Show vanilla bar",
                "Mostrar barra de vanilla",
                "Mostrar barra de vanilla",
                "Mostrar barra de vanilla");
        text("utilitiesextras.configuration.client.armorThresholdMedium",
                "Medium threshold (%)",
                "Umbral medio (%)",
                "Umbral medio (%)",
                "Umbral medio (%)");
        text("utilitiesextras.configuration.client.armorThresholdLow",
                "Low threshold (%)",
                "Umbral bajo (%)",
                "Umbral bajo (%)",
                "Umbral bajo (%)");
        text("utilitiesextras.configuration.client.armorThresholdCritical",
                "Critical threshold (%)",
                "Umbral crítico (%)",
                "Umbral crítico (%)",
                "Umbral crítico (%)");
        text("utilitiesextras.configuration.client.armorColorHigh",
                "High durability color",
                "Color de durabilidad alta",
                "Color de durabilidad alta",
                "Color de durabilidad alta");
        text("utilitiesextras.configuration.client.armorColorMedium",
                "Medium durability color",
                "Color de durabilidad media",
                "Color de durabilidad media",
                "Color de durabilidad media");
        text("utilitiesextras.configuration.client.armorColorLow",
                "Low durability color",
                "Color de durabilidad baja",
                "Color de durabilidad baja",
                "Color de durabilidad baja");
        text("utilitiesextras.configuration.client.armorColorCritical",
                "Critical durability color",
                "Color de durabilidad crítica",
                "Color de durabilidad crítica",
                "Color de durabilidad crítica");
        text("utilitiesextras.configuration.client.damageNumbers",
                "Damage numbers",
                "Números de daño",
                "Números de daño",
                "Números de daño");
        text("utilitiesextras.configuration.client.damageNumbers.button",
                "Edit",
                "Editar",
                "Editar",
                "Editar");
        text("utilitiesextras.configuration.client.numbersEnabled",
                "Damage numbers",
                "Números de daño",
                "Números de daño",
                "Números de daño");
        text("utilitiesextras.configuration.client.numbersHealing",
                "Show healing",
                "Mostrar curación",
                "Mostrar curación",
                "Mostrar curación");
        text("utilitiesextras.configuration.client.numbersOwnPlayer",
                "Show on yourself",
                "Mostrar sobre ti",
                "Mostrar sobre vos",
                "Mostrar sobre ti");
        text("utilitiesextras.configuration.client.numbersSeeThrough",
                "Visible through blocks",
                "Visibles a través de bloques",
                "Visibles a través de bloques",
                "Visibles a través de bloques");
        text("utilitiesextras.configuration.client.numbersRange",
                "Range (blocks)",
                "Alcance (bloques)",
                "Alcance (bloques)",
                "Alcance (bloques)");
        text("utilitiesextras.configuration.client.numbersScale",
                "Text scale",
                "Escala del texto",
                "Escala del texto",
                "Escala del texto");
        text("utilitiesextras.configuration.client.numbersColorDamage",
                "Damage color",
                "Color del daño",
                "Color del daño",
                "Color del daño");
        text("utilitiesextras.configuration.client.numbersColorHeal",
                "Healing color",
                "Color de la curación",
                "Color de la curación",
                "Color de la curación");
        text("utilitiesextras.configuration.client.targetPanel",
                "Target panel",
                "Panel de objetivo",
                "Panel de objetivo",
                "Panel de objetivo");
        text("utilitiesextras.configuration.client.targetPanel.button",
                "Edit",
                "Editar",
                "Editar",
                "Editar");
        text("utilitiesextras.configuration.client.panelEnabled",
                "Target panel",
                "Panel de objetivo",
                "Panel de objetivo",
                "Panel de objetivo");
        text("utilitiesextras.configuration.client.panelAnchor",
                "Alignment",
                "Alineación",
                "Alineación",
                "Alineación");
        text("utilitiesextras.configuration.client.panelOffsetX",
                "X offset",
                "Desplazamiento X",
                "Desplazamiento X",
                "Desplazamiento X");
        text("utilitiesextras.configuration.client.panelOffsetY",
                "Y offset",
                "Desplazamiento Y",
                "Desplazamiento Y",
                "Desplazamiento Y");
        text("utilitiesextras.configuration.client.panelRange",
                "Range (blocks)",
                "Alcance (bloques)",
                "Alcance (bloques)",
                "Alcance (bloques)");
        text("utilitiesextras.configuration.client.panelLingerTicks",
                "Linger time (ticks)",
                "Permanencia (ticks)",
                "Permanencia (ticks)",
                "Permanencia (ticks)");
        text("utilitiesextras.configuration.client.panelShowModel",
                "Show entity model",
                "Mostrar modelo de la entidad",
                "Mostrar modelo de la entidad",
                "Mostrar modelo de la entidad");
        text("utilitiesextras.configuration.client.panelShowArmor",
                "Show armor value",
                "Mostrar armadura",
                "Mostrar armadura",
                "Mostrar armadura");
        text("utilitiesextras.configuration.client.panelScale",
                "Panel scale",
                "Escala del panel",
                "Escala del panel",
                "Escala del panel");
        text("utilitiesextras.configuration.client.anchor.top_left",
                "Top left",
                "Arriba a la izquierda",
                "Arriba a la izquierda",
                "Arriba a la izquierda");
        text("utilitiesextras.configuration.client.anchor.top_center",
                "Top center",
                "Arriba al centro",
                "Arriba al centro",
                "Arriba al centro");
        text("utilitiesextras.configuration.client.anchor.top_right",
                "Top right",
                "Arriba a la derecha",
                "Arriba a la derecha",
                "Arriba a la derecha");
        text("utilitiesextras.configuration.client.anchor.middle_left",
                "Middle left",
                "Centro izquierda",
                "Centro izquierda",
                "Centro izquierda");
        text("utilitiesextras.configuration.client.anchor.middle_right",
                "Middle right",
                "Centro derecha",
                "Centro derecha",
                "Centro derecha");
        text("utilitiesextras.configuration.client.anchor.bottom_left",
                "Bottom left",
                "Abajo a la izquierda",
                "Abajo a la izquierda",
                "Abajo a la izquierda");
        text("utilitiesextras.configuration.client.anchor.bottom_center",
                "Bottom center",
                "Abajo al centro",
                "Abajo al centro",
                "Abajo al centro");
        text("utilitiesextras.configuration.client.anchor.bottom_right",
                "Bottom right",
                "Abajo a la derecha",
                "Abajo a la derecha",
                "Abajo a la derecha");
        text("utilitiesextras.configuration.client.orientation.vertical",
                "Vertical",
                "Vertical",
                "Vertical",
                "Vertical");
        text("utilitiesextras.configuration.client.orientation.horizontal",
                "Horizontal",
                "Horizontal",
                "Horizontal",
                "Horizontal");
        text("utilitiesextras.configuration.client.durabilityMode.value",
                "Exact value",
                "Valor exacto",
                "Valor exacto",
                "Valor exacto");
        text("utilitiesextras.configuration.client.durabilityMode.percent",
                "Percentage",
                "Porcentaje",
                "Porcentaje",
                "Porcentaje");
        text("utilitiesextras.configuration.client.potionEnabled.tooltip",
                "Replaces the vanilla effect icons.",
                "Sustituye los iconos de efectos de vanilla.",
                "Reemplaza los íconos de efectos de vanilla.",
                "Reemplaza los íconos de efectos de vanilla.");
        text("utilitiesextras.configuration.client.potionInInventory.tooltip",
                "Also draws the HUD over inventory screens and keeps JEI out of the way.",
                "También dibuja el HUD en los inventarios y aparta JEI.",
                "También dibuja el HUD en los inventarios y aparta JEI.",
                "También dibuja el HUD en los inventarios y aparta JEI.");
        text("utilitiesextras.configuration.client.armorEnabled.tooltip",
                "Command: /armorstatus config",
                "Comando: /armorstatus config",
                "Comando: /armorstatus config",
                "Comando: /armorstatus config");
    }

    private void addContent() {
        text("itemGroup.utilitiesextras.content",
                "Utilities Extras",
                "Utilities Extras",
                "Utilities Extras",
                "Utilities Extras");
        text("entity.utilitiesextras.temporal_accelerator",
                "Temporal Accelerator",
                "Acelerador temporal",
                "Acelerador temporal",
                "Acelerador temporal");
        text("item.utilitiesextras.temporal_bottle",
                "Temporal Bottle",
                "Botella temporal",
                "Botella temporal",
                "Botella temporal");
        text("item.utilitiesextras.temporal_bottle.stored",
                "Stored time %s:%s:%s",
                "Tiempo almacenado %s:%s:%s",
                "Tiempo almacenado %s:%s:%s",
                "Tiempo almacenado %s:%s:%s");
        text("item.utilitiesextras.temporal_bottle.total",
                "Total accumulated time %s:%s:%s",
                "Tiempo total acumulado %s:%s:%s",
                "Tiempo total acumulado %s:%s:%s",
                "Tiempo total acumulado %s:%s:%s");
        text("item.utilitiesextras.blaze_spear",
                "Blaze Spear",
                "Lanza de blaze",
                "Lanza de blaze",
                "Lanza de blaze");
        text("item.utilitiesextras.blaze_spear.desc",
                "Fire Aspect X, hits harder the more creatures burn nearby. Sneak + use changes mode.",
                "Aspecto ígneo X; pega más cuantos más seres ardan cerca. Agachado + usar cambia de modo.",
                "Aspecto ígneo X; pega más cuantos más seres ardan cerca. Agachado + usar cambia de modo.",
                "Aspecto ígneo X; pega más cuantos más seres ardan cerca. Agachado + usar cambia de modo.");
        text("item.utilitiesextras.crystal_spear",
                "Crystal Spear",
                "Lanza de cristal",
                "Lanza de cristal",
                "Lanza de cristal");
        text("item.utilitiesextras.crystal_spear.desc",
                "Marks targets, breaks blocking and deals void damage that grows with armor. Sneak + use changes mode.",
                "Marca objetivos, rompe el bloqueo y hace daño de vacío que crece con la armadura. Agachado + usar cambia de modo.",
                "Marca objetivos, rompe el bloqueo y hace daño de vacío que crece con la armadura. Agachado + usar cambia de modo.",
                "Marca objetivos, rompe el bloqueo y hace daño de vacío que crece con la armadura. Agachado + usar cambia de modo.");
        text("item.utilitiesextras.infinity_spear",
                "Infinity Spear",
                "Lanza infinita",
                "Lanza infinita",
                "Lanza infinita");
        text("item.utilitiesextras.infinity_spear.desc",
                "Kills in one hit, Looting X, marks targets. Sneak + use changes mode.",
                "Mata de un golpe, Botín X y marca objetivos. Agachado + usar cambia de modo.",
                "Mata de un golpe, Botín X y marca objetivos. Agachado + usar cambia de modo.",
                "Mata de un golpe, Botín X y marca objetivos. Agachado + usar cambia de modo.");
        text("item.utilitiesextras.infinity_spear.no_target",
                "No target in range",
                "No hay objetivos al alcance",
                "No hay objetivos al alcance",
                "No hay objetivos al alcance");
        text("item.utilitiesextras.spear_mode",
                "Mode: %s",
                "Modo: %s",
                "Modo: %s",
                "Modo: %s");
        text("item.utilitiesextras.spear_mode.normal",
                "Normal",
                "Normal",
                "Normal",
                "Normal");
        text("item.utilitiesextras.spear_mode.blast",
                "Blast",
                "Estallido",
                "Explosión",
                "Explosión");
        text("item.utilitiesextras.spear_mode.shatter",
                "Shatter",
                "Fragmentación",
                "Fragmentación",
                "Fragmentación");
        text("item.utilitiesextras.spear_mode.sevenfold",
                "Seven in, seven out",
                "Siete entradas, siete salidas",
                "Siete entradas, siete salidas",
                "Siete entradas, siete salidas");
        text("item.utilitiesextras.spear_mode.lunge",
                "Lunge",
                "Embestida",
                "Embestida",
                "Embestida");
        text("item.utilitiesextras.spear_mode.long_range",
                "Long range",
                "Largo alcance",
                "Largo alcance",
                "Largo alcance");
        text("item.utilitiesextras.spear_marked",
                "Marked target: %s",
                "Objetivo marcado: %s",
                "Objetivo marcado: %s",
                "Objetivo marcado: %s");
        text("item.utilitiesextras.crystal_spear.cooldown",
                "Recharging: %s s",
                "Recargando: %s s",
                "Recargando: %s s",
                "Recargando: %s s");
        text("item.utilitiesextras.crystal_spear.no_target",
                "No target in range",
                "No hay objetivos al alcance",
                "No hay objetivos al alcance",
                "No hay objetivos al alcance");
        text("item.utilitiesextras.crystal_spear.target_unavailable",
                "Target unavailable",
                "Objetivo no disponible",
                "Objetivo no disponible",
                "Objetivo no disponible");
        text("item.utilitiesextras.crystal_spear.exhausted",
                "Thrusts spent, recharging for %s s",
                "Estocadas agotadas, recarga de %s s",
                "Estocadas agotadas, recarga de %s s",
                "Estocadas agotadas, recarga de %s s");
        text("item.utilitiesextras.crystal_spear.thrusts",
                "Thrusts remaining: %s/14",
                "Estocadas restantes: %s/14",
                "Estocadas restantes: %s/14",
                "Estocadas restantes: %s/14");
        text("item.utilitiesextras.infinity_spear.target_unavailable",
                "Target unavailable",
                "Objetivo no disponible",
                "Objetivo no disponible",
                "Objetivo no disponible");
        text("item.utilitiesextras.infinity_spear.long_range",
                "Use: jump to the marked target",
                "Usar: salta hasta el objetivo marcado",
                "Usar: salta hasta el objetivo marcado",
                "Usar: salta hasta el objetivo marcado");
        text("item.utilitiesextras.music_disc_manteca",
                "Music Disc",
                "Disco de música",
                "Disco de música",
                "Disco de música");
        text("jukebox_song.utilitiesextras.manteca",
                "Alonso Mazza - Manteca",
                "Alonso Mazza - Manteca",
                "Alonso Mazza - Manteca",
                "Alonso Mazza - Manteca");
        text("item.utilitiesextras.music_disc_la_mujer_del_pelotero",
                "Music Disc",
                "Disco de música",
                "Disco de música",
                "Disco de música");
        text("jukebox_song.utilitiesextras.la_mujer_del_pelotero",
                "Angel Dr - La mujer del pelotero",
                "Angel Dr - La mujer del pelotero",
                "Angel Dr - La mujer del pelotero",
                "Angel Dr - La mujer del pelotero");
        text("item.utilitiesextras.music_disc_pucho_loco",
                "Music Disc",
                "Disco de música",
                "Disco de música",
                "Disco de música");
        text("jukebox_song.utilitiesextras.pucho_loco",
                "Damas Gratis - Pucho loco",
                "Damas Gratis - Pucho loco",
                "Damas Gratis - Pucho loco",
                "Damas Gratis - Pucho loco");
        text("item.utilitiesextras.music_disc_sos_un_boton",
                "Music Disc",
                "Disco de música",
                "Disco de música",
                "Disco de música");
        text("jukebox_song.utilitiesextras.sos_un_boton",
                "Flor de Piedra - Sos un botón",
                "Flor de Piedra - Sos un botón",
                "Flor de Piedra - Sos un botón",
                "Flor de Piedra - Sos un botón");
        text("item.utilitiesextras.music_disc_la_marca_de_la_gorra",
                "Music Disc",
                "Disco de música",
                "Disco de música",
                "Disco de música");
        text("jukebox_song.utilitiesextras.la_marca_de_la_gorra",
                "Mala Fama - La marca de la gorra",
                "Mala Fama - La marca de la gorra",
                "Mala Fama - La marca de la gorra",
                "Mala Fama - La marca de la gorra");
        text("item.utilitiesextras.music_disc_quieren_bajarme",
                "Music Disc",
                "Disco de música",
                "Disco de música",
                "Disco de música");
        text("jukebox_song.utilitiesextras.quieren_bajarme",
                "Quieren bajarme",
                "Quieren bajarme",
                "Quieren bajarme",
                "Quieren bajarme");
        text("item.utilitiesextras.music_disc_yo_uso_visera",
                "Music Disc",
                "Disco de música",
                "Disco de música",
                "Disco de música");
        text("jukebox_song.utilitiesextras.yo_uso_visera",
                "Re Fantasma ft. Mala Fama - Yo uso visera",
                "Re Fantasma ft. Mala Fama - Yo uso visera",
                "Re Fantasma ft. Mala Fama - Yo uso visera",
                "Re Fantasma ft. Mala Fama - Yo uso visera");
        text("subtitles.utilitiesextras.uiia",
                "Cat spins",
                "Un gato gira",
                "Un gato gira",
                "Un gato gira");
        text("utilitiesextras.configuration.section.utilitiesextras.content.server.toml",
                "Content (gameplay)",
                "Contenido (juego)",
                "Contenido (juego)",
                "Contenido (juego)");
        text("utilitiesextras.configuration.section.utilitiesextras.content.server.toml.title",
                "Content (gameplay)",
                "Contenido (juego)",
                "Contenido (juego)",
                "Contenido (juego)");
        text("utilitiesextras.configuration.section.utilitiesextras.content.client.toml",
                "Content (visuals)",
                "Contenido (visual)",
                "Contenido (visual)",
                "Contenido (visual)");
        text("utilitiesextras.configuration.section.utilitiesextras.content.client.toml.title",
                "Content (visuals)",
                "Contenido (visual)",
                "Contenido (visual)",
                "Contenido (visual)");
        text("utilitiesextras.configuration.temporalBottle",
                "Temporal Bottle",
                "Botella temporal",
                "Botella temporal",
                "Botella temporal");
        text("utilitiesextras.configuration.temporalBottleMaxStoredTime",
                "Bottle: max stored time (ticks)",
                "Botella: tiempo máximo almacenado (ticks)",
                "Botella: tiempo máximo almacenado (ticks)",
                "Botella: tiempo máximo almacenado (ticks)");
        text("utilitiesextras.configuration.temporalBottleMaxTimeRatePower",
                "Bottle: max speed (power of 2)",
                "Botella: velocidad máxima (potencia de 2)",
                "Botella: velocidad máxima (potencia de 2)",
                "Botella: velocidad máxima (potencia de 2)");
        text("utilitiesextras.configuration.temporalBottleEachUseDuration",
                "Bottle: seconds per use",
                "Botella: segundos por uso",
                "Botella: segundos por uso",
                "Botella: segundos por uso");
        text("utilitiesextras.configuration.temporalBottleAverageRandomTick",
                "Bottle: average random tick (ticks)",
                "Botella: tick aleatorio medio (ticks)",
                "Botella: tick aleatorio medio (ticks)",
                "Botella: tick aleatorio medio (ticks)");
        text("utilitiesextras.jei.disc_drops",
                "Music discs",
                "Discos de música",
                "Discos de música",
                "Discos de música");
        text("utilitiesextras.jei.disc_drops.chance",
                "Chance: %s%%",
                "Probabilidad: %s %%",
                "Probabilidad: %s %%",
                "Probabilidad: %s %%");
        text("utilitiesextras.jei.disc_drops.creeper",
                "Creeper killed by a skeleton",
                "Creeper matado por un esqueleto",
                "Creeper matado por un esqueleto",
                "Creeper matado por un esqueleto");
        text("utilitiesextras.jei.disc_drops.other",
                "Not dropped by mobs",
                "No lo sueltan los mobs",
                "No lo sueltan los mobs",
                "No lo sueltan los mobs");
        text("utilitiesextras.configuration.vanillaDiscMobDrops",
                "Mobs drop vanilla discs",
                "Los mobs sueltan discos vanilla",
                "Los mobs sueltan discos vanilla",
                "Los mobs sueltan discos vanilla");
        text("utilitiesextras.jei.disc_drops.disabled",
                "Disabled in config",
                "Desactivado en la config",
                "Desactivado en la config",
                "Desactivado en la config");
        text("utilitiesextras.configuration.musicDiscDrops",
                "Mobs drop the new discs",
                "Los mobs sueltan los discos nuevos",
                "Los mobs sueltan los discos nuevos",
                "Los mobs sueltan los discos nuevos");
        text("utilitiesextras.configuration.musicDiscDropChance",
                "New disc drop chance",
                "Probabilidad de disco nuevo",
                "Probabilidad de disco nuevo",
                "Probabilidad de disco nuevo");
        text("utilitiesextras.configuration.vanillaSpearBehavior",
                "Spears like Minecraft 26.1.2",
                "Lanzas como en Minecraft 26.1.2",
                "Lanzas como en Minecraft 26.1.2",
                "Lanzas como en Minecraft 26.1.2");
        text("utilitiesextras.configuration.vanillaSpearDurability",
                "Vanilla spear durability",
                "Durabilidad vanilla de las lanzas",
                "Durabilidad vanilla de las lanzas",
                "Durabilidad vanilla de las lanzas");
        text("utilitiesextras.configuration.section.utilitiesextras.content.startup.toml",
                "Content (startup)",
                "Contenido (arranque)",
                "Contenido (arranque)",
                "Contenido (arranque)");
        text("utilitiesextras.configuration.section.utilitiesextras.content.startup.toml.title",
                "Content (startup)",
                "Contenido (arranque)",
                "Contenido (arranque)",
                "Contenido (arranque)");
        text("utilitiesextras.configuration.avaritiaSpears",
                "Avaritia spears",
                "Lanzas de Avaritia",
                "Lanzas de Avaritia",
                "Lanzas de Avaritia");
        text("utilitiesextras.configuration.infinitySpearKills",
                "Infinity Spear instant kill",
                "La lanza infinita mata de un golpe",
                "La lanza infinita mata de un golpe",
                "La lanza infinita mata de un golpe");
        text("entity.utilitiesextras.nautilus",
                "Nautilus",
                "Nautilus",
                "Nautilus",
                "Nautilus");
        text("entity.utilitiesextras.zombie_nautilus",
                "Zombie Nautilus",
                "Nautilus zombi",
                "Nautilus zombi",
                "Nautilus zombi");
        text("item.utilitiesextras.copper_nautilus_armor",
                "Copper Nautilus Armor",
                "Armadura de cobre para nautilus",
                "Armadura de cobre para nautilus",
                "Armadura de cobre para nautilus");
        text("item.utilitiesextras.iron_nautilus_armor",
                "Iron Nautilus Armor",
                "Armadura de hierro para nautilus",
                "Armadura de hierro para nautilus",
                "Armadura de hierro para nautilus");
        text("item.utilitiesextras.golden_nautilus_armor",
                "Golden Nautilus Armor",
                "Armadura de oro para nautilus",
                "Armadura de oro para nautilus",
                "Armadura de oro para nautilus");
        text("item.utilitiesextras.diamond_nautilus_armor",
                "Diamond Nautilus Armor",
                "Armadura de diamante para nautilus",
                "Armadura de diamante para nautilus",
                "Armadura de diamante para nautilus");
        text("item.utilitiesextras.netherite_nautilus_armor",
                "Netherite Nautilus Armor",
                "Armadura de netherita para nautilus",
                "Armadura de netherita para nautilus",
                "Armadura de netherita para nautilus");
        text("item.utilitiesextras.nautilus_spawn_egg",
                "Nautilus Spawn Egg",
                "Huevo generador de nautilus",
                "Huevo generador de nautilus",
                "Huevo generador de nautilus");
        text("item.utilitiesextras.zombie_nautilus_spawn_egg",
                "Zombie Nautilus Spawn Egg",
                "Huevo generador de nautilus zombi",
                "Huevo generador de nautilus zombi",
                "Huevo generador de nautilus zombi");
        text("effect.utilitiesextras.breath_of_the_nautilus",
                "Breath of the Nautilus",
                "Aliento del nautilus",
                "Aliento del nautilus",
                "Aliento del nautilus");
        text("item.utilitiesextras.spear_marked.jade",
                "Spear mark: %s s remaining",
                "Marca de lanza: quedan %s s",
                "Marca de lanza: quedan %s s",
                "Marca de lanza: quedan %s s");
        text("item.utilitiesextras.infinity",
                "Infinity",
                "Infinito",
                "Infinito",
                "Infinito");
        text("config.jade.plugin_utilitiesextras.spear_mark",
                "Spear mark",
                "Marca de lanza",
                "Marca de lanza",
                "Marca de lanza");
        text("subtitles.utilitiesextras.nautilus.ambient",
                "Nautilus chirps",
                "Un nautilus gorjea",
                "Un nautilus gorjea",
                "Un nautilus gorjea");
        text("subtitles.utilitiesextras.nautilus.hurt",
                "Nautilus hurts",
                "Un nautilus sufre",
                "Un nautilus sufre",
                "Un nautilus sufre");
        text("subtitles.utilitiesextras.nautilus.death",
                "Nautilus dies",
                "Un nautilus muere",
                "Un nautilus muere",
                "Un nautilus muere");
        text("subtitles.utilitiesextras.nautilus.swim",
                "Nautilus swims",
                "Un nautilus nada",
                "Un nautilus nada",
                "Un nautilus nada");
        text("subtitles.utilitiesextras.nautilus.eat",
                "Nautilus eats",
                "Un nautilus come",
                "Un nautilus come",
                "Un nautilus come");
        text("subtitles.utilitiesextras.nautilus.dash",
                "Nautilus dashes",
                "Un nautilus embiste",
                "Un nautilus embiste",
                "Un nautilus embiste");
        text("subtitles.utilitiesextras.nautilus.dash_ready",
                "Nautilus recovers",
                "Un nautilus se recupera",
                "Un nautilus se recupera",
                "Un nautilus se recupera");
        text("subtitles.utilitiesextras.nautilus.saddle",
                "Saddle equips",
                "Se coloca la silla",
                "Se coloca la silla",
                "Se coloca la silla");
        text("subtitles.utilitiesextras.nautilus.armor",
                "Nautilus armor equips",
                "Se coloca la armadura de nautilus",
                "Se coloca la armadura de nautilus",
                "Se coloca la armadura de nautilus");
        text("subtitles.utilitiesextras.zombie_nautilus.ambient",
                "Zombie Nautilus gurgles",
                "Un nautilus zombi borbotea",
                "Un nautilus zombi borbotea",
                "Un nautilus zombi borbotea");
        text("subtitles.utilitiesextras.zombie_nautilus.hurt",
                "Zombie Nautilus hurts",
                "Un nautilus zombi sufre",
                "Un nautilus zombi sufre",
                "Un nautilus zombi sufre");
        text("subtitles.utilitiesextras.zombie_nautilus.death",
                "Zombie Nautilus dies",
                "Un nautilus zombi muere",
                "Un nautilus zombi muere",
                "Un nautilus zombi muere");
        text("utilitiesextras.configuration.nautilus",
                "Nautilus",
                "Nautilus",
                "Nautilus",
                "Nautilus");
        text("utilitiesextras.configuration.nautilusNaturalSpawn",
                "Natural nautilus spawning",
                "Aparición natural de nautilus",
                "Aparición natural de nautilus",
                "Aparición natural de nautilus");
        text("utilitiesextras.configuration.nautilusSpawnChance",
                "Nautilus spawn chance",
                "Probabilidad de aparición del nautilus",
                "Probabilidad de aparición del nautilus",
                "Probabilidad de aparición del nautilus");
        text("utilitiesextras.configuration.zombieNautilusJockeyChance",
                "Zombie nautilus jockey chance",
                "Probabilidad de ahogado montando nautilus zombi",
                "Probabilidad de ahogado montando nautilus zombi",
                "Probabilidad de ahogado montando nautilus zombi");
        text("utilitiesextras.configuration.nautilusArmorLoot",
                "Nautilus armor in chests",
                "Armaduras de nautilus en cofres",
                "Armaduras de nautilus en cofres",
                "Armaduras de nautilus en cofres");
        text("utilitiesextras.configuration.nautilusDash",
                "Nautilus dash",
                "Embestida del nautilus",
                "Embestida del nautilus",
                "Embestida del nautilus");
        text("utilitiesextras.configuration.nautilusBreathEffect",
                "Breath of the Nautilus effect",
                "Efecto Aliento del nautilus",
                "Efecto Aliento del nautilus",
                "Efecto Aliento del nautilus");
        text("utilitiesextras.configuration.monoMusicDiscs",
                "Positional music discs (mono)",
                "Discos posicionales (mono)",
                "Discos posicionales (mono)",
                "Discos posicionales (mono)");
        text("utilitiesextras.configuration.catSpin",
                "Spinning cats (uiia)",
                "Gatos que giran (uiia)",
                "Gatos que giran (uiia)",
                "Gatos que giran (uiia)");
        text("utilitiesextras.configuration.catSpinCooldownSeconds",
                "Seconds between cat spins",
                "Segundos entre giros",
                "Segundos entre giros",
                "Segundos entre giros");
        text("utilitiesextras.configuration.catSpinRandom",
                "Random cat spins",
                "Giros al azar",
                "Giros al azar",
                "Giros al azar");
        text("utilitiesextras.configuration.catSpinJukeboxRadius",
                "Jukebox dance radius",
                "Radio de baile del tocadiscos",
                "Radio de baile del tocadiscos",
                "Radio de baile del tocadiscos");
        text("utilitiesextras.configuration.catSpinAnchor",
                "Cat image anchor",
                "Anclaje de la imagen del gato",
                "Anclaje de la imagen del gato",
                "Anclaje de la imagen del gato");
        text("utilitiesextras.configuration.catSpinOffsetX",
                "Cat image X offset",
                "Desplazamiento X de la imagen del gato",
                "Desplazamiento X de la imagen del gato",
                "Desplazamiento X de la imagen del gato");
        text("utilitiesextras.configuration.catSpinOffsetY",
                "Cat image Y offset",
                "Desplazamiento Y de la imagen del gato",
                "Desplazamiento Y de la imagen del gato",
                "Desplazamiento Y de la imagen del gato");
        text("utilitiesextras.configuration.catSpinOverlay",
                "Spinning cat overlay",
                "Imagen del gato en pantalla",
                "Imagen del gato en pantalla",
                "Imagen del gato en pantalla");
    }

    private void addTwilightOres() {
        text("utilitiesextras.configuration.section.utilitiesextras.twilight.ores.server.toml",
                "Twilight Forest ores",
                "Minerales del Bosque Crepuscular",
                "Minerales del Bosque Crepuscular",
                "Minerales del Bosque Crepuscular");
        text("utilitiesextras.configuration.section.utilitiesextras.twilight.ores.server.toml.title",
                "Twilight Forest ores",
                "Minerales del Bosque Crepuscular",
                "Minerales del Bosque Crepuscular",
                "Minerales del Bosque Crepuscular");
        text("utilitiesextras.configuration.twilightOres",
                "Mod ores in the Twilight Forest",
                "Minerales de mods en el Bosque Crepuscular",
                "Minerales de mods en el Bosque Crepuscular",
                "Minerales de mods en el Bosque Crepuscular");
        text("utilitiesextras.configuration.twilightOres.tooltip",
                "Only affects new chunks.",
                "Solo afecta a chunks nuevos.",
                "Solo afecta a chunks nuevos.",
                "Solo afecta a chunks nuevos.");
        text("utilitiesextras.configuration.automaticModOres",
                "Automatic mod ores",
                "Minerales automáticos de mods",
                "Minerales automáticos de mods",
                "Minerales automáticos de mods");
        text("utilitiesextras.configuration.automaticModOres.tooltip",
                "Adds the overworld ores of other mods, one mod per material.",
                "Añade los minerales del mundo principal de otros mods, un mod por material.",
                "Agrega los minerales del mundo principal de otros mods, un mod por material.",
                "Añade los minerales del mundo principal de otros mods, un mod por material.");
        text("utilitiesextras.configuration.oreCountMultiplier",
                "Vein multiplier",
                "Multiplicador de vetas",
                "Multiplicador de vetas",
                "Multiplicador de vetas");
        text("utilitiesextras.configuration.oreCountMultiplier.tooltip",
                "About 1.6 restores the density lost by the deeper floor.",
                "Con 1,6 aprox. se recupera la densidad perdida por la mayor profundidad.",
                "Con 1,6 aprox. se recupera la densidad perdida por la mayor profundidad.",
                "Con 1,6 aprox. se recupera la densidad perdida por la mayor profundidad.");
        text("utilitiesextras.configuration.oreMaxY",
                "Highest vein height",
                "Altura máxima de las vetas",
                "Altura máxima de las vetas",
                "Altura máxima de las vetas");
        text("utilitiesextras.configuration.oreMaxY.tooltip",
                "The Twilight Forest surface is low.",
                "La superficie del Bosque Crepuscular es baja.",
                "La superficie del Bosque Crepuscular es baja.",
                "La superficie del Bosque Crepuscular es baja.");
        text("utilitiesextras.configuration.foldHighVeins",
                "Move high veins down",
                "Bajar las vetas altas",
                "Bajar las vetas altas",
                "Bajar las vetas altas");
        text("utilitiesextras.configuration.foldHighVeins.tooltip",
                "Moves veins above the maximum height into the rock.",
                "Mete en la roca las vetas que quedarían por encima del máximo.",
                "Mete en la roca las vetas que quedarían por encima del máximo.",
                "Mete en la roca las vetas que quedarían por encima del máximo.");
        text("utilitiesextras.configuration.oreDeepslateVariants",
                "Deepslate variants",
                "Variantes de pizarra profunda",
                "Variantes de pizarra profunda",
                "Variantes de pizarra profunda");
        text("utilitiesextras.configuration.oreDeepslateVariants.tooltip",
                "Uses the deepslate ore inside deepslate.",
                "Usa el mineral de pizarra profunda dentro de ella.",
                "Usa el mineral de pizarra profunda dentro de ella.",
                "Usa el mineral de pizarra profunda dentro de ella.");
        text("utilitiesextras.configuration.twilightOreBiomes",
                "Biomes with mod ores",
                "Biomas con minerales de mods",
                "Biomas con minerales de mods",
                "Biomas con minerales de mods");
        text("utilitiesextras.configuration.twilightOreBiomes.tooltip",
                "Biome ids or #tags.",
                "Ids de biomas o #etiquetas.",
                "Ids de biomas o #etiquetas.",
                "Ids de biomas o #etiquetas.");
        text("utilitiesextras.configuration.oreBlacklist",
                "Ore blacklist",
                "Lista negra de minerales",
                "Lista negra de minerales",
                "Lista negra de minerales");
        text("utilitiesextras.configuration.oreBlacklist.tooltip",
                "Mods, features, blocks or c:ores materials.",
                "Mods, generaciones, bloques o materiales c:ores.",
                "Mods, generaciones, bloques o materiales c:ores.",
                "Mods, generaciones, bloques o materiales c:ores.");
        text("utilitiesextras.configuration.orePriority",
                "Mod priority",
                "Prioridad de mods",
                "Prioridad de mods",
                "Prioridad de mods");
        text("utilitiesextras.configuration.orePriority.tooltip",
                "Which mod wins when several add the same material.",
                "Qué mod gana cuando varios dan el mismo material.",
                "Qué mod gana cuando varios dan el mismo material.",
                "Qué mod gana cuando varios dan el mismo material.");
    }

    private void addStructures() {
        text("utilitiesextras.configuration.section.utilitiesextras.structures.server.toml",
                "Added structures",
                "Estructuras añadidas",
                "Estructuras añadidas",
                "Estructuras añadidas");
        text("utilitiesextras.configuration.section.utilitiesextras.structures.server.toml.title",
                "Added structures",
                "Estructuras añadidas",
                "Estructuras añadidas",
                "Estructuras añadidas");
        text("utilitiesextras.configuration.addedStructures",
                "Generate added structures",
                "Generar las estructuras añadidas",
                "Generar las estructuras añadidas",
                "Generar las estructuras añadidas");
        text("utilitiesextras.configuration.addedStructuresBlacklist",
                "Structure blacklist",
                "Lista negra de estructuras",
                "Lista negra de estructuras",
                "Lista negra de estructuras");
        text("utilitiesextras.configuration.structureGroups",
                "Structures by mod",
                "Estructuras por mod",
                "Estructuras por mod",
                "Estructuras por mod");
        text("utilitiesextras.configuration.structureGroups.button",
                "Edit",
                "Editar",
                "Editar",
                "Editar");
        text("utilitiesextras.configuration.ad_astra",
                "Ad Astra",
                "Ad Astra",
                "Ad Astra",
                "Ad Astra");
        text("utilitiesextras.configuration.ae2",
                "Applied Energistics 2",
                "Applied Energistics 2",
                "Applied Energistics 2",
                "Applied Energistics 2");
        text("utilitiesextras.configuration.aether",
                "The Aether",
                "The Aether",
                "The Aether",
                "The Aether");
        text("utilitiesextras.configuration.alexscaves",
                "Alex's Caves",
                "Alex's Caves",
                "Alex's Caves",
                "Alex's Caves");
        text("utilitiesextras.configuration.alexsmobs",
                "Alex's Mobs",
                "Alex's Mobs",
                "Alex's Mobs",
                "Alex's Mobs");
        text("utilitiesextras.configuration.ars_nouveau",
                "Ars Nouveau",
                "Ars Nouveau",
                "Ars Nouveau",
                "Ars Nouveau");
        text("utilitiesextras.configuration.artifacts",
                "Artifacts",
                "Artifacts",
                "Artifacts",
                "Artifacts");
        text("utilitiesextras.configuration.biomesoplenty",
                "Biomes O' Plenty",
                "Biomes O' Plenty",
                "Biomes O' Plenty",
                "Biomes O' Plenty");
        text("utilitiesextras.configuration.biomeswevegone",
                "Oh The Biomes We've Gone",
                "Oh The Biomes We've Gone",
                "Oh The Biomes We've Gone",
                "Oh The Biomes We've Gone");
        text("utilitiesextras.configuration.botania",
                "Botania",
                "Botania",
                "Botania",
                "Botania");
        text("utilitiesextras.configuration.create",
                "Create",
                "Create",
                "Create",
                "Create");
        text("utilitiesextras.configuration.epicfight",
                "Epic Fight",
                "Epic Fight",
                "Epic Fight",
                "Epic Fight");
        text("utilitiesextras.configuration.iceandfire",
                "Ice and Fire",
                "Ice and Fire",
                "Ice and Fire",
                "Ice and Fire");
        text("utilitiesextras.configuration.immersiveengineering",
                "Immersive Engineering",
                "Immersive Engineering",
                "Immersive Engineering",
                "Immersive Engineering");
        text("utilitiesextras.configuration.irons_spellbooks",
                "Iron's Spells 'n Spellbooks",
                "Iron's Spells 'n Spellbooks",
                "Iron's Spells 'n Spellbooks",
                "Iron's Spells 'n Spellbooks");
        text("utilitiesextras.configuration.mowziesmobs",
                "Mowzie's Mobs",
                "Mowzie's Mobs",
                "Mowzie's Mobs",
                "Mowzie's Mobs");
        text("utilitiesextras.configuration.naturalist",
                "Naturalist",
                "Naturalist",
                "Naturalist",
                "Naturalist");
        text("utilitiesextras.configuration.quark",
                "Quark",
                "Quark",
                "Quark",
                "Quark");
        text("utilitiesextras.configuration.tconstruct",
                "Hephaestus (Tinkers)",
                "Hephaestus (Tinkers)",
                "Hephaestus (Tinkers)",
                "Hephaestus (Tinkers)");
        text("utilitiesextras.configuration.twilightforest",
                "Twilight Forest",
                "Twilight Forest",
                "Twilight Forest",
                "Twilight Forest");
    }
}
