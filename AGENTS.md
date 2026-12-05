# AGENTS.md — Rangers Warfare Mod

Guidance for working on this codebase.

## Project overview

- **Mod:** Rangers Warfare (`modid = rangerswarfare`) — ranged/strategic combat mod: crossbows, arrows, and deployable traps.
- **Stack:** Minecraft **1.21.1**, **NeoForge 21.1.268**, Parchment mappings (2024.11.17), Java 21, ModDevGradle 2.0.143.
- **Root package:** `net.Bruhun.rangerswarfare`.
- **Build/run:** `.\gradlew.bat build` (compile+jar), `.\gradlew.bat runClient` (dev client), `.\gradlew.bat runGameTestServer` (game tests), `.\gradlew.bat runData` (datagen). Run from the repo root.
- **Tunable values:** every config value, GUI slider range, worldgen number, and data map entry must be documented in `documentation.md` at the repo root. Update it whenever you add or change one of these.
- `todo.md` at the root is the working plan for the catapult rework — it is **gitignored**.

## Package structure

```
net.Bruhun.rangerswarfare
├── RangersWarfare.java      main @Mod class: registrations, creative tab contents,
│                            client setup (renderers, layer defs, RegisterMenuScreensEvent),
│                            payload registration (PayloadRegistrar("1").playToServer(...))
├── Config.java              ModConfigSpec (COMMON) — all tunable defaults live here
├── block/
│   ├── ModBlocks.java       DeferredRegister of blocks
│   └── BrokenTrapBlock.java solid block with `trap_type` state (FLAME/CATAPULT);
│                            RMB with Trap Tools returns the trap item; loot table drops per state
├── entity/
│   ├── ModEntities.java     EntityType registry
│   └── custom/              entity classes ONLY (no client code here)
│       ├── AbstractTrapEntity.java  base trap: owner UUID, uses counter, per-trap settings
│       │                            (NBT `Settings` list), exhaust→BrokenTrapBlock, interact()
│       ├── CatapultEntity.java      charge state machine, aimed throw (force/launchAngle settings)
│       ├── FlameTrapEntity.java     burn area trap (damage/duration/distance settings)
│       ├── TrapSetting.java         record (key, min, max, step) — one GUI slider spec
│       └── HandCrossbowBoltEntity.java, TestamentArrowEntity.java  projectiles
├── item/
│   ├── ModItems.java        item registry
│   ├── ModCreativeModeTabs.java  "traps" tab
│   ├── ModRecipes.java
│   └── custom/              trap items, TrapToolsItem, HandCrossbowItem, TestamentItem
├── menu/                    COMMON code (server uses it)
│   ├── ModMenuTypes.java
│   └── TrapConfigMenu.java  no-inventory menu; DataSlots carry entityId + settings (×10)
├── network/
│   └── TrapSettingPayload.java  client→server slider value (entityId, index, rawValue)
├── gametest/
│   └── ModGameTests.java    @GameTestHolder catapult tests; templates in data/rangerswarfare/structure/
├── datagen/                 runData providers: loot, tags, recipes, models,
│                            blockstates, ModDatapackProvider (worldgen), ModDataMapProvider
├── worldgen/
│   ├── ModConfiguredFeatures.java  sulphur ore feature (+ datagen bootstrap)
│   ├── ModPlacedFeatures.java      placement: count 12, -64..80, overworld (+ bootstrap)
│   └── ModBiomeModifiers.java      datapack biome modifier (bootstrap only — biomes are
│                                   datapack-driven in 1.21, no runtime registration)
└── client/                  ALL client-only code
    ├── model/               CatapultModel, FlameTrapModel
    ├── renderer/entity/     CatapultRenderer, FlameTrapRenderer, projectile renderers
    └── screen/              TrapConfigScreen (vanilla sliders)
```

Resources live in `src/main/resources/assets/rangerswarfare/` (textures, models, blockstates, lang) and `data/rangerswarfare/` (loot tables, recipes, tags).

## Trap system (core feature)

- Traps are **entities** placed by items (`useOn`), owned by the placing player (UUID).
- **Per-trap settings** are stored on the entity (double array → NBT), defaulting from `Config.java` at construction. They are NOT global config values.
- **Trap Tools** interactions (see `AbstractTrapEntity.interact`):
  - RMB with tool → opens `TrapConfigMenu`/`TrapConfigScreen` (owner only)
  - Shift+RMB with tool → `onToolShiftInteract`: catapult **aims** (ray eye→bottom-center pivot, x/z→yaw), flame trap **picks up**
  - Shift+RMB empty hand → pick up (owner only)
- Sliders are server-authoritative: client sends `TrapSettingPayload`; menu validates entity + index, clamps to the `TrapSetting` range, and DataSlots re-sync the value.
- **Uses/exhaust:** each activation consumes a use (`maxUses`, 0 = infinite). At 0, the trap becomes `BrokenTrapBlock`; RMB the block with Trap Tools (or mining it) returns the trap item.

### Catapult specifics

- Settings: `force` (0.5–5.0), `launchAngle` (5–90°), `maxUses`.
- Entities standing on it start a 2s charge (`Config.CATAPULT_CHARGE_SECONDS`); walking off resets it.
- Throw: `Vec3.directionFromRotation(-pitch, getYRot())` — **pitch must be negated**: MC's convention is positive pitch = downward.
- Synched data: `DATA_CHARGE`, `DATA_CHARGE_MAX`, `DATA_PITCH` (angle ×10) — the renderer reads these.
- Aiming yaw persists via base `Entity` Rotation save; placement sets it to the player's yaw (`CatapultItem`).

### Model/renderer conventions

- `CatapultModel` is split into `base`, `chargePad`, `arm` parts, each pivoted at its `PartPose.offset` — the arm hinges at `(0, 20, 0)`.
- Rotate model **parts** for animations (`arm.zRot` via `setArmRotation`), never rotate the whole `PoseStack` around the model root — that swings parts around the wrong pivot.
- Charge pad color = **vertex tint** (red→green HSV lerp) multiplied over the texture; keep the pad's texture region light/desaturated.
- Whole-model orientation: `Axis.YP.rotationDegrees(getYRot() - 90)` maps the +X arm onto the entity yaw; renderer applies `scale(-1,-1,1)` first, which mirrors Z rotations (flip signs when tuning `PULL_BACK_DEGREES`/`ARM_START_OFFSET_DEGREES`).

## MC 1.21.x / NeoForge 21.x gotchas (already fixed here — do not reintroduce)

- `Entity.level` is private → always `this.level()`.
- `SoundEvents.UI_BUTTON_CLICK` is a `Holder.Reference<SoundEvent>` → pass `.value()`.
- `renderToBuffer` takes `int color` (not r,g,b,a floats); `ModelPart.render` 5-arg variant.
- `AbstractContainerScreen.renderBackground(...)` **calls `renderBg(...)`** — never call `renderBackground` inside `renderBg` (infinite recursion → StackOverflowError).
- `MenuScreens.register` is deprecated/private in 21.0 → use `RegisterMenuScreensEvent` on the mod bus (see `RangersWarfare.ClientModEvents`).
- Menu DataSlots sync one tick after the screen opens — screens must lazily rebuild widgets once data arrives (`TrapConfigScreen.containerTick` pattern).
- `PayloadRegistrar(String version)` in the mod constructor + `PacketDistributor.sendToServer(...)`; there is no `PacketDistributor.SERVER.noarg()` in 21.0.

## Style notes

- Registry classes use `DeferredRegister` + `DeferredHolder`/`DeferredItem`/`DeferredBlock`, registered in `RangersWarfare`'s constructor.
- Follow the existing conventions: entities in `entity/custom`, client-only code under `client/`, menus/payloads in `menu/`/`network/`.
- Lang keys: `item.rangerswarfare.*`, `entity.rangerswarfare.*`, `block.rangerswarfare.*`, `gui.rangerswarfare.trap_config`, `setting.rangerswarfare.*`.
- `Config.java` values feed per-trap defaults; GUI slider ranges are hardcoded in each entity's `SETTINGS` list (keep them in sync with Config ranges).
