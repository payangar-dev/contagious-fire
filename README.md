# Contagious Fire

A tiny Minecraft mod: when a burning entity touches another entity, the fire
spreads to it, and mobs try to keep their distance from burning entities so they
don't catch fire in the first place.

- **Minecraft**: 26.2
- **Loaders**: Fabric and NeoForge (shared common code)
- **Side**: server-only logic (safe on vanilla clients, works in singleplayer and on dedicated servers)
- **Dependencies**: none (not even Fabric API)
- **Config**: none

## How it works

Two common Mixins, both purely additive (they inject at a tail, replacing nothing),
using only public vanilla methods, so the mod is designed to coexist with others.

**Spread** (`Entity.tick` tail): for each entity that is actually on fire (a one-int
fast check skips everyone else), it queries the entities overlapping its bounding box
and ignites them for a few seconds. The burn is refreshed every tick while contact
lasts, then burns out normally once the entities separate.

**Avoidance** (`Mob` constructor tail, server side): every non-fire-immune mob gets a
vanilla `AvoidEntityGoal` that makes it flee any living entity currently on fire within
6 blocks. This runs before attacking and wandering but after survival goals (float,
panic).

Fire immunity (by entity type) and spectators are respected everywhere; fire-resistant
entities (the potion effect) catch fire visually but take no damage, exactly like
vanilla. The avoidance is skipped for fire-immune mobs, which can't catch fire anyway.

### Notes and tuning

- Avoidance targets **any** burning entity, including a burning player, so setting
  yourself on fire will make nearby mobs back off. To exclude players, add a
  `!(e instanceof Player)` clause to the predicate in `FireAvoidance`.
- It applies to all goal-driven mobs. Brain-driven mobs (villagers, piglins, ...) keep
  the goal but may not react to it, since their movement is brain-controlled.
- Detection range, flee speed and priority are constants at the top of `FireAvoidance`.

## Building

```bash
./gradlew build
```

Artifacts land in `fabric/build/libs/` and `neoforge/build/libs/`.
