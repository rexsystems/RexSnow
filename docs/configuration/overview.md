---
title: Settings
description: Every section of config.yml.
sidebar:
  order: 1
---

## snowfall

| Key | Default | Meaning |
|---|---|---|
| `enabled` | `true` | Turns snowfall off for everyone when false |
| `default-enabled` | `true` | Whether a player who never used `/snow` sees snow |
| `default-density` | `normal` | Level for a player who never picked one |
| `densities` | light 6, normal 14, heavy 28 | Particles per cycle for each level, at most 200 |
| `particle` | `SNOWFLAKE` | Any particle that needs no extra data |
| `period-ticks` | `4` | Ticks between cycles |
| `radius` | `12.0` | Blocks around the player where flakes spawn |
| `min-height`, `max-height` | `2.0`, `10.0` | Heights above the player's feet |
| `fall-speed` | `0.12` | How fast flakes fall |
| `wind-x`, `wind-z`, `wind-jitter` | `0.02`, `0.0`, `0.03` | Sideways drift |
| `only-outdoors` | `true` | No snow under a roof |
| `require-storm` | `false` | Only snow during rain or snow weather |
| `worlds` | `["*", "!world_nether", "!world_the_end"]` | `*` for all worlds, `!name` to leave one out |
| `regions-only` | `false` | Only snow inside regions whose snowfall flag is true |
| `biomes.mode` | `any` | `any`, `cold`, or `list` |
| `biomes.cold-threshold` | `0.15` | Highest biome temperature that counts as cold |
| `biomes.list` | snowy biomes | Biome names for `list` mode |

## accumulation

| Key | Default | Meaning |
|---|---|---|
| `enabled` | `true` | Snow builds up in regions with the accumulate flag |
| `mode` | `always` | `always`, or `storm` to build up only while it storms |
| `interval-ticks` | `20` | Ticks between cycles |
| `columns-per-cycle` | `6` | Columns each region tries per cycle |
| `max-layers` | `3` | Layer cap, 1 to 8 |
| `max-snow-blocks` | `5000` | RexSnow stops placing snow at this many blocks |
| `melt.enabled` | `true` | Melt one layer at a time where snow is not building up |
| `melt.blocks-per-cycle` | `10` | Blocks melted per region per cycle |
| `clear-on-disable` | `false` | Remove placed snow on shutdown. Paper and Purpur only |

## snowballs

| Key | Default | Meaning |
|---|---|---|
| `enabled` | `true` | Turns snowball extras on |
| `worlds` | `["*"]` | Worlds where they apply |
| `damage` | `1.0` | Damage per hit. 2 is one heart |
| `affect-players`, `affect-mobs` | `true`, `false` | Who takes the damage and knockback |
| `knockback`, `knockback-y` | `0.35`, `0.18` | Extra push away from the thrower and upward |
| `freeze-ticks` | `60` | Frost on the screen after a hit, at most 139 |
| `cooldown-ticks` | `0` | Ticks between throws |
| `hit-particles` | `true` | Snowflakes where the snowball lands |
| `hit-sound` | `block.snow.break` | Sound key, volume, and pitch |

## join-effects

| Key | Default | Meaning |
|---|---|---|
| `enabled` | `true` | Burst of snow and a sound on join |
| `worlds` | `["*"]` | Worlds where it plays |
| `delay-ticks` | `20` | Wait after the join |
| `particles` | `40` | Snowflakes in the burst |
| `sound` | `block.amethyst_block.chime` | Sound key, volume, and pitch |
| `title.enabled` | `false` | Show a title. `{player}` is the player's name |
| `message` | empty | Chat line sent to the player who joined |

Sounds use sound keys such as `block.snow.break` or `entity.player.levelup`.
