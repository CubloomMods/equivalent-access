# Skills

Schools of skills players buy with coins, one file a school.

One file per school in `config/equivalent_access/skills/`; the file name is the school's id. The mod has six vanilla schools; a file of the same name changes one, and `{ "remove": true }` takes it out. Without a school there is no Skills page.

```json
{ "name": "Water", "icon": "minecraft:water_bucket", "color": "#3C80C8", "order": 1,
  "facts": { "know": "neoforge:attachments.\"mod:magic\".knowledge.water" },
  "ranks": [
    { "id": "elementary", "name": "Elementary", "color": "#5C9C4C",
      "seal": { "price": { "perMissing": 60, "fact": "know", "target": 10 },
                "commands": ["mod knowledge water set 10"], "verify": [{ "fact": "know", "min": 10 }] },
      "skills": [ { "id": "ball", "name": "Water Ball", "icon": "minecraft:snowball", "price": 1200,
                    "commands": ["mod spell give mod:water_ball"] } ] } ] }
```

| Field | Meaning |
|---|---|
| `name`, `icon`, `color`, `order` | How the school looks and where it sits. `icon` is an item id or a whole item stack |
| `facts` | Names for places in the player's saved data, as in a shop file |
| `ranks[].id` | Required and unique in the school; a bought seal is saved under it |
| `ranks[].name`, `color` | The rank's tab |
| `ranks[].seal` | Optional. What opens the rank; without it the rank is open |
| `seal.verify` | While it holds the rank is open, however it came to hold. Without it, the seal is open once bought |
| `seal.commands` | Run when the seal is bought. A seal with `verify` and no `commands` is not sold: it only opens by itself |
| `skills[].id` | Unique in the school; purchases are saved under it |
| `price`, `requires`, `commands`, `verify` | As in a shop file, see [A shop file](shops.md#a-shop-file) |
| `skills[].after` | Ids of skills of the same school that must be owned first |
| `skills[].reapply` | Runs the commands again after a death or a return from the End |
| `skills[].also` | The id of the skill's second school, named on the card and opened by clicking it |
| `skills[].button` | Optional. Your own button on the card: see below |
| `skills[].note` | A few words beside the price |
| `skills[].description`, `chant` | What the skill does and the words spoken to use it: a text or a language key |
| `skills[].effects` | Short lines shown in place of the description: `{ "icon": "minecraft:water_bucket", "text": "Puts out fire" }`. The text may use Minecraft's `§` colour codes |
| `skills[].noteIcon` | An item drawn before the note |
| `seal.description` | A text or language key about the rank, above the rows of the skills it opens |

A skill or seal opens in a panel beside the window. Left and Right step to the next one, the mouse wheel or
Page Up and Page Down scroll a long text, and buying takes a second press.

The panel shows each missing requirement with its icon, name, `have / need` and a bar, and each met one as a
small chip.

| Requirement | Counts |
|---|---|
| `{"stat": "killed:minecraft:zombie", "min": 20}` | that creature defeated |
| `{"stat": "killed", "min": 100}` | any creature defeated |
| `{"stat": "mined:minecraft:diamond_ore", "min": 5}` | that block mined |
| `{"stat": "mined:#minecraft:logs", "min": 64}` | any block of a tag mined |
| `{"stat": "walked", "min": 5000}` | blocks walked, sprinted or sneaked |

- These count the player's whole history in the world, and shops and rewards can use them too.
- A block that is placed and mined again counts again.
- Any requirement of a skill or seal may set `"icon"`, an item id or a whole item stack.
- A long name wraps: keep `label` short.

A button of your own, above **Buy**, opens a school or runs commands:

```json
"button": { "label": "Go to Blade", "school": "blade" }
"button": { "label": "Say it", "commands": ["say %player% asked"] }
```

- Its commands run on the server with full permission, each time it is pressed, whether or not the skill is owned.
- It costs nothing, and a long label is cut off.

- A skill is owned once bought, or while its `verify` holds.
- A seal without `verify` is sold only while the rank below is open.
- Attribute bonuses given by command are lost on death and on a return from the End, so give them `reapply`.
- A bonus to maximum health comes back with full health after a death, and with the health held after the End.
- A pack that removes a bought skill keeps its bonus until the player's next death.
- At most 12 schools, 7 ranks a school and 13 skills a rank; more are logged and left out.
- On the front page a school's line fills with its colour by the share of its skills owned.
- The sides of its box light by the share of ranks reached; a school without seals has none.
- A green dot marks a school or rank where something can be bought now.
- Search finds skills by name in every school.

A resource pack changes the sprites under `textures/gui/sprites/skills/` (`tier.png` is the lit box side, tinted with the school\'s colour), the colours of `codex_theme.json` and the words starting `skills.equivalent_access` in the language files.
