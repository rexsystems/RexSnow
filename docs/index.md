---
title: RexSnow
description: Snowfall, snow cover, and snowball fights for Paper, Purpur, and Folia.
---

RexSnow shows falling snow around each player who has it on. You can mark regions where snow layers build up on the ground and melt again, and snowballs can deal damage, knockback, and frost.

Messages use MiniMessage. Legacy `&` codes, `&#RRGGBB`, and `#RRGGBB` also work.

## Files

```
plugins/RexSnow/
  config.yml
  regions.yml
  snow-data.yml
```

`regions.yml` holds the regions made with `/snow region`. `snow-data.yml` lists every snow layer RexSnow placed, so it melts only its own snow.

A reload that changes the file writes `config.yml.bak.<timestamp>` first, then adds any keys that were missing. Values you already set stay as they are.

## Next

- [Installation](/rexsnow/getting-started/installation/)
- [Settings](/rexsnow/configuration/overview/)
- [Snow regions](/rexsnow/guides/regions/)
