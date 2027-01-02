# Changelog

## Unreleased

### Fixed

- Other mods' buttons above the window, such as a quest book's, work from the Codex.
- An Estate scene starts from its beginning when its page opens and when one is bought.
- A moving Estate scene no longer shows as stripes when GeckoLib is installed.
- The first Codex opened after joining has all its tabs, instead of adding them a moment later.
- The words of the sale question and of the notice over the grid no longer smear on the page.
- Behind the sale question, items no longer light up or show their price over it.
- An open Bestiary shows new sigil prices when `sigilPrice` changes.
- A creature without a sigil shows no fixed price when its drops cannot be read.

### Added

- A value rule's `field` can name a place in a list, such as `materials.0`.
- A skill can carry a `description` and a `chant`, each a text or a language key.
- A seal can carry a `description`, a text or a language key.
- A skill can carry `effects`, short lines with an icon, and a `noteIcon`.
- Each skill of the six default schools shows short effect lines with icons.
- A resource pack can picture each holding's Holding Deed, creature's Summoning Sigil and knowledge set's Knowledge Scroll.
- The sounds of using a sigil, a voucher and a scroll can be replaced in `sounds.json`.

### Changed

- The rule `summonedCreaturesDamageBlocks` is under "Equivalent Access" on the Game Rules screen.
- The world settings are game rules, set at world creation or with `/gamerule`.
- With the table, tablet and key all off, the key still works.
- "Generator income" is now "Estate income", and its rule `estateIncome`.
- Game rules switch Estate, Bestiary, Skills and Compasses on or off.
- A creature or mod can set `pricePercent`, which scales its sigil's worked out price.
- `bestiary price`, `percent` and `reset` set a creature's sigil price by command.
- `/eqa` is short for `/equivalentaccess`.
- `generated/examples/` holds a creature file and a shop file to copy.
- Breaking: the Bestiary's `enabled` setting is replaced by the `bestiaryEnabled` game rule.
- The Mods screen's "World" page is "New worlds" and sets what new worlds start with.
- Breaking: world settings are not kept; packs rename `equivalent_access-server.toml` to `-common.toml`.
- With `sellPercent` over 75, sigils cost more, so that farming earns only the set margin.
- The sale question names each item in full, as its tooltip does.
- A long note in the skill panel wraps under the price instead of being cut.
- Clicking the grid with an item from your inventory sells it; a just-bought one stays.
- Nothing is written over the Codex grid; an empty Codex says how to fill it in the search box.
- Why a trade failed shows as a small tag by the mouse, not a strip over the grid.
- The words for a failed trade are shorter, such as "Locked" and "Too expensive".
- Selling something that cannot be bought back asks first, and its tooltip warns in red.
- A skill or seal opens in a panel beside the window, so that the ring stays whole.
- Arrow keys move the panel to the next skill or seal.
- A seal's panel lists the skills it opens; click one to open it.
- Short of coins, the price turns red and the button says how many are missing.
- A locked buy button says what is missing.
- A missing requirement is a tile with icon, numbers and bar; met ones are small chips.
- A requirement's `icon` may be a whole item stack.
- The panel header shows the picture, school colour, price and note badges, and a boxed chant.
- Ids, files and commands now say chronicle, story and keepsake; players still see Estate.
- Breaking: nothing from earlier versions is read.
- Breaking: the item `holding_deed` is now `keepsake`, and its component `holding` is now `story`.
- Breaking: `estate/holdings.json` is now `chronicle/stories.json`, and its list `holdings` is `stories`.
- Breaking: statistic `holdings` is now `stories`, and saved `holdings_owned` is `stories_owned`.
- Breaking: translation keys, sounds and scene pictures named `estate` or `holding` are renamed.

## 0.2.1 - 2026-12-30

### Added

- Enchanted books and gear sell for their enchantments.
- World settings on the Mods screen turn the table, the tablet and the key on or off.
- World settings set what selling pays and scale generator income and sigil prices.
- `balance` shows and, for operators, changes coins; `pay` sends them.
- Players without cheats can use `value get`.
- Summoned creatures no longer damage blocks, unless `summonedCreaturesDamageBlocks` is on.
- A switch for flying coins, and price tooltips always, with Shift or off.
- The mod's defaults are readable in `generated/defaults/`, and `defaults.json` turns them all off.
- `countedChance` leaves rare drops out of a sigil's price; they come on top.
- `value set hand` prices the held item or one table line; `value data` shows what can be priced.
- Item values can be split into files under `values/`.
- `each` rules price lists such as enchantments, and a tag can hold rules.
- Rules price variants of one item, such as potions or spell tomes, by their data.
- A `values.json` entry can set `value` and `learns` together.
- `"learns": false` makes an item pay on sale without ever being bought back.
- `value get` and `value report` show what items are worth and why.
- `value learns` sets what selling an item teaches.

### Changed

- A value is the buy price: `buyPercent` and `sellPercent` left `economy/settings.json`.
- A sale never pays more than the buy price.
- `access.json` is gone: set the ways into the Codex in `equivalent_access-server.toml`.
- Config files are grouped by feature. Move your old folder aside: old paths are not read.
- Old files in `skills/` are still read, so copies from 0.2.0 keep the old goals and prices.
- A file over a datapack's changes single fields of an entry; `[]` empties a list.
- Defaults stay inside the mod; the config folder holds only your changes.
- Delete config files you never edited: old full copies keep the old numbers.
- Datapack files follow the same new paths.
- The economy is rebalanced at about ten times the old numbers.
- Twenty of each generator earn about what mining does.
- Coin vouchers hold ten times as much.
- Generators store two hours, and up to six as you own more.
- One `check` covers everything; `shop check` and `bestiary check` are gone.
- `check` names unknown files and settings in the config folder.
- `value set` and `value remove` keep the rest of an entry.
- Value commands change the file that holds the entry.
- `sells_as` is gone: write `learns` in your `values.json` instead.
- Server and players must both update: the price message between them changed.
- `value set` and the Bestiary's price show your coins instead of copper.

### Fixed

- An item crafted from one that stands for another now gets a value.
- A sale or a voucher that would pass the largest balance is refused instead of losing coins.
- Buying holdings with fast clicks no longer stalls.
- A compass is bought with one click, like everything else.
- The compass filters can be read in every look.
- A held compass says how far its place is, as does its tooltip.
- The skill sheet closes with its cross or a click above it.
- Only the Fleet upgrades ask for walking; the Logs line shows an axe.
- The sell slot looks like the other slots, with its faded coin, instead of solid red.
- The notices switch shows its name instead of a translation key.

## 0.2.0 - 2026-12-28

Nothing from earlier versions is carried over: saves, ids, commands and config files changed.

### Added

- A Codex of our own: sell an item to learn it, then buy it back with coins.
- A craftable Codex Table, and a Codex Tablet that opens the Codex anywhere.
- `access.json` turns each way of opening the Codex on or off.
- Gold, silver and copper coins; a pack can set one to four of its own.
- Values for every obtainable vanilla item, crafted items priced from their recipes.
- `values.json` changes item values or turns the built-in ones off.
- `economy.json` sets the buy and sell percentages.
- `sells_as` in `values.json` makes an item trade as another one.
- Potions, tipped arrows and enchanted books sell as glass bottle, arrow and book.
- Favourite items, search by mod and price tooltips on every item.
- Locks against selling: one single item when it does not stack, otherwise every one of its kind.
- A confirmation before selling a filled, damaged, enchanted or renamed item.
- Modded containers with things inside cannot be sold; uncheckable ones warn first.
- An Estate journal: a page per holding with what it yields and when it pays back.
- Holdings store coins for a set time until collected, and are bought one or many at once.
- Packs set tiers and limits for owning many of a holding.
- Holdings have animated scenes, and a notice says when one is full.
- A Bestiary of the creatures you have met, with a page for each, search and pinning.
- Sigils of unlocked creatures can be bought, priced from what the creature drops.
- Kill milestones pay coins; packs set them, with commands or sigil discounts.
- The warden and the elder guardian drop trophies worth 8 and 3 gold.
- `bestiary.json` and one file per creature configure sigils and drops.
- A Skills page: a wheel of schools with ranks, bought with coins, one file per school.
- Skill requirements show progress and can count mined blocks, defeated creatures and blocks walked.
- A Compasses page sells a compass for each kind of place, kept in the Codex.
- A compass leads to the nearest of its places and can hang in an item frame.
- Each place has a page showing its danger, who is there and what can be found.
- Completing a category, a source or every compass earns coins.
- Packs set places and prices, including places another mod's command finds, such as Steadings landmarks.
- A Minecraft look, and Archive, Brass workshop and Tech panel in Resource Packs.
- Resource packs can restyle every page, its icons, art and sounds.
- Sounds for coins, pages and clicks, with a client setting.
- Datapacks can ship the server's config files, and the config folder wins over them.
- Commands to set values and to check config files and datapacks.
- A new install gets five holdings, six skill schools, compasses and three rewards.

### Changed

- The Codex is now the mod's own window, without ProjectE's Transmutation screen.
- Shops, holdings, vouchers, scrolls and rewards use coins and our own learned items.
- Generators are now holdings, and `income.json` and `generators.json` are now `estate.json`.
- `baseEmcPerMinute` is now `baseIncome`, and a reward's `emc` is now `coins`.
- `intervalTicks` is gone; income is paid once a second.
- `milestones.json` is now `rewards.json`, with its list named `rewards`.
- The `emc` statistic is now `coins`, and `generators` is now `holdings`.
- EMC Vouchers are now Coin Vouchers, `coin_voucher_*` with the `coins` component.
- The Generator Deed is now `holding_deed`, with the `holding` component.
- Summoned creatures drop what they picked up or were given, but not ordinary spawn gear.
- Buying a shop entry shows no command replies in chat.
- The server refuses a shop or Estate purchase unless the Codex is open.
- Example configs are written only on a new install, so a deleted file stays deleted.
- A wrong holding or a repeated shop entry is skipped, and the rest still load.

### Removed

- The ProjectE dependency and EMC.
- `summon.json`; creature settings replace it.
- The Surveyor's Compass and `locator.json`; compasses and `compasses.json` replace them.

### Fixed

- An error from a modded creature or a command no longer breaks the whole action.
- The server log no longer names the player who earns a reward.
- A failed purchase whose refund is refused now says your payment was not returned.

## 0.1.0 - 2026-12-22

### Added

- Codex: a tabbed window over ProjectE's Transmutation menu, opened by its own key (default apostrophe).
- Estate: buy virtual generators with EMC for passive income. Generator Deeds grant one.
- Shops: each file in `config/equivalent_access/shops/` is a tab selling items for EMC.
- Shop entries can have unlock conditions and purchase limits.
- Shop entries can run commands instead of giving an item, refunded when a command fails.
- Shop entries can require saved player data, and prices can follow the player's progress.
- Milestones grant knowledge, run commands and show a message when a player reaches a goal.
- Milestones can complete an FTB Quests custom task and show its progress.
- EMC Vouchers in five tiers, and Knowledge Scrolls that teach item sets.
- Summoning Sigils that summon whitelisted creatures where you click, with configurable drops.
- Surveyor's Compass, which finds the nearest structure.
- `chat_filters.json` hides chat lines matching your patterns.
- Commands: `/equivalentaccess learn` and `/equivalentaccess shop check`.
