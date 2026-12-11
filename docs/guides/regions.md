---
title: Snow regions
description: Let snow build up on the ground in chosen areas.
sidebar:
  order: 1
---

A region is a box in one world. It has two flags:

- `snowfall`: players inside see snow when `snowfall.regions-only` is true. On by default.
- `accumulate`: snow layers build up on the ground inside. Off by default.

## Make one

1. Stand at one corner and run `/snow region pos1`.
2. Stand at the opposite corner and run `/snow region pos2`.
3. Run `/snow region create <name>`.
4. Run `/snow region flag <name> accumulate true`.

The box includes both corners, top to bottom. Snow only lands where the highest block of a column sits inside the box, so include a little height above the ground.

## How it melts

RexSnow writes every layer it places to `snow-data.yml`, and it only grows or removes those layers.

- With `accumulation.mode: storm`, layers build up during a storm and melt one layer at a time after it ends.
- With `always`, layers stay until you run `/snow melt <name>` or `/snow melt all`.
- `/snow region delete <name>` removes the region and its snow.
- A player who breaks a placed layer keeps the snowball, and RexSnow forgets that block.

Snow in chunks that are not loaded stays listed and is handled the next time that chunk is loaded.
