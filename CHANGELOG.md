# Changelog - Equivalent Legacy 26.1.2


## [0.0.0-beta.13] - 2026-12-23

### Changed

- **Guía**: la entrada de Sumideros de entropía explica que con el menú no hace falta tolva, y la de la Tolva de filtrado EMC indica que se apunta al sumidero en vez de ponerla debajo (en inglés y español). En español, "tolva" en vez de "embudo" en Cadenas de automatización.

### Removed

- **Compatibilidad con el Patchouli original**: el mod ya no incluye una copia de la guía para Patchouli. La guía del juego necesita ahora **Vellumli** (opcional); quien use solo Patchouli deja de tenerla.

## [0.0.0-beta.12] - 2026-12-22

### Changed

- **Llave de EMC**: textura rehecha con la misma paleta de hierro que la Tubería de EMC.

## [0.0.0-beta.11] - 2026-12-19

### Added

- **Modos por cara en la Tubería de EMC**: cada cara de una tubería puede estar en Normal (recibe y entrega, como hasta ahora), Entrada (solo recibe), Salida (solo entrega) o Desactivada (cortada: sin brazo y sin paso de EMC). Por defecto todo es Normal, así que las tuberías ya colocadas no cambian. Las caras de entrada y salida muestran un anillo brillante (cian y naranja respectivamente).
- **Llave de EMC** (`equivalent_legacy:emc_wrench`): clic derecho sobre una cara de una tubería cambia su modo (Normal, Entrada, Salida, Desactivada); Mayús + clic derecho lo cambia hacia atrás. Si se pulsa un brazo cambia ese brazo; si se pulsa el núcleo, la cara pulsada. Receta: lingote de hierro, polvo de redstone y Combustible Mobius en diagonal.
- **Jade**: muestra el modo de la cara de la tubería a la que se apunta (opción propia en la configuración de Jade).

### Changed

- **Tubería de EMC**: textura nueva de 64x64 con cuerpo, núcleo con gema de redstone y boca de brazo propios, con UV por cara en los modelos.
- **Guía**: actualizada la entrada de la Tubería de EMC con los modos de cara y añadida la entrada de la Llave de EMC, en inglés y español.

## [0.0.0-beta.10] - 2026-12-19

### Added

- **Tolva de filtrado EMC** (`equivalent_legacy:emc_hopper`): tolva nueva con el mismo comportamiento que la vanilla (forma, orientación, bloqueo por redstone, 5 ranuras, velocidad y enfriamiento) que solo acepta objetos con valor de EMC en cualquier vía de inserción (contenedor de arriba, entidades de objeto, otras tolvas, tuberías y dispensadores). Receta: 8 de Combustible Mobius alrededor de 1 tolva vanilla. Se pica con pico.
- **Paso directo en los Sumideros de entropía**: si el bloque justo debajo del sumidero es una tolva vanilla, los objetos sin EMC que llegan por automatización (tolvas, tuberías, capacidad de objetos) pasan directamente a esa tolva en vez de rechazarse; los objetos con EMC se siguen quemando en el sumidero. La inserción manual por la interfaz no cambia.

### Changed

- **Sumideros de entropía**: ahora aceptan objetos que llevan un contenedor vacío (tolvas, cofres, barriles...), que antes se rechazaban por llevar el componente de contenedor aunque estuviera vacío. Solo se siguen rechazando los contenedores con objetos dentro, con botín o las cajas shulker.
- **Guía**: añadida la entrada de la Tolva de filtrado EMC y actualizada la de Sumideros de entropía con el paso directo a una tolva vanilla, en inglés y español.

## [0.0.0-beta.9] - 2026-12-18

### Added

- **Tubería de EMC**: bloque nuevo que transporta EMC entre bloques de EMC contiguos. Se conecta sola por las 6 caras a otras tuberías y a cualquier bloque que almacene EMC (colectores, relés, condensadores, sumideros de entropía y condensador estelar) y su modelo se une y se dobla automáticamente. Búfer de 100 000 EMC y hasta 50 000 EMC por tick; reparte a partes iguales, nunca devuelve el EMC por la cara por la que lo recibió y, entre tuberías, solo fluye hacia la menos llena. Receta: 8 lingotes de hierro alrededor de 1 polvo de redstone dan 8 tuberías.
- **Menú del Sumidero de Entropía** (los 3 niveles): clic derecho abre un menú con 9 ranuras (solo objetos quemables), barra de EMC, nivel, dueño y estadísticas de quemado. Las tolvas y los inyectores de otros mods siguen funcionando.
- **Menú del Condensador Estelar**: menú informativo sin ranuras con barra de EMC, dueño, radio de captura y EMC ganado en el último minuto frente al límite flexible por minuto.
- **Compatibilidad con Jade (opcional)**: Jade muestra el EMC almacenado (almacenado / máximo) de todos los bloques que guardan EMC. El mod funciona igual sin Jade.

### Changed

- **Guía**: reescritas las entradas de Sumideros de entropía, Condensador estelar y Cadenas de automatización (sin referencias a tuberías de otros mods) y añadida la entrada de la Tubería de EMC, en inglés y español.
- Los 3 sumideros de entropía, el condensador estelar y la tubería de EMC se pueden picar con pico.

## [0.0.0-beta.8] - 2026-12-17

### Added

- **Tooltip de EMC con valor de combustible y coste en el condensador**: además del valor EMC del ítem, el tooltip muestra ahora el combustible (lo que se obtiene al quemarlo, solo si el valor de venta está activo) y el EMC que necesita el condensador para producirlo (valor × `balance.emc.condenserCostMultiplier`). Las pilas muestran los totales. Claves de idioma nuevas `emc.equivalent_legacy.tooltip.fuel`, `.condenser`, `.stack.fuel` y `.stack.condenser` en todos los idiomas.

## [0.0.0-beta.7] - 2026-12-11

### Fixed

- **Talismanes de reparación**: ya no queman ítems del inventario para pagar el coste de EMC. Solo se alimentan de contenedores de EMC (Klein Star, en Curios o en el inventario); sin Klein Star con EMC suficiente, el Talismán de Reparación Avanzado no repara.

## [0.0.0-beta.6] - 2026-12-10

### Fixed

- **Tooltip de los talismanes de reparación**: ahora indica cada cuánto reparan 1 de durabilidad mientras se llevan equipados (curios, Regalia o inventario), según la configuración del servidor (`cooldown.player.repair` / `cooldown.player.basicRepair`). Clave de idioma nueva `tooltip.equivalent_legacy.repair_talisman.4` en todos los idiomas.
- **JEI y libro de recetas**: las recetas del Talismán de Reparación Avanzado no aparecían porque `RecipeShapedCounted` no exponía `display()`. Ahora delega en la receta interna.
- **Guía**: las entradas de los talismanes de reparación dicen "por defecto" al dar los intervalos, porque son configurables.

## [0.0.0-beta.5] - 2026-12-09

### Fixed

- **La creación de mundo se quedaba colgada** (`IllegalStateException: Trying to access unbound tag 'c:strings'`): `RecipeShapedCounted` reconstruía la receta serializando cada ingrediente a JSON, lo que falla con ingredientes de tag mientras los tags aún no están enlazados (recetas de los talismanes de reparación y `black_hole_band`). Ahora construye la `ShapedRecipe` directamente con `ShapedRecipePattern.of`, sin pasar por JSON.

## [0.0.0-beta.4] - 2026-12-09

### Added

- **Talismán de Reparación Avanzado** (`equivalent_legacy:advanced_repair_talisman`): mismo aspecto que el Talismán de Reparación, con brillo de encantamiento. Repara a la velocidad completa configurada y cuesta **4 EMC fijos por punto de durabilidad**, tomados de una Klein Star o combustible en curios, ranuras de Regalia o inventario. Funciona en el cinturón de curios, el Pedestal y la Bolsa Alquímica (el Cofre Alquímico no tiene jugador al que cobrar, así que repara gratis).
- **Receta del avanzado**: mismo patrón que el básico pero con **5 ítems en cada ranura**. Nuevo tipo de receta `equivalent_legacy:crafting_shaped_counted` (forma con cantidad por ingrediente); el consumo se hace reduciendo las pilas de entrada en `getRemainingItems` y la receta está marcada como manejada en el mapeador de EMC.
- **Guía**: entrada nueva del avanzado y entradas actualizadas del talismán básico y del sistema de balance.

### Changed

- **Talismán de Reparación**: ya no cuesta EMC ni necesita fuente de EMC, pero repara más despacio (un punto cada 20 s por defecto, 4 s en el Pedestal).
- **Config**: se elimina `balance.repair.emcPerRepair`; `cooldown.player.repair` (máx. 10 s) y `cooldown.pedestal.repair` pasan a ser del avanzado; nuevas `cooldown.player.basicRepair` (20 s por defecto, máx. 30 s), `cooldown.pedestal.basicRepair` (4 s) y `balance.repair.advancedConsumesEmc` (`true`).

## [0.0.0-beta.3] - 2026-12-07

### Fixed

- **Categoría de teclas en Controles**: la cabecera de la sección del mod mostraba la clave en bruto `key.category.equivalent_legacy.keys`. La clave de idioma se renombra de `key.categories.equivalent_legacy.keys` a `key.category.equivalent_legacy.keys` (formato de `KeyMapping.Category` en 26.x) en `en_us` y `es_es`.
- **Guía, Tomo del Conocimiento**: se quita la página de receta (`vellumli:crafting` → `equivalent_legacy:tome`) de la entrada en `en_us` y `es_es`; la receta está desactivada por defecto (`craftableTome`) y la página salía vacía con el aviso `Recipe equivalent_legacy:tome not found`.

## [0.0.0-beta.2] - 2026-12-03

### Fixed

- **Versión mínima de JEI**: la dependencia opcional exigía una beta de JEI y el juego no cargaba con la última release. El mínimo pasa a JEI 29.47.0 (release); se siguen aceptando releases y betas posteriores.

## [0.0.0-beta.1] - 2026-12-03

### Added

- **Port a Minecraft 26.1.2 / NeoForge 26.1.2.122** (línea nueva, parte de la base de la línea 26.2 `1.8.0`). Dependencias: `regalia_slots_api` 26.1.2 `0.0.0-beta.2` (obligatoria); `vellumli` 26.1.2 `0.0.0-beta.2`, Patchouli, JEI 29.53.0.115 y WTHIT 19.0.1 (opcionales).

### Fixed

- **Recetas con formato antiguo**: `guide_book` y `full_star_gem_*` / `full_star_tome*` fallaban al parsearse en 26.x; migradas al formato de ingredientes de 26.x.
- **`guide_book` sin Vellumli**: la receta lleva ahora la condición `neoforge:mod_loaded` de `vellumli`, de modo que el mod arranca sin él y la receta simplemente no se carga.

### Changed

- Adaptaciones de API de 26.2 a 26.1.2 (tipos de entidad, `CriteriaTriggers`, pantalla/HUD en cliente, knockback del proyectil Swiftwolf, banderas del escudo decorado y contorno del overlay de transmutación).
- Sin probar en cliente; servidor dedicado probado con y sin Vellumli (0 errores, 1669 / 1668 recetas).
