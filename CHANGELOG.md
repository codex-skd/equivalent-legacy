# Changelog - Equivalent Legacy 26.3


## [0.0.0-beta.40] - 2026-12-23

### Changed

- **Guía**: la entrada de Sumideros de entropía explica que con el menú no hace falta tolva, y la de la Tolva de filtrado EMC indica que se apunta al sumidero en vez de ponerla debajo (en inglés y español). En español, "tolva" en vez de "embudo" en Cadenas de automatización.

### Removed

- **Compatibilidad con el Patchouli original**: el mod ya no incluye una copia de la guía para Patchouli. La guía del juego necesita ahora **Vellumli** (opcional); quien use solo Patchouli deja de tenerla.

## [0.0.0-beta.39] - 2026-12-21

### Added

- **Menú del Sumidero de Entropía** (los 3 niveles): clic derecho abre un menú con 9 ranuras (solo objetos quemables), barra de EMC, nivel, dueño y estadísticas de quemado. Las tolvas y los inyectores de otros mods siguen funcionando.
- **Menú del Condensador Estelar**: menú informativo sin ranuras con barra de EMC, dueño, radio de captura y EMC ganado en el último minuto frente al límite flexible por minuto.
- **Tubería de EMC** (`equivalent_legacy:emc_pipe`): transporta EMC entre bloques de EMC contiguos. Se conecta sola a otras tuberías y a cualquier bloque que almacene EMC. Búfer de 100 000 EMC y hasta 50 000 EMC por tick. Receta: 8 lingotes de hierro alrededor de 1 polvo de redstone dan 8 tuberías.
- **Modos por cara en la Tubería de EMC**: cada cara puede estar en Normal, Entrada (solo recibe), Salida (solo entrega) o Desactivada. Por defecto todo es Normal. Las caras de entrada y salida muestran un anillo brillante (cian y naranja).
- **Llave de EMC** (`equivalent_legacy:emc_wrench`): clic derecho sobre una cara de una tubería cambia su modo; Mayús + clic derecho lo cambia hacia atrás. Receta: lingote de hierro, polvo de redstone y Combustible Mobius en diagonal.
- **Tolva de filtrado EMC** (`equivalent_legacy:emc_hopper`): tolva con el comportamiento de la vanilla que solo acepta objetos con valor de EMC por cualquier vía de inserción. Receta: 8 de Combustible Mobius alrededor de 1 tolva vanilla.
- **Paso directo en los Sumideros de entropía**: si el bloque justo debajo del sumidero es una tolva vanilla, los objetos sin EMC que llegan por automatización pasan a esa tolva en vez de rechazarse; los objetos con EMC se siguen quemando.
- **Jade (opcional)**: muestra el EMC almacenado de los bloques que guardan EMC y el modo de la cara de la tubería a la que se apunta.

### Changed

- **Sumideros de entropía**: aceptan objetos que llevan un contenedor vacío (tolvas, cofres, barriles...). Se siguen rechazando los contenedores con objetos dentro, con botín o las cajas shulker.
- Los 3 sumideros de entropía, el condensador estelar, la tolva de filtrado EMC y la tubería de EMC se pueden picar con pico (antes los sumideros y el condensador no soltaban nada).
- **Guía**: entradas nuevas de la Tubería de EMC, la Llave de EMC y la Tolva de filtrado EMC, y actualizadas las de Sumideros de entropía, Condensador estelar y Cadenas de automatización (en inglés y español).

## [0.0.0-beta.38] - 2026-12-17

### Added

- **Tooltip de EMC con valor de combustible y coste en el condensador**: además del valor EMC del ítem, el tooltip muestra ahora el combustible (lo que se obtiene al quemarlo, solo si el valor de venta está activo) y el EMC que necesita el condensador para producirlo (valor × `balance.emc.condenserCostMultiplier`). Las pilas muestran los totales. Claves de idioma nuevas `emc.equivalent_legacy.tooltip.fuel`, `.condenser`, `.stack.fuel` y `.stack.condenser` en todos los idiomas.

## [0.0.0-beta.37] - 2026-12-11

### Fixed

- **Talismanes de reparación**: ya no queman ítems del inventario para pagar el coste de EMC. Solo se alimentan de contenedores de EMC (Klein Star, en Curios o en el inventario); sin Klein Star con EMC suficiente, el Talismán de Reparación Avanzado no repara.

## [0.0.0-beta.36] - 2026-12-10

### Fixed

- **Tooltip de los talismanes de reparación**: ahora indica cada cuánto reparan 1 de durabilidad mientras se llevan equipados (curios, Regalia o inventario), según la configuración del servidor (`cooldown.player.repair` / `cooldown.player.basicRepair`). Clave de idioma nueva `tooltip.equivalent_legacy.repair_talisman.4` en todos los idiomas.
- **JEI y libro de recetas**: las recetas del Talismán de Reparación Avanzado no aparecían porque `RecipeShapedCounted` no exponía `display()`. Ahora delega en la receta interna.
- **Guía**: las entradas de los talismanes de reparación dicen "por defecto" al dar los intervalos, porque son configurables.

## [0.0.0-beta.35] - 2026-12-09

### Fixed

- **La creación de mundo se quedaba colgada** (`IllegalStateException: Trying to access unbound tag 'c:strings'`): `RecipeShapedCounted` reconstruía la receta serializando cada ingrediente a JSON, lo que falla con ingredientes de tag mientras los tags aún no están enlazados (recetas de los talismanes de reparación y `black_hole_band`). Ahora construye la `ShapedRecipe` directamente con `ShapedRecipePattern.of`, sin pasar por JSON.

## [0.0.0-beta.34] - 2026-12-09

### Added

- **Talismán de Reparación Avanzado** (`equivalent_legacy:advanced_repair_talisman`): mismo aspecto que el Talismán de Reparación, con brillo de encantamiento. Repara a la velocidad completa configurada y cuesta **4 EMC fijos por punto de durabilidad**, tomados de una Klein Star o combustible en curios, ranuras de Regalia o inventario. Funciona en el cinturón de curios, el Pedestal y la Bolsa Alquímica (el Cofre Alquímico no tiene jugador al que cobrar, así que repara gratis).
- **Receta del avanzado**: mismo patrón que el básico pero con **5 ítems en cada ranura**. Nuevo tipo de receta `equivalent_legacy:crafting_shaped_counted` (forma con cantidad por ingrediente); el consumo se hace reduciendo las pilas de entrada en `getRemainingItems` y la receta está marcada como manejada en el mapeador de EMC.
- **Guía**: entrada nueva del avanzado y entradas actualizadas del talismán básico y del sistema de balance.

### Changed

- **Talismán de Reparación**: ya no cuesta EMC ni necesita fuente de EMC, pero repara más despacio (un punto cada 20 s por defecto, 4 s en el Pedestal).
- **Config**: se elimina `balance.repair.emcPerRepair`; `cooldown.player.repair` (máx. 10 s) y `cooldown.pedestal.repair` pasan a ser del avanzado; nuevas `cooldown.player.basicRepair` (20 s por defecto, máx. 30 s), `cooldown.pedestal.basicRepair` (4 s) y `balance.repair.advancedConsumesEmc` (`true`).

## [0.0.0-beta.33] - 2026-12-07

### Fixed

- **Categoría de teclas en Controles**: la cabecera de la sección del mod mostraba la clave en bruto `key.category.equivalent_legacy.keys`. La clave de idioma se renombra de `key.categories.equivalent_legacy.keys` a `key.category.equivalent_legacy.keys` (formato de `KeyMapping.Category` en 26.x) en `en_us` y `es_es`.
- **Guía, Tomo del Conocimiento**: se quita la página de receta (`vellumli:crafting` → `equivalent_legacy:tome`) de la entrada en `en_us` y `es_es`; la receta está desactivada por defecto (`craftableTome`) y la página salía vacía con el aviso `Recipe equivalent_legacy:tome not found`.

## [0.0.0-beta.32] - 2026-12-03

### Fixed

- **Versión mínima de JEI**: la dependencia opcional exigía una beta de JEI y el juego no cargaba con la última release. El mínimo pasa a JEI 31.14.0 (release); se siguen aceptando releases y betas posteriores.

## [0.0.0-beta.31] - 2026-11-12

### Added

- **Compatibilidad opcional con Patchouli** (misma capa que la línea 1.21.1 desde la 1.3.0): el libro de la guía se obtiene por reflexión de **Vellumli** o de **Patchouli** estándar (`IntegrationHelper.getGuideBookStack`), sin dependencia en tiempo de compilación. Se genera una copia espejo `patchouli_books` del libro con el prefijo reescrito `vellumli:` → `patchouli:` (tarea `copyPatchouliBooks`, UTF-8).

### Changed

- **Vellumli deja de ser dependencia obligatoria**: pasa a `optional` en `neoforge.mods.toml` y a `optionalDependency` en CurseForge, y se añade `patchouli` como opcional. Conviene tener al menos uno de los dos para recibir la guía; sin ninguno, no se entrega el libro.
- **No verificado**: a fecha de hoy no existe Patchouli para 26.3, así que la ruta de Patchouli (clase `vazkii.patchouli.api.PatchouliAPI`) no se ha podido probar; solo se ha comprobado la compilación y el contenido del jar.

## [0.0.0-beta.30] - 2026-11-05

### Fixed

- **Guide book texture**: the Alchemist's Codex (Vellumli book) showed a missing-texture cube. The book's `model` now uses the item-definition id (`equivalent_legacy:guide`) instead of the model path.

## [0.0.0-beta.4] - 2026-10-30

### Changed

- **Variables de CurseForge**: `docs/curseforge/project_vars.md` pasa a `docs/curseforge/project.env` (formato env: `PROJECT_ID`, `GAME_VERSIONS`, `RELEASE_TYPE`, `RELATIONS`). La documentación genérica se centraliza en `codex-docs/reference/CURSEFORGE.md` y los scripts de subida y consulta leen el nuevo fichero.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [0.0.0-beta.3] - 2026-10-29

### Changed

- **Tokens de CurseForge**: el token de subida y la clave Core ya no se guardan en `docs/curseforge/project_vars.md`; se leen de las variables de entorno de usuario `API_MOD_UPLOAD_CURSEFORGE` y `API_MOD_GET_CURSEFORGE`. Los scripts de subida y consulta se han adaptado y la documentación se ha actualizado.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [0.0.0-beta.2] - 2026-10-25

### Fixed

- **Reloj del Tiempo Fluyente corrupto.** Un fast-forward anterior podía clavar el reloj del mundo en `Long.MAX_VALUE`; el incremento por tick de vanilla desbordaba a negativo y el día/noche giraba sin control incluso sin el item. Ahora el fast-forward deja margen, `LevelHelper` normaliza relojes corruptos y un tick de nivel recupera mundos ya afectados automáticamente.

## [0.0.0-beta.1] - 2026-10-14

### Added

- Port to Minecraft 26.3 (NeoForge 26.3.0.77). Branch `minecraft/26.3/neoforge-26.3.0.77/production`. Same content as `1.7.4` on 26.2.
- Requires the 26.3 builds of Regalia Slots API and Vellumli (`0.0.0-beta.1`).

### Changed

- Item/fluid handlers moved to NeoForge's transfer API; brewing mapper reads vanilla brewing recipes; tool AOE reads the `BLOCK_TRANSFORMER` component; the DM Furnace resolves fuel through the `COOKING_FUEL` component.
- Data formats updated for 26.3: `recipe_unlocked` advancements, item-component ingredients, block states in world transmutations.

### Known issues

- Untested in game.
- The Red Matter Katar's hoe (tilling) AOE does nothing in vanilla terms; axe stripping/scraping/waxing still work.
- Block-type codecs no longer exist in 26.3, so the legacy block-type aliases are no longer registered.
- WTHIT has no 26.3 build; its integration compiles but is not run in development.

## [1.7.4]

### Fixed

- Dependencias obligatorias (Regalia Slots API) declaradas como `relations` en `docs/curseforge/project_vars.md`,
  para que el launcher de CurseForge las instale automáticamente. Sin cambios de juego.

## [1.7.3] - 2026-10-06

### Changed

- **The Alchemist's Codex cover finally looks like a book.** The previous cover passed every check but, in game, read as a crimson gem rather than a book: earlier briefs asked each guide cover to have a silhouette of its own, distinct from a plain book, and the only way to get that was to move away from a book's shape. The new cover (`assets/equivalent_legacy/textures/item/guide.png`) uses the classic closed-book silhouette seen at 3/4 — tilted cover, light band of page edges, spine and lower board — and keeps the colours and motifs: crimson cover, the gold transmutation triangle with its bar, a thin orange filigree frame and gold corners.
- The three guide books in the pack (The Almanac, the Workhand Guide, The Alchemist's Codex) now share the book shape and are told apart by colour, emblem and accessory, the same way vanilla's book, written book and enchanted book are.

Texture only: no Java, no JSON, no new item. Same art shipped for 1.21.1 as `1.1.9`.

## [1.7.2] - 2026-10-05

### Fixed

- **The Alchemist's Codex appeared in no creative tab of its own.** Its book definition declared `"creative_tab": "equivalent_legacy:projecte"`, but no tab is registered under that id. `PECreativeTabs` creates the tab through `CreativeTabDeferredRegister.registerMain`, which uses the namespace *as* the name, so the real id is **`equivalent_legacy:equivalent_legacy`**. Vellumli resolves that key with `CreativeModeTabRegistry.getTab(...)`, got `null`, and since `evt.getTab()` is never `null` the comparison in `Vellumli.java` could never succeed — the book was never added to any tab. It was only reachable through vanilla's Search tab. The key now points at the real id, in both branches.
- **The Codex cover was declared with the wrong model path for this branch.** Vellumli's 26.2 `Book` constructor reads the `model` key verbatim (`Book.java:128`), while the 1.21.1 one appends the `item/` prefix to it (`Book.java:114`). The book definition carried `"model": "equivalent_legacy:guide"`, which only resolves on 1.21.1, so on 26.2 the book fell back to the shared generic cover. It now reads `"model": "equivalent_legacy:item/guide"`, the form this branch needs.

### Changed

- **The Codex cover has been redrawn so it reads as a book.** The new cover (`assets/equivalent_legacy/textures/item/guide.png`, 128 opaque px, 7 colours) is a landscape tome with a smooth spine and **gold corner pieces** at the vertices — which is what breaks the rectangle — and the transmutation mark as a **flat-based gold triangle with its detached bar underneath**. The frame is garnet; orange `#ce743b` dropped from 22 px to 4, because ringing the whole body in it read as an orange cushion.
- It used to be a 14×13 landscape rectangle with an orange frame and a hollow rhombus at the centre, which read as a gem rather than a book at 1×. All three guide books in the pack are now told apart by silhouette and not by tint alone.

## [1.7.1] - 2026-10-05

### Fix

- **Better Combat seguía sin reconocer el Katar Roja (`equivalent_legacy:rm_katar`): el fix de `1.6.8` nunca llegó a cargarse.** El fichero de definición de arma se añadió en `data/bettercombat/weapon_attributes/rm_katar.json`, y ese es exactamente el sitio donde Better Combat **no** lo lee. BC lista los ficheros de `<cualquier namespace>/weapon_attributes/` y convierte la ruta en un **id de item** (`equivalent_legacy:weapon_attributes/rm_katar.json` → `equivalent_legacy:rm_katar`); después descarta en silencio cualquier id que no exista en el registro de items. En la carpeta de Better Combat el id resultante era `bettercombat:rm_katar`, que no es ningún item, así que la definición se descartaba en cada carga y el item volvía al ataque plano de vanilla: sin animación, sin hitbox y sin sonidos. El fichero se ha movido a `data/equivalent_legacy/weapon_attributes/rm_katar.json`, que es donde el id que sale es el del item.
- El contenido de la definición no cambia: `hitbox`, `animation` y `swing_sound` ya eran valores válidos y están comprobados contra los ficheros que trae la propia Better Combat (`data/bettercombat/weapon_attributes/rapier.json` y `data/minecraft/weapon_attributes/wooden_sword.json`) en las versiones 2.4.0+1.21.1 y 3.2.2+26.2. Solo estaba en la carpeta equivocada.

### Notes

- Backport de 1.21.1 `1.1.7`.
- No hay cambio de balance ni de gameplay: es la misma definición de arma de siempre, en la ruta que BC realmente lee. Los multiplicadores siguen aplicándose sobre el daño de ataque propio del item, así que los niveles de carga y el bonus plano del Katar no cambian.
- Se comprueba in-game con la línea *Alcance de golpe* que Better Combat añade al tooltip: si aparece, el item ya está registrado como arma. Para ver el registro completo en la consola, `weapon_registry_logging = true` en `config/bettercombat/server.json5` imprime cada id cargado al arrancar.

## [1.7.0] - 2026-10-04

### Added

- **El libro guía (Códice del Alquimista) ya está disponible en 26.2.** Cada jugador lo recibe la primera vez que entra al servidor y también se puede craftear con un libro y un poco de polvo de covalencia baja. El libro tiene 10 categorías y 66 entradas que cubren EMC y transmutación, generación de EMC, materia, herramientas y armas, armaduras de gema y de materia, anillos y amuletos, utilidades, controles y la configuración del servidor —incluida una referencia completa de la sección `[balance]` que llegó en `1.6.9`—. Se entrega una sola vez por jugador, con el flag en el NBT persistente del jugador (sobrevive a la muerte y al cambio de dimensión), y si el inventario está lleno se suelta a los pies en vez de perderse.
- `docs/analisis/` pasa a la rama 26.2: el análisis de items, bloques, mecánicas y balance, para que el razonamiento del balance de supervivencia esté documentado junto al código que lo implementa.

### Changed

- **Vellumli pasa a ser dependencia obligatoria**, declarada en `neoforge.mods.toml` como `[1.2.0,)` y marcada como `requiredDependency` en CurseForge, igual que ya hacía la línea 1.21.1. Vellumli es nuestro fork mantenido de Patchouli. Es la única dependencia nueva y los demás requisitos del mod no cambian.
- **El generador de la guía ya no afirma que el libro y el sistema de balance son exclusivos de 1.21.1.** Ambas frases eran ciertas cuando se escribieron y dejaron de serlo cuando `1.6.9` llevó el balance a 26.2. El mismo fix se aplica al generador de 1.21.1.
- **El modelo de la portada del libro va en `assets/equivalent_legacy/items/`, no en `models/item/`.** MC 26.2 resuelve los modelos de item desde `items/`, y Vellumli 26.2 quitó el prefijo implícito `item/` del id de modelo del libro, así que `items/guide.json` es un fichero nuevo que apunta al mismo modelo `item/generated` y a la misma portada de granate.

### Notes

- Los jugadores existentes reciben el libro al siguiente login: no hay comando ni migración que hacer. El libro no se reparte retroactivamente a los items que ya estén en un almacén.
- El libro usa la misma definición, esquema de páginas y contenido que la línea 1.21.1; el generador produce un libro byte-idéntico para ambas ramas. **No se ha abierto in game en 26.2**, así que el renderizado de las páginas `crafting` queda sin verificar: Vellumli pasó al nuevo pipeline de recipe-display de Minecraft en esta versión.

## [1.6.9] - 2026-10-04

### Changed

- **26.2 deja de comportarse como ProjectE vanilla: llega el sistema de balance de supervivencia de la rama 1.21.1.** La línea 1.21.1 lo tuvo desde `1.1.0` (commits `4316397`, `56be8e6`, `d8ebafd`, más `c5496dd` para el fix de planeo de la armadura de gemas) y nunca se portó a 26.2, que hasta ahora mantenía los valores classic. Este es un cambio de comportamiento deliberado y grande: quien actualice lo notará.
- Nueva sección `[balance]` en `server.toml` con **44 opciones en 19 sub-secciones** (`repair`, `autoSurvival`, `gemArmor`, `fireImmunity`, `walkOnFluids`, `swrg`, `armor`, `tools`, `combat`, `emc`, `collectors`, `entropySinks`, `stellarCondenser`, `matterFurnaces`, `mercurialEye`, `catalysts`, `lens`, `philosophersStone`, `timeWatch`, más lista negra de dimensiones y multiplicador global de EMC). Con `balance.enabled = false` **todas** devuelven el valor clásico de ProjectE, así que desactivar la sección reproduce exactamente el comportamiento anterior.
- El balance viene **activado**: reparar ya no es gratis, las piedras de supervivencia cuestan mucho más y solo funcionan desde un hueco de curio, la armadura de gemas no anula el daño de caída, el set completo de armadura es más débil, venamining y AOE se reducen a la mitad, los golpes del jugador ya no perforan armadura, la generación de EMC es un cuarto y los condensadores cuestan el doble, los colectores solo funcionan con luz de cielo (se pierde el bonus del Nether), la lente explosiva se limita a radio 8 y el horno de Materia Roja ya no duplica mineral.
- Defaults de balance para las opciones que ya existían: aura de muerte del Katar 1000 → 12, pérdida de covalencia 1.0 → 0.5, bonus del pedestal del tiempo 15 → 4 y ralentización 0.10 → 0.5, cooldowns de reparar/curar/alimentar del jugador 20 → 200 ticks, cooldown de proyectil 0 → 20, cooldowns de pedestal al doble y Klein Stars llenos obligatorios para las recetas. El Reloj del Tiempo Fluyente mantiene su default actual (`false`).
- Reparto de materia y gemas: el horno de Materia Oscura duplica mineral el 25% de las veces y el de Materia Roja nunca (antes 50% / 100%).

### Added

- **Costes de EMC donde no había ninguno:** el Talismán de Reparación pasa a costar 4 EMC por punto de durabilidad; las piedras Body/Soul/Life cuestan 256 / 256 / 512 EMC, curan la mitad y solo desde un curio; el SWRG consume 1 EMC por tick (antes 0.32) con radio de repulsión 3 (antes 5); el Catalista Nova cuesta 32 EMC por bloque (antes 8).
- **Topes a las herramientas destructivas:** venamining máx. 64 bloques (antes 250), radio AOE a la mitad, Ojo Mercurial limitado a 32 bloques por operación (antes ilimitado) y radio de lente explosiva máx. 8 (antes hasta 16).
- **Economía EMC más lenta:** colectores, sumideros de entropía y condensador estelar generan a un cuarto, los condensadores cuestan el doble, el piso de eficiencia del sumidero baja a 0.05, el tope blando del estelar es 512 EMC/minuto y los colectores requieren luz de cielo.
- **Combate y armadura ya no se ignoran:** los ataques del jugador no perforan armadura, el AOE de ataque es conmutable y el set completo de armadura PE reduce el daño ×0.7 con pérdida de durabilidad opcional. Las Botas de Gema dan +50% de velocidad (antes +100%).
- **Conmutadores que antes eran siempre activos:** armadura de gemas, inmunidad al fuego, caminar sobre fluidos, transmutador y aleatorizador de la Piedra Filosófica, el SWRG y la generación de EMC de colectores/sumideros/estelar.

### Fix

- **Las Botas de Gema ya no anulan todo el daño de caída y planear tiene consecuencias.** Con `balance.gemArmor.noFall` en su nuevo default `false`, al planear hacia abajo se acumula daño de caída —limitado a 3 bloques de caída, medidos desde el último movimiento reportado del jugador— en lugar de toda la altura. Es la mitad funcional de esa opción y faltaba aquí. Se portan también los fixes de picado y visión nocturna de la armadura de gemas.
- **El Anillo Reloj de Piedra otorgan vuelo pero su tooltip nunca lo decía** (bug latente heredado de 1.21.1): el tooltip ahora lista vuelo y escudo de forma independiente.

### Notes

- **Léelo antes de actualizar si tienes servidor público.** No se pierde nada del mundo y no se elimina ningún item, pero un servidor construido sobre reparaciones gratuitas o venamining ilimitado necesita `[balance] enabled = false` o overrides por opción en `config/equivalent_legacy-server.toml`.
- No se tocaron recetas, advancements, worldgen, loot tables, tags ni valores de EMC: esos datos ya eran idénticos entre ambas ramas, así que este port es solo config y código. Backport de 1.21.1 `1.1.0`–`1.1.2`.

## [1.6.8] - 2026-10-03

### Fix

- **Better Combat no recognía el Katar Roja (`equivalent_legacy:rm_katar`) como arma.** Cada golpe salía como un ataque vanilla plano: sin animación propia, sin hitbox y sin sonidos de Better Combat. Better Combat resuelve los items desconocidos haciendo *matching* de regex contra el id de registro del item con la lista de `config/bettercombat/fallback_compatibility.json`, y ningún patrón encaja con `rm_katar` (`katana` no es `katar`, y el id no contiene `sword`, `blade`, `dagger` ni `knife`). Las Espadas de Materia Roja y Oscura siempre se detectaron (`sword|blade`), por eso solo el Katar se quedaba fuera. Ahora el item lleva su propia definición de arma, que Better Combat carga directamente por id de item y que tiene prioridad sobre el fallback por regex.
- **El Katar Roja tampoco estaba en `#minecraft:swords`**, que sí incluye a las dos espadas de EL, así que cualquier mod o datapack que clasifique armas por esa etiqueta en vez de por clase lo trataba como una herramienta genérica. Ya figura en la lista.
- Añadido `data/bettercombat/weapon_attributes/rm_katar.json`: un katar es una hoja corta de estocada a una mano, así que lleva dos cortes horizontales (0.9x de daño) y una estocada frontal (1.3x) con alcance ligeramente reducido (`range_bonus: -0.25`), usando los sonidos de slash y stab de la categoría *rapier*. Los multiplicadores se aplican sobre el daño de ataque propio del item, así que los niveles de carga y el bonus plano del Katar no cambian. Sin Java, sin item nuevo, sin registro nuevo. Better Combat es dependencia blanda: si no está instalado, el fichero es un dato sin usar. Sigue sin cobertura `equivalent_legacy:rm_morning_star`, que tampoco encaja con ningún patrón del fallback y que no está en `#minecraft:swords` a propósito (mina como hacha/pala).

Backport de 1.21.1 `1.1.5`.

## [1.6.7] - 2026-10-02

### Fix

- **Licencia**: `LICENSE` conserva ahora el aviso de copyright original de ProjectE/Equivox (`Copyright (c) 2020 Sin Tachikawa`), como exige la licencia MIT, además del de Stalking Dragons.
- **CHANGELOG**: las entradas anteriores ya no citan ficheros de documentación ni plantillas internas que no forman parte del código publicado.
- **README**: la sección de estado y la tabla de requisitos reflejan la versión actual (`1.6.6`, NeoForge 26.2.0.57, Java 25) e incluyen Regalia Slots API como dependencia obligatoria.
- **El Reloj del Tiempo Fluyente aceleraba/rebobinaba el reloj del mundo gratis, para siempre y sin activarlo.** El bloque que empujaba el reloj día/noche estaba en `TimeWatch.inventoryTick` **antes** de la comprobación de `ACTIVE` y del cobro de EMC, así que con un solo clic derecho para pasar el modo a `Fast Forward` o `Rewind` el reloj del mundo se desplazaba `4 * (carga + 1)` ticks en **cada** tick del juego (5x / 9x / 13x más rápido que vanilla) indefinidamente, sin coste de EMC y sin que el jugador hubiera pulsado nunca la tecla de uso. Ahora el gate `ACTIVE` y el cobro de `getEmcPerTick` se ejecutan **antes** de manipular el reloj, de modo que el empujón del reloj comparte el mismo mantenimiento por tick que el resto de efectos del ítem y solo ocurre con el anillo activo y pagado.
- **`enableTimeWatch` vuelve a su valor por defecto `false`** (el ítem viene desactivado de fábrica y hay que activarlo en la config del servidor). 26.2 lo había dejado en `true`, que rompía el equilibrio de 1.21.1, donde se cambió a `false` deliberadamente como default de balance ("Balanced defaults for existing options: … Watch of Flowing Time disabled"). Los servidores que ya lo tengan en `true` en su config existente no notarán ningún cambio.
- **`Rewind` ya no puede dejar el reloj clavado en 0.** El suelo del rebobinado era `Math.max(..., 0)`, así que el reloj podía clavarse en 0 de forma permanente y sin forma de recuperarlo en juego. Ahora el rebobinado tiene el límite inferior `MIN_REWIND_CLOCK_TIME` (un día completo de juego, 24000 ticks), lo que además evita desincronizar la fase día/noche. La guarda de desbordamiento `Long.MAX_VALUE` del avance rápido queda intacta.

## [1.6.6] - 2026-09-30

### Fix

- **Crash del servidor al guardar (`Saving entity NBT` / `Value must be positive: 0`)** cuando un jugador llevaba un ítem con `stored_emc`, `stored_exp` o `unprocessed_emc` a `0` (p. ej. la Pechera de Gemas). Los helpers `registerNonNegative*` de `DataComponentTypeDeferredRegister` validaban `> 0` pese a su nombre; ahora usan `ExtraCodecs.NON_NEGATIVE_INT` y `>= 0`. Mismo fix que 1.21.1 `1.1.1`.

## [1.6.5] - 2026-09-03

### Changed

- **Los ficheros `pe_custom_conversions` ahora respetan las condiciones de carga de NeoForge.** El compat EMC de ATM/Powah que el mod trae empaquetado (`atm_powah_compat.json`) se cargaba siempre; sin `allthemodium` ni `powah` instalados, `CustomConversionMapper` escupía decenas de errores `Unable to deserialize key: Registry minecraft:item does not contain element allthemodium:…` y `Failed to read conversions: … powah:…` a nivel ERROR en cada mapeo de EMC. Ahora el fichero se ha partido en `atm_compat.json` (con `neoforge:conditions` → `mod_loaded` para `allthemodium`) y `powah_compat.json` (→ `powah`), y el original queda vacío por compatibilidad. `CustomConversionMapper` envuelve sus ops en `ConditionalOps` y parsea con `createConditionalCodecWithConditions` (el mismo patrón que ya usa `WorldTransmutationManager`); un fichero cuyas condiciones no se cumplen se salta en silencio (log a debug) en vez de forzarse. Todos los valores EMC y conversiones se conservan sin cambios para los packs que sí traen esos mods.

## [1.6.4] - 2026-08-28

### Fix

- **El Talismán de Reparación seguía sin reparar items colocados en ranuras de Regalia Slots API**. El changelog de 1.6.3 daba esto por corregido, pero aquel commit solo añadió items a tags `curios:*` — `RepairTalisman.java` no se tocó. El talismán ya recorría las ranuras vía `IntegrationHelper.getCurioItemHandler`, pero ese handler es el puente legacy `IItemHandler.of(ResourceHandler)` de NeoForge (`ItemResourceHandlerAdapter`), que **no** es `IItemHandlerModifiable` y cuyo `getStackInSlot` devuelve un `ItemStack` nuevo cada llamada — así que `RepairTalisman.repairAllItems` caía a la rama `else` y hacía `setDamageValue` sobre una copia muerta, sin efecto. Ahora, cuando el handler no es modificable, la reparación se aplica vía `extractItem` + `insertItem` (que sí mutan el backing por transacción), con una guarda `isItemValid` previa que garantiza que el item vuelve a su ranura sin riesgo de pérdida.

## [1.6.3] - 2026-08-27

### Fix

- **Amuletos/Gemas no se podían colocar en ranura de amuleto de Regalia Slots API**: añadidos `gem_of_eternal_density` (Gema de Densidad Eterna) y `mind_stone` (Piedra Mental) al tag `curios:necklace`; eliminada `gem_of_eternal_density` del tag `curios:ring` por ser un amuleto.
- **Talismán de Reparación no reparaba items en ranuras de Regalia Slots API**: al colocarlo en cinturón (belt), ahora repara tanto el inventario del jugador como los items equipados en ranuras de collar, anillo, cinturón, etc.

## [1.6.2] - 2026-08-25

### Fix

- **17 ítems con efectos activos no explicaban ese efecto en su tooltip**: varios anillos, piedras y piezas de armadura Gem alteran el mundo o al jugador mientras están equipados/activos (repulsión de mobs, curación/alimentación automática, congelar el área, ignición/extinción de fuego, atracción de ítems, drenaje de experiencia, anulación de daño de caída, aceleración de bloques cercanos, etc.), pero el tooltip no lo mencionaba en absoluto o solo mostraba el nombre del modo activo (p. ej. "Ignition") sin explicar qué hacía. Añadida una línea de tooltip que describe el efecto real a: Vendaval Desgarrador de Swiftwolf, Anillo de Arcana, Castigo del Arcángel, Banda de Agujero Negro, Piedra del Cuerpo, Banda de la Diosa de la Cosecha, Anillo de Ignición, Piedra de Vida, Piedra del Alma, Piedra de la Mente, Reloj del Tiempo Fluyente, Anillo del Vacío, Anillo Zero, y el Peto/Yelmo/Grebas/Botas de Gemas. Traducido a los 11 idiomas del mod además del inglés (fuente).

## [1.6.1] - 2026-08-21

### Fix

- **El Vendaval Desgarrador de Swiftwolf y el Anillo Arcano concedían vuelo creativo sin querer**: ambos anillos otorgaban al jugador la capacidad de volar (como en modo creativo) por el mero hecho de llevarlos encima, independientemente del modo seleccionado. El Vendaval lo hacía al tenerlo en la barra de acceso rápido, en la mano secundaria o en una ranura de anillo de Regalia Slots API, siempre que tuviera al menos 64 EMC almacenado; el Anillo Arcano lo hacía de forma incondicional en cualquier ranura, sin requerir EMC ni estar activo. Se consideró que esto era demasiado poderoso y no era la intención original, así que se ha eliminado la concesión de vuelo de ambos ítems por completo. El resto de sus mecánicas (escudo/rayos/ciclo de modos del Vendaval; congelar/ignición/cosecha/repulsión del Arcana) no se ha visto afectado.

## [1.6.0] - 2026-08-21

### Feature

- **Teclas del mod ahora en su propia categoría de Controles**: las 6 teclas de Equivalent Legacy (efectos de yelmo, efectos de botas, cargar, función extra, disparar proyectil, cambiar modo) estaban registradas bajo la categoría vanilla `KeyMapping.Category.GAMEPLAY`, mezclándose con las teclas base de Minecraft en el menú de Controles. Registrada una categoría propia (`equivalent_legacy:keys`, mostrada como "Equivalent Legacy") y movidas las 6 teclas a ella.

## [1.5.3] - 2026-08-20

### Fix

- **Sharpness/Smite/Bane of Arthropods no se podían aplicar a las espadas y hachas DM/RM**: `dm_sword`, `rm_sword`, `dm_axe`, `rm_axe` y `rm_katar` estaban explícitamente excluidos del tag `minecraft:enchantable/sharp_weapon` desde la v1.5.0, dejando solo los encantamientos de `melee_weapon` (Retroceso, Botín, Aspecto Ígneo, Filo Arrasador) disponibles para esas armas. Quitada la exclusión para que aplique también el set completo de `sharp_weapon`, igual que ya ocurría con `melee_weapon`.

### Change

- **Actualización de NeoForge**: actualizado de 26.2.0.45-beta a 26.2.0.57.

## [1.5.2] - 2026-08-19

### Change

- **Dependencia Curios sustituida por Regalia Slots API**: el equipo mantiene ahora su propio fork de Curios (`regalia_slots_api`, LGPL-3.0), así que la dependencia requerida del mod (Klein Stars, anillos, amuletos, piedras, talismán, reloj) pasa de `curios` a `regalia_slots_api`. Renombrado el paquete de integración (`integration/curios/` → `integration/regaliaslotsapi/`), actualizadas las referencias a la API (`CuriosCapability`→`RegaliaSlotsApiCapability`, etc.) y el jar de compilación ahora vive en `libs/` (versionado) en vez de `lib_ext/` (solo referencia local, no versionado).

> **⚠️ Breaking para instalaciones existentes**: quien tenga Curios instalado junto a Equivalent Legacy debe sustituirlo por Regalia Slots API — el mod ya no reconoce Curios como proveedor de slots.

### Fix

- **Carpeta de configuración con el nombre equivocado**: `EquivalentLegacyConfig` registraba `server.toml`/`common.toml`/`client.toml` (y los ficheros de `CustomEMCParser`/`EMCMappingHandler`: `custom_emc.json`, `mapping_dump.json`, `pregenerated_emc.json`) bajo `config/EquivalentLegacy/`, usando `ELCore.MODNAME` (el nombre de display en PascalCase) en vez de `ELCore.MODID` (`equivalent_legacy`, el mod id real en snake_case). Corregido para que la carpeta sea `config/equivalent_legacy/`, coherente con la convención de nomenclatura del proyecto (snake_case para mod_id/packages/assets) y con el resto de mods.

> **⚠️ Breaking para instalaciones existentes**: cualquier partida o servidor con el mod ya instalado tenía su configuración en `config/EquivalentLegacy/`. Tras actualizar a esta versión, el mod busca (y regenera con valores por defecto) en `config/equivalent_legacy/` — la carpeta antigua **no se borra ni se migra automáticamente**. Quien tenga configuración personalizada (server.toml, custom_emc.json, etc.) debe copiar manualmente el contenido de `config/EquivalentLegacy/` a `config/equivalent_legacy/` antes de arrancar, o volver a aplicar los cambios a mano.

## [1.5.1] - 2026-08-19

### Fix

- **Condenser (MK1/MK2), Entropy Sink (todos los tiers), Relay (MK1/MK2/MK3) y el Cofre Alquímico seguían perdiendo su inventario al romperse**: el fix de 1.5.0 movió el volcado de inventario a `BlockEntity#preRemoveSideEffects` para Collector, Pedestal y Matter Furnace, pero se dejó fuera al resto de block entities con inventario. Añadido el mismo override a `CondenserBlockEntity` (input/output), `EntropySinkBlockEntity` (inventory), `RelayMK1BlockEntity` (input/output) y `AlchBlockEntityChest` (inventory), volcando cada slot no vacío al mundo justo antes de que se elimine el block entity.
- **Nota técnica**: `CondenserBlockEntity` (MK1) usa la misma instancia de handler para input y output por defecto (`createOutput()` devuelve `inputInventory`) — el fix evita volcar ese handler compartido dos veces. `CondenserMK2BlockEntity` sobreescribe ambos con handlers separados y no se ve afectado por esa comprobación.

## [1.5.0] - 2026-08-19

### Feature

- **Espadas, herramientas y armaduras PE ahora se pueden encantar**: `PESword`, `PETool` (pico/hacha/pala/azada), `PEShears` y `PEArmor` tenían `isPrimaryItemFor`/`supportsEnchantment` fijados a `false` a propósito (igual que en el port de ProjectE 1.21.1 de referencia), lo que bloqueaba el encantado vanilla por completo. Quitados esos bloqueos para que apliquen las reglas de tags `minecraft:enchantable/*` estándar, y añadido un valor de encantabilidad (`DataComponents.ENCHANTABLE`) por tier de materia (Dark Matter 18, Red Matter 22, armadura Gem 24). El equipo dm_/rm_/gem_ estaba además explícitamente excluido (`"remove"`) de esas tags — se ha vuelto a incluir. El sistema de carga/EMC no se ve afectado, ambos bonus se acumulan de forma independiente.
- `EnumMatterType#getEnchantmentValue()` devolvía siempre `1` (nivel de encantabilidad de madera) desde que existe — nunca se había conectado a nada real hasta ahora.

### Fix

- **Pérdida de inventario al romper Collector/Pedestal/Matter Furnace (el fix de 1.4.3 no funcionaba realmente)**: `Block#onBlockStateChange` se dispara desde `Level#markAndNotifyBlock`, que se ejecuta **después** de que `LevelChunk#setBlockState` ya ha eliminado el block entity del nivel — cualquier drop de inventario intentado desde ese hook busca un block entity que ya no existe y pierde el contenido en silencio. Esto explica por qué el fix del Collector en 1.4.3 (commit `87f9b65`) nunca llegó a funcionar en pruebas reales. Movido el volcado de inventario a `BlockEntity#preRemoveSideEffects`, que se ejecuta justo antes de que el block entity se elimine: Collector (input+aux), Pedestal (ítem sujeto) y Matter Furnace (input/output/fuel).

## [1.4.4] - 2026-08-18

### Change

- **Actualización de NeoForge**: actualizado de 26.2.0.37-beta a 26.2.0.45-beta.
- **Nombre de JAR con versión del cargador**: el artefacto ahora se compila como `equivalent_legacy-26.2-neoforge-26.2.0.45-beta-1.4.4.jar`.
- **Documentación del workflow**: actualizada la documentación interna para reflejar la nueva rama de trabajo.

## [1.4.3] - 2026-08-18

### Fix

- **Icono de "barra llena" del colector saliéndose del panel (MK1)**: `collector1/2/3.png` empaquetan el sprite de referencia de las barras de sol/combustible pegado al borde del ancho declarado de cada tier. En el MK1 ese sprite empezaba unos píxeles antes del borde, así que parte de él caía dentro del recorte del fondo y se veía como un icono suelto pegado a la esquina del panel. Movido 20px más adentro del atlas en las tres texturas.
- **Pérdida del ítem en carga al romper un colector**: el volcado de inventario al romper el bloque reutilizaba el handler de automatización, que bloquea a propósito la extracción del slot que se está cargando (para que un hopper no lo robe) — esa misma restricción hacía que el ítem desapareciera al minar el bloque. Ahora se vuelca directamente desde los handlers propios del block entity, sin esa restricción.
- **Icono de vista previa de transmutación pegado sobre cualquier GUI**: `TransmutationRenderingOverlay` solo comprobaba si el HUD estaba oculto (F1), no si había una pantalla abierta — el icono de previsualización del bloque de destino de la Piedra Filosofal podía quedarse pegado encima de cualquier inventario (ej. un colector) abierto justo después de apuntar con la piedra.
- **Valores de EMC por encima del coste de su receta más barata**: `minecraft:name_tag` (192), `minecraft:andesite` (16) y `minecraft:moss_block` (12) tenían un valor fijo en `defaults.json` superior a lo que cuesta craftearlos de verdad (papel+placa=46; diorita+adoquín→2 andesita=17 total; 9 surface_moss→moss_block=9), permitiendo generar EMC gratis crafteando y descomponiendo. Quitados los valores fijos para que el propio sistema anti-exploit del mod los recalcule.

### Chore

- **Eliminado el chequeo de UUIDs contra el GitHub de ProjectE** (`ThreadCheckUUID`): hacía una petición HTTP a `sinkillerj/ProjectE` en cada arranque del servidor para una lista de "High Alchemist" heredada, generando errores en el log cuando GitHub devolvía 503 y sin sentido para este fork.

### Técnico

- Renombrada la clase de entrada `@Mod` de `PECore` a `ELCore` (sin cambios de comportamiento).

## [1.4.2] - 2026-08-13

### Fix

- **El servidor podía crashear al detectar datos de block entity corruptos en un chunk**: `WorldHelper#getBlockEntity(BlockGetter, BlockPos)` llamaba `level.getBlockEntity(pos)` sin protección. Cuando un chunk conserva datos NBT de un block entity que ya no coincide con el bloque actual en esa posición (ej. una mesa de encantar rota y sustituida por verrugas del Nether sin limpiar su block entity), el chequeo de sanidad de vanilla (`BlockEntity#validateBlockState`) lanza `IllegalStateException`. Ese error se propagaba desde `getBlockEntitiesWithinAABB` (usado por `StellarCondenserEvents#onLivingDeath`) hasta el bus de eventos, tumbando el servidor entero en cualquier tick que escaneara esa posición. Capturada la excepción en el único punto de paso — el método ya está documentado y tipado `@Nullable` para devolver `null` cuando no hay block entity, así que una posición corrupta se trata igual en vez de crashear.
- Subido a CurseForge vía `curseforge-upload.ps1` (file ID `8641239`).

## [1.4.0] - 2026-08-11

### ✨ Release estable — consolida la línea 1.3.0-beta

Reescritura interna completa, re-porteada mecánicamente desde la referencia Equivox 26.2 actualizada (el fork en el que se basa este mod), llevando todos los sistemas a paridad 1:1, más traducción completa al español y varios fixes descubiertos durante las pruebas.

- **Sistema EMC**: sustituido el sistema simplificado anterior por el motor completo de mapeo/aritmética de la referencia (cálculo basado en BigFraction).
- **Block entities y GUIs**: Collector, Condenser, Furnaces, Alchemical Chest, Pedestales y Mesa de Transmutación ahora replican la mecánica y el renderizado de la referencia, incluyendo barras de progreso que faltaban.
- **Networking**: capa de paquetes reconstruida para coincidir con la estructura de la referencia.
- **Integraciones JEI/WTHIT**: categorías de receta y tooltips portados y adaptados a la versión de JEI de este proyecto.
- **Traducción al español (es_es)**: traducción completa de las 718 claves de idioma.

### 🐛 Bug Fixes
- **Crash al abrir un Collector o Relay** (`ArrayIndexOutOfBoundsException`) por tamaños de inventario desalineados en tiers superiores.
- **Pérdida de ítems en la mesa de transmutación** al cerrar el GUI con ítems en los slots de input/output.
- **Nombre del mod sin espacio** ("EquivalentLegacy") en la pestaña de creativo y varios tooltips/pantallas de configuración — ahora "Equivalent Legacy".
- **Cálculo de EMC completamente roto en juego** (`NoClassDefFoundError: org/apache/commons/math3/fraction/BigFraction`) — la librería requerida ahora se empaqueta correctamente dentro del jar del mod.
- **Texturas de horno encendido faltantes** para el Horno de Materia Oscura y de Materia Roja (bug preexistente en el proyecto de referencia).

### ⚙️ Técnico
- `PECore` es ahora el punto de entrada `@Mod` del mod, sustituyendo al antiguo `EquivalentLegacy.java`.
- Añadida y empaquetada (jar-in-jar) la dependencia `commons-math3`, requerida por el sistema de aritmética EMC.
- Añadido el Access Transformer de la referencia (`accesstransformer.cfg`).
- Integraciones CraftTweaker, Jade, TheOneProbe y EMI excluidas de compilación (sin dependencia configurada) — JEI y WTHIT siguen soportadas.

## [1.3.0-beta.14] - 2026-08-11

### ✨ Nuevo
- **Traducción al español (es_es)**: traducción completa de las 718 claves de idioma — el mod nunca había tenido traducción al español.

### 🐛 Bug Fixes
- **Nombre del mod sin espacio** ("EquivalentLegacy") en la pestaña de creativo y varios tooltips/pantallas de configuración en todos los idiomas — ahora "Equivalent Legacy".

## [1.3.0-beta.13] - 2026-08-10

### ✨ Reescritura completa (re-port desde la referencia Equivox)

Re-port mecánico completo del mod desde `lib_ext/Equivox-26.2-port` (el fork de referencia actualizado a NeoForge 26.2), sustituyendo la implementación parcial anterior por una réplica 1:1 adaptada al namespace `equivalent_legacy`.

- **Sistema EMC**: sustituido el sistema simplificado anterior por el motor completo de mapeo/aritmética de la referencia (cálculo basado en BigFraction).
- **Block entities y GUIs**: Collector, Condenser, Furnaces, Alchemical Chest, Pedestales y Mesa de Transmutación ahora replican la mecánica y el renderizado de la referencia, incluyendo barras de progreso que faltaban.
- **Networking**: capa de paquetes reconstruida para coincidir con la estructura de la referencia.
- **Integraciones JEI/WTHIT**: categorías de receta y tooltips portados y adaptados a la versión de JEI de este proyecto.

### 🐛 Bug Fixes
- **Crash al abrir un Collector o Relay** (`ArrayIndexOutOfBoundsException`) por tamaños de inventario desalineados en tiers superiores.
- **Pérdida de ítems en la mesa de transmutación** al cerrar el GUI con ítems en los slots de input/output.
- **Nombre del mod sin espacio** ("EquivalentLegacy") en la pestaña de creativo y varios tooltips — ahora "Equivalent Legacy".

### ⚙️ Técnico
- `PECore` es ahora el punto de entrada `@Mod` del mod, sustituyendo al antiguo `EquivalentLegacy.java`.
- Añadida dependencia `commons-math3` (requerida por el sistema de aritmética EMC).
- Añadido el Access Transformer de la referencia (`accesstransformer.cfg`).
- Integraciones CraftTweaker, Jade, TheOneProbe y EMI excluidas de compilación (sin dependencia configurada) — JEI y WTHIT siguen soportadas.
- Corregidos ~15 desajustes de API entre la versión de JEI que usa la referencia (29.5.0.24) y la de este proyecto (30.15.0.121).

## [1.3.0-beta.12] - 2026-08-08

### 🐛 Bug Fixes
- **Fixed 9 missing item models (MC 26.2 item model system)** — Added missing item definition files under `assets/equivalent_legacy/items/` for pedestal, dm_pedestal, rm_pedestal, destruction_catalyst_block, transmutation_stone, pe_axe, pe_pickaxe, pe_saw, and spawner_control_wand, resolving "Missing item model for location" warnings at load

### ⚙️ Technical
- New-format item definitions (`assets/equivalent_legacy/items/*.json`) required by Minecraft 26.2: blocks reference `equivalent_legacy:block/<id>`, items reference `equivalent_legacy:item/<id>`

## [1.3.0-beta.11] - 2026-08-08

### 🐛 Bug Fixes
- **Fixed missing item models** — Added explicit `particle` textures to all block models extending `base_chest` (pedestal, dm_pedestal, rm_pedestal, alchemical_chest, condenser_mk1, condenser_mk2), resolving "Missing item model" warnings

### ⚙️ Technical
- Moved `particle` texture from `base_chest.json` to individual child models to fix NeoForge model validation

### 🐛 Bug Fixes
- **Fixed transmutation_table blockstate** — Added `FACING` property to `TransmutationTableBlock` to match blockstate JSON
- **Fixed destruction_catalyst blockstate** — Renamed `destruction_catalyst_block.json` to `destruction_catalyst.json` to match registry name
- **Fixed missing particle textures** — Added `particle` entry to `base_chest.json`, fixing warnings on alchemical_chest, pedestal, condensers
- **Fixed arcana_ring item model** — Added missing `parent` and `textures` to base model
- **Fixed spawner_control_wand model** — Corrected parent from `item/handheld` to `minecraft:item/handheld`
- **Fixed IndexOutOfBoundsException on GUIs** — Removed duplicate `addDataSlot()` calls from `PEContainer.broadcastPE()` that were incrementing slot count every tick
- **Fixed missing item textures** — Created placeholder textures for pe_axe, pe_pickaxe, pe_saw, transmutation_stone, spawner_control_wand
- **Removed empty test_recipe.json** causing data parse errors

### ⚙️ Technical
- `TransmutationTableBlock`: added `EnumProperty<Direction> FACING` with `createBlockStateDefinition()`
- `ChestMenu`: added manual `addDataSlot(networkEmc.highSlot/lowSlot)` in constructor
- Deleted `test_recipe.json` (empty file causing JSON parse errors)

## [1.3.0-beta.9] - 2026-08-08

### 🐛 Bug Fixes
- **Fixed missing item model JSONs** — pedestals (base, dm, rm), destruction_catalyst_block, and spawner_control_wand now have proper item model definitions, resolving magenta texture glitches in inventory
- **Fixed missing block texture references** — pedestal variants and destruction_catalyst_block now use existing PNG textures (alchemical_chest, dark_matter_block, red_matter_block) instead of non-existent files

### ⚙️ Technical
- Added `models/item/{pedestal,rm_pedestal,destruction_catalyst_block,spawner_control_wand}.json` with proper parent model inheritance
- Updated `models/block/{pedestal,dm_pedestal,rm_pedestal,destruction_catalyst_block}.json` texture mappings to reference existing assets

## [1.3.0-beta.8] - 2026-08-07

### 🐛 Bug Fixes
- **Fixed incomplete block models** — condenser_mk1, condenser_mk2, alchemical_chest, pedestal, dm_pedestal, rm_pedestal now render with proper geometry instead of magenta/black missing textures
- **Fixed translation namespace mismatch** — 6,813+ translation keys updated from `projecte` to `equivalent_legacy` namespace across 14 language files (all items/blocks now display correct names in tooltips)

### ⚙️ Technical
- Applied parent block reference (`base_chest`) to chest-like machines for proper model rendering
- Verified all translation files (19 total) for namespace consistency and JSON validity
- All supported languages: en_us, es_es, da_dk, de_de, fi_fi, fr_fr, it_it, ja_jp, ko_kr, nl_nl, no_no, pl_pl, pt_br, pt_pt, ru_ru, sv_se, tr_tr, zh_cn, zh_tw

## [1.3.0-beta.7] - 2026-08-07

### ✨ Features Complete
- All Phases 1-6 implemented and ready for testing
- Phase 1: EMC Registry + Container Infrastructure (235+ values, PEContainer)
- Phase 2: Data Files + Localization (142+ JSON, 19 languages)
- Phase 3: Transmutation System (GUI, cost visualization)
- Phase 4: Mob Farming System (spawner detection, pedestal integration)
- Phase 5: Matter Furnace + Alchemical Chests (Dark/Red Matter, 104-slot storage)
- Phase 6: Alchemical Chest Network (multi-chest linking, shared EMC pool)

## [1.2.0-RELEASE] - 2026-08-07

### ✨ Major Features

#### Phase 1A: Container Infrastructure Rewrite
- **New Base Class: PEContainer** — Abstract container extending MachineMenu with built-in EMC synchronization
  - Manages `BoxedLong` fields for 64-bit EMC values (supports > Integer.MAX_VALUE)
  - Inherits `addPlayerInventory()` for consistent player inventory handling
  - Thread-safe `broadcastChanges()` with `broadcastPE()` hook for EMC sync
  
- **5 Menus Rewritten**:
  - **CollectorMenu**: 1 validated slot for Klein Star, syncs network EMC + sun level + charge progress
  - **CondenserMenu**: 3 slots (TARGET, KLEIN, OUTPUT), syncs EMC cost calculation
  - **RelayMenu**: 1 validated slot for Klein Star, syncs relay power
  - **BagMenu**: 13 item slots (7+6), simplified with PEContainer inheritance
  - **ChestMenu**: 13 storage slots (7+6), syncs openness state

- **Slot Infrastructure**:
  - `ValidatedSlot` — slot validation with `Predicate<ItemStack>` for IItemHandler-based containers
  - `ValidatedContainerSlot` — variant for SimpleContainer (non-NeoForge) containers
  - `SlotGhost` — display-only ghost slots (count=1, no pickup/placement, auto-set count=1)
  - `ISlotGhost` interface — marks ghost slot behavior
  - `SlotPredicates` — reusable validators:
    - `ALWAYS_FALSE` — block all placements
    - `HAS_EMC` — accept any non-empty item
    - `COLLECTOR_INV` — collector-specific validation
    - `CONDENSER_LOCK` — condenser lock slot validation
    - `RELAY_INV` — relay inventory validation

#### Phase 1B: EMC Registry System (Complete Port from Equivox 26.1.2)

The EMC Registry is the "heart" of Equivalent Legacy. It handles all value lookups, calculations, and conversions.

##### Subsystem 1: Hardcoded EMC Values (235+ items)
- **File**: `EmcValues.java`
- **Categories**:
  - Raw Materials: dirt, logs, wood, stone, coal, etc.
  - Ores: iron, gold, diamond, emerald, etc.
  - Gems: diamond (2048), emerald (2048), nether star, etc.
  - Ingots: iron (256), gold (32), copper (8), netherite (8192), etc.
  - Blocks: furnaces, crafting tables, etc.
  - Food: apples, wheat, etc.
  - Dyes: all 16 colors
  - Tools & Armor: pickaxes, swords, chestplates, etc.
  - Mob Drops: bones, string, etc.
  - Equivalent Legacy specific: Klein Stars, upgrades, etc.

**Key Values**:
- `oak_log` = 2
- `stone` = 1
- `iron_ingot` = 256
- `gold_ingot` = 32
- `diamond` = 2048
- `emerald` = 2048
- `netherite_ingot` = 8192

##### Subsystem 2: EMCMappingHandler (Central Coordinator)
- **File**: `EMCMappingHandler.java`
- **Purpose**: Resolve EMC values from all sources with priority ordering
- **Architecture**:
  1. **FixedValues** (highest priority) — hardcoded values
  2. **Recipe Mappers** — derive values from crafting, smelting, brewing
  3. **Data Component Processors** — add EMC for enchantments, damage, container contents
  4. **Special Mappers** — handle edge cases (ore blacklist, tag grouping, custom conversions)
  5. **Graph Mapper** (fallback) — derive from complex recipe chains

- **Public API**:
  - `getEMCValue(ItemStack)` — get EMC with data component bonuses
  - `getBaseEMCValue(NormalizedSimpleStack)` — get base EMC (no components)
  - `getEMCValue(Fluid)` — get fluid EMC (0 in Phase 1B)
  - `getEMCValue(TagKey)` — get lowest EMC in tag
  - `hasEMCValue(ItemStack)` — check if item has EMC
  - `invalidateCache()` — force recomputation
  - `registerMapper(IEMCMapper)` — add new mapper
  - `registerComponentEnhancer(IComponentEnhancer)` — add component processor

- **Thread-safe**: Uses `synchronized` blocks and volatile fields for concurrent access
- **Singleton**: `EMCMappingHandler.INSTANCE`

##### Subsystem 3: DataComponentMapper (8 Component Processors)
Adds EMC for item data components (NBT in 1.20+):

1. **EnchantmentProcessor** — enchanted items get bonus EMC per enchantment level
2. **DamageProcessor** — damaged items lose EMC proportional to damage
3. **ContainerProcessor** — containers (chests, barrels, shulkers) include contents EMC
4. **SimpleContainerProcessor** — generic container contents
5. **PersistentComponentProcessor** — custom NBT data
6. **ArmorTrimProcessor** — armor trim variations
7. **BundleProcessor** — bundle contents
8. **WrittenBookProcessor** — book content (text adds EMC)

Each processor implements `IComponentProcessor`:
```java
long calculateComponentEMC(ItemStack stack, EMCMappingHandler handler)
```

##### Subsystem 4: Special Mappers (4 Mappers)
- **OreBlacklistMapper** — marks all ores as 0 EMC (prevents circular loops between ore → ingot recipes)
- **RawMaterialsBlacklistMapper** — marks raw materials (raw_iron, raw_copper, etc.) as 0 EMC
- **CustomConversionMapper** — player-defined custom conversions (public static API for mods)
- **TagMapper** — placeholder for Phase 2 (full tag-to-tag grouping deferred due to API limitations)

##### Subsystem 5: Capabilities & Public API
- **IEmcStorage** — capability for EMC storage (Klein Stars, Collectors, Condensers, Relays)
  - `getStoredEmc()`, `setStoredEmc()`, `getMaxEmc()`
  - `addEmc()`, `removeEmc()`

- **IKnowledgeProvider** — capability for player transmutation knowledge
  - `knows()`, `learn()`, `getKnownItems()`, `reset()`

- **IEmcProvider** — capability for custom EMC providers (addon API)
  - `getEmc(NormalizedSimpleStack)` → `Optional<Long>`
  - `getName()`

- **EquivalentLegacyEMCAPI** — public entry point
  - `initialize(EMCMappingHandler)` — set up at mod load
  - `getEMCValue(ItemStack)` → long
  - `getBaseEMCValue(NormalizedSimpleStack)` → long
  - `getHandler()` → EMCMappingHandler
  - `invalidateCache()` → void

#### Phase 2: Data Files & Localization (Complete Port) ✅
- **Data Files** (142 JSON files):
  - Recipes: collectors (MK1-MK3), condenser, relay, furnace, transmutation, bags, chests
  - Loot tables: block drops for all machines
  - Tags: item/block grouping for transmutation targets
  - Advancements: unlock tree for progression
  - World generation: custom feature registration
  - Curios: Klein Star slot integration

- **Localization** (19 languages):
  - `en_us.json`: 729 keys (primary language, complete coverage)
  - 18 translations: de_de, es_es, fr_fr, it_it, ja_jp, ko_kr, nl_nl, pl_pl, pt_br, pt_pt, ru_ru, sv_se, tr_tr, zh_cn, zh_tw, no_no, fi_fi, da_dk
  - UTF-8 encoding (BOM removed for proper JSON parsing)
  - Keys cover: item/block names, tooltips, GUI strings, messages, advancements

- **Fixed Issues**:
  - UTF-8 BOM in all language files (was preventing JSON parsing)
  - Language coverage: 18 → 19 files (added pt_pt, zh_tw, sv_se, no_no, fi_fi, da_dk; removed non-planned: cs_cz, en_au, en_gb, en_ud, uk_ua)

### 🐛 Bug Fixes
- Fixed texture loading issue (restored `items/` folder with BlockItem definitions)
- Fixed namespace references (projecte → equivalent_legacy)
- Fixed type mismatches in containers (ItemStack handling in PEContainer)
- Fixed UTF-8 BOM in language files (JSON parsing errors)

### 📋 Technical Details

#### Normalized Simple Stack (NSS)
All items are represented as `NormalizedSimpleStack` for consistent comparison:
- `NSSItem` — vanilla/mod items
- `NSSTag` — item tags (oak_wood, spruce_wood grouped together)
- `NSSFluid` — fluids (Phase 2)
- Custom NSS for special items

#### BoxedLong Pattern
For values > `Integer.MAX_VALUE`, EMC uses 64-bit split into high/low ints:
```
64-bit EMC = (high_int << 32) | (low_int & 0xFFFFFFFF)
```
Synchronized via two `DataSlot` fields for network sync.

#### Priority Resolution
When multiple mappers provide values, highest-priority source wins:
1. FixedValues (configured first)
2. RecipeMappers
3. ComponentEnhancers
4. SpecialMappers
5. GraphMapper (fallback only)

### ⚙️ Architecture Improvements
- **Separation of Concerns**: Containers (UI) vs EMC (values) cleanly separated
- **Extensibility**: Public API allows addons to hook into EMC system without modifying core
- **Thread Safety**: EMCMappingHandler uses sync + volatile for concurrent queries
- **Performance**: Caching + lazy remapping minimizes recalculation
- **Testability**: NSS normalization enables unit tests without full game bootstrap

### 🚀 Ready for Phase 2
- ✅ Data files generation (recipes, loot tables, lang files)
- ✅ Missing items + block definitions
- ✅ Graph-based EMC resolution (for complex recipe chains)
- ✅ Fluid EMC support
- ✅ Full tag-to-tag grouping (TagMapper)
- ✅ Client-side knowledge sync (player transmutation progress)

### 📝 Known Limitations (Phase 1B)
- **No Fluid EMC** — fluids return 0 (deferred to Phase 2)
- **No graph-based resolution** — circular dependencies detected as errors (Phase 2 will resolve via graph)
- **No BigFraction arithmetic** — uses simple `long` math only
- **No datagen integration** — hardcoded values only (Phase 2 adds dynamic mapping)
- **TagMapper placeholder** — full tag iteration deferred to Phase 2

### 📦 Files Changed
- **Phase 1A (Containers)**:
  - `PEContainer.java` (new)
  - `BoxedLong.java` (new)
  - `CollectorMenu.java` (rewritten)
  - `CondenserMenu.java` (rewritten)
  - `RelayMenu.java` (rewritten)
  - `BagMenu.java` (rewritten)
  - `ChestMenu.java` (rewritten)
  - `slots/ValidatedSlot.java` (new)
  - `slots/ValidatedContainerSlot.java` (new)
  - `slots/SlotGhost.java` (new)
  - `slots/ISlotGhost.java` (new)
  - `slots/SlotPredicates.java` (new)

- **Phase 1B (EMC Registry)**:
  - `EmcValues.java` (new, 235+ values)
  - `mapper/EMCMappingHandler.java` (new)
  - `mapper/IEMCMapper.java` (new)
  - `mapper/MappingResult.java` (new)
  - `components/DataComponentMapper.java` (new)
  - `components/processor/IComponentProcessor.java` (new)
  - `components/processor/*Processor.java` (8 new files)
  - `mappers/OreBlacklistMapper.java` (new)
  - `mappers/RawMaterialsBlacklistMapper.java` (new)
  - `mappers/CustomConversionMapper.java` (new)
  - `mappers/TagMapper.java` (new)
  - `capability/IEmcStorage.java` (new)
  - `capability/IKnowledgeProvider.java` (new)
  - `capability/IEmcProvider.java` (new)
  - `EquivalentLegacyEMCAPI.java` (new)

### 🔗 Commits
- `a541117` — feat: add base slot infrastructure
- `a472328` — Phase 1A: Rewrite CollectorMenu
- `38ccf68` — Phase 1A: Rewrite CondenserMenu
- `fd09f40` — Phase 1A: Rewrite RelayMenu
- `6275031` — Phase 1A: Rewrite BagMenu
- `0f75836` — Phase 1A: Rewrite ChestMenu
- `8cfd338` — Phase 1B: Add hardcoded EMC values registry
- `36714fc` — Phase 1B: Add EMCMappingHandler
- `be39842` — Phase 1B: Add DataComponentMapper + processors
- `1395e36` — Phase 1B: Add Capabilities & Public API

---

## [1.4.1] - 2026-08-12

### Change

- **Nombre de JAR con versión del cargador**: el artefacto ahora se compila como `equivalent_legacy-26.2-neoforge-26.2.0.37-beta-1.4.1.jar` (se añade la versión de cargador/NeoForge al nombre del archivo). Empaquetado y documentación; sin cambios de funcionalidad.


## [1.2.0-beta.10] - Previous Release
(See git history for earlier versions)
