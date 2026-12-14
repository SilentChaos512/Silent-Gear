> **Applies to:** Silent Gear 4 (MC 1.21.1 and later), except where noted.

## Check your logs first

The logs will give you clues when something fails. Don't forget to _load a world first_, as most files are loaded after the world starts loading, same as other data pack resources.

Silent Gear should never crash (keyword being _should_) because of malformed JSON files. Such files will either be ignored or partially loaded, to whatever extent the mod is able to do so.

## Missing parts/traits, cannot craft gear

This lovely bug is caused when something goes wrong when loading data files, usually in another mod. This causes all files that would have loaded after the error to not load, including files from unrelated mods.

**You can identify the problem by searching your log file for "Failed to reload data packs".** The stacktrace after that will usually mention the offending mod.

## Invalid data pack files

Since 4.4.2, a material, part or trait file that Silent Gear can't read is skipped instead of stopping the rest of the data pack from loading. The skipped files are listed in chat when you join a world, and the reason is in the log.

Since 4.3.1, a material whose ingredient uses a tag that doesn't exist (for example, from a mod that isn't installed) is removed and reported in the log and chat, instead of disconnecting players. If a tag might not exist, use the `silentgear:optional_tag` ingredient type; see [Materials](Materials#tags-that-might-not-exist).

## Or if all else fails...

You can ask me on my Discord server: https://discord.gg/Adyk9zHnUn. Please do not direct message (DM) me. But you will get a response to questions in the `#silent-gear` or `tech-support` channels.

If you are sure something is actually broken or you feel it could be improved, open a new issue on the [issue tracker](https://github.com/SilentChaos512/Silent-Gear/issues). Issues are the best way to ensure bugs get fixed.
