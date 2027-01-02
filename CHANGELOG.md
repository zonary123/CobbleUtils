# Changelog

## [1.3.16] - 2027-01-02

### Added

- **Faster Permission Checks & Temporary Permission Support**: Added cached permission lookups and support for reading permission expiration times and extra metadata across compatible mods (such as UltraBoosters).

### Fixed

- **More Accurate LuckPerms Permission Handling**: Negated permissions (including inherited denials), server context filters, and case-insensitive prefix matching are now respected properly.
- **Smoother Server Performance**: Prevented permission lookups from stalling the main server thread.
- **Multi-Platform Mod Info Banner**: Updated startup mod banner detection to work reliably on both Fabric and NeoForge and properly format full website/support links.

## [1.3.15] - 2026-12-23

### Added

- **Custom Menu Compatibility Across Mods**: Companion mods and custom user interface systems (such as custom phones, panels, or native client screens) can now replace CobbleUtils' default chest menus for selecting Pokémon from your party or PC, confirming actions, previewing loot and reward pools, and claiming pending rewards from storage.
- **Full Backwards Compatibility**: If no custom interface mod is installed, all menus continue to work exactly as before with no configuration changes required.

## [1.3.14] - 2026-12-22

### Added

- **Translatable & Human-Friendly Condition Requirements Across All Mods**:
  - Added a centralized `conditionMessages` map and formatting settings in the CobbleUtils language file (`lang/*.json`) covering all 35+ built-in conditions (permissions, worlds, biomes, zones, structures, nearby blocks, items, potion effects, health, hunger, XP levels, weather, in-game clock, schedules, and Cobblemon party/level filters).
  - Item, block, potion effect, biome, world, and Pokémon requirements now automatically display clean, player-friendly translated names instead of raw internal registry IDs.
  - Added an optional `customReason` text field to every condition (editable directly in-game by pressing **Q (Drop)** or **Middle-Click** in the Condition Editor menu, or in JSON) so server owners can write custom player-facing descriptions for advanced permissions or MoLang rules.
  - Exposed reusable condition formatting and requirement tree helpers in `ConditionApi` so any compatible mod (such as UltraQuests) can register its own condition translations and display unified ✔/✘ requirement lists.

### Fixed

- **Console Log Prefix Formatting**: Simplified prefixed console message handling to avoid formatting edge cases across dependent mods.

## [1.3.13] - 2026-12-03

### Changed

- **TM Machine Hook Moved to CobblemonPatches**: Moved the TM Machine crafting detection hook out of CobbleUtils and into **CobblemonPatches** so CobbleUtils no longer modifies Cobblemon internals directly and server owners can toggle the patch in `cobblemonpatches.json`.

## [1.3.12] - 2026-12-03

### Added

- **New Quest & Reward Events**:
  - Added support for tracking new player activities across compatible mods: repairing or renaming gear on an anvil, cheating death with a Totem of Undying, curing zombie villagers, hitting target blocks with projectiles, and activating beacon pyramids.
- **Custom Technical Machine (TM) Unlock Requirements**:
  - Server owners and datapack creators can now lock Cobblemon TMs behind gameplay conditions (biomes, weather, time of day, items, Pokémon party, levels, structures, and combined rules) or permissions (LuckPerms / operator levels).
  - Supports both live rank-based access (TMs unlock/lock automatically as a player's rank changes) and permanent unlocks, with full support for unmodified vanilla Cobblemon clients.
  - Added a ready-to-use datapack guide (`TM_OBTAIN_METHODS.md`) with examples.

### Changed

- **Cobblemon 1.8.4 Compatibility**:
  - Updated compatibility for Cobblemon `1.8.4` (Minecraft `1.21.1`).

### Fixed

- **TM Machine Crafting Detection**: Fixed an issue where crafting TMs at a TM Machine was not detected on live servers.
- **Fast Crop & Block Harvesting**: Fixed a timing issue when breaking multiple crops or blocks in quick succession that caused some breaks not to register.
- **Locked TM Visibility**: Fixed an issue where restricted TMs could appear unlocked by default for players who had not met the requirements yet.
- **TM Override Guide**: Clarified where custom TM overrides must be placed in datapacks and noted that **CobblemonPatches** is required for full TM unlock enforcement on Cobblemon `1.8.x`.

## [1.3.11] - 2026-11-15

### Fixed

- **Resource & Documentation Extraction Classpath Isolation**:
  - Fixed classpath resource collision and shadowing on Fabric/Architectury where calling `UtilsFile.extractWiki` or `UtilsFile.getResourceAsStream` could extract the base `CobbleUtils` documentation or resources instead of the caller mod's own assets.
  - Implemented container-aware resource discovery via `FabricLoader` and code source path resolution, guaranteeing each mod extracts its own documentation cleanly.

## [1.3.10] - 2026-11-05

### Fixed

- **Global Broadcast and Server Announcement Stability**:
  - Fixed an error that could occur when sending global broadcasts or shop rotation alerts that do not target a specific player.
- **Message System Resiliency & Local-First Delivery**:
  - Messages sent to players connected to the local server are now delivered directly and immediately, eliminating unnecessary network latency.
  - Added an automatic fallback to local delivery whenever Redis is offline or disconnected, ensuring messages and announcements are never lost.
- **Prefix Formatting Safety**:
  - Added safe handling for messages configured without a prefix, avoiding formatting errors.

## [1.3.9] - 2026-10-25

### Fixed

- **Database Stability on Server Shutdown**:
  - Protected shared SQL database connections from being closed too early by other mods when stopping the server. All dependent mods can now safely finish saving their data without connection errors.

## [1.3.8] - 2026-10-18

### Added

- **Automatic In-Mod Wiki & Resource Extraction**:
  - Added built-in tools for mods to easily export documentation (`WIKI.md`) and bundled resources directly from their `.jar` files into the server configuration folder. Server administrators and players can now access up-to-date guides locally without needing external links.
- **Support for Namespaced Economy Currencies**:
  - Added full support for custom economy currencies with namespaces (e.g., `money:'mania:dollars':20` or `money:mania:dollars:20`). You can now safely wrap currencies in quotes so that complex modded currencies (like Impactor currencies) work seamlessly in reward pools.
- **Enhanced Economy Management**:
  - Added automatic detection and registration of active and supported server economies, making reward payouts cleaner and more reliable across all economy plugins.

### Changed

- **Evolution Rarity Calculation & Spawn Rates**:
  - Improved how Pokémon rarity percentages and spawn chances are calculated. Evolved forms now properly consider their base evolutionary family when calculating appearance rates, ensuring fairer and more consistent calculations across different worlds.
- **Flexible Reward Configuration**:
  - Reward configurations now support both `"item"` and `"reward"` keys in `.json` files interchangeably, making configuration files more intuitive and forgiving.
- **Dependency Updates**:
  - Updated Cobblemon compatibility to version `1.8.2`.

### Fixed

- **Blacklist Filter Fallback**:
  - Pokémon with unclassified or unknown rarity now properly fall back to common rarity during blacklist checks, preventing them from unintentionally bypassing spawn and reward restrictions.
- **Clear Console Warnings for Invalid Rewards**:
  - If a reward has a typo or unknown currency in the configuration, the server console will now display a clean visual guide highlighting the exact mistake, along with copy-pasteable examples of how to write each type of reward correctly instead of crashing with a confusing error.

## [1.3.7] - 2026-10-12

### Changed

- **License**: Changed project license from GPL-3.0 to CC-BY-NC-4.0 (Non-Commercial).

## [1.3.6] - 2026-10-10

### Fixed

- **Impactor Currency Resolution & Fallback Protection**:
  - Fixed an issue where custom or secondary currencies (such as crystals) could fail to resolve properly and silently fall back to the primary currency (dollars).
  - Improved currency key lookups to handle case variations, namespaces (`impactor:currency`), and registry identifiers reliably.
  - Added strict validation so transactions will safely halt with clear console error details if a configured currency does not exist, preventing unintended deductions from players' primary balances.
- **Economy Configuration Compatibility**:
  - Enhanced `EconomyUse` model deserialization so both lowercase (`economyId`) and capitalized (`EconomyId`) configuration fields are correctly loaded without resetting or falling back to default economies.

## [1.3.5] - 2026-10-04

### Added

- **Reusable In-Game Editor Menus**:
  - Added visual in-game editor menus for Pokémon filters, blacklists, weighted spawn/reward chances, formula calculators, and schedules.
  - Allows server administrators and developers across dependent mods (such as UltraQuests, UltraHunt, etc.) to easily configure and test Pokémon restrictions, rotation timers, and probability distributions directly through intuitive menus without needing to manually edit complex config files.

## [1.3.4] - 2026-10-02

### Fixed

- **Reward Animation Entity Persistence**:
  - Prevented animation entities (`CustomBlockDisplayEntity`, `CustomItemDisplayEntity`, `CustomArmorStandEntity`) used in reward animations (e.g., gift boxes, magic sprouts) from saving into world chunk files, ensuring no orphaned or lingering entities remain if the server shuts down or crashes unexpectedly.

## [1.3.3] - 2026-09-25

### Added

- **Generic Entity Shearing Event**:
  - Full support for shearing Cobblemon Pokémon (such as Wooloo, Dubwool, Slowpoke tail, etc.) alongside vanilla sheep.
  - New shearing validation system allowing other mods (UltraQuests, UltraJobs) to filter by entity type, shears tool, and dropped items.

### Fixed

- **Campfire Pot Shift-Click Detection**:
  - Fixed an issue where taking cooked items out of the Campfire Pot using Shift + Click (quick move) failed to trigger quest progress and events.

## [1.3.2] - 2026-09-22

### Added

- **Zone Shape Getters & Data Integration**:
  - Added full Lombok `@Data` and `@EqualsAndHashCode` annotations across all zone shape models (`PolygonShape`, `CuboidShape`, etc.), cleanly exposing public getters and setters for points, bounds (`min`, `max`), and vertical limits (`minY`, `maxY`) without needing reflection.
- **Button Click Sound Integration**:
  - `ItemModel` can now trigger configured sound effects automatically upon clicking menu buttons.
- **Resilient MongoDB Operations**:
  - Added safe MongoDB access methods (`initSafely`, `getDatabaseSafe`, `getCollectionSafe`, `isAvailable`) that handle offline or disconnected database states gracefully without crashing the server.

## [1.3.1] - 2026-09-06

### Added

- **TM Craft Event & Validator**: Added `CobbleUtilsEvents.TM_CRAFT_EVENT`, `EventTMCraft`, and `TMCraftValidator` for filtering and validating TM crafting events, moves, and TM items across dependent mods (such as UltraJobs, UltraQuests).

### Changed

- **Cobblemon 1.8.0 Compatibility**: Updated compatibility and dependencies to support Cobblemon 1.8.0 (Minecraft 1.21.1).
- **SpawnRates Calculation**: Adapted `SpawnRates` calculation to Cobblemon 1.8.0 spawn system changes (`worldBuckets` configuration map).
- **Single Mod Update Requirement**: Only **CobbleUtils** needs to be updated on servers/clients to ensure full Cobblemon 1.8.0 compatibility across all dependent ecosystem mods. If any other mod experiences issues after updating CobbleUtils, please report it.

## [1.3.0] - 2026-09-04

### Added

- **Strict Database Startup Guard**: The server will now safely abort startup by throwing an explicit exception if it cannot establish a connection to the configured database (MongoDB, MySQL, SQLite, MariaDB, H2). This protects player data from desync or corruption when the database is offline or unreachable.
- **Admin Pokémon Info Command**: Added the `/cobbleutils pokemoninfo <slot>` command for admins to easily inspect Showdown ID, aspects, and persistent data of a party Pokémon.

### Improved

- **Database Connection Health Checks**: Added immediate connectivity validation on server startup with clear error feedback if credentials or database hosts are invalid.

## [1.2.9] - 2026-08-24

### Added

- **New Custom Pokémon Properties**:
  - `ivs`: Configure Pokémon IVs quickly using comma-separated values (e.g. `ivs=31,31,31,31,31,31` in standard HP,
    Attack, Defence, Sp. Atk, Sp. Def, Speed order) or keyword shortcuts like `perfect`, `zero`, or `random`.
  - `evs`: Set or reset effort values (EVs) directly in commands, gachas, and rewards (e.g. `evs=0,252,0,0,4,252`,
    `evs=reset`, or `evs=max`).
  - `random`: Generate random Pokémon filtered by category (e.g. `random=legendary`, `random=starter`,
    `random=mythical`, `random=ultrabeast`, `random=paradox`, `random=baby`, `random=fossil`) or by generation (
    `random=gen1` to `random=gen9`).

### Fixed

- **MiniMessage & MiniPlaceholders Expansion Registration**: Fixed `NoSuchMethodError` when registering MiniPlaceholders expansions on runtime environments with differing API builds by safely isolating metadata setup (`author` and `version`).
- **MongoDB Connection Pool & Idle Socket Handling**: Configured explicit `maxConnectionIdleTime` (60s),
  `maxConnectionLifeTime` (30m), socket timeouts (10s connect / 30s read), and automatic `retryWrites` in
  `MongoDBManager` to eliminate `MongoSocketReadException: Prematurely reached end of stream` errors caused by
  intermediate firewalls, NAT, or server-side idle connection drops.

## [1.2.8] - 2026-08-24

### Improved

- **CobbleDollars Economy Integration**: Improved stability, reliability, and precision when handling player balances,
  deposits, and withdrawals with CobbleDollars.

### Fixed

- **Economy Startup Logs**: Fixed unnecessary error warnings appearing in the server console when optional economy mods
  are not installed.
- **Transaction Safety**: Added extra safety checks to prevent unexpected errors when transferring money or checking
  balances if players are offline.

## [1.2.7] - 2026-08-21

### Added

- **Unified Placeholders Engine**: Added universal placeholder API (`PlaceholderApi`, `PlaceholdersUtils`,
  `CobblePlaceholderContext`, `PlaceholderValueConverter`) with equitable, bidirectional support for **MiniPlaceholders
  ** (Adventure / MiniMessage) and **PlaceholderAPI** (PB4 / Minecraft Text), along with an internal in-memory fallback
  replacement engine.
- **Mutual Context Object**: Added `CobblePlaceholderContext` encapsulating players, audiences, relational targets,
  objects (`Pokemon`, `ItemStack`, etc.), servers, and typed argument helpers (`getArgInt`, `getArgBool`, `targetAs`).
- **Defensive Error Handling**: Fully protected all placeholder evaluations and class lookups with isolated `try-catch`
  blocks and dedicated logging to guarantee that runtime or third-party placeholder errors never crash the server.
- **Unit Test Coverage**: Added comprehensive JUnit test suites for placeholder context, safe object casting,
  cross-engine parsing, and unregistration.

## [1.2.6] - 2026-08-17

### Fixed

- Standardized robust `try-catch` exception handling catching `Throwable` across all Mixin injection handlers to prevent
  unhandled mixin errors from crashing the server tick loop.
- Replaced raw `e.printStackTrace()` calls across all mixins and `EventChannel` with structured
  `CobbleUtils.LOGGER_RAW.error(...)` logs tagged with class and method names for clear bug reporting.

## [1.2.5] - 2026-08-13

### Fixed

- Fixed `ClassCastException` and item drop cancellation in `SweetBerriesMixin`.
- Added exception isolation to `EventChannel.emit` so failing event listeners cannot break game logic or other
  listeners.

## [1.2.4] - 2026-07-23

### Added

- Added `apiJar` task to build a lightweight API jar (includes only api, models, utils, and adapter packages).
- Added `ConditionApi` (`register`, `check`, `getDefaultConditions`, `getRegisteredTypes`) to handle custom conditions.
- Included existing APIs in the lightweight jar: `PermissionApi`, `RewardsApi`, `EconomyApi`, `BlocksAPI`, `PartyAPI`,
  and `GuildAPI`.
- Added external placeholder registration in `PokemonUtils` (`registerPlaceholder`, `unregisterPlaceholder`) for
  external mods.

## [1.2.3] - 2026-07-22

### Optimizations

- Optimized Pokémon blacklist property matching to reduce server load.

## [1.2.2] - 2026-07-22

### Added

- Added `cumulativeLootTable` boolean option to `AdvancedItemChance` (defaults to `true`). When set to `false`, the loot
  table evaluation stops at the first permission match (top-to-bottom priority), rather than merging all lists.
- Implemented cross-server teleportation command (`TeleportCommand`) and Redis-based location/teleportation
  synchronizer (`RedisTeleportHandler`).
- Added automatic world synchronization across server instances using Redis messaging.
