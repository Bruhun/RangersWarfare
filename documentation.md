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
| `maxUses` | 0 | 100 | 1 |

### Catapult (`CatapultEntity`)

| Slider | Min | Max | Step |
| --- | --- | --- | --- |
| `force` | 0.5 | 5.0 | 0.1 |
| `launchAngle` | 5.0 | 90.0 | 1.0 |
| `maxUses` | 0 | 100 | 1 |

### Bear trap (`BearTrapEntity`)

| Slider | Min | Max | Step |
| --- | --- | --- | --- |
| `damage` | 0.0 | 50.0 | 0.5 |
| `duration` | 0.0 | 30.0 | 0.5 |
| `maxUses` | 0 | 1000 | 1 |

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
