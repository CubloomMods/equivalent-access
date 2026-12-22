# Architecture

## Principle
Each feature is a **slice** that owns everything it needs: registrations, logic, client code, data. Slices do not reach into each other, except through a small public API (for example `Ledger` and `PlayerStats`). The mod entry point (`EquivalentAccess`) only composes slices.

```
core/          EquivalentAccess (@Mod entry)   FeatureSlice (interface: name / registerCommon / registerClient)
               ConfigFile<T>, ConfigDirectory<T> (typed JSON under config/equivalent_access/, hot-reloaded, sample written if missing)
               PlayerStats (emc | income | generators | earned, used by milestones and shop unlocks)
core/hub/      HubTab (id, title, icon, order, panel factory), HubTabs (client registry), CodexPanel (one tab's content),
               CodexHost (what a panel may ask of the window), TabBarWidget, Fmt (number formatting)
condition/     Requirement (sealed: Stat, Minimum, Below, Known, Lacks), Requirements (parse and evaluate JSON conditions), FactSource (what a condition may ask
               about a player), PlayerFacts (the game adapter: one lazy snapshot of the player's saved data), Numbers. Used by shops; milestones are next.
projecte/      ProjectEBridge: the ONLY class that touches ProjectE's player data (EMC add/remove, learn an item)
transmutation/ TransmutationSlice, OpenTransmutationPayload, TransmutationOpener (server: opens ProjectE's own menu),
               TransmutationKeyClient (client: the Codex key, the Transmute tab, the screen swap), CodexRequest (which screen the key asked for),
               CodexScreen (the window), ExchangePanel (ProjectE's slots in our layout)
income/        IncomeSlice, Ledger (public API: owned, rate, earned, buy, grant), Generator, GeneratorCatalog (generators.json),
               IncomeService (pays base + generators every few ticks, with a lossless carry), GeneratorDeedItem,
               LedgerPayloads / LedgerService (network), client/EstatePanel + LedgerClient (Estate tab)
shop/          ShopSlice, Shop (parsed shops/*.json), ShopCatalog, Price (fixed, or per missing unit of a fact), ShopService (state, purchases, limits), ShopPayloads, purchase/PurchaseFlow (charge, commands, verify, refund),
               ShopCommand (/equivalentaccess shop check), client/ShopClient + ShopPanel (one Codex tab per shop file)
voucher/       VoucherSlice, EmcVoucherItem (five tiers, data component equivalent_access:emc)
knowledge/     KnowledgeSlice, KnowledgeScrollItem, KnowledgeSetRepository, KnowledgeCommand
milestone/     MilestoneSlice, MilestoneService (statistics every 2 s, saved-data conditions every 5 s, one lazy snapshot per player per pass), MilestoneSet (milestones.json: shared facts + milestones),
               Milestone (conditions -> knowledge set + commands + message, once per player)
summon/        SummonSlice, SummonSigilItem, SummonService (a sigil summons where you click and stacks to 64, whitelist in summon.json; marks what it summoned), SummonedLoot (no drops from those when summon.json says noLoot)
locator/       LocatorSlice, SurveyorCompassItem, LocatorService (nearest structure; locator.json: EMC cost, radius)
```
Adding a feature = add a package with a `*Slice implements FeatureSlice` and list it in `EquivalentAccess`.

## The Codex window
ProjectE's Transmutation menu is opened by the server as usual. On the client, `ScreenEvent.Opening` swaps ProjectE's `GUITransmutation` for `CodexScreen`, built on the same menu, but only for the screen the Codex key asked for (`CodexRequest`: one screen, within 5 seconds), so the Transmutation Table and tablet keep ProjectE's own. The window draws ProjectE's slots at its own positions and routes clicks with `slotClicked`, so burning, learning, EMC rules and syncing stay ProjectE's.

Why the screen and not the menu: slot positions are `final`, and the server tells the client which menu type to build (ProjectE's), so a custom menu can never reach the client. Replacing only the screen is the part we control.

Other tabs are `CodexPanel`s registered by their slices, so switching tabs is instant: the menu stays open and only the panel changes.

Limits: ProjectE exposes 16 output slots per page (12 regular + 4 fuel, filled in that order by ProjectE) with its own search and page arrows. A larger scrollable catalog would need our own engine.

## Notes worth knowing
- ProjectE's output slots are indexed inside one combined inventory (inputs, lock, burn, unlearn, then outputs), so the first output slot is not index 0.
- Income is configured per minute but paid every `intervalTicks`; a carry counter keeps the fraction.
- FTB Quests parses ids typed in commands as signed 64-bit numbers: ids with the top bit set cannot be targeted by `/ftbquests change_progress` (pack tooling must generate ids below 2^63).
