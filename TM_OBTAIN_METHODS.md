# 💿 CobbleUtils — Technical Machine (TM) Obtain Methods Reference

Cobblemon uses Technical Machines (TMs) defined in datapacks under `data/<namespace>/tms/<movename>.json`. Each TM defines an `obtainMethods` array that controls **how, when, and where** a player can craft, unlock, or view the TM in the TM Machine.

CobbleUtils provides two custom obtain methods:
1. **`cobbleutils:permission`** — Simple permission/OP-level gating.
2. **`cobbleutils:condition`** (or **`cobbleutils:conditions`**) — Advanced gating powered by the entire CobbleUtils `Condition` framework (Biomes, Pokémon party, weather, items, time, and boolean logic).

---

## 📑 Table of Contents
1. [Core Datapack Schema](#-core-datapack-schema)
2. [Passive vs. Non-Passive Behavior](#-passive-vs-non-passive-behavior)
3. [Condition Catalog by Category](#-condition-catalog-by-category)
   - [Cobblemon & Party Conditions](#1-cobblemon--party-conditions)
   - [World & Environment Conditions](#2-world--environment-conditions)
   - [Player State & Inventory Conditions](#3-player-state--inventory-conditions)
   - [Time & Calendar Conditions](#4-time--calendar-conditions)
   - [Composite Logic & Probability](#5-composite-logic--probability)
4. [Full Production Examples](#-full-production-examples)

---

## 📐 Core Datapack Schema

> [!IMPORTANT]
> **Overriding existing Cobblemon TMs:** Always place overrides under the `cobblemon` namespace:
> `data/cobblemon/tms/<movename>.json` (e.g. `data/cobblemon/tms/seedbomb.json`).
> Using a custom namespace (e.g. `data/myserver/tms/seedbomb.json`) creates a **duplicate** TM entry alongside `cobblemon:seedbomb` instead of replacing it.
>
> **Cobblemon 1.8.x Requirement:** Cobblemon 1.8.x does not natively enforce `obtainMethods` during Pokemon evolution/catch/Data Monitor unlocks or dynamic passive TM syncs. Install **CobblemonPatches** alongside **CobbleUtils** to enforce `obtainMethods` on the server.

Place your TM JSON file inside:
`data/cobblemon/tms/<movename>.json` (when modifying a built-in Cobblemon TM) or `data/<namespace>/tms/<movename>.json` (only for brand-new custom TMs).

```json
{
  "moveName": "thunderbolt",
  "type": "electric",
  "recipe": [
    { "item": "minecraft:iron_ingot", "count": 5 },
    { "item": "cobblemon:thunder_stone", "count": 1 }
  ],
  "obtainMethods": [
    {
      "variant": "cobbleutils:condition",
      "passive": true,
      "conditions": [
        {
          "type": "PERMISSION",
          "permission": "cobbleutils.tm.thunderbolt"
        }
      ]
    }
  ]
}
```

### General Configuration Keys

| Field | Type | Required | Description |
|---|---|---|---|
| `variant` | `String` | Yes | Must be `"cobbleutils:condition"`, `"cobbleutils:conditions"`, or `"cobbleutils:permission"`. |
| `passive` | `Boolean` | No (Default: `false`) | Determines if the unlock is dynamic real-time or persistent. |
| `conditions` | `Array` / `Object` | Yes | A list of condition objects (or a single condition object) to evaluate. |

---

## ⚙️ Passive vs. Non-Passive Behavior

* **`"passive": true` (Dynamic Real-Time Unlock)**:
  - Evaluated on-the-fly when the player opens the TM Machine.
  - If all conditions are met, the TM is immediately visible and craftable.
  - If conditions are no longer met (e.g., player leaves the biome or unsets a permission), the TM immediately locks.
  - Does not pollute player persistent data files.
* **`"passive": false` (Persistent / Stored Unlock)**:
  - Requires the player to unlock the TM permanently via `/tm unlock`, a quest reward, or a shop script.
  - The condition check acts as an eligibility gate before adding to `learnedTMs`.

---

## 📚 Condition Catalog by Category

Every condition in the `conditions` array requires `"type": "<TYPE_NAME>"`.

---

### 1. Cobblemon & Party Conditions

#### `HAS_POKEMON_PARTY`
Checks if the player has at least one Pokémon matching the specified filter in their party.
```json
{
  "type": "HAS_POKEMON_PARTY",
  "filter": {
    "pokemons": ["charizard", "arcanine"],
    "types": ["fire"],
    "aspects": ["shiny"],
    "labels": ["legendary"],
    "properties": ["gender=female", "nature=adamant"],
    "allowEvolutions": true,
    "onlyImplemented": true
  }
}
```

#### `HAS_POKEMON_PARTY_AMOUNT`
Checks if the player has a specific amount of Pokémon matching the filter.
```json
{
  "type": "HAS_POKEMON_PARTY_AMOUNT",
  "size": 3,
  "filter": {
    "types": ["water"]
  }
}
```

#### `POKEMON_LEVEL`
Checks if party Pokémon meet a specific level range.
```json
{
  "type": "POKEMON_LEVEL",
  "minLevel": 50,
  "maxLevel": 100,
  "anyInParty": true
}
```

#### `STATS`
Checks a player's Minecraft scoreboard or custom statistics.
```json
{
  "type": "STATS",
  "typeId": "minecraft:custom",
  "statId": "minecraft:play_time",
  "requiredValue": 72000
}
```

---

### 2. World & Environment Conditions

#### `BIOME`
Checks if the player is currently in one of the specified biomes.
```json
{
  "type": "BIOME",
  "biomes": [
    "minecraft:ocean",
    "minecraft:deep_ocean",
    "minecraft:warm_ocean"
  ]
}
```

#### `WORLD`
Restricts access to specific dimensions.
```json
{
  "type": "WORLD",
  "worlds": [
    "minecraft:overworld",
    "minecraft:the_nether"
  ]
}
```

#### `HEIGHT`
Checks player Y-coordinate altitude.
```json
{
  "type": "HEIGHT",
  "minHeight": 64,
  "maxHeight": 320
}
```

#### `WEATHER`
Checks raining or thundering world weather.
```json
{
  "type": "WEATHER",
  "requiresRaining": true,
  "requiresThundering": true
}
```

#### `TIME_OF_DAY_MINECRAFT`
Checks Minecraft world tick time (`0` = sunrise, `6000` = noon, `13000` = sunset, `18000` = midnight).
```json
{
  "type": "TIME_OF_DAY_MINECRAFT",
  "minTime": 13000,
  "maxTime": 23000
}
```

#### `LIGHT_LEVEL`
Checks the light level at the player's position.
```json
{
  "type": "LIGHT_LEVEL",
  "minLight": 0,
  "maxLight": 7,
  "lightType": "BLOCK"
}
```

#### `NEAR_BLOCK`
Checks if a specific block exists within a radius of the player.
```json
{
  "type": "NEAR_BLOCK",
  "blockIds": ["minecraft:beacon", "minecraft:enchanting_table"],
  "radius": 5
}
```

#### `STRUCTURE`
Checks if the player is located within a structure.
```json
{
  "type": "STRUCTURE",
  "structures": [
    "minecraft:village",
    "minecraft:ancient_city"
  ]
}
```

#### `SERVER`
For multi-server networks, restricts access to specific backend servers.
```json
{
  "type": "SERVER",
  "servers": ["survival-1", "survival-2"]
}
```

---

### 3. Player State & Inventory Conditions

#### `PERMISSION`
Checks if the player has a LuckPerms or vanilla permission node.
```json
{
  "type": "PERMISSION",
  "permission": "cobbleutils.tm.hyperbeam"
}
```

#### `HOLDING_ITEM`
Checks what item the player is currently holding in their hand.
```json
{
  "type": "HOLDING_ITEM",
  "itemIds": ["minecraft:nether_star"],
  "mainHand": true,
  "offHand": false
}
```

#### `HAS_ITEM`
Checks if the player has a minimum amount of an item in their inventory.
```json
{
  "type": "HAS_ITEM",
  "itemIds": ["minecraft:emerald"],
  "minAmount": 10
}
```

#### `EXPERIENCE_LEVEL`
Checks the player's vanilla experience level.
```json
{
  "type": "EXPERIENCE_LEVEL",
  "minLevel": 30,
  "maxLevel": 9999
}
```

#### `GAME_MODE`
```json
{
  "type": "GAME_MODE",
  "gameModes": ["survival", "adventure"]
}
```

#### `HEALTH` & `HUNGER`
```json
{
  "type": "HEALTH",
  "minHealth": 10.0,
  "maxHealth": 20.0
}
```
```json
{
  "type": "HUNGER",
  "minHunger": 15,
  "maxHunger": 20
}
```

#### `EFFECT`
Checks active potion/status effects.
```json
{
  "type": "EFFECT",
  "effects": ["minecraft:strength", "minecraft:regeneration"],
  "minAmplifier": 1
}
```

#### `IN_WATER`, `ON_FIRE`, `SNEAKING`
```json
{
  "type": "IN_WATER",
  "requiresInWater": true
}
```
```json
{
  "type": "ON_FIRE",
  "requiresOnFire": true
}
```
```json
{
  "type": "SNEAKING",
  "requiresSneaking": true
}
```

---

### 4. Time & Calendar Conditions

#### `REAL_TIME`
Real-world wall clock hour (24h format).
```json
{
  "type": "REAL_TIME",
  "minTime": "18:00",
  "maxTime": "23:59"
}
```

#### `DAY_OF_WEEK`
```json
{
  "type": "DAY_OF_WEEK",
  "days": ["SATURDAY", "SUNDAY"]
}
```

#### `DAY_OF_MONTH` / `MONTH` / `YEAR`
```json
{
  "type": "DAY_OF_MONTH",
  "days": [1, 15, 30]
}
```
```json
{
  "type": "MONTH",
  "months": [10, 11, 12]
}
```
```json
{
  "type": "YEAR",
  "years": [2026]
}
```

#### `DATE_RANGE`
```json
{
  "type": "DATE_RANGE",
  "startDate": "2026-12-01",
  "endDate": "2026-12-31"
}
```

---

### 5. Composite Logic & Probability

#### `AND`
All nested conditions must be satisfied.
```json
{
  "type": "AND",
  "conditions": [
    { "type": "WEATHER", "requiresRaining": true },
    { "type": "TIME_OF_DAY_MINECRAFT", "minTime": 13000, "maxTime": 23000 }
  ]
}
```

#### `OR`
At least one nested condition must be satisfied.
```json
{
  "type": "OR",
  "conditions": [
    { "type": "PERMISSION", "permission": "vip.access" },
    { "type": "EXPERIENCE_LEVEL", "minLevel": 50 }
  ]
}
```

#### `NOT`
Inverts the nested condition.
```json
{
  "type": "NOT",
  "condition": {
    "type": "WORLD",
    "worlds": ["minecraft:the_end"]
  }
}
```

#### `RANDOM_CHANCE`
Evaluates a probabilistic percentage (0.0 to 1.0).
```json
{
  "type": "RANDOM_CHANCE",
  "chance": 0.25
}
```

---

## 🚀 Full Production Examples

### Example 1: TM Surf (`data/cobblemon/tms/surf.json`)
Requirements: Player must be in an Ocean biome, have Lapras in their party, and possess the permission node.

```json
{
  "moveName": "surf",
  "type": "water",
  "recipe": [
    { "count": 16, "item": "minecraft:prismarine_shard" },
    { "count": 1, "item": "minecraft:heart_of_the_sea" }
  ],
  "obtainMethods": [
    {
      "variant": "cobbleutils:condition",
      "passive": true,
      "conditions": [
        {
          "type": "PERMISSION",
          "permission": "cobbleutils.tm.surf"
        },
        {
          "type": "BIOME",
          "biomes": [
            "minecraft:ocean",
            "minecraft:deep_ocean",
            "minecraft:warm_ocean"
          ]
        },
        {
          "type": "HAS_POKEMON_PARTY",
          "filter": {
            "pokemons": ["lapras"]
          }
        }
      ]
    }
  ]
}
```

### Example 2: TM Solar Beam (`data/cobblemon/tms/solarbeam.json`)
Requirements: Daytime in Minecraft (noon), clear weather, Grass-type Pokémon level 40+.

```json
{
  "moveName": "solarbeam",
  "type": "grass",
  "recipe": [
    { "count": 8, "item": "cobblemon:sun_stone" },
    { "count": 16, "item": "minecraft:glowstone_dust" }
  ],
  "obtainMethods": [
    {
      "variant": "cobbleutils:condition",
      "passive": true,
      "conditions": [
        {
          "type": "TIME_OF_DAY_MINECRAFT",
          "minTime": 4000,
          "maxTime": 8000
        },
        {
          "type": "POKEMON_LEVEL",
          "minLevel": 40,
          "maxLevel": 100,
          "anyInParty": true
        },
        {
          "type": "HAS_POKEMON_PARTY",
          "filter": {
            "types": ["grass"]
          }
        }
      ]
    }
  ]
}
```
