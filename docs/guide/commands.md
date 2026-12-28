# Commands

The operator commands, for setting values and checking files.

All need op level 2.

- `/equivalentaccess check` lists the files and datapack files that do not work, and what values, coins, skills and `bestiary.json` leave out. Other left-out entries are in the log.
- `/equivalentaccess value set <item> <copper>` gives an item a value, written to `values.json`.
- `/equivalentaccess value reset <item>` takes that entry out again.
- `/equivalentaccess value remove <item>` stops the item being traded.
- `/equivalentaccess learn <set> [players]` teaches a knowledge set.
- `/equivalentaccess bestiary edit <creature>` creates the creature's file.
- `/equivalentaccess bestiary info <creature>` shows its settings and where each comes from.
- `/equivalentaccess bestiary check` lists what does not work in the Bestiary files.
- `/equivalentaccess shop check <shop>` lists what does not work in a shop file.
