# Rangers Warfare — Tunable Values Reference

Central documentation for every tunable number in the mod. **Keep this file up to date
whenever you add, change, or remove a config value, GUI slider range, worldgen number,
or data map entry.**

## How the value layers work

1. **Global config** — `Config.java` (`ModConfigSpec`, type COMMON) → written to
   `rangerswarfare-common.toml` (dev: `run/config/rangerswarfare-common.toml`).
   These are the defaults every new trap copies when placed.
2. **Per-trap settings** — stored on the trap entity (`Settings` NBT). The owner adjusts
   them in-game via Trap Tools → `TrapConfigScreen`. Slider ranges are hardcoded in each
   entity's `SETTINGS` list and must stay in sync with the config ranges.
3. **Worldgen / data maps** — hardcoded constants (not in the config) that `runData`
   turns into JSON under `src/generated/resources/data/`.

---

## 1. Config values (`rangerswarfare-common.toml`)

### Hand crossbow

| Key | Type | Default | Range | Notes |
| --- | --- | --- | --- | --- |
| `handCrossbowDrawTicks` | int | `8` | `1..72000` | Ticks to full draw (20 = 1s). Vanilla crossbow is 25 |
| `handCrossbowBoltSpeed` | double | `2.0` | `0.1..10.0` | Bolt velocity multiplier. Vanilla arrow = 3.15, fireworks = 1.6 |
| `handCrossbowBoltDamage` | double | `4.0` | `0.5..100.0` | Flat bolt damage. Vanilla crossbow is random 6–11 |
| `handCrossbowBoltRange` | double | `28.0` | `5.0..100.0` | Bolt maximum range |
| `handCrossbowDrawSlowdown` | double | `0.6` | `0.2..1.0` | Movement slowdown while drawing. Vanilla = 0.2, 1.0 = none |

### Gale force

| Key | Type | Default | Range | Notes |
| --- | --- | --- | --- | --- |
| `galeForceChargeTicks` | int | `8` | `1..72000` | Ticks to fully charge (20 = 1s). Auto-load finishes at full draw |
| `galeForceDashSpeed` | double | `1.2` | `0.1..5.0` | Dash speed in blocks/tick when firing while moving (8-way) |

### Testament (arrow)

| Key | Type | Default | Range | Notes |
| --- | --- | --- | --- | --- |
| `testamentExplosionRadius` | double | `3.0` | `0.2..10.0` | Explosion radius |
| `testamentExplosionDamage` | double | `3.0` | `0.0..100.0` | Explosion damage to entities |

### Trap targeting

| Key | Type | Default | Range | Notes |
| --- | --- | --- | --- | --- |
| `trapTargetMode` | int | `1` | `0..2` | Default for flame, bear, and tesla traps: `0` = all mobs/players including the owner, `1` = all mobs/players except friendly players (currently the owner; FTB teammates later), `2` = non-hostile mobs only |

### Flame trap

| Key | Type | Default | Range | Notes |
| --- | --- | --- | --- | --- |
| `flameTrapDamage` | double | `4.0` | `0.0..50.0` | Damage per burn tick |
| `flameTrapDuration` | double | `8.0` | `0.0..30.0` | Active duration in seconds |
| `flameTrapBurnDistance` | double | `3.0` | `1.0..15.0` | Damage range in blocks |
| `flameTrapMaxUses` | int | `10` | `0..1000` | Activations before the trap breaks. `0` = never breaks |

### Catapult

| Key | Type | Default | Range | Notes |
| --- | --- | --- | --- | --- |
| `catapultForce` | double | `2.0` | `0.5..5.0` | Launch force = velocity in blocks/tick |
| `catapultLaunchAngle` | double | `45` | `5.0..90.0` | Launch pitch in degrees |
| `catapultChargeSeconds` | double | `2.0` | `0.0..10.0` | Charge time before throwing |
| `catapultMaxUses` | int | `10` | `0..1000` | Throws before the trap breaks. `0` = never breaks |

### Bear trap

| Key | Type | Default | Range | Notes |
| --- | --- | --- | --- | --- |
| `bearTrapDamage` | double | `4.0` | `0.0..50.0` | Damage when the trap snaps shut |
| `bearTrapDuration` | double | `8.0` | `0.0..30.0` | Hold duration in seconds before the trap re-opens or breaks |
| `bearTrapMaxUses` | int | `10` | `0..1000` | Snaps before the trap breaks. `0` = never breaks |

### Tesla trap

| Key | Type | Default | Range | Notes |
| --- | --- | --- | --- | --- |
| `teslaTrapDamage` | double | `4.0` | `0.0..50.0` | Damage per zap |
| `teslaTrapRange` | double | `1.5` | `0.5..15.0` | Zap range in blocks (radius). `1.5` covers a full 3x3 area |
| `teslaTrapTargetCount` | int | `2` | `1..10` | Max targets per zap volley |
| `teslaTrapAttackIntervalTicks` | int | `50` | `5..400` | Ticks between zap volleys (20 = 1s) |
| `teslaTrapStunTicks` | int | `20` | `1..200` | Stun duration applied per zap in ticks |
| `teslaTrapMaxUses` | int | `10` | `0..1000` | Zap volleys before the trap breaks. `0` = never breaks |

`TeslaTrapEntity.CHARGE_TICKS` = `10` (0.5 s) — delay between detecting a target and firing the
zap volley. `block.respawn_anchor.charge` plays when the trap starts charging, `item.trident.thunder`
plays at the zap.

### Ghillie armor set

| Key | Type | Default | Range | Notes |
| --- | --- | --- | --- | --- |
| `ghillieStealthPieces` | int | `2` | `1..4` | Worn pieces needed for trap detection stealth. The catapult ignores this |
| `ghillieFullSetPieces` | int | `4` | `1..4` | Worn pieces needed for the full set bonus (speed boost, hidden nametag, silenced footsteps/fall/swim, translucency; trap immunity if enabled) |
| `ghillieSpeedBoost` | int | `15` | `0..100` | Full-set move speed bonus in % of base speed, paused while hurt |
| `ghillieTrapImmunity` | boolean | `false` | — | Full-set wearers ignore trap damage |
| `ghillieTranslucency` | double | `0.6` | `0.0..1.0` | Opacity of the player model while wearing the full set (`1.0` = opaque) |
| `ghillieHideNametag` | boolean | `true` | — | Hide the nametag above full-set wearers |
| `ghillieSilenceSounds` | boolean | `true` | — | Silence footstep/fall/swim/splash sounds from full-set wearers |

Set behavior (all checks count worn items in `#rangerswarfare:ghillie_pieces`):

- **2+ pieces:** flame/bear/tesla traps don't *detect* the wearer (no triggering, no charging).
  They still take collateral damage from a trap that is already active (e.g. walking into a
  burning flame trap or a tesla volley aimed at someone else). The catapult ignores this tier.
- **4 pieces:** full set — +15% move speed (paused while hurt), trap damage immunity only if
  `ghillieTrapImmunity` is on (`#rangerswarfare:trap_damage`), nametag
  hidden for all viewers, footsteps/fall/swim/splash sounds silenced for all listeners, and
  the player model renders translucent. The catapult still charges and throws full-set
  wearers (nothing hides from the catapult).

---

## 2. Per-trap GUI slider ranges

Hardcoded in each entity's `SETTINGS` list (`TrapSetting` = key, min, max, step).
**Keep in sync with the config ranges above.**

### Flame trap (`FlameTrapEntity`)

| Slider | Min | Max | Step |
| --- | --- | --- | --- |
| `damage` | 0.0 | 50.0 | 0.1 |
| `duration` | 0.0 | 30.0 | 0.1 |
| `distance` | 1.0 | 15.0 | 0.1 |
| `maxUses` | 0 | 1000 | 1 |
| `targetMode` | 0 | 2 | 1 |

### Catapult (`CatapultEntity`)

| Slider | Min | Max | Step |
| --- | --- | --- | --- |
| `force` | 0.5 | 5.0 | 0.1 |
| `launchAngle` | 5.0 | 90.0 | 1.0 |
| `maxUses` | 0 | 1000 | 1 |

### Bear trap (`BearTrapEntity`)

| Slider | Min | Max | Step |
| --- | --- | --- | --- |
| `damage` | 0.0 | 50.0 | 0.5 |
| `duration` | 0.0 | 30.0 | 0.5 |
| `maxUses` | 0 | 1000 | 1 |
| `targetMode` | 0 | 2 | 1 |

### Tesla trap (`TeslaTrapEntity`)

| Slider | Min | Max | Step |
| --- | --- | --- | --- |
| `damage` | 0.0 | 50.0 | 0.5 |
| `range` | 0.5 | 15.0 | 0.1 |
| `targetCount` | 1 | 10 | 1 |
| `attackSpeed` | 5 | 400 | 1 |
| `maxUses` | 0 | 1000 | 1 |
| `targetMode` | 0 | 2 | 1 |

`targetMode` uses `TrapTargetMode`: `0` = `EVERYTHING`, `1` = `ALL_EXCEPT_FRIENDLIES`,
`2` = `PASSIVE_MOBS_ONLY`. Hostile mobs implement `Enemy`; passive/non-hostile targets
are other `Mob` instances (including neutral mobs). Players are never passive targets.

---

## 3. Sulphur ore worldgen
Constants in `worldgen/` classes; `runData` generates the JSON.
**Changing these requires re-running `.\gradlew.bat runData`.**

| Setting | Value | Where |
| --- | --- | --- |
| Vein size | `9` | `ModConfiguredFeatures` |
| Replaceable blocks | stone + deepslate ore replaceables (both place the same block) | `ModConfiguredFeatures` |
| Veins per chunk | `12` (`CountPlacement.of(12)`) | `ModPlacedFeatures` |
| Height range | `-64..80`, uniform | `ModPlacedFeatures` |
| Dimension/biomes | Overworld (`#minecraft:is_overworld`) | `ModBiomeModifiers` |
| Decoration step | `underground_ores` | `ModBiomeModifiers` |
| Ore drops | 1–2 sulphur | `ModBlockLootTableProvider` |

Ore only appears in newly generated chunks.

---

## 4. Data maps

Generated by `ModDataMapProvider` into `data/neoforge/data_maps/item/furnace_fuels.json`.
**Changing these requires re-running `.\gradlew.bat runData`.**

| Item | Map | Value |
| --- | --- | --- |
| sulphur | furnace fuels | `burn_time: 600` ticks (30s = 3 items smelted) |

---

## 5. Hardcoded behavior constants

Not configurable yet; listed for visibility. Move them to `Config.java` if tuning is needed.

| Constant | Value | Notes |
| --- | --- | --- |
| `THROW_COOLDOWN_TICKS` | `20` | Catapult cooldown after a throw |
| Catapult target scan gate | every `5` ticks | Until charging starts, then every tick |
| Flame trap activation check | every `10` ticks | While idle |
| Flame trap burn tick | every `10` ticks | While active |
| Flame jet particles | every `2` ticks | While active |
| Flame trap sound loop | every `20` ticks | While active |
| Bear trap trigger scan | every `10` ticks | While idle |
| Bear trap detection radius | `1.0` block | Hardcoded `getDistance()` in `BearTrapEntity`; entities must also have line of sight |
| Bear trap hold strength | full immobilization | Held target is snapped to the trap's position and velocity zeroed every tick while active |
| Bear trap cooldown | `20` ticks | After a hold ends |
| Bear trap jaw snap | `TRIGGER_TICKS = 4` | Ticks to fully close/reopen the jaws (`BearTrapEntity`) |
| Bear trap jaw closed angle | `75` degrees | `CLOSED_DEGREES` in `BearTrapRenderer`; jaws rotate on Y |
| Cone hat durability loss | `max(1, damage / 4)` per hit | `RangersWarfare.onLivingIncomingDamage` |
| GaleForce auto-load | auto-completes the load at full draw while charging; player must start the charge | `GaleForceItem.inventoryTick` |
| GaleForce draw time | `galeForceChargeTicks` config, default `8` ticks | `Config.GALEFORCE_CHARGE_TICKS` |
| GaleForce release margin | `+3` ticks (vanilla release window) | `GaleForceItem.getUseDuration` |
| Ghillie durability multiplier | `1` (`ArmorItem.Type#getDurability(1)`) | Lowest the game allows: hood 11, suit 16, leggings 15, boots 13 |
| Ghillie armor points | hood `0.5`, suit `1`, leggings `1`, boots `0.5` (full set `3`) | `GhillieArmorItem.createAttributes` in `ModItems`; overrides the chainmail material's defense. Vanilla floors the total for damage (`LivingEntity.getArmorValue`), so e.g. hood alone protects like 0 |
| Ghillie placeholder material | vanilla chainmail | `ArmorMaterials.CHAIN` in `ModItems`; swap to a custom material + oak-leaf textures later |
| Ghillie sound suffixes | `.step`, `fall`, `swim`, `splash` | Registry-path suffix matching in `GhillieSet.shouldSilenceSound`, plus `#rangerswarfare:silent_for_ghillie` as the datapack extension point |
| Ghillie translucency render path | translucent render type + alpha-masked vertex consumer | `GhilliePlayerRenderer`; armor-layer cutout types are swapped for `entityTranslucent` |
| Trap damage type | `rangerswarfare:trap` | `data/rangerswarfare/damage_type/trap.json`; all trap damage uses `DamageSources.source(ModDamageTypes.TRAP, trapEntity)` |
| Player renderer hook | access transformer on `EntityRenderers#PLAYER_PROVIDERS` | `META-INF/accesstransformer.cfg`; NeoForge 21.0 ignores `EntityType.PLAYER` in the normal renderer map |
