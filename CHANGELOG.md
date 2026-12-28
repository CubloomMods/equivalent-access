# Changelog

## Unreleased

Nothing from earlier versions is carried over: saves, ids, commands and config files changed.

### Added

- Three more looks in the Resource Packs menu: Archive, Brass workshop and Tech panel, each with its own items.
- Compasses show on their rows, with a grey or lime dye to take or put back.
- A question mark on the Compasses, creature and Estate pages explains the clicks.
- `/equivalentaccess check` lists what does not work in the config files and datapacks.
- A new install gets five generators with animated scenes, six skill schools and three rewards.
- Kill milestones pay coins once and leave sigil prices alone.
- A pack can set one to four coins in `economy.json`, as pictures or symbols.
- Pointing at a shortened balance shows the full amount.
- The open Codex tab joins the window and shows its name.
- Resource packs can change tab, requirement and sell slot icons, badge colors and the locked shade.
- Compass headings take their icons from `compasses.json`.
- `builtInValues` in `values.json` turns the mod's own item values off.
- Datapacks can ship the server's config files, and the config folder wins over them.
- A Codex of our own: sell an item to learn it, then buy it back with coins.
- A craftable Codex Table that opens the Codex.
- A Codex Tablet, crafted from a table, that opens the Codex anywhere.
- `access.json` turns each way of opening the Codex on or off.
- Values for every obtainable vanilla item, crafted items priced from their recipes.
- `values.json` changes item values, and `economy.json` the buy and sell percentages.
- Gold, silver and copper coins with icons.
- Favourite items, search by mod and price tooltips on every item.
- Locks against selling: one single item when it does not stack, otherwise every one of its kind.
- Commands to set, reset or remove an item's value.
- A Bestiary page listing the creatures you have met, with heads, search and filters.
- A page per creature with its picture, health, attack, kills and drops seen.
- Resource packs can describe creatures and restyle the Bestiary.
- Sigils of unlocked creatures can be bought, priced from what the creature drops.
- The warden and the elder guardian drop trophies worth 8 and 3 gold.
- Arrow keys, right-click and a draggable scrollbar move around the Bestiary.
- Kill milestones make a creature's sigils cheaper, and packs set them.
- Milestones can pay coins and run commands.
- Drops show their chance and value, and packs set what unseen ones reveal.
- A notice says when a sigil unlocks.
- Buying a sigil sounds and says how many, or why not.
- Creatures can be pinned to the top of the Bestiary.
- Commands to create, explain and check creature settings.
- Kills of every creature are counted per player, summoned ones apart.
- `bestiary.json` and one file per creature configure sigils and their drops.
- `sells_as` in `values.json` makes an item trade as another one.
- Potions, tipped arrows and enchanted books sell as glass bottle, arrow and book.
- Modded containers with things inside cannot be sold; uncheckable ones warn first.
- A confirmation before selling a filled, damaged, enchanted or renamed item.
- Coin and page-turn sounds, with a client setting.
- A Minecraft look that a resource pack can replace.
- An Estate journal: a page per holding with what it yields and when it pays back.
- Holdings store coins up to a set number of minutes, until collected one or all.
- Buy one, ten or all affordable holdings at once.
- Packs set tiers for owning many of a holding: more yield, storage and cheaper growth.
- Animated scenes that grow with a holding, replaceable by resource packs.
- A count on the Estate tab says how many holdings are full.
- A notice says when a holding fills.
- Packs can limit how many of a holding a player owns.
- The first of a holding is bought from the index, and purchases and collecting are animated.
- Hovering "Collect all" shows what each holding adds.
- The Estate works with Tab, Enter and the narrator.
- Page turns, filters, favourites, locks and refused clicks have sounds.
- A Skills page: a wheel of schools, one ring a rank, bought with coins.
- Rank seals that open a rank's skills, bought or earned.
- Skill cards show each requirement with its progress, and packs can add their own button.
- Requirements can count mined blocks, defeated creatures and blocks walked.
- Packs write one file per school; a new install gets four vanilla schools.
- Buying a skill or shop entry shows no command replies in chat.
- Skills can be searched, used by keyboard and narrator, and restyled by resource pack.
- A Compasses page sells a compass for each kind of place, by source, dimension and category.
- A bought compass is yours alone, kept in the Codex, taken out and returned for free.
- A compass can hang in an item frame as decoration, its needle still pointing.
- Selling sends coins flying to the balance, which counts up.
- Each use searches again, spins the needle and says how far, or that the place is new.
- Categories, sources and the whole collection earn coins; packs set the copper and silver shares.
- Packs can set the icons of the Compasses page's source and dimension lists.
- A place in `compasses.json` can set the dimensions it is listed and used in.
- Packs set the places and prices, and resource packs replace each compass's art or whole model.
- Favourite places stay on top of the list.
- A page per place shows its danger, who is there and what can be found.
- Packs can sell compasses to places another mod's command finds, such as Steadings landmarks.

### Removed

- `summon.json`; creature settings replace it.
- The Surveyor's Compass and `locator.json`; compasses and `compasses.json` replace them.
- The ProjectE dependency, its Transmutation screen in the Codex and EMC.

### Changed

- Example configs are written only on a new install, so a deleted file stays deleted.
- Generators are now holdings, set with their income in `estate.json`.
- Shops, holdings, vouchers, compasses, scrolls and rewards use coins and our learned items.
- The server refuses a shop or Estate purchase unless the Codex is open.
- `emc_voucher_*` items are now `coin_voucher_*`, with the `coins` component.
- Summoned creatures drop what they picked up or were given, but not ordinary spawn gear.
- Config fields: `baseEmcPerMinute` is `baseIncome` in `estate.json`, and a reward's `emc` is `coins`.
- `milestones.json` is now `rewards.json`, with its list named `rewards`.
- `milestones.json` is now `rewards.json`, with its list named `rewards`.
- The locator's `emcCost` is `cost`.
- The `generators` statistic is now `holdings`.
- The Generator Deed is now `holding_deed`, with the `holding` component.
- `intervalTicks` and `intervalSeconds` are gone; income is paid once a second.
- The `emc` statistic is now `coins`.
- Config changes are picked up within a second.
- A wrong holding or a repeated shop entry is skipped and logged, and the rest still load.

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
