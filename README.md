<p align="center">
  <img src=".github/icon.png" alt="RexSnow logo" width="128">
</p>

# RexSnow

Winter for Paper, Purpur, and Folia. Players see snow falling around them, snow layers build up in the areas you choose and melt again, and snowballs hit a little harder.

<p>
  <img src="https://img.shields.io/badge/Minecraft-1.21%2B-62B47A?style=for-the-badge" alt="Minecraft 1.21+">
  <img src="https://img.shields.io/badge/Java-21-blue?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21">
</p>

## Features

- Falling snow around each player, sent only to that player's client
- Each player turns it on or off with `/snow` and picks a level with `/snow density`
- Limit snowfall by world, by region, to cold biomes or a biome list, to stormy weather, and to open sky
- Snow layers build up inside regions you mark, up to a layer cap and a block cap
- Only snow that RexSnow placed is ever grown or removed, so builds and natural snow stay as they are
- Placed snow melts layer by layer when a region stops snowing, and `/snow melt` clears it at once
- Snowball fights: damage, knockback, frost on the screen, hit particles and sound, and an optional throw cooldown
- Snowball damage goes through the normal damage event, so areas without PvP stay without PvP
- A burst of snow and a sound when a player joins, with an optional title
- MiniMessage everywhere, plus legacy `&` codes and hex colors

## Requirements

- Java 21
- Paper, Purpur, or Folia 1.21+

## Install

1. Put the jar in `plugins/`
2. Restart
3. Edit `plugins/RexSnow/config.yml`
4. Run `/snow reload`

## Commands

| Command | Permission |
|---|---|
| `/snow` or `/snow toggle` | `rexsnow.toggle` |
| `/snow on`, `/snow off`, `/snow status` | `rexsnow.toggle` |
| `/snow density <level>` | `rexsnow.density` |
| `/snow region pos1`, `pos2` | `rexsnow.admin` |
| `/snow region create <name>` | `rexsnow.admin` |
| `/snow region flag <name> <snowfall\|accumulate> <true\|false>` | `rexsnow.admin` |
| `/snow region delete <name>`, `list`, `info <name>` | `rexsnow.admin` |
| `/snow melt <region\|all>` | `rexsnow.admin` |
| `/snow reload` | `rexsnow.reload` |

The main command is `/rexsnow`. Aliases: `/snow`, `/rsnow`

`rexsnow.toggle` and `rexsnow.density` are on for everyone by default. `rexsnow.admin` and `rexsnow.reload` default to op.

## Snow that builds up

1. Stand at one corner and run `/snow region pos1`, then at the other corner run `/snow region pos2`
2. Run `/snow region create square`
3. Run `/snow region flag square accumulate true`

Layers appear on the highest block of random columns in that box. With `accumulation.mode: storm` they only build up while it storms and melt when the storm ends. With `always` they stay until you run `/snow melt square`.

RexSnow saves the list of layers it placed in `plugins/RexSnow/snow-data.yml`.

## Performance

- Snowfall is one small task per player, on that player's own scheduler, and the particles go to that player only
- Snow cover only works inside regions, only in chunks that are already loaded, and stops at `max-snow-blocks`
- Block changes run on the region that owns the chunk, so Folia is supported

## Documentation

The pages in [docs/](docs/index.md) drop into a Starlight site at `src/content/docs/rexsnow/`. Paste `docs/sidebar.mjs` into the site sidebar.

## License

Licensed under the [GNU Affero General Public License v3.0](LICENSE).
