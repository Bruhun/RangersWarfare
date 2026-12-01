# Rangers Warfare — Known Issues

## 1. Adjacent bear traps can grab each other's trapped entity

**Status: FIXED (attachment marker).** See `ModAttachments.TRAPPED_BY`.

- `activate()` marks the target with the trap's UUID (`DataAttachment`, non-persistent).
- `findTargetsInRange(...)` skips any entity already carrying a marker, so a second
  trap can never steal a held target.
- `releaseTarget()` clears the marker, and `remove(Entity.RemovalReason)` releases on
  every removal path (pickup, exhaust, commands, chunk unload), so stale markers cannot
  block future targeting.
- `holdTarget()` now routes target-death through `releaseTarget()` as well.

Covered by gametests: `bearTrapDoesNotStealFromAdjacentTrap`,
`bearTrapRemovalMidHoldReleasesTarget`, `bearTrapExhaustsIntoBrokenBlockAndReleases`.

---

## 2. How the "hold" mechanic works (mob gets stuck in the trap)

`BearTrapEntity.holdTarget()` runs every tick while `activeTicksRemaining > 0`
(duration setting × 20 ticks):

- **Position snap:** the target's position is set to **the trap entity's own position**
  (`this.getX()/getY()/getZ()`), NOT to the target's own center. In Minecraft,
  `Entity.position` is the bottom-center (feet) of the bounding box, so the mob's feet
  are pinned to the trap's feet point — the mob ends up standing *inside* / overlapping
  the trap entity rather than on top of it.
- **Snap threshold:** the teleport only happens when
  `target.distanceToSqr(holdPos) > 0.04` (i.e. more than 0.2 blocks away), which
  prevents per-tick micro-teleport jitter.
- **Movement suppression:** `setDeltaMovement(Vec3.ZERO)` every tick and
  `fallDistance = 0` — knockback, sprint, and gravity push are all negated while held,
  and no fall damage accumulates.
- **Release:** after the duration ends, `releaseTarget()` just nulls the reference;
  the mob keeps its zero velocity and normal physics resumes (it is not ejected with a
  launch or knockback).

Notes on current behavior:

- `setPos(...)` is used directly instead of `moveTo(...)`, so no collision/movement
  event fires during the snap.
- While held, the mob's bounding box intersects the trap's. The trap has
  `isPushable() == false`, so the mob cannot push the trap away; on release, vanilla
  entity-collision resolution slides the mob out of the trap.
- If the trap is picked up (`pickup()`) or removed by other means mid-hold,
  `releaseTarget()` is not called — the mob is left standing at the trap position with
  zero velocity but is no longer actively frozen (no trap is ticking `holdTarget()`).
