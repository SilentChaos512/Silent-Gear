Notes for anyone adding content to Silent Gear from their own mod. For data packs, start with [Materials](Materials-(1.21-and-up)), [Gear Types](Gear-Types) and [Part Types](Part-Types).

## Silent Gear 4 (Minecraft 1.21 and later)

Silent Gear now uses registries for anything not directly loaded from a JSON file. Part types, gear types, trait effect types, and more are now registries. Simply create a `DeferredRegister` with the appropriate registry in `SgRegistries` and register your new objects!

## Older versions

If you want to add new parts or traits with your mod, the process is very similar to creating a data pack. Just create the part/trait JSON files and make sure they are in the [correct location](Gear-Parts#adding-parts).

If you are adding a new part type or none of the existing trait types do what you need, ~~you will need to register a new serializer for them. See the `register` method in `PartSerializers` and `TraitSerializers`.~~ Creating a new [part type](Part-Types) as soon as your mod begins constructing should also register the serializer for you. The concept is very similar to vanilla's recipe serializers and the like.
