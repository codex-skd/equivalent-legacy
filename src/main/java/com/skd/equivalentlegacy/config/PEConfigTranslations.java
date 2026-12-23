package com.skd.equivalentlegacy.config;

import com.skd.equivalentlegacy.ELCore;
import net.minecraft.util.Util;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

//TODO: Re-evaluate all these translations
public enum PEConfigTranslations implements IConfigTranslation {
	//Client Config
	CLIENT_PHILO_OVERLAY("client.philo_overlay", "Pulsating Overlay", "The Philosopher's Stone overlay softly pulsates."),

	CLIENT_TOOLTIPS("client.tooltips", "Tooltip Settings", "Settings for configuring Tooltips provided by EquivalentLegacy.", true),

	CLIENT_TOOLTIPS_EMC("client.tooltips.emc", "EMC Tooltips", "Show the EMC value as a tooltip on items and blocks."),
	CLIENT_TOOLTIPS_EMC_SHIFT("client.tooltips.emc.shift", "Shift EMC Tooltips",
			"Requires holding shift to display the EMC value as a tooltip on items and blocks. Note: this does nothing if EMC Tooltips are disabled."),
	CLIENT_TOOLTIPS_LEARNED_SHIFT("client.tooltips.learned.shift", "Shift Learned Tooltips",
			"Requires holding shift to display the learned/unlearned text as a tooltip on items and blocks. Note: this does nothing if EMC Tooltips are disabled."),
	CLIENT_TOOLTIPS_PEDESTAL("client.tooltips.pedestal", "DM Pedestal Tooltips", "Show Dark Matter Pedestal functions in item tooltips."),
	CLIENT_TOOLTIPS_STATS("client.tooltips.stats", "Stat Tooltips", "Show stats as tooltips for various EquivalentLegacy blocks."),
	CLIENT_TOOLTIPS_TAGS("client.tooltips.tags", "Tag Tooltips", "Show item tags in tooltips (useful for custom EMC registration)."),

	//Common Config
	COMMON_DEBUG_LOGGING("common.debug_logging", "Debug Logging", "Enable more verbose debug logging."),

	COMMON_CRAFTING("common.crafting", "Crafting Settings", "Settings for configuring crafting requirements of specific EquivalentLegacy recipes.", true),
	COMMON_CRAFTING_TOME("common.crafting.tome", "Craftable Tome", "Enable crafting the Tome of Knowledge."),
	COMMON_CRAFTING_FULL_KLEIN("common.crafting.full_klein", "Require Full Klein Stars",
			"Require full omega klein stars in the tome of knowledge and gem armor recipes. This is the same behavior that EE2 had."),

	//Server Config
	SERVER_COOLDOWN("server.cooldown", "Cooldown Settings",
			"Settings for configuring the Cooldown (in ticks) for various features in EquivalentLegacy. "
			+ "A cooldown of -1 will disable the functionality. A cooldown of 0 will allow the actions to happen every tick. "
			+ "Use caution as a very low value on features that run automatically could cause TPS issues.", true),

	SERVER_COOLDOWN_PEDESTAL("server.cooldown.pedestal", "Pedestal Cooldown Settings",
			"Cooldown settings for various items within Dark Matter Pedestals.", "Edit Pedestal Cooldowns"),
	SERVER_COOLDOWN_PEDESTAL_ARCHANGEL("server.cooldown.pedestal.archangel", "Archangel",
			"Delay between Archangel Smite shooting arrows while in the pedestal."),
	SERVER_COOLDOWN_PEDESTAL_BODY_STONE("server.cooldown.pedestal.body_stone", "Body Stone",
			"Delay between Body Stone healing 0.5 shanks while in the pedestal."),
	SERVER_COOLDOWN_PEDESTAL_EVERTIDE("server.cooldown.pedestal.evertide", "Evertide Amulet",
			"Delay between Evertide Amulet trying to start rain while in the pedestal."),
	SERVER_COOLDOWN_PEDESTAL_HARVEST("server.cooldown.pedestal.harvest", "Harvest",
			"Delay between Harvest Goddess trying to grow and harvest while in the pedestal."),
	SERVER_COOLDOWN_PEDESTAL_IGNITION("server.cooldown.pedestal.ignition", "Ignition",
			"Delay between Ignition Ring trying to light entities on fire while in the pedestal."),
	SERVER_COOLDOWN_PEDESTAL_LIFE_STONE("server.cooldown.pedestal.life_stone", "Life Stone",
			"Delay between Life Stone healing both food and hunger by 0.5 shank/heart while in the pedestal."),
	SERVER_COOLDOWN_PEDESTAL_REPAIR("server.cooldown.pedestal.repair", "Advanced Repair",
			"Delay between the Advanced Repair Talisman trying to repair player items while in the pedestal."),
	SERVER_COOLDOWN_PEDESTAL_BASIC_REPAIR("server.cooldown.pedestal.basic_repair", "Basic Repair",
			"Delay between the basic Repair Talisman trying to repair player items while in the pedestal."),
	SERVER_COOLDOWN_PEDESTAL_SWRG("server.cooldown.pedestal.swrg", "SWRG",
			"Delay between SWRG trying to smite mobs while in the pedestal."),
	SERVER_COOLDOWN_PEDESTAL_SOUL_STONE("server.cooldown.pedestal.soul_stone", "Soul Stone",
			"Delay between Soul Stone healing 0.5 hearts while in the pedestal."),
	SERVER_COOLDOWN_PEDESTAL_VOLCANITE("server.cooldown.pedestal.volcanite", "Volcanite Amulet",
			"Delay between Volcanite Amulet trying to stop rain while in the pedestal."),
	SERVER_COOLDOWN_PEDESTAL_ZERO("server.cooldown.pedestal.zero", "SWRG",
			"Delay between Zero Ring trying to extinguish entities and freezing ground while in the pedestal."),

	SERVER_COOLDOWN_PLAYER("server.cooldown.player", "Player Cooldown Settings", "Cooldown settings for various items when being used by a player.",
			"Edit Player Cooldowns"),
	SERVER_COOLDOWN_PLAYER_PROJECTILE("server.cooldown.player.projectile", "Projectile", "A cooldown for firing projectiles."),
	SERVER_COOLDOWN_PLAYER_GEM_CHESTPLATE("server.cooldown.player.gem_chestplate", "Gem Chestplate", "A cooldown for Gem Chestplate explosion."),
	SERVER_COOLDOWN_PLAYER_REPAIR("server.cooldown.player.repair", "Advanced Repair",
			"Delay between the Advanced Repair Talisman trying to repair player items while in a player's inventory."),
	SERVER_COOLDOWN_PLAYER_BASIC_REPAIR("server.cooldown.player.basic_repair", "Basic Repair",
			"Delay between the basic Repair Talisman trying to repair player items while in a player's inventory."),
	SERVER_COOLDOWN_PLAYER_HEAL("server.cooldown.player.heal", "Heal",
			"Delay between heal attempts while in a player's inventory. (Soul Stone, Life Stone, Gem Helmet)."),
	SERVER_COOLDOWN_PLAYER_FEED("server.cooldown.player.feed", "Feed",
			"Delay between feed attempts while in a player's inventory. (Body Stone, Life Stone, Gem Helmet)."),


	SERVER_DIFFICULTY("server.difficulty", "Difficulty Settings", "Settings for configuring Difficulty options provided by EquivalentLegacy.", true),
	SERVER_DIFFICULTY_OFFENSIVE_ABILITIES("server.difficulty.offensive_abilities", "Offensive Abilities",
			"Set to false to disable Gem Armor offensive abilities (helmet zap and chestplate explosion)."),
	SERVER_DIFFICULTY_KATAR_DEATH_AURA("server.difficulty.katar_death_aura", "Katar Death Aura", "Amount of damage the Katar's Extra Function deals."),

	SERVER_DIFFICULTY_COVALENCE_LOSS("server.difficulty.covalence_loss", "Covalence Loss",
			"Adjusting this ratio changes how much EMC is received when burning a item. For example setting this to 0.5 will return half of the EMC cost."),
	SERVER_DIFFICULTY_COVALENCE_LOSS_ROUNDING("server.difficulty.covalence_loss.rounding", "Covalence Loss Rounding",
			"How rounding occurs when Covalence Loss results in a burn value less than 1 EMC. If true the value will be rounded up to 1. "
			+ "If false the value will be rounded down to 0."),

	SERVER_EFFECTS("server.effects", "Effect Settings", "Settings for configuring Effect options provided by EquivalentLegacy.", true),
	SERVER_EFFECTS_TIME_PEDESTAL_BONUS("server.effects.time_pedestal.bonus", "Time Pedestal Bonus",
			"Maximum bonus ticks the Watch of Flowing Time can apply while in a pedestal (0-15). Per-pedestal speed is set with sneak + scroll. 0 = no bonus."),
	SERVER_EFFECTS_TIME_PEDESTAL_MOB_SLOWNESS("server.effects.time_pedestal.mob_slowness", "Time Pedestal Mob Slowness",
			"Factor the Watch of Flowing Time slows down mobs by while in the pedestal. Set to 1.0 for no slowdown."),
	SERVER_EFFECTS_INTERDICTION_MODE("server.effects.interdiction_mode", "Interdiction Mode",
			"If true the Interdiction Torch only affects hostile mobs and projectiles. If false it affects all non blacklisted living entities."),

	SERVER_ITEMS("server.items", "Item Settings", "Settings for configuring Item options provided by EquivalentLegacy.", true),
	SERVER_ITEMS_PICKAXE_AOE_VEIN_MINING("server.items.pickaxe_aoe_vein_mining", "Pickaxe AOE Vein Mining",
			"Instead of vein mining the ore you right click with your Dark/Red Matter Pick/Star it vein mines all ores in an AOE around you "
			+ "like it did in EquivalentLegacy before version 1.4.4."),
	SERVER_ITEMS_HARVEST_BAND_INDIRECT("server.items.harvest_band_indirect", "Harvest Band Indirect",
			"Allows the Harvest Goddess Band to passively grow things like tall grass, flowers, etc, on top of grass blocks and nylium. Also allows it to make moss spread."),
	SERVER_ITEMS_DISABLE_ALL_RADIUS_MINING("server.items.disable_all_radius_mining", "Disable All Radius Mining",
			"If set to true, disables all radius-based mining functionality (right click of tools)."),
	SERVER_ITEMS_TIME_WATCH("server.items.time_watch", "Watch of Flowing Time", "Enables the Watch of Flowing Time."),
	SERVER_ITEMS_OP_EVERTIDE("server.items.op_evertide", "Overpowered Evertide Amulet",
			"Allow the Evertide amulet to place water in dimensions that water evaporates. For example: The Nether."),

	SERVER_MISC("server.misc", "Misc Settings", "Settings for configuring misc options provided by EquivalentLegacy.", true),
	SERVER_MISC_UNSAFE_KEY_BINDS("server.misc.unsafe_key_binds", "Unsafe Key Binds",
			"False requires your hand be empty for Gem Armor Offensive Abilities to be readied or triggered."),
	SERVER_MISC_LOOKING_AT_DISPLAY("server.misc.looking_at_display", "Looking At Display",
			"Shows the EMC value of blocks when looking at them in Jade, TOP, or WTHIT."),

	SERVER_BALANCE("server.balance", "Balance Settings",
			"Settings for configuring the survival balance options provided by EquivalentLegacy. "
			+ "When disabled every balance option falls back to the legacy (pre-balance) behaviour.", true),

	SERVER_BALANCE_ENABLED("server.balance.enabled", "Enabled",
			"Master switch for the survival balance system. If false every balance option is ignored and the legacy behaviour is used."),
	SERVER_BALANCE_EFFECT_EMC_MULTIPLIER("server.balance.effect_emc_multiplier", "Effect EMC Multiplier",
			"Multiplies the EMC cost of every item effect covered by the balance system (repair, heal, feed, SWRG shield)."),
	SERVER_BALANCE_DIMENSION_BLACKLIST("server.balance.dimension_blacklist", "Dimension Blacklist",
			"Item abilities covered by the balance system do nothing in these dimensions. Example: minecraft:the_nether"),

	SERVER_BALANCE_REPAIR("server.balance.repair", "Repair Settings", "Settings for the Repair Talismans.", true),
	SERVER_BALANCE_REPAIR_ENABLED("server.balance.repair.enabled", "Enabled", "Enables the Repair Talismans repairing items."),
	SERVER_BALANCE_REPAIR_ADVANCED_CONSUMES_EMC("server.balance.repair.advanced_consumes_emc", "Advanced Talisman Consumes EMC",
			"If true the Advanced Repair Talisman charges a fixed 4 EMC per durability point. If false it repairs for free."),
	SERVER_BALANCE_REPAIR_INCLUDE_CURIOS("server.balance.repair.include_curios", "Include Curios",
			"Also repairs items equipped in Curios/regalia slots with either Repair Talisman."),
	SERVER_BALANCE_REPAIR_INCLUDE_ALCH_STORAGE("server.balance.repair.include_alch_storage", "Include Alchemical Storage",
			"Also repairs items stored inside alchemical bags and alchemical chests with either Repair Talisman."),

	SERVER_BALANCE_AUTO_SURVIVAL("server.balance.auto_survival", "Auto Survival Settings",
			"Settings for the automatic heal/feed effects (Body Stone, Soul Stone, Life Stone, Gem Helmet and Gem Chestplate).", true),
	SERVER_BALANCE_AUTO_SURVIVAL_ENABLED("server.balance.auto_survival.enabled", "Enabled",
			"Enables automatic healing and feeding from the auto survival items."),
	SERVER_BALANCE_AUTO_SURVIVAL_EMC_PER_HEAL("server.balance.auto_survival.emc_per_heal", "EMC Per Heal",
			"EMC charged for each automatic heal."),
	SERVER_BALANCE_AUTO_SURVIVAL_EMC_PER_FEED("server.balance.auto_survival.emc_per_feed", "EMC Per Feed",
			"EMC charged for each automatic feed."),
	SERVER_BALANCE_AUTO_SURVIVAL_HEAL_AMOUNT("server.balance.auto_survival.heal_amount", "Heal Amount",
			"Amount of health restored by each automatic heal."),
	SERVER_BALANCE_AUTO_SURVIVAL_FEED_AMOUNT("server.balance.auto_survival.feed_amount", "Feed Amount",
			"Amount of food restored by each automatic feed."),
	SERVER_BALANCE_AUTO_SURVIVAL_REQUIRE_CURIO("server.balance.auto_survival.require_curio", "Require Curio",
			"Auto survival items (and the Repair Talisman) only work when equipped in a Curios/regalia slot, "
			+ "not from the hotbar, offhand or inventory."),

	SERVER_BALANCE_GEM_ARMOR("server.balance.gem_armor", "Gem Armor Settings",
			"Settings for the Gem Armor special abilities.", true),
	SERVER_BALANCE_GEM_ARMOR_ENABLED("server.balance.gem_armor.enabled", "Enabled", "Enables the Gem Armor special abilities."),
	SERVER_BALANCE_GEM_ARMOR_NO_FALL("server.balance.gem_armor.no_fall", "No Fall Damage", "Gem Boots cancel fall damage."),
	SERVER_BALANCE_GEM_ARMOR_SPEED_BONUS("server.balance.gem_armor.speed_bonus", "Speed Bonus",
			"Movement speed bonus granted by the Gem Boots."),

	SERVER_BALANCE_FIRE_IMMUNITY("server.balance.fire_immunity", "Fire Immunity Settings",
			"Settings for fire immunity granted by EquivalentLegacy items and armor.", true),
	SERVER_BALANCE_FIRE_IMMUNITY_ENABLED("server.balance.fire_immunity.enabled", "Enabled",
			"Enables fire immunity granted by EquivalentLegacy items and armor."),

	SERVER_BALANCE_WALK_ON_FLUIDS("server.balance.walk_on_fluids", "Walk On Fluids Settings",
			"Settings for walking on fluids granted by EquivalentLegacy items and armor.", true),
	SERVER_BALANCE_WALK_ON_FLUIDS_ENABLED("server.balance.walk_on_fluids.enabled", "Enabled",
			"Enables walking on fluids granted by EquivalentLegacy items and armor."),

	SERVER_BALANCE_SWRG("server.balance.swrg", "SWRG Settings", "Settings for the Swiftwolf's Rending Gale.", true),
	SERVER_BALANCE_SWRG_ENABLED("server.balance.swrg.enabled", "Enabled", "Enables the Swiftwolf's Rending Gale abilities."),
	SERVER_BALANCE_SWRG_EMC_PER_TICK("server.balance.swrg.emc_per_tick", "EMC Per Tick",
			"EMC consumed per tick while the SWRG shield is active."),
	SERVER_BALANCE_SWRG_REPEL_RADIUS("server.balance.swrg.repel_radius", "Repel Radius",
			"Radius in blocks the SWRG shield repels entities."),

	SERVER_BALANCE_ARMOR("server.balance.armor", "Armor Settings",
			"Settings for Dark Matter, Red Matter and Gem Armor.", true),
	SERVER_BALANCE_ARMOR_REDUCTION_MULTIPLIER("server.balance.armor.reduction_multiplier", "Reduction Multiplier",
			"Scales the damage reduction granted by a full set of armor."),
	SERVER_BALANCE_ARMOR_ABSORB_MULTIPLIER("server.balance.armor.absorb_multiplier", "Absorb Multiplier",
			"Scales the maximum absorb per armor piece."),
	SERVER_BALANCE_ARMOR_DURABILITY_LOSS("server.balance.armor.durability_loss", "Durability Loss",
			"If true EquivalentLegacy armor takes durability damage."),

	SERVER_BALANCE_TOOLS("server.balance.tools", "Tool Settings", "Settings for EquivalentLegacy tools.", true),
	SERVER_BALANCE_TOOLS_INFINITE_DURABILITY("server.balance.tools.infinite_durability", "Infinite Durability",
			"EquivalentLegacy tools have infinite durability."),
	SERVER_BALANCE_TOOLS_VEIN_MINE_MAX_BLOCKS("server.balance.tools.vein_mine_max_blocks", "Vein Mine Max Blocks",
			"Maximum number of blocks vein mining may break at once."),
	SERVER_BALANCE_TOOLS_AOE_RADIUS_MULTIPLIER("server.balance.tools.aoe_radius_multiplier", "AOE Radius Multiplier",
			"Scales the radius/depth of dig, shear, till and strip AOE actions."),

	SERVER_BALANCE_COMBAT("server.balance.combat", "Combat Settings", "Settings for EquivalentLegacy combat.", true),
	SERVER_BALANCE_COMBAT_KATAR_ENABLED("server.balance.combat.katar_enabled", "Katar Death Aura Enabled",
			"Enables the Red Katar's death aura mode."),
	SERVER_BALANCE_COMBAT_ARMOR_PIERCING("server.balance.combat.armor_piercing", "Armor Piercing",
			"If false the extra armor-ignoring hit of swords, hammers, katars and morning stars deals normal damage instead."),
	SERVER_BALANCE_COMBAT_ATTACK_AOE("server.balance.combat.attack_aoe", "Attack AOE",
			"Enables AOE attacks for EquivalentLegacy weapons."),

	SERVER_BALANCE_EMC("server.balance.emc", "EMC Settings",
			"Settings for EMC generation and condenser costs.", true),
	SERVER_BALANCE_EMC_ENABLED("server.balance.emc.enabled", "Enabled",
			"Enables the EMC generation and condenser cost balance options."),
	SERVER_BALANCE_EMC_GENERATION_MULTIPLIER("server.balance.emc.generation_multiplier", "Generation Multiplier",
			"Scales the EMC generated by collectors and other generators."),
	SERVER_BALANCE_EMC_CONDENSER_COST_MULTIPLIER("server.balance.emc.condenser_cost_multiplier", "Condenser Cost Multiplier",
			"Scales the EMC cost of condenser operations."),

	SERVER_BALANCE_COLLECTORS("server.balance.collectors", "Collector Settings", "Settings for EMC collectors.", true),
	SERVER_BALANCE_COLLECTORS_SUN_ONLY("server.balance.collectors.sun_only", "Sun Only",
			"Collectors only generate EMC when they can see the sun."),

	SERVER_BALANCE_ENTROPY_SINKS("server.balance.entropy_sinks", "Entropy Sink Settings", "Settings for EMC entropy sinks.", true),
	SERVER_BALANCE_ENTROPY_SINKS_EFFICIENCY_FLOOR("server.balance.entropy_sinks.efficiency_floor", "Efficiency Floor",
			"Minimum efficiency of an entropy sink. 0 disables the floor (legacy behaviour)."),

	SERVER_BALANCE_STELLAR_CONDENSER("server.balance.stellar_condenser", "Stellar Condenser Settings",
			"Settings for the Stellar Condenser.", true),
	SERVER_BALANCE_STELLAR_CONDENSER_SOFT_CAP_PER_MINUTE("server.balance.stellar_condenser.soft_cap_per_minute",
			"Soft Cap Per Minute", "Maximum EMC the Stellar Condenser may produce per minute."),

	SERVER_BALANCE_MATTER_FURNACES("server.balance.matter_furnaces", "Matter Furnace Settings",
			"Settings for the Dark Matter and Red Matter furnaces.", true),
	SERVER_BALANCE_MATTER_FURNACES_DM_DOUBLE_ORE_CHANCE("server.balance.matter_furnaces.dm_double_ore_chance",
			"DM Double Ore Chance", "Chance for the Dark Matter Furnace to double ore output."),
	SERVER_BALANCE_MATTER_FURNACES_RM_DOUBLE_ORE_CHANCE("server.balance.matter_furnaces.rm_double_ore_chance",
			"RM Double Ore Chance", "Chance for the Red Matter Furnace to double ore output."),

	SERVER_BALANCE_MERCURIAL_EYE("server.balance.mercurial_eye", "Mercurial Eye Settings", "Settings for the Mercurial Eye.", true),
	SERVER_BALANCE_MERCURIAL_EYE_MAX_AREA("server.balance.mercurial_eye.max_area", "Max Area",
			"Maximum area the Mercurial Eye may place. 0 means unlimited."),

	SERVER_BALANCE_CATALYSTS("server.balance.catalysts", "Catalyst Settings", "Settings for Nova Catalysts.", true),
	SERVER_BALANCE_CATALYSTS_EMC_PER_BLOCK("server.balance.catalysts.emc_per_block", "EMC Per Block",
			"EMC value assumed per block destroyed by a Nova Catalyst."),

	SERVER_BALANCE_LENS("server.balance.lens", "Explosive Lens Settings", "Settings for the Explosive Lens.", true),
	SERVER_BALANCE_LENS_MAX_RADIUS("server.balance.lens.max_radius", "Max Radius", "Maximum radius of the Explosive Lens."),

	SERVER_BALANCE_PHILOSOPHERS_STONE("server.balance.philosophers_stone", "Philosopher's Stone Settings",
			"Settings for the Philosopher's Stone.", true),
	SERVER_BALANCE_PHILOSOPHERS_STONE_WORLD_TRANSMUTE("server.balance.philosophers_stone.world_transmute", "World Transmute",
			"Enables the Philosopher's Stone world transmutation."),
	SERVER_BALANCE_PHILOSOPHERS_STONE_MOB_RANDOMIZER("server.balance.philosophers_stone.mob_randomizer", "Mob Randomizer",
			"Enables the Philosopher's Stone mob randomizer."),

	SERVER_BALANCE_TIME_WATCH("server.balance.time_watch", "Watch of Flowing Time Settings",
			"Settings for the Watch of Flowing Time.", true),
	SERVER_BALANCE_TIME_WATCH_INVENTORY_BONUS("server.balance.time_watch.inventory_bonus", "Inventory Bonus",
			"Bonus ticks the Watch of Flowing Time can apply while in a player's inventory."),

	//EMC Mapping
	MAPPING_DUMP_TO_FILE("mapping.dump_to_file", "Dump Everything To File",
			"Want to take a look at the internals of EMC Calculation? Enable this to write all the conversions and setValue-Commands to config/EquivalentLegacy/mapping_dump.json"),
	MAPPING_PREGENERATED("mapping.pregenerated", "Pregenerate EMC",
			"When the next EMC mapping occurs write the results to config/EquivalentLegacy/pregenerated_emc.json and only ever run the mapping again when that file "
			+ "does not exist, this setting is set to false, or an error occurred parsing that file."),
	MAPPING_LOG_EXPLOITS("mapping.log_exploits", "Log Known EMC Exploits",
			"Logs known EMC Exploits. This can not and will not find all possible exploits. This will only find exploits that result in fixed/custom emc values "
			+ "that the algorithm did not overwrite. Exploits that derive from conversions that are unknown to EquivalentLegacy will not be found."),

	MAPPING_MAPPERS("mapping.mapper", "EMC Mappers", "Used to configure settings for the various EMC Mappers.", true),

	MAPPING_BREWING_MAPPER("mapping.mapper.brewing", "Brewing Mapper", "Add Conversions for Brewing Recipes.", true),
	MAPPING_OXIDATION_MAPPER("mapping.mapper.oxidation", "Oxidization Mapper", "Add Conversions for all oxidizable blocks.", true),
	MAPPING_TAG_MAPPER("mapping.mapper.tag", "Tag Mapper",
			"Adds back and forth conversions of objects and their Tag variant. (EMC values assigned to tags will not behave properly if this mapper is disabled)",
			"Edit Tags"),
	MAPPING_WAXABLE_MAPPER("mapping.mapper.waxable", "Waxable Mapper", "Add Conversions for all waxable blocks", true),

	MAPPING_CUSTOM_CONVERSION_MAPPER("mapping.mapper.custom.conversion", "Custom Conversion Mapper",
			"Loads json files within datapacks (data/<domain>/pe_custom_conversions/*.json) to add values and conversions.", "Edit Custom Conversions"),
	MAPPING_CUSTOM_EMC_MAPPER("mapping.mapper.custom.emc", "Custom EMC Mapper", "Uses the `custom_emc.json` File to add EMC values.", "Edit Custom EMC"),

	MAPPING_CRT_CONVERSION_MAPPER("mapping.mapper.crt.conversion", "CrT Conversion EMC Mapper",
			"Allows adding custom conversions through CraftTweaker. This behaves similarly to if someone used a custom conversion file instead.",
			"Edit CrT Conversion"),
	MAPPING_CRT_EMC_MAPPER("mapping.mapper.crt.emc", "CrT Custom EMC Mapper",
			"Allows setting EMC values through CraftTweaker. This behaves similarly to if someone used the custom emc file instead.", "Edit CrT Custom EMC"),

	MAPPING_BLACKLIST_ORE_MAPPER("mapping.mapper.blacklist.ore", "Ore Blacklist Mapper", "Set EMC=0 for everything in the c:ores tag.",
			"Edit Ore Blacklist"),
	MAPPING_BLACKLIST_RAW_ORE_MAPPER("mapping.mapper.blacklist.raw_ore", "Raw Ore Blacklist Mapper",
			"Set EMC=0 for everything in the c:raw_materials tag.", "Edit Raw Ores Blacklist"),

	MAPPING_CRAFTING_MAPPER("mapping.mapper.crafting", "Crafting Mapper",
			"Add Conversions for Crafting Recipes gathered from net.minecraft.world.item.crafting.RecipeManager", true),
	MAPPING_CRAFTING_MAPPER_VANILLA("mapping.mapper.crafting.vanilla", "Vanilla Recipe Types", "Maps the different vanilla recipe types.", true),
	MAPPING_CRAFTING_MAPPER_SMITHING("mapping.mapper.crafting.smithing", "Smithing", "Maps smithing recipes.", true),
	MAPPING_CRAFTING_MAPPER_FALLBACK("mapping.mapper.crafting.fallback", "Fallback",
			"Fallback for default handling of recipes that extend ICraftingRecipe, AbstractCookingRecipe, SingleItemRecipe, or SmithingRecipe. "
			+ "This will catch modded extensions of the vanilla recipe classes, and if the VanillaRecipeTypes mapper is disabled, "
			+ "this mapper will still catch the vanilla recipes.", true),

	MAPPING_CRAFTING_MAPPER_MARK_HANDLED("mapping.mapper.crafting.mark_handled", "Mark Special Recipes Handled",
			"This mapper does not actually map anything, but instead just marks recipe classes as having been handled, if we either expose a processor for them, "
			+ "or they are self referencing (for example map cloning recipes).", "Edit Special Recipes"),
	MAPPING_CRAFTING_MAPPER_SHULKER_RECOLORING("mapping.mapper.crafting.shulker_recoloring", "Shulker Recoloring Mapper",
			"Propagates shulker box values to colored variants.", "Edit Shulker Recoloring"),
	MAPPING_CRAFTING_MAPPER_TIPPED_ARROW("mapping.mapper.crafting.tipped_arrow", "Tipped Arrow Mapper",
			"Add conversions for all lingering potions to arrow recipes.", "Edit Tipped Arrows"),
	MAPPING_CRAFTING_MAPPER_DECORATED_POT("mapping.mapper.crafting.decorated_pot", "Decorated Pot Mapper",
			"Adds conversions for all the different decorated pot combinations.", "Edit Decorated Pots"),
	MAPPING_CRAFTING_MAPPER_SUSPICIOUS_STEW("mapping.mapper.crafting.suspicious_stew", "Suspicious Stew Mapper",
			"Adds conversions for all the different types of suspicious stews.", "Edit Suspicious Stew"),

	MAPPING_MAPPER_ENABLED("mapping.mapper.enabled", "Enabled", "Determines whether this EMC Mapper is enabled."),
	MAPPING_RECIPE_TYPE_MAPPER_ENABLED("mapping.mapper.recipe_type.enabled", "Enabled", "Determines whether this Recipe Type Mapper is enabled."),

	//Data Component Processors
	MAPPING_PROCESSORS("mapping.processors", "Data Component Processors", "Used to configure settings for the various Data Component Processors.",
			"Edit Processors"),

	DCP_ARMOR_TRIM("processing.data_component_processor.armor_trim", "Armor Trim Processor", "Calculates EMC value of trimmed armor.", true),
	DCP_BANNERS("processing.data_component_processor.banner", "Banner Processor", "Calculates EMC value of patterned banners.", true),
	DCP_BUNDLE("processing.data_component_processor.bundle", "Bundle Processor", "Calculates EMC value of items stored in bundles.", true),
	DCP_CONTAINER("processing.data_component_processor.container", "Container Processor", "Calculates EMC value of items stored in vanilla's container component. For example shulker boxes.", true),
	DCP_DAMAGE("processing.data_component_processor.damage", "Damage Processor", "Reduces the EMC value the more damaged an item is.", true),
	DCP_DECORATED_POT("processing.data_component_processor.decorated_pot", "Decorated Pot Processor",
			"Takes the different sherds into account for each decorated pot.", "Edit Pot Processor"),
	DCP_DECORATED_SHIELD("processing.data_component_processor.decorated_shield", "Decorated Shield Processor", "Calculates EMC value of decorated shield.",
			"Edit Shield Processor"),
	DCP_ENCHANTMENT("processing.data_component_processor.enchantment", "Enchantment Processor",
			"Increases the EMC value to take into account any enchantments on an item.", true),
	DCP_ENCHANTMENT_EMC_BONUS("processing.data_component_processor.enchantment.emc_bonus", "Enchantment EMC Bonus",
			"The amount (scaled by rarity) to increase EMC value by for enchantments."),

	DCP_FIREWORK("processing.data_component_processor.firework", "Firework Processor", "Calculates EMC value of fireworks.", true),
	DCP_FIREWORK_STAR("processing.data_component_processor.firework_star", "Firework Star Processor",
			"Calculates the EMC value of Firework Stars, based on what was required to craft them.", "Edit Star Processor"),
	DCP_MAP_EXTENSION("processing.data_component_processor.map_extension", "Map Extension Processor",
			"Increases the EMC value of maps that have had their range extended.", "Edit Map Ext. Processor"),
	DCP_MERCURIAL_EYE("processing.data_component_processor.mercurial_eye", "Mercurial Eye Processor",
			"Factors in the EMC value of Klein Stars stored in Mercurial eyes.", "Edit Eye Processor"),
	DCP_STORED_EMC("processing.data_component_processor.stored_emc", "Stored EMC Processor",
			"Increases the EMC value of the item to take into account any EMC the item has stored.", true),
	DCP_WRITABLE_BOOK("processing.data_component_processor.writable_book", "Writable Book Processor",
			"Allows persisting the contents of writable books. Does not change the EMC value.", "Edit Writable Books"),
	DCP_WRITTEN_BOOK("processing.data_component_processor.written_book", "Written Book Processor",
			"Allows persisting the contents of written books. Does not change the EMC value.", true),

	DCP_ENABLED("processing.enabled", "Enabled", "Determines whether this Data Component Processor is enabled and can adjust the EMC value of items."),
	DCP_PERSISTENT("processing.persistent", "Persistent",
			"Determines whether this Data Component Processor can affect the persistent data that gets saved to knowledge/copied in a condenser."),

	;

	private final String key;
	private final String title;
	private final String tooltip;
	@Nullable
	private final String button;

	PEConfigTranslations(String path, String title, String tooltip) {
		this(path, title, tooltip, false);
	}

	PEConfigTranslations(String path, String title, String tooltip, boolean isSection) {
		this(path, title, tooltip, IConfigTranslation.getSectionTitle(title, isSection));
	}

	PEConfigTranslations(String path, String title, String tooltip, @Nullable String button) {
		this.key = Util.makeDescriptionId("configuration", ELCore.rl(path));
		this.title = title;
		this.tooltip = tooltip;
		this.button = button;
	}

	@NotNull
	@Override
	public String getTranslationKey() {
		return key;
	}

	@Override
	public String title() {
		return title;
	}

	@Override
	public String tooltip() {
		return tooltip;
	}

	@Nullable
	@Override
	public String button() {
		return button;
	}
}