# Chronicle

Stories that earn coins over time, set in `chronicle/stories.json`.

Players see them as the Estate and its holdings, and the keepsake item as the Holding Deed. A resource pack can rename all three.

`chronicle/stories.json` holds the whole Chronicle:

```json
{ "baseIncome": 0, "capMinutes": 120,
  "stories": [
    { "id": "mine", "name": "Iron Mine", "icon": "minecraft:iron_pickaxe",
      "baseCost": 12000, "incomePerMinute": 900, "costGrowth": 1.15,
      "capMinutes": 240, "scene": "equivalent_access:mine",
      "tiers": [ { "at": 10, "percent": 25, "capMinutes": 300, "costGrowth": 1.10 },
                 { "at": 25, "percent": 25, "capMinutes": 360 } ] } ] }
```

| Field | Meaning |
|---|---|
| `capMinutes` (the file) | How many minutes of its income a story stores. Default 120, `0` for no cap. |
| `bulkAmount` | How many the middle seal buys, at most `mostPerPurchase`. Default 10. |
| `mostPerPurchase` | The most one purchase buys, up to 10000. Default 1000. |
| `listedInHover` | Stories named when hovering "Collect all", up to 20. Default 8. |
| `baseCost`, `costGrowth` | The next one costs `baseCost * costGrowth^owned`. |
| `incomePerMinute` | Money each one yields a minute. |
| `tiers` | Optional. What changes from `at` owned: see below. |
| `tiers[].percent` | Added to the yield. Percentages of the tiers reached add up. |
| `tiers[].capMinutes` | The new storage time. It does nothing on a story whose cap is `0`. |
| `tiers[].costGrowth` | The new growth, for later buys only, so a price never drops. |
| `capMinutes` | Optional. Overrides the file's `capMinutes` for this story; `0` pays straight to the balance. |
| `maxOwned` | Optional. The most of this story a player can own, at least 1. Without it there is no limit. |
| `scene` | Optional. The picture of its page; without one it shows a workshop with the icon on its sign. |

- A `name` of about 16 letters fits the page header; the index cuts a longer one.
- A story stores coins until its owner collects them, one story at a time or all together.
- The Chronicle tab shows how many stories are full, and a notice says when one fills.
- The first of a story is bought by clicking it on the index, and only owned stories have a page.
- It fills while the server runs, also while its owner is offline, and stops at its cap.
- A new rate or cap also applies to the time since the story was last collected or bought.
- Changing a cap to `0` pays what was stored to the balance, once the owner is online.
- Buying is never refused by the cap: more stories raise it.
- At `maxOwned` nothing more can be bought, a keepsake is kept, and lowering it takes nothing away.
- `baseIncome` is money a minute for everyone, paid straight to the balance.
- A scene `mod:name` is four 152x52 sprites, `assets/mod/textures/gui/sprites/chronicle/name_1.png` to `name_4.png`.
- To make one move, stack its frames top to bottom in the PNG and add `name_1.png.mcmeta` beside it, as below.
- It grows to the next picture at each tier, or at 10, 25 and 50 owned without tiers.
- The mod brings `equivalent_access:` `farm`, `lumber_camp`, `fishery`, `mine`, `trading_post` and `workshop`.

```json
{ "animation": { "width": 152, "height": 52, "frametime": 3 } }
```

`frametime` is how many ticks each frame stays, and a PNG without the `.mcmeta` file stays still.
