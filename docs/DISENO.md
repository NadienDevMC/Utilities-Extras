# Utilities Extras — diseño y reparto

Minecraft 1.21.1, NeoForge 21.1.240, Java 21, mappings Mojang + Parchment. modid `utilitiesextras`.
Modpack de referencia (jars e ids, SOLO LECTURA, no modificar ni borrar nada): `C:\Users\SrNadien\curseforge\minecraft\Instances\Inter Galactical`
Jar vanilla: `C:\Users\SrNadien\curseforge\minecraft\Install\versions\1.21.1\1.21.1.jar`

## Reglas para todos los agentes
- Todo configurable también por comando y recargable sin cerrar el juego (server y un jugador). El comando genérico lo escribe el integrador; cada módulo lee la config en el momento o refresca en `ModConfigEvent.Reloading`. Jugabilidad en config SERVER, visual en CLIENT.
- Idiomas, modelos, blockstates, data maps, recetas, tags y loot se generan por DATAGEN: clase principal en `nadiendev.utilitiesextras.datagen` (la escribe el integrador) y providers en `nadiendev.utilitiesextras.datagen.providers`, con prefijo de módulo (`ContentItemModelProvider`, `WorldBlockTagsProvider`...). No escribir esos JSON a mano en `src/main/resources`. Lang: dejar `docs/lang/<modulo>/{en_us,es_es,es_ar,es_mx}.json`; el integrador los junta en UN solo Java (`datagen/providers/ModLanguageProvider`) que genera en_us, es_es, es_ar y es_mx.
- TODOS los mixins van en `nadiendev.utilitiesextras.mixin.<modulo>` (carpeta `mixin/` común); en `utilitiesextras.<modulo>.mixins.json` poner `"package": "nadiendev.utilitiesextras.mixin.<modulo>"`. No usar `<modulo>/mixin`.
- TODOS los registros (DeferredRegister: ítems, bloques, sonidos, componentes, pestañas, attachments, etc.) van en `nadiendev.utilitiesextras.registry`. Si dos módulos necesitan el mismo tipo, cada uno usa su clase con prefijo (`ContentItems`, `WorldItems`...).
- Hablar y reportar SIEMPRE en español. Textos del mod en inglés (`en_us`) y también `es_es` / `es_ar`.
- Nada de nombres de clase completos en el código: usar `import` (salvo choque de nombres).
- Cada agente toca SOLO su paquete `nadiendev.utilitiesextras.<modulo>`, su `utilitiesextras.<modulo>.mixins.json` y sus recursos. No tocar `build.gradle`, `gradle.properties`, `neoforge.mods.toml`, `UtilitiesExtras*.java` ni paquetes ajenos; si hace falta (dependencia, access transformer), pedirlo en el informe final.
- Idiomas: no editar `assets/utilitiesextras/lang`; escribir `docs/lang/<modulo>/{en_us,es_es,es_ar}.json` y el integrador los une.
- NO ejecutar Gradle ni abrir el juego (compila el integrador). Se pueden leer los jars de `C:\Users\SrNadien\.gradle` y del modpack para verificar firmas (extraer en el scratchpad).
- Sin servidores de prueba, GameTests ni autotests. Sin commits.
- Repos marcados "solo ideas": no copiar código. Todo el código es propio (el mod es All Rights Reserved: no copiar código LGPL).
- Cada función con su opción activar/desactivar en un `ModConfigSpec` del módulo, registrado en `<Modulo>Module.init` con nombre `utilitiesextras/<modulo>-<tipo>.toml` (aparece en el menú de config de NeoForge). Añadir las claves de traducción de la config. Compatibilidad con mezz_config / su GUI (jar `mezz_config` en el modpack): investigar si basta con el spec de NeoForge y reportarlo.
- Mixins a otros mods: `@Pseudo` con objetivo por nombre, que no rompa si el mod falta.
- Texturas: NO crear texturas definitivas; dejar la lista de texturas necesarias en el informe (se aprueban con el usuario al final).

## Módulo `world` — estructuras, yunque, portales
1. Estructuras de vanilla y mods también en `twilightforest:twilight_forest` (generador noise, fuente de biomas `twilightforest:twilight_biomes`). Automático, sin listar mod por mod: toda estructura de superficie o subterránea del Overworld. Excluir Nether, End, planetas Ad Astra, océano y muy profundas (ancient city). Solo estos biomas (configurable): forest, dense_forest, clearing, oak_savannah, firefly_forest, mushroom_forest, enchanted_forest, snowy_forest, swamp, spooky_forest, highlands, underground, highlands_underground. No encima de los hitos de Twilight. No cambiar tags generales como is_forest. Config con lista negra de estructuras o mods. Respetar lo que `kubejs\data` desactiva o modifica. El datapack actual (`kubejs:twilight_structure_biomes`, carpetas `tf_structure` y quienes los referencian) queda sustituido: listar qué quitar, NO borrar.
2. Poder elegir en config en qué dimensión se generan las estructuras (vanilla y mods).
3. Estructuras de Tinkers del mod Compat Structure (https://www.curseforge.com/minecraft/mc-mods/compat-structure, MIT según su descripción) adaptadas a Hephaestus, y lo mismo para comidas si ese mod las tiene (el usuario dice que es el mismo enlace; en una primera mirada no se vieron). Investigar y reportar antes de copiar archivos.
4. Twilight Forest y Nether con capas negativas como el overworld (min_y -64); avisar de efectos en mundos ya creados; desactivable.
5. Yunque: al caer y aterrizar sobre obsidiana u obsidiana llorosa, mirar los ítems justo encima. Con exactamente 1 ítem encantado (herramienta, arma, armadura) y >=1 libro normal: pasar encantamientos a los libros, uno por libro y en orden; quitar solo los que pasaron; sonido de yunque/experiencia y partículas; el yunque no aplasta ni destruye los ítems. Desactivable. SFM hace algo parecido (tag de bloque `sfm:anvil_disenchanting`): explicar cómo evitar la doble mecánica (no tocar el modpack).
6. Desactivar portales en ruinas (por defecto: portales en ruinas desactivados).
7. Portal del Nether construible con obsidiana llorosa.
8. Portal del End construible como uno del Nether pero requiriendo ojos de ender.
9. Si se quita la obsidiana de un portal del Nether, el portal sigue existiendo.
10. Fix de enlace de portales (ida y vuelta al portal correcto) para Nether y End. Idea: NetherPortalFix (solo ideas).

## Módulo `tweaks` — reglas de juego y servidor
Todas con config; "por defecto activada" significa que la restricción/ajuste viene puesto.
- Libro de recetas vanilla desactivado por defecto.
- Sin popups: logros, recetas desbloqueadas, tutorial, cualquier toast vanilla.
- Singleplayer sin mundos muestra la lista vacía (no abre "Crear mundo").
- Caer al vacío del End te manda al spawn del End (activado).
- No mostrar el fuego en pantalla al quemarte (activado).
- Ver normal nadando en lava (activado).
- Sin vendedores ambulantes (activado). Sin phantoms (activado).
- Activar/desactivar mano secundaria.
- Activar/desactivar PvP estilo 1.7.10.
- Keep inventory en ciertas dimensiones.
- Comando para encontrar las protecciones (claims) de FTB Chunks de los jugadores (dependencia compileOnly ya declarada; opcional en ejecución).
- AE2 siempre en modo de canales x2 (el usuario pidió mixin; AE2 ya tiene configuración de modo de canales: usar la vía más robusta y explicarlo).
- `/rtp` sin lag ni caída de TPS (búsqueda y carga de chunks asíncronas, cooldown).
- Bloquear dimensiones y exigir cierto ítem para entrar.
- Flux Networks: activar la carga inalámbrica de inventario y desactivar por defecto su chunkloading.
- "Everything bone meal": el polvo de hueso funciona en cañas, cactus, nether wart, enredaderas, etc. (ideas de mods similares).

## Módulo `client` — HUDs
- HUD de pociones como las fotos del usuario: casillas cuadradas oscuras con borde gris (borde turquesa para efectos de ambiente/beacon), icono grande del efecto, barra fina de duración abajo con el color del efecto, y tiempo `m:ss` pequeño arriba a la izquierda. Fila alineada a la derecha, segunda fila para los negativos. Debe verse también con el inventario abierto, y JEI no debe taparlo (exclusion areas de JEI). Ocultar el HUD vanilla de efectos cuando esté activo.
- Armor Status HUD (ideas: https://github.com/bspkrs/ArmorStatusHUD, código desde cero): armadura equipada e ítems en mano con durabilidad, flechas restantes, colores por nivel de daño, alineación/orientación, offsets x/y, valor exacto o porcentaje, mostrar/ocultar texto, máximo, nombres y barra vanilla; comando `/armorstatus config` abre la config.
- Damage indicators (ideas: https://github.com/AlexModGuy/RetroDamageIndicators): números de daño/cura sobre las entidades y panel de la entidad apuntada con vida.
- NO ahora: funciones de JourneyMap en FTB Chunks (fase final).

## Módulo `content` — objetos y extras
- Temporal Bottle (botella que acumula tiempo y acelera un bloque; ideas de GAG https://github.com/MaxNeedsSnacks/gag/tree/1.21.1, sin copiar código). Ojo: el modpack ya tiene GAG; reportarlo.
- Discos de música nuevos con los `.ogg` de `C:\Users\SrNadien\Desktop\mod audios` (ignorar la carpeta "no usar"). Los discos requieren ogg Vorbis mono para sonido posicional: comprobar el formato.
- Meme del gato que gira (uiia; GIF https://media.tenor.com/IM5M_XdzslEAAAAM/meme-uiia.gif; ver cómo funciona https://github.com/Buuz135/OO-EE-A-E-A sin usar su código). No descargar recursos: dejar el sistema listo y pedir el GIF/sonido al integrador.
- Lanzas: `spearcore` es dependencia REQUERIDA y pone todo lo de lanzas (las de materiales vanilla, estocada, carga, animaciones, IA de mobs, sonidos y el encantamiento Lunge). No se duplica ninguna mecánica. Los antiguos ids `utilitiesextras:<material>_spear` son alias de los de `spearcore`.
- Lanzas de Re:Avaritia (blaze, crystal, infinity; rama `neo/26.1.2` de https://github.com/Nova-Committee/Re-Avaritia) si el mod `avaritia` está presente: ítems propios sobre `ConfiguredSpearItem` de Spear Core que solo añaden sus efectos (modos, marcas, estocada a distancia, Jade, tooltip).
- Nautilus y nautilus zombi como en 26.1.2: domesticación, silla, embestida, armaduras, inventario de montura, efecto Breath of the Nautilus, aparición natural y botín. Todo configurable.
- Las estructuras para otros mods (JSON de `data/`) se generan con `CompatStructureProvider`.
- NO en esta tanda: funciones de Extra Utilities (segunda tanda).

## Fase final (no hacer ahora)
Funciones faltantes de Extra Utilities 1 y 2; JourneyMap en FTB Chunks (capas de cuevas, iconos de entidades, activable); ver a través de los portales y quitar la pantalla de carga entre dimensiones (compatible con Create).
