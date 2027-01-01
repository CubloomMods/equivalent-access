# Changing the look

What a resource pack can replace.

The mod comes in the Minecraft look, with three more in the game's **Resource Packs** menu: Archive, Brass workshop and Tech panel. A modpack can turn one on for its players the usual way.

A resource pack replaces any of these, with no change to the mod:

| File under `assets/` | What it is |
|---|---|
| `equivalent_access/textures/gui/sprites/codex/*.png` | Window, slots, sell slot, search box, tabs, scrollbar, star, padlock and sparkle |
| `equivalent_access/codex_theme.json` | Text and line colours, as `#RRGGBB` or `#AARRGGBB`, and the Chronicle's fades and animations, below |
| `equivalent_access/textures/font/coins.png` | The coin pictures, 8x8 each, in a row: gold, silver, copper, platinum, emerald, diamond |
| `equivalent_access/textures/item/*.png` and `textures/block/codex_table_*.png` | Item icons and the Codex Table; each look brings its own |
| `equivalent_access/textures/gui/sprites/chronicle/*.png` | The Chronicle's scenes, see [Chronicle](chronicle.md) |
| `equivalent_access/lang/*.json` | All wording |
| `equivalent_access/models/item/keepsake/<story>.json` | The Keepsake of one story, see below |
| `equivalent_access/models/item/summon_sigil/<mod>/<creature>.json` | The sigil of one creature |
| `equivalent_access/models/item/knowledge_scroll/<set>.json` | The scroll of one knowledge set |
| `equivalent_access/sounds.json` | Every sound the mod plays, also of using a sigil, a voucher or a scroll |

## A picture for each story, creature or set

Add an item model named after the id, and the picture it shows. Without one, the item keeps its shared picture.

`assets/equivalent_access/models/item/keepsake/roxy_lessons.json`:

```json
{ "parent": "minecraft:item/generated", "textures": { "layer0": "equivalent_access:item/keepsake/roxy_lessons" } }
```

The picture goes in `assets/equivalent_access/textures/item/keepsake/roxy_lessons.png`. A creature's id is a folder and a
file: `minecraft:zombie` is `summon_sigil/minecraft/zombie.json`.

## Colours and animations

The Chronicle reads these from `codex_theme.json` too:

| Key | Meaning | Default |
|---|---|---|
| `fade` | The wash over the icon of a story not yet owned | `#A0E9D9B0` |
| `icons` | Item icons the mod picks by itself: `{ "tab.collection": "minecraft:book" }`, see below. | none |
| `badges` | The colors of a source drawn as its first letter | six |
| `tabJoin` | How far the open tab reaches down over the window's frame, 0 to 8 | 2 |
| `lockedVeil` | The shade over a locked skill | `#99140C08` |
| `noMetal` | The coin of a group that has earned none | `#5A4636` |
| `card`, `cardOff`, `cardLine` | A row's card, one not yet yours, and its edge | parchment tones |
| `track` | The empty part of a bar | `#382808` |
| `barFill`, `barNext` | Bars toward a sigil or a full store, and toward a kill milestone | green, blue |
| `barFull`, `barSilver`, `barCopper` | A full store or a gold group, and silver and copper groups | gold, silver, copper |
| `focus` | The frame around what the keyboard is on, on the Skills page | `#FFFFFF` |
| `faint` | Writing for what is not yet yours | `#99806850` |
| `fadedScene` | A tint over a scene before it inks in; its alpha says how much shows | `#66FFFFFF` |
| `inkTicks` | Ticks a first scene takes to ink in; `0` for none | 24 |
| `stampTicks` | Ticks the ink scatters after a purchase; `0` for none | 14 |
| `coinTicks` | Ticks collected coins fly; `0` for none | 24 |
| `coinsOfAKind` | The most coins of one metal that fly, up to 20 | 5 |

The keys of `icons` are `tab.<id>` (`collection`, `bestiary`, `skills`, `chronicle`, `compasses` or a shop's id) and `need.<kind>` for a requirement line (`coins`, `earned`, `income`, `stories`, `killed`, `walked`, `rank`, `mined_tag`), `seal` for a rank seal's card, and `compass.stored` and `compass.carried` for the dye that says where a compass is (grey and lime by default). `sell` is the faded item in the empty sell slot; without it the lowest coin shows there.

Buttons and the search box are Minecraft's own, so a pack restyles them the vanilla way.

Players turn the sounds or the price tooltips off, or change the volume, in the mod's settings or `config/equivalent_access-client.toml`.
