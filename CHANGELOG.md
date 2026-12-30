# Equivalent Legacy (1.21.1) — Changelog

Branch `minecraft/1.21.1/neoforge-21.1.259/production`. History independent of the 26.2 branch.

## [1.5.2] - 2026-12-30

### Fixed

- **Recetas con estrella Klein llena**: la armadura de gemas (4 piezas) y el Tomo de Conocimiento (2 recetas) vuelven a poder fabricarse con `fullKleinStars = true`. Las recetas usaban la clave `neoforge:ingredient_type`, que NeoForge 21.1 no reconoce. Ahora solo piden una estrella Klein Omega llena. Comprobado en un servidor de prueba.

## [1.5.1] - 2026-12-23

### Changed

- **Guía**: la entrada de Sumideros de entropía explica el menú y que con él no hace falta tolva, y la de la Tolva de filtrado EMC indica que se apunta al sumidero en vez de ponerla debajo (en inglés y español).

### Removed

- **Compatibilidad con el Patchouli original**: el mod ya no incluye una copia de la guía para Patchouli. La guía del juego necesita ahora **Vellumli** (opcional); quien use solo Patchouli deja de tenerla.

## [1.5.0] - 2026-12-21

### Added

- **Tubería de EMC** (`equivalent_legacy:emc_pipe`): bloque nuevo que transporta EMC entre bloques de EMC contiguos. Se conecta sola por las 6 caras a otras tuberías y a cualquier bloque que almacene EMC (colectores, relés, condensadores, sumideros de entropía y condensador estelar) y su modelo se une y se dobla automáticamente. Búfer de 100 000 EMC y hasta 50 000 EMC por tick; reparte a partes iguales, nunca devuelve el EMC por la cara por la que lo recibió y, entre tuberías, solo fluye hacia la menos llena. Receta: 8 lingotes de hierro alrededor de 1 polvo de redstone dan 8 tuberías.
- **Modos por cara en la Tubería de EMC**: cada cara puede estar en Normal (recibe y entrega), Entrada (solo recibe), Salida (solo entrega) o Desactivada (cortada: sin brazo y sin paso de EMC). Por defecto todo es Normal. Las caras de entrada y salida muestran un anillo brillante (cian y naranja respectivamente). Textura nueva de 64x64.
- **Llave de EMC** (`equivalent_legacy:emc_wrench`): clic derecho sobre una cara de una tubería cambia su modo (Normal, Entrada, Salida, Desactivada); Mayús + clic derecho lo cambia hacia atrás. Si se pulsa un brazo cambia ese brazo; si se pulsa el núcleo, la cara pulsada. Receta: lingote de hierro, polvo de redstone y Combustible Mobius en diagonal.
- **Tolva de filtrado EMC** (`equivalent_legacy:emc_hopper`): tolva con el mismo comportamiento que la vanilla (forma, orientación, bloqueo por redstone, 5 ranuras, velocidad y enfriamiento) que solo acepta objetos con valor de EMC. Receta: 8 de Combustible Mobius alrededor de 1 tolva vanilla.
- **Paso directo en los Sumideros de entropía**: si el bloque justo debajo del sumidero es una tolva vanilla, los objetos sin EMC que llegan por automatización pasan directamente a esa tolva en vez de rechazarse; los objetos con EMC se siguen quemando en el sumidero.
- **Menú del Sumidero de Entropía** (los 3 niveles): clic derecho abre un menú con 9 ranuras (solo objetos quemables), barra de EMC, nivel, dueño y estadísticas de quemado.
- **Menú del Condensador Estelar**: menú informativo sin ranuras con barra de EMC, dueño, radio de captura y EMC ganado en el último minuto.
- **WTHIT (opcional)**: muestra el EMC almacenado (almacenado / máximo) de los bloques que guardan EMC y el modo de la cara de la tubería a la que se apunta.

### Changed

- **Sumideros de entropía**: ahora aceptan objetos que llevan un contenedor vacío (tolvas, cofres, barriles...), que antes se rechazaban. Los contenedores con objetos dentro, con botín o las cajas shulker se siguen rechazando.
- **Guía**: añadidas las entradas de la Tubería de EMC, la Llave de EMC y la Tolva de filtrado EMC, y actualizada la de Sumideros de entropía, en inglés y español.

### Fixed

- Los 3 sumideros de entropía y el condensador estelar se pueden picar con pico.

## [1.4.3] - 2026-12-17

### Added

- **Tooltip de EMC con valor de combustible y coste en el condensador**: además del valor EMC del ítem, el tooltip muestra ahora el combustible (lo que se obtiene al quemarlo, solo si el valor de venta está activo) y el EMC que necesita el condensador para producirlo (valor × `balance.emc.condenserCostMultiplier`). Las pilas muestran los totales. Claves de idioma nuevas `emc.equivalent_legacy.tooltip.fuel`, `.condenser`, `.stack.fuel` y `.stack.condenser` en todos los idiomas.

## [1.4.2] - 2026-12-11

### Fixed

- **Talismanes de reparación**: ya no queman ítems del inventario para pagar el coste de EMC. Solo se alimentan de contenedores de EMC (Klein Star, en Curios o en el inventario); sin Klein Star con EMC suficiente, el Talismán de Reparación Avanzado no repara.

## [1.4.1] - 2026-12-10

### Fixed

- **Tooltip de los talismanes de reparación**: ahora indica cada cuánto reparan 1 de durabilidad mientras se llevan equipados (curios, Regalia o inventario), según la configuración del servidor (`cooldown.player.repair` / `cooldown.player.basicRepair`). Clave de idioma nueva `tooltip.equivalent_legacy.repair_talisman.4` en todos los idiomas.
- **Guía**: las entradas de los talismanes de reparación dicen "por defecto" al dar los intervalos, porque son configurables.

## [1.4.0] - 2026-12-09

### Added

- **Talismán de Reparación Avanzado** (`equivalent_legacy:advanced_repair_talisman`): mismo aspecto que el Talismán de Reparación, con brillo de encantamiento. Repara a la velocidad completa configurada y cuesta **4 EMC fijos por punto de durabilidad**, tomados de una Klein Star o combustible en curios, ranuras de Regalia o inventario. Funciona en el cinturón de curios, el Pedestal y la Bolsa Alquímica (el Cofre Alquímico no tiene jugador al que cobrar, así que repara gratis).
- **Receta del avanzado**: mismo patrón que el básico pero con **5 ítems en cada ranura**. Nuevo tipo de receta `equivalent_legacy:crafting_shaped_counted` (forma con cantidad por ingrediente); el consumo se hace reduciendo las pilas de entrada en `getRemainingItems` y la receta está marcada como manejada en el mapeador de EMC.
- **Guía**: entrada nueva del avanzado y entradas actualizadas del talismán básico y del sistema de balance.

### Changed

- **Talismán de Reparación**: ya no cuesta EMC ni necesita fuente de EMC, pero repara más despacio (un punto cada 20 s por defecto, 4 s en el Pedestal).
- **Config**: se elimina `balance.repair.emcPerRepair`; `cooldown.player.repair` (máx. 10 s) y `cooldown.pedestal.repair` pasan a ser del avanzado; nuevas `cooldown.player.basicRepair` (20 s por defecto, máx. 30 s), `cooldown.pedestal.basicRepair` (4 s) y `balance.repair.advancedConsumesEmc` (`true`).

## [1.3.5] - 2026-11-18

### Added

- **Traducciones completas**: los 13 idiomas existentes (cs_cz, de_de, en_au, en_gb, en_ud, fr_fr, it_it, ja_jp, ru_ru, tr_tr, uk_ua, zh_cn y es_es) cubren ahora las 917 claves de `en_us`. Antes faltaban entre 183 y 895 claves según el idioma.
- **Idiomas nuevos**: es_mx, pt_br, pl_pl, ko_kr y zh_tw.

### Notas

- Las traducciones nuevas son automáticas (OpenCode, modelo gratuito); las existentes no se han modificado. `es_mx` es copia de `es_es`; `en_au` y `en_gb` heredan el texto de `en_us`.
- No hay cambios de jugabilidad ni de código.

## [1.3.4] - 2026-11-12

### Fixed

- **Guía vacía en Patchouli**: la copia espejo `patchouli_books` se generaba solo renombrando la carpeta de `vellumli_books`, así que su contenido seguía usando los tipos de página `vellumli:text`, `vellumli:crafting` y `vellumli:spotlight`. Patchouli lanzaba `Template vellumli:spotlight does not exist` y descartaba todo el libro `equivalent_legacy:guide`.
- La tarea `copyPatchouliBooks` de `build.gradle` ahora reescribe el prefijo `vellumli:` → `patchouli:` en los JSON espejados (con `filteringCharset = 'UTF-8'` para no estropear los acentos). La copia `vellumli_books` no se toca.
- **No cambia**: los avisos de vellumli `Recipe equivalent_legacy:tome / full_star_gem_* not found` siguen apareciendo cuando `craftableTome` y `fullKleinStars` están en `false`; las recetas condicionales no existen y la guía las referencia. Es cosmético.

## [1.3.3] - 2026-10-30

### Changed

- **Variables de CurseForge**: `docs/curseforge/project_vars.md` pasa a `docs/curseforge/project.env` (formato env: `PROJECT_ID`, `GAME_VERSIONS`, `RELEASE_TYPE`, `RELATIONS`). La documentación genérica se centraliza en `codex-docs/reference/CURSEFORGE.md` y los scripts de subida y consulta leen el nuevo fichero.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [1.3.2] - 2026-10-29

### Changed

- **Tokens de CurseForge**: el token de subida y la clave Core ya no se guardan en `docs/curseforge/project_vars.md`; se leen de las variables de entorno de usuario `API_MOD_UPLOAD_CURSEFORGE` y `API_MOD_GET_CURSEFORGE`. Los scripts de subida y consulta se han adaptado y la documentación se ha actualizado.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [1.3.1]

### Fixed

- **Reloj del Tiempo Fluyente corrupto.** Un fast-forward anterior pod�a clavar el reloj del mundo en `Long.MAX_VALUE`; el incremento por tick de vanilla desbordaba a negativo y el d�a/noche giraba sin control incluso sin el item. Ahora el fast-forward deja margen, `LevelHelper` normaliza relojes corruptos y un tick de nivel recupera mundos ya afectados autom�ticamente.

## [1.3.0]

### Added

- Capa de compatibilidad opcional: se soporta **Curios API** como alternativa a **Regalia Slots API**
  (los baubles se equipan en slots de cualquiera de los dos) y **Patchouli** como alternativa a
  **Vellumli** (se entrega el libro gu�a con cualquiera de los dos). Se env�an los tags `curios`
  y una copia espejo `patchouli_books` del libro.

### Changed

- **Regalia Slots API** y **Vellumli** dejan de ser dependencias duras: el mod carga con
  cualquiera de los dos pares (fork propio o est�ndar). Conviene tener al menos uno de cada par.

## [1.2.1]

### Fixed

- Dependencias obligatorias (Regalia Slots API) declaradas como `relations` en `docs/curseforge/project_vars.md`,
  para que el launcher de CurseForge las instale automáticamente. Sin cambios de juego.

## [1.2.0]

### Changed

- NeoForge bumped 21.1.249 → 21.1.259. New branch `minecraft/1.21.1/neoforge-21.1.259/production`.
  No gameplay changes: same EMC values, same transmutations, same book content.

## [1.1.9] - 2026-10-06

### Changed

- **The Alchemist's Codex cover finally looks like a book.** The previous cover passed every check but, in game, read as a crimson gem rather than a book: earlier briefs asked each guide cover to have a silhouette of its own, distinct from a plain book, and the only way to get that was to move away from a book's shape. The new cover (`assets/equivalent_legacy/textures/item/guide.png`) uses the classic closed-book silhouette seen at 3/4 — tilted cover, light band of page edges, spine and lower board — and keeps the colours and motifs: crimson cover, the gold transmutation triangle with its bar, a thin orange filigree frame and gold corners.
- The three guide books in the pack (The Almanac, the Workhand Guide, The Alchemist's Codex) now share the book shape and are told apart by colour, emblem and accessory, the same way vanilla's book, written book and enchanted book are.

Texture only: no Java, no JSON, no new item. Same art shipped for 26.2 as `1.7.3`.

## [1.1.8] - 2026-10-05

### Fixed

- **El Códice del Alquimista no aparecía en ninguna pestaña de la lista de creativo.** Su definición de
  libro declaraba `"creative_tab": "equivalent_legacy:projecte"`, pero la pestaña no se registra con
  ese id: `PECreativeTabs` la crea con `CreativeTabDeferredRegister.registerMain`, que usa el
  namespace como nombre, así que su id real es **`equivalent_legacy:equivalent_legacy`**. Vellumli
  resuelve esa clave con `CreativeModeTabRegistry.getTab(...)`, obtenía `null`, y como
  `evt.getTab()` nunca es `null` la comparación de `Vellumli.java:65` no se cumplía nunca y el libro
  no se añadía a ninguna pestaña propia. Solo era alcanzable por la pestaña de búsqueda de vanilla.
  La clave apunta ahora al id real, en las dos ramas.

### Changed

- **La portada del Códice se ha redibujado: ahora se lee como un libro.** La nueva
  (`assets/equivalent_legacy/textures/item/guide.png`, 128 px opacos, 7 colores) es un tomo apaisado
  con lomo liso, **cantoneras doradas** en los vértices — que es lo que rompe el rectángulo — y el
  símbolo de la transmutación como **triángulo de base plana con su barra exenta debajo**, en oro. El
  marco va en granate: el naranja `#ce743b` bajó de 22 px a 4 px, porque en un anillo alrededor de
  todo el cuerpo producía un efecto "cojín naranja".
- Antes era un rectángulo apaisado de 14×13 con marco naranja y un rombo en el centro; a 1× se leía
  como una gema, no como un libro. Los tres libros-guía del pack ahora se distinguen por silueta y no
  solo por tinte.

## [1.1.7] - 2026-10-05

### Fixed

- **Better Combat seguía sin reconocer el Katar Roja (`equivalent_legacy:rm_katar`): el fix de `1.1.5` nunca llegó a cargarse.** El fichero de definición de arma se añadió en `data/bettercombat/weapon_attributes/rm_katar.json`, y ese es exactamente el sitio donde Better Combat **no** lo lee. BC lista los ficheros de `<cualquier namespace>/weapon_attributes/` y convierte la ruta en un **id de item** (`equivalent_legacy:weapon_attributes/rm_katar.json` → `equivalent_legacy:rm_katar`); después descarta en silencio cualquier id que no exista en el registro de items. En la carpeta de Better Combat el id resultante era `bettercombat:rm_katar`, que no es ningún item, así que la definición se descartaba en cada carga y el item volvía al ataque plano de vanilla: sin animación, sin hitbox y sin sonidos. El fichero se ha movido a `data/equivalent_legacy/weapon_attributes/rm_katar.json`, que es donde el id que sale es el del item.
- El contenido de la definición no cambia: `hitbox`, `animation` y `swing_sound` ya eran valores válidos y están comprobados contra los ficheros que trae la propia Better Combat (`data/bettercombat/weapon_attributes/rapier.json` y `data/minecraft/weapon_attributes/wooden_sword.json`) en las versiones 2.4.0+1.21.1 y 3.2.2+26.2. Solo estaba en la carpeta equivocada.

### Notes

- No hay cambio de balance ni de gameplay: es la misma definición de arma de siempre, en la ruta que BC realmente lee. Los multiplicadores siguen aplicándose sobre el daño de ataque propio del item, así que los niveles de carga y el bonus plano del Katar no cambian.
- Se comprueba in-game con la línea *Alcance de golpe* que Better Combat añade al tooltip: si aparece, el item ya está registrado como arma. Para ver el registro completo en la consola, `weapon_registry_logging = true` en `config/bettercombat/server.json5` imprime cada id cargado al arrancar.
- Si vienes de `1.1.5` o `1.1.6`, no hace falta tocar nada en la config: el fichero antiguo estaba en la carpeta de Better Combat, donde no competía con nada.

## [1.1.6] - 2026-10-04

### Fixed

- **El Anillo Reloj de Piedra otorgan vuelo pero su tooltip nunca lo decía.** Todos los modos del SWRG que llevan vuelo realmente lo otorgan —el anillo comprueba `mode.hasFlight()` antes de dejar al jugador seguir en el aire—, pero el tooltip solo listaba el escudo. La línea de vuelo se había plegado dentro de la del escudo, y tanto `PELang.TOOLTIP_SWRG_FLIGHT` como sus claves `en_us`/`es_es` habían desaparecido. Ahora el tooltip lista vuelo y escudo de forma independiente, así que se puede ver de un vistazo qué habilidades da el modo que llevas.

### Notes

- Solo tooltip. El vuelo nunca estuvo roto: el anillo siempre dejó volar en los modos con vuelo. Lo que se arregla aquí es el tooltip que no distinguía vuelo de escudo.

## [1.1.5] - 2026-10-03

### Fixed

- **Better Combat no reconía el Katar Roja (`equivalent_legacy:rm_katar`) como arma.** Cada golpe salía como un ataque vanilla plano: sin animación propia, sin hitbox y sin sonidos de Better Combat. Better Combat resuelve los items desconocidos haciendo *matching* de regex contra el id de registro del item con la lista de `config/bettercombat/fallback_compatibility.json`, y ningún patrón encaja con `rm_katar` (`katana` no es `katar`, y el id no contiene `sword`, `blade`, `dagger` ni `knife`). Las Espadas de Materia Roja y Oscura siempre se detectaron (`sword|blade`), por eso solo el Katar se quedaba fuera. Ahora el item lleva su propia definición de arma, que Better Combat carga directamente por id de item y que tiene prioridad sobre el fallback por regex.
- **El Katar Roja tampoco estaba en `#minecraft:swords`**, que sí incluye a las dos espadas de EL, así que cualquier mod o datapack que clasifique armas por esa etiqueta en vez de por clase lo trataba como una herramienta genérica. Ya figura en la lista.

### Added

- `data/bettercombat/weapon_attributes/rm_katar.json` — definición de arma que carga Better Combat. Un katar es una hoja corta de estocada a una mano, así que lleva dos cortes horizontales (0.9x de daño) y una estocada frontal (1.3x) con alcance ligeramente reducido (`range_bonus: -0.25`), usando los sonidos de slash y stab de lacategory *rapier*. Los multiplicadores se aplican sobre el daño de ataque propio del item, así que los niveles de carga y el bonus plano del Katar no cambian. Sin Java, sin item nuevo, sin registro nuevo.

### Notes

- Better Combat es dependencia blanda: si no está instalado, el fichero nuevo es simplemente un dato sin usar. Si usas un `fallback_compatibility.json` propio, déjalo tal cual — un item con su propio `weapon_attributes` se salta la pasada de regex. In-game se comprueba con la línea *Alcance de golpe* que Better Combat añade al tooltip.
- Sigue sin cobertura de Better Combat: `equivalent_legacy:rm_morning_star`. Su id tampoco encaja con ningún patrón del fallback y no está en `#minecraft:swords` a propósito, porque mina como hacha/pala y no como espada.

## [1.1.4] - 2026-10-03

### Fixed

- **El Códice del Alquimista se veía igual que los demás libros del pack.** El guía es un único item
  (`vellumli:guide_book`) que se identifica por un componente de datos, y su `book.json` no declaraba
  modelo propio, así que Vellumli le ponía siempre la textura genérica `vellumli:book_brown`: el
  Códice salía con la misma portada que la Guía Workhand y que El Almanaque, y su EMC en el tooltip
  era el del item compartido. Ahora el libro declara su propio modelo y tiene portada propia
  (tapa de granate con el símbolo alquímico de transmutación en oro y cantoneras doradas), distinguible
  de un vistazo de las otras dos guías y de las variantes genéricas de Vellumli.

### Added

- `assets/equivalent_legacy/textures/item/guide.png` y `models/item/guide.json` — portada del Códice
  del Alquimista. Sin item nuevo, sin registro nuevo y sin código Java.

## [1.1.3] - 2026-10-02

### Fixed

- **Reloj del Tiempo Fluyente: el ciclo día/noche se aceleraba gratis y para siempre** con un solo
  clic derecho en el modo `Adelantamiento rápido` o `Rebobinado`. El bloque que empujaba el reloj
  del mundo estaba antes de la comprobación de activación (`ACTIVE`) y del coste de EMC, así que
  corría en cada tick (5x / 9x / 13x según la carga) aunque el jugador nunca activase el ítem y sin
  consumir energía. Ahora el empujón del reloj se ejecuta después de comprobar `ACTIVE` y de cobrar
  el EMC por tick, igual que el resto de efectos del anillo.
- **Reloj del Tiempo Fluyente: `Rebobinado` podía dejar el reloj del mundo clavado en 0**, con la
  fase de sol/luna fijada y sin ninguna forma de recuperarse dentro del juego. El límite inferior
  del rebobinado es ahora un día completo (24000 ticks), así que el reloj nunca queda en 0 ni
  desincroniza la fase del día.
- **Licencia**: `LICENSE` conserva ahora el aviso de copyright original de ProjectE/Equivox (`Copyright (c) 2020 Sin Tachikawa`), como exige la licencia MIT, además del de Stalking Dragons.
- **README**: el enlace a Regalia Slots API apunta ahora al repositorio público de GitHub (`github.com/codex-skd/regalia-slots-api`) en lugar del GitLab privado.

### Added

- **Wiki**: el generador de la guía (`guide/tools/build_guide.py`) publica la tabla de versiones de todas las ramas (1.21.1 y las cuatro de 26.2) con sus diferencias, y añade páginas solo de wiki en `guide/wiki/`: comandos y nodos de permiso, y créditos y licencia (inglés y español).

## [1.1.2] - 2026-09-30

### Fixed

- **Botas de Gema: el planeo no evitaba el daño de caída** con `balance.gemArmor.noFall = false`
  (valor por defecto). El planeo es solo de cliente y el servidor acumulaba toda la altura. Ahora,
  mientras el descenso que informa el cliente (`ServerPlayer#getKnownMovement`) no supera la
  velocidad de planeo (0,75 bloques/tick), la distancia de caída se limita a 3 bloques (como
  Caída Lenta); una caída rápida (picado con las grebas) sigue acumulando.
- **Grebas de Gema: el daño del picado no se aplicaba nunca**: se calculaba en el servidor con
  `getDeltaMovement()`, que no refleja el movimiento real del jugador. Usa `getKnownMovement()`.
- **Casco de Gema quitaba cualquier Visión Nocturna** (pociones, faros, otros mods) cuando su
  visión nocturna estaba desactivada. Ahora solo retira la suya (ambiental, invisible, ≤ 11 s).
- Tooltips del Casco y el Peto de Gema indican cuándo sus habilidades ofensivas están
  desactivadas por el servidor (`difficulty.offensiveAbilities`, desactivado por defecto).

## [1.1.1] - 2026-09-30

### Fixed

- **Crash del servidor al guardar (`Saving entity NBT` / `Value must be positive: 0`)** cuando un
  jugador llevaba un ítem con `stored_emc`, `stored_exp` o `unprocessed_emc` a `0` (p. ej. la
  Pechera de Gemas). Los helpers `registerNonNegative*` de `DataComponentTypeDeferredRegister`
  validaban `> 0`; ahora usan `ExtraCodecs.NON_NEGATIVE_INT` y `>= 0`.

## [1.1.0] - 2026-09-29

### Added

- **Survival balance system**: new `[balance]` section in `server.toml`. Every option falls back
  to the classic ProjectE value when `balance.enabled = false`. The balanced preset ships as the
  default: Repair Talisman costs 4 EMC per durability point; Body/Soul/Life stones heal/feed half
  a point every 10 s for 256 EMC; both only work from a curio slot; Gem Boots no longer cancel
  fall damage (+50% speed); PE armor full-set reduction x0.7; vein mining capped at 64 blocks and
  AOE radius halved; no armor-piercing hits; SWRG repel radius 3 at 1 EMC/tick; collectors
  generate 1/4 and only from sunlight; condensers cost x2; Mercurial Eye max 32 blocks per
  operation; catalysts 32 EMC per block; lens radius max 8; Red/Dark Matter furnace ore doubling
  0%/25%; dimension blacklist and effect EMC multiplier.
- **Alchemist's Codex**: in-game guide book (Vellumli), given once on first login and craftable
  from a book and Low Covalence Dust. Full English and Spanish content, also published on the
  GitHub wiki.
- **Vellumli is now a required dependency.**

### Changed

- Balanced defaults for existing options: Katar death aura 12, covalence loss 0.5, Watch of
  Flowing Time disabled, player repair/heal/feed cooldowns 200 ticks, projectile cooldown 20
  ticks, pedestal cooldowns doubled, Klein Stars must be full for recipes. Existing config files
  keep their stored values.
- Tooltips now describe hidden abilities (curio slots, EMC costs, water/lava walking, fire
  immunity, mode/charge keys) in English and Spanish.

### Fixed

- Mind Stone and Watch of Flowing Time did nothing in their curio slots.
- Swiftwolf's Rending Gale tooltip claimed it grants flight.

## [1.0.3] - 2026-09-15

### Fixed

- **Dark Matter, Red Matter and Gem armor could not be enchanted**: `PEArmor` hard-overrode
  `isEnchantable`, `isBookEnchantable`, `isPrimaryItemFor` and `supportsEnchantment` to always
  return `false`, unlike the 26.2 branch's equivalent class, which has no such overrides. On top
  of that, all three `ArmorMaterial` definitions (`dark_matter`, `red_matter`, `gem_armor`) had
  `enchantmentValue` set to `0`. Removed the blocking overrides from `PEArmor` and set
  `enchantmentValue` to 18/22/24 respectively, matching the values already used on the 26.2
  branch. The `enchantable/*` item tags were already correct on this branch, so no datapack
  changes were needed. `./gradlew clean build` OK; not yet verified in-game.

## [1.0.2] - 2026-09-13

### Fixed

- **Self-crafting-remainder items consumed on craft**: `ItemPE` had no override for
  NeoForge's stack-aware `getCraftingRemainingItem(ItemStack)` /
  `hasCraftingRemainingItem(ItemStack)`, unlike the 26.2 branch's equivalent override. Any item
  implementing `ISelfCraftingRemainder` — Philosopher's Stone, Repair Talisman, Volcanite Amulet,
  Evertide Amulet, Arcana Ring, Zero Ring — was silently consumed by any recipe using it as an
  ingredient instead of being returned to the crafting grid. Restored: for these items,
  `getCraftingRemainingItem` now returns a count-1 copy of the same stack (preserving its
  components, e.g. stored EMC) instead of falling through to vanilla's item-level remainder.
  `./gradlew clean build` OK; not yet verified in-game.

## [1.0.1] - 2026-09-13

### Fixed

- **Double-rendered alchemical chests**: `AlchemicalChest#getRenderShape` returned
  `RenderShape.MODEL`, so the chunk renderer baked and drew the static `base_chest.json` model
  (a closed chest with real geometry) in addition to `ChestRenderer` (the block-entity renderer)
  drawing its own animated lid/bottom/lock model. Alchemical Chest, Condenser and Condenser MK2
  looked like two superimposed chests — one static-closed, one animated — especially from a
  distance. Switched to `RenderShape.ENTITYBLOCK_ANIMATED`, matching vanilla `ChestBlock`: only
  the animated model is drawn now. No gameplay change. `./gradlew clean build` OK; not yet
  verified in-game.

## [1.0.0] - 2026-09-09

First stable release for **Minecraft 1.21.1 / NeoForge 21.1.249** (Java 21). Consolidates the
`0.0.0-beta.1` → `0.0.0-beta.4` line with no further code changes. This build has been running in
the *(Develop) Mystical Realms* modded-server pack.

### Summary of the beta line

- **beta.1** — initial API port of the stable 26.2 line (1.6.4), 474 classes; the fork's own
  adaptations preserved, only 26.2-only Minecraft/NeoForge API reverted to its 1.21.1 form (using
  upstream ProjectE 1.21.1 as the API reference). Dependency: Regalia Slots API (the team's fork
  of the Curios API). Fixed item loss when breaking machines (`Block#onRemove` +
  `dropContentsOnRemoval(...)` on the 7 block-entity classes) and re-encoded 161 recipe JSONs +
  2 tags from the 26.2 bare-string datapack format to the 1.21.1 object form (151 recipes and
  2 tags had failed to load).
- **beta.2** — JEI optional-dependency range corrected from `[30.15.0,)` (a newer-Minecraft
  template bound) to `[19.50.0.414,)`, the JEI `19.x` line used by 1.21.1.
- **beta.3** — added the 19 missing block-item models (`models/item/<id>.json`, each parenting its
  block model) so alchemical-fuel blocks, Collector MK1–3, Entropy Sink, Stellar Condenser, matter
  furnaces/blocks, Nova Catalyst/Cataclysm and Relay MK1–3 no longer render as the missing-texture
  checkerboard.
- **beta.4** — `pe_custom_conversions` files now honour NeoForge load conditions:
  `CustomConversionMapper` parses through `ConditionalOps` /
  `createConditionalCodecWithConditions`; the bundled ATM/Powah EMC compat was split into
  `atm_compat.json` (gated on `allthemodium`) and `powah_compat.json` (gated on `powah`),
  silencing the "Unable to deserialize key" ERROR spam on packs without those mods. EMC values
  unchanged.

### Notes

- No gameplay change relative to `0.0.0-beta.4`. Verified: `./gradlew clean build` is green;
  `./gradlew runServer` reaches `Done` with 0 FATAL and 0 recipe/tag parse errors.
- Same CurseForge project as the 26.2 line (`1632317`); pick the file that matches your Minecraft
  version. Requires Regalia Slots API.

## [0.0.0-beta.4] - 2026-09-03

### Changed

- **pe_custom_conversions files now support neoforge load conditions.** The bundled
  ATM/Powah EMC compat (`atm_powah_compat.json`) has been split into `atm_compat.json`
  (gated behind `neoforge:mod_loaded` for `allthemodium`) and `powah_compat.json`
  (gated behind `neoforge:mod_loaded` for `powah`). The original file is kept empty for
  backwards compat. This silences "Unable to deserialize key" ERROR spam when those mods
  are absent. `CustomConversionMapper` now parses with the conditional codec, matching
  the pattern used by `WorldTransmutationManager`.

## [0.0.0-beta.3] - 2026-09-02

### Fixed

- **Missing item textures on 19 block items.** Minecraft 1.21.1 resolves item models from
  `assets/equivalent_legacy/models/item/<id>.json`. The port produced those models for every
  standalone item but not for the block items, so Alchemical Coal / Mobius Fuel / Aeternalis Fuel
  blocks, Collector MK1-3, Entropy Sink (all tiers), Stellar Condenser, Dark/Red Matter Furnace,
  Dark/Red Matter blocks, Nova Catalyst, Nova Cataclysm and Relay MK1-3 all rendered as the
  missing-texture checkerboard in the creative inventory and in hand. Added the 19 item models,
  each parenting its existing block model (same pattern already used by `dm_pedestal`,
  `interdiction_torch` and the chest-like blocks).

### Notes

- The `assets/equivalent_legacy/items/` directory (item model definitions) is the 1.21.4+ format
  and is ignored by 1.21.1; it is left in place but has no effect on this version.

## [0.0.0-beta.2] - 2026-09-02

### Fixed

- **JEI optional dependency range.** `neoforge.mods.toml` declared the JEI dependency as
  `versionRange="[30.15.0,)"`, a bound carried over from a newer-Minecraft template. JEI for
  1.21.1 uses the `19.x` line, so any real install failed the check and NeoForge logged
  `Unsupported installed optional dependencies: Mod ID: 'jei' ... Expected range: '[30.15.0,)'`.
  The range is now `[19.50.0.414,)` — the JEI build shipped by the target modpack, or newer.
  JEI stays `type="optional"`; the mod still loads and works without it.

## [0.0.0-beta.1] - 2026-09-02

### Added

- **Initial port to Minecraft 1.21.1 / NeoForge 21.1.249** (Java 21). API port of the stable
  26.2 line (1.6.4), 474 classes. The fork's own adaptations (behaviour, added/removed features,
  renames) are preserved; only 26.2-only Minecraft / NeoForge API was reverted to its 1.21.1 form,
  using upstream ProjectE 1.21.1 as the API reference. Dependency: Regalia Slots API (the team's
  own fork of the Curios API), not Curios.

### Fixed

- **Item loss when breaking machines** (regression introduced while removing the 26.2-only
  `BlockEntity#preRemoveSideEffects` hook). Breaking a Collector, Relay, Condenser, Matter Furnace,
  Pedestal, Entropy Sink or Alchemical Chest voided its stored items instead of dropping them.
  Each block entity now exposes `dropContentsOnRemoval(...)`, called from a `Block#onRemove`
  override on the seven block classes — `onRemove` still runs while the block entity is valid,
  unlike `onBlockStateChange`.
- **151 recipes and 2 tags failed to load.** The 26.2 datapack used bare-string ingredients
  (`"minecraft:flint_and_steel"`, `"#c:gems/emerald"`) where 1.21.1 requires the object form
  (`{"item": "..."}` / `{"tag": "..."}`). All 161 recipe JSON files under `data/equivalent_legacy/recipe/`
  re-encoded, preserving the fork's recipe set and the `neoforge:components` ingredients. Removed
  `minecraft:bush` from `tags/block/override/plantable` and 7 spawn eggs added after 1.21.1 from
  `tags/item/ignore_missing_emc`.

### Technical

- 26.2 → 1.21.1 API reversions: `net.minecraft.resources.Identifier` → `ResourceLocation`;
  the 26.2 unified `neoforge.transfer` API → 1.21.1 `neoforge.items` / `fluids` / `energy`
  capabilities; `Item.appendHoverText` reverted to the 4-arg `(ItemStack, Item.TooltipContext,
  List<Component>, TooltipFlag)` form (no `TooltipDisplay`, ~112 sites); `Item.use` →
  `InteractionResultHolder<ItemStack>`; `Item.hurtEnemy` / `inventoryTick` / `onCraftedBy`
  signatures; the 1.21.1 recipe / `RecipeSerializer` / `CustomRecipe` / `assemble` API; the
  custom `DeferredRegister` / `DeferredHolder` / `PEDeferredHolder` layer; `Util` package move;
  `EntitySpawnReason` → `MobSpawnType`; `EntityTypes` → `EntityType`;
  `net.minecraft.util.TriState` → `net.neoforged.neoforge.common.util.TriState`;
  `ItemUseAnimation` → `UseAnim`; `AddServerReloadListenersEvent` → `AddReloadListenerEvent`;
  `net.minecraft.world.clock` / `net.minecraft.server.permissions` removed;
  `FuelValues` → `ItemStack.getBurnTime`; `ScheduledTickAccess` → 1.21.1 `updateShape`;
  JEI `IRecipeType` → `RecipeType`; `ItemInput.createItemStack`; `KeyMapping.Category`;
  `ServerExplosion` → `Explosion`. 26.2-only method bodies were reverted rather than dropped;
  the only files removed are 4 26.2-only shims with no 1.21.1 form — the render-state classes
  `rendering/ChestRenderState` and `rendering/PedestalRenderState` (the 26.2 render-state
  architecture does not exist in 1.21.1) and `utils/LegacyItemHandlerResourceHandler` /
  `utils/LegacyFluidHandlerResourceHandler` (wrappers around the 26.2 unified transfer API).
- Build: `net.neoforged.moddev` retargeted to NeoForge 21.1.249 / Java 21; `modLoader` /
  `loaderVersion` added to `neoforge.mods.toml`; `crafttweaker` / `jade` / `top` / `emi`
  integration packages excluded from compilation (kept in source). `regalia_slots_api` is
  `compileOnly` against its `-api.jar`, with the full mod jar on `localRuntime` so the dedicated
  server loads it.
- Verified: `./gradlew build` OK; `./gradlew runServer` → `Done (6.8s)`, 0 FATAL, 0 recipe/tag
  parse errors, EMC mapper and world-transmutation files register with no exceptions.
  Not verified in-game or with a running client.
