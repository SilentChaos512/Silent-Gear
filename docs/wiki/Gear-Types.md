> **Applies to:** Silent Gear 4 (MC 1.21.1 and later).

Gear types are used to classify gear items for certain purposes. Example uses include assigning textures and blacklisting parts for gear crafting. There is a gear type for each item, but there are also broader categories so you do not need to list out every single item. Mods can add additional gear types.

Gear type identifiers are like most others in Minecraft, requiring both a namespace and path (e.g. `silentgear:harvest_tool`).

## List

Includes all gear types added by Silent Gear, all of which are under the `silentgear` namespace (not shown below). Items from other mods will likely have one of these types as their "parent". Gear types will "match" with themselves or their parent(s). The types of all gear items share "all" as a common parent.

- all
    - tool
        - fishing_rod
        - harvest_tool
            - axe
            - excavator
            - hammer
            - hoe
            - mattock
            - paxel
            - pickaxe
            - prospector_hammer
            - saw (or lumber_axe in 1.15.2)
            - shears
            - shovel
            - sickle
        - weapon
            - melee_weapon
                - dagger
                - katana
                - knife
                - mace
                - machete
                - spear
                - sword
            - ranged_weapon
                - bow
                - crossbow
                - slingshot
            - hybrid_weapon
                - trident
                - throwing_weapon
                    - tomahawk
        - shield
    - projectile
        - arrow
    - armor
        - boots
        - chestplate
        - elytra
        - helmet
        - leggings
    - curio
        - bracelet
        - ring
        - necklace
- none - Matches nothing. Mostly just used internally.
