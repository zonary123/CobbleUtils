# CobbleUtils — `ItemChance` & `AdvancedItemChance` Guide

Reference documentation for configuring and using **CobbleUtils** rewards (`ItemChance`) and permission-based loot tables (`AdvancedItemChance`).

---

## 1. `ItemChance` (Single Reward Entry)

An `ItemChance` represents one reward entry inside a reward list or loot table.

### JSON Fields

| Field | Type | Required | Default | Description |
| --- | --- | --- | --- | --- |
| `item` *(alias: `reward`)* | `String` | Yes | `"minecraft:dirt"` | Reward definition string (see supported formats below). |
| `chance` | `double` | Yes | `100` | Relative weight for random rolls. **Negative values (`< 0`) are guaranteed rewards** (always granted alongside rolled rewards). |
| `unique` | `Boolean` | No | `null` | When `true`, tracks claims per player in the database and prevents duplicate wins in the same roll or while on cooldown. |
| `identifier` | `String` | No | `null` | Unique ID used with `unique: true` to track player claim state and cooldowns. |
| `amount` | `Integer` | No | `null` | Optional fixed amount override (when `null`, amount is parsed from the `item` string). |
| `cooldown` | `DurationValue` | No | `null` | Cooldown before a `unique: true` reward can be obtained again (e.g. `"1d"`, `"12h"`, `"30m"`). |
| `display` | `String` | No | `null` | Custom display icon string shown in preview GUIs and animations (uses the same item/pokemon/mod syntax). |
| `displayname` | `String` | No | `null` | Custom display name shown in preview GUIs and animations (supports MiniMessage & legacy `&` color codes). |

### Supported `item` Formats

#### Items
- **Simple item (1x):**
  `cobblemon:poke_ball`
- **Item with fixed amount or random range (`min-max`):**
  `item:16:minecraft:diamond`
  `item:1-5:cobblemon:ultra_ball`
- **Item with 1.21 Data Components / NBT:**
  `item:1:minecraft:dirt#[minecraft:custom_model_data=1]`

#### Pokémon
- **Cobblemon properties string:**
  `pokemon:rattata alola`
  `pokemon:pikachu shiny=yes level=50`
  *(Added directly to the player's party, or PC if the party is full.)*

#### Commands
- **Single server command:**
  `command:lp user %player% permission set vip.perk`
- **Multiple commands (separated by `#`, preserves `<#hex>` color tags):**
  `command:heal %player%#say %player% claimed a reward!`
- **Base64-encoded command (useful for complex quotes/JSON):**
  `command:base64:<base64_encoded_command>`
- *Note:* In non-base64 commands, single quotes (`'`) are automatically converted to double quotes (`"`).

#### Money / Economy
- **Default currency (fixed or random range):**
  `money:100`
  `money:10-50`
- **Specific currency:**
  `money:tokens:100`
- **Namespaced currency:**
  `money:'mania:dollars':20` or `money:mania:dollars:20`
- **Specific economy provider + currency:**
  `money:impactor:pokedollars:100`
  `money:impactor:'mania:dollars':20`

#### Messages
- **Send formatted chat message:**
  `message:&aYou received a bonus reward!`

#### Registered Mod Items
- **Custom item registered via `ItemChance.addModItem(modid, itemId, itemStack)`:**
  `mod:cobblehunt:radar`
  `mod:cobblehunt:radar:2`

#### Referenced Reward Template
- **Reference a reusable reward defined in `RewardsApi`:**
  `id:battle`

#### Multi-Reward Bundle (Pipe `|`)
- **Grant multiple rewards together as a single entry:**
  `cobblemon:poke_ball|money:100|command:say %player% won a bundle!`
  *(All pipe-separated parts are granted. GUI icon/title defaults to the first part unless `display` / `displayname` are set.)*

### Example `ItemChance` Entries

```json
[
  {
    "item": "item:5-10:cobblemon:ultra_ball",
    "chance": 50.0
  },
  {
    "item": "pokemon:eevee shiny=yes level=15",
    "chance": 5.0,
    "unique": true,
    "identifier": "weekly_shiny_eevee",
    "cooldown": "7d"
  },
  {
    "item": "command:lp user %player% permission set perk.fly#say %player% unlocked Fly!",
    "chance": 10.0,
    "display": "minecraft:feather",
    "displayname": "<gold>Fly Permission"
  },
  {
    "item": "money:pokedollars:250-500",
    "chance": -1.0
  }
]
```

> **Tip:** In the example above, `chance: -1.0` makes the Pokédollars **guaranteed** on every roll in addition to the randomly rolled rewards.

---

## 2. `AdvancedItemChance` (Permission Loot Table + GUI + Animations)

An `AdvancedItemChance` wraps one or more `ItemChance` lists into a full reward system with permission-based pools, variable roll counts, preview GUI, sounds, particles, animations, and offline storage support.

### JSON Fields

| Field | Type | Default | Description |
| --- | --- | --- | --- |
| `id` | `String` | `""` | Optional template ID from `AdvancedRewardsConfig`. If non-empty, loads that shared template instead of the inline fields. |
| `showMenu` | `boolean` | `true` | Enables or disables the reward preview GUI. |
| `title` | `String` | `""` | Custom GUI title (uses CobbleUtils default `titleLoot` if empty). |
| `giveAll` | `boolean` | `false` | When `true`, grants **all** available rewards from the player's resolved loot table instead of rolling. |
| `cumulativeLootTable` | `boolean` | `true` | `true`: merges all `lootTable` permission groups the player has.<br>`false`: uses **only the first** matching permission group in `lootTable` order. |
| `amountRewardsPermission` | `Map<String, Integer>` | `{"": 1, "group.vip": 1}` | Maps permission node (`""` = everyone) to roll count. The player gets the **highest** count among their permissions (minimum `1`). |
| `newSound` | `Sound` | default | Sound played to the player when receiving rewards. |
| `particle` | `Particle` | default | Particle effect spawned at the player when receiving rewards. |
| `animation` | `Animations` | `"NONE"` | Visual reward animation queued via `AnimationQueue` (see list below). |
| `lootTable` | `Map<String, List<ItemChance>>` | `{"": [...], "group.vip": [...]}` | Ordered map of permission node (`""` = everyone) → list of `ItemChance` rewards. |

### Available `animation` Values

`NONE`, `RANDOM`, `CSGO`, `CIRCLE`, `ALLCIRCLE`, `HELIX`, `SHOWER`, `GIFT`, `DICE`, `PYRAMID`, `VORTEX`, `SLOT`, `SCRATCH`, `SUPERNOVA`, `CYCLONE`, `FIREWORKS`, `CONSTELLATION`, `METEOR`, `MAGIC_SPROUT`, `WISHING_WELL`, `BLACK_HOLE`, `ORBITAL`, `TOTEM_AURA`, `PLINKO`, `CARD_FLIP`, `WHEEL_OF_FORTUNE`, `SAFE_CRACKER`, `LOOTBOX`, `MINESWEEPER`, `MYSTERY_CHEST`, `CONVEYOR`, `POWER_HAMMER`, `ENTITY_WHEEL_OF_FORTUNE`, `ENTITY_PLINKO`

### How Rolling & Permissions Work

1. **Template Resolution:** If `id` is set, the matching template from `AdvancedRewardsConfig` is used.
2. **Loot Pool Resolution (`lootTable`):**
   - Keys are permission nodes (`""` always matches).
   - If `cumulativeLootTable` is `true`, every matching key's list is combined.
   - If `cumulativeLootTable` is `false`, only the **first** matching key is used.
3. **Roll Count (`amountRewardsPermission`):**
   - Evaluates all keys the player has permission for and picks the **maximum** integer value (must be `>= 1`).
4. **Selection:**
   - If `giveAll` is `true`, all non-exhausted rewards in the resolved pool are given.
   - Otherwise, `ItemChance.getRewards(...)` rolls `amount` weighted rewards (excluding exhausted `unique` items and avoiding duplicate `unique` wins) and appends any guaranteed (`chance < 0`) rewards.
5. **Delivery & Offline Support:**
   - **Online player (`giveRewards(player)` / `giveRewards(uuid)`):** Grants rewards immediately, records `unique` claims in the database, plays sound/particles, and enqueues the animation.
   - **Offline player (`giveRewards(uuid)`):** Resolves permissions and rolls rewards, records `unique` claims, and saves the rewards into the player's CobbleUtils `StorageRewards` to claim when they log in.

### Full `AdvancedItemChance` JSON Example

```json
{
  "id": "",
  "showMenu": true,
  "title": "<gradient:#ffaa00:#ffff55>Crate Rewards</gradient>",
  "giveAll": false,
  "cumulativeLootTable": true,
  "amountRewardsPermission": {
    "": 1,
    "group.vip": 2,
    "group.mvp": 3
  },
  "animation": "CSGO",
  "lootTable": {
    "": [
      {
        "item": "item:10:cobblemon:poke_ball",
        "chance": 60.0
      },
      {
        "item": "money:250-500",
        "chance": 35.0
      },
      {
        "item": "pokemon:charmander shiny=yes level=10",
        "chance": 5.0,
        "unique": true,
        "identifier": "crate_shiny_charmander",
        "cooldown": "30d"
      }
    ],
    "group.vip": [
      {
        "item": "item:1:cobblemon:master_ball",
        "chance": 10.0,
        "displayname": "<light_purple>VIP Master Ball"
      }
    ]
  }
}
```

---

## 3. Developer Quick Reference (Java)

```java
// Give rewards to an online player
advancedItemChance.giveRewards(player);

// Give rewards by UUID (automatically stores in CobbleUtils StorageRewards if offline)
advancedItemChance.giveRewards(playerUuid);

// Open the paginated preview GUI with custom back/close handler
advancedItemChance.openMenu(
  player,
  template -> { /* optional extra buttons */ },
  action -> UIManager.closeUI(action.getPlayer())
);

// Give a single ItemChance directly
itemChance.giveReward(player);

// Register a custom mod item usable as "mod:<modid>:<itemId>"
ItemChance.addModItem("mymod", "custom_ticket", ticketStack);
```
