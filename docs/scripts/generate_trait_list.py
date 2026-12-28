#!/usr/bin/env python3
"""Generate docs/wiki/Trait-List.md from the mod's built-in data files.

Reads the trait, material and part JSON files under src/generated/resources/data,
the English lang file, and the trait effect type descriptions in TraitEffectTypes.java,
and writes the wiki's Trait List. Run it from anywhere:

    python3 docs/scripts/generate_trait_list.py            # write the page
    python3 docs/scripts/generate_trait_list.py --check    # exit 1 if the page is out of date

The page lists the mod's built-in traits only. Traits from other mods and data packs
can be listed in game with `/sgear traits dump_md`.
"""

import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
DATA = ROOT / "src/generated/resources/data/silentgear"
LANG_FILE = ROOT / "src/main/resources/assets/silentgear/lang/en_us.json"
EFFECT_TYPES_JAVA = ROOT / "src/main/java/net/silentchaos512/gear/setup/gear/TraitEffectTypes.java"
OUTPUT = ROOT / "docs/wiki/Trait-List.md"
SOURCE_URL = "https://github.com/SilentChaos512/Silent-Gear/blob/master/src/generated/resources/data/silentgear/silentgear_traits/"

LANG = json.loads(LANG_FILE.read_text(encoding="utf-8"))


def load_json_files(folder):
    for path in sorted(folder.rglob("*.json")):
        yield path, json.loads(path.read_text(encoding="utf-8"))


def text(component, fallback=""):
    """Resolve a text component ({"translate": key} or a plain string)."""
    if isinstance(component, dict):
        if "translate" in component:
            key = component["translate"]
            if key in LANG:
                return LANG[key]
            # Vanilla keys such as block.minecraft.barrier aren't in the mod's lang file
            return fallback or key.rsplit(".", 1)[-1].replace("_", " ").title()
        if "text" in component:
            return component["text"]
    if isinstance(component, str):
        return component
    return fallback


def humanize(resource_id):
    """minecraft:fire_resistance -> Fire Resistance"""
    return resource_id.split(":")[-1].replace("_", " ").title()


def gear_type_name(gear_type):
    path = gear_type.split(":")[-1]
    return LANG.get(f"gearType.silentgear.{path}", humanize(gear_type))


def part_type_name(part_type):
    path = part_type.split(":")[-1]
    return LANG.get(f"part.silentgear.type.{path}", humanize(part_type))


def property_name(prop):
    path = prop.split(":")[-1]
    return LANG.get(f"property.silentgear.{path}", humanize(prop))


def roman(n):
    return {1: "I", 2: "II", 3: "III", 4: "IV", 5: "V"}.get(n, str(n))


def percent(fraction):
    """0.075 -> 7.5%, 0.2 -> 20%"""
    return f"{100 * fraction:.1f}".rstrip("0").rstrip(".") + "%"


def number(value):
    return f"{value:g}" if isinstance(value, float) else str(value)


# ---------------------------------------------------------------- conditions

def condition_text(cond):
    kind = cond.get("type", "").split(":")[-1]
    if kind == "gear_type":
        return LANG["trait.condition.silentgear.gear_type"] % gear_type_name(cond["gear_type"])
    if kind == "material_count":
        return LANG["trait.condition.silentgear.material_count"].replace("%d", str(cond["count"]))
    if kind == "material_ratio":
        return LANG["trait.condition.silentgear.material_ratio"].replace("%d%%", f"{round(cond['ratio'] * 100)}%")
    if kind == "primary_material":
        return LANG["trait.condition.silentgear.primary_material"]
    if kind == "not":
        child = cond.get("value") or (cond.get("values") or [{}])[0]
        return LANG["trait.condition.silentgear.not"] % condition_text(child)
    if kind in ("and", "or"):
        joiner = LANG[f"trait.condition.silentgear.{kind}"]
        return "(" + joiner.join(condition_text(c) for c in cond.get("values", [])) + ")"
    return kind


def conditions_text(conditions):
    if not conditions:
        return ""
    if len(conditions) == 1:
        inner = condition_text(conditions[0])
        return inner if inner.startswith("(") else f"({inner})"
    return condition_text({"type": "silentgear:and", "values": conditions})


# ------------------------------------------------------------------- effects

def effect_type_descriptions():
    """Read the descriptions passed to each effect type in TraitEffectTypes.java."""
    source = EFFECT_TYPES_JAVA.read_text(encoding="utf-8")
    found = {}
    for match in re.finditer(r'register\(\s*"([a-z_]+)"(.*?)"([^"]+)"\s*\)', source, re.S):
        found[f"silentgear:{match.group(1)}"] = match.group(3)
    return found


def effect_lines(effect):
    """Lines describing one effect, in the style of the in-game dump."""
    kind = effect["type"].split(":")[-1]
    out = []
    if kind == "number_property_modifier":
        for prop, mod in effect.get("property_modifiers", {}).items():
            line = f"{property_name(prop)}: {number(mod['base_multiplier'])} * level"
            if mod.get("multiply_damage_ratio"):
                line += " * damage"
            if mod.get("multiply_original_value"):
                line += " * value"
            out.append(line)
    elif kind == "wielder_effect":
        level_text = {"trait_level": "by trait level", "piece_count": "by armor piece count",
                      "full_set_only": "requires full set of armor"}
        for gear_type, potions in effect.get("potion_effects", {}).items():
            out.append(gear_type_name(gear_type))
            for p in potions:
                levels = ", ".join(str(x) for x in p.get("levels", []))
                out.append(f"  {humanize(p['effect'])}: [{levels}] ({level_text.get(p.get('type'), p.get('type'))})")
    elif kind == "attribute":
        for key, mods in effect.get("attribute_modifiers", {}).items():
            gear_type, _, slot = key.partition("/")
            out.append(gear_type_name(gear_type) + (f" ({slot})" if slot and slot != "any" else ""))
            for m in mods:
                values = ", ".join(number(float(v)) for v in m.get("values", []))
                out.append(f"  {m['attribute']}: {m['operation']} [{values}] (by trait level)")
    elif kind == "target_effect":
        for gear_type, by_level in effect.get("effects_by_level", {}).items():
            out.append(gear_type_name(gear_type))
            for level, effects in by_level.items():
                parts = []
                for e in effects:
                    amp = e.get("amplifier", 0) + 1
                    seconds = e.get("duration", 0) / 20
                    parts.append(f"{humanize(e['id'])} {roman(amp)} for {number(seconds)} s")
                out.append(f"  Level {level}: " + ", ".join(parts))
    elif kind == "durability":
        out.append(f"{effect.get('effect_scale', 1)} damage with a {percent(effect['activation_chance'])} chance per level")
    elif kind == "extra_damage":
        targets = {"all": "all mobs", "high_health": "mobs with more than 21 max health",
                   "fire_immune": "fire-immune mobs", "aquatic": "aquatic mobs (`#minecraft:aquatic`)"}
        target = targets.get(effect.get("affected_type"), effect.get("affected_type"))
        if effect.get("affected_type") == "tagged":
            target = f"mobs in `#{effect.get('affected_entities_tag')}`"
        out.append(f"+{number(effect['bonus_damage_per_level'])} damage per level against {target}")
    elif kind == "ignite_target":
        out.append(f"Burns for {number(effect['seconds_per_level'])} seconds per level")
    elif kind == "self_repair":
        amount = effect.get("repair_amount", 1)
        verb = "restoring" if amount > 0 else "losing"
        out.append(f"{100 * effect['activation_chance']:.1f}% chance per level of {verb} {abs(amount)} durability each second")
        out.append("Only works if equipped or in a player's inventory")
    elif kind == "synergy_multiplier":
        multi = effect["multiplier"]
        sign = f"+{number(multi)}" if multi > 0 else number(multi)
        lo, hi = effect.get("range_min"), effect.get("range_max")
        if lo is not None and hi is not None:
            out.append(f"{sign} synergy per level if between {round(lo * 100)}% and {round(hi * 100)}%")
        elif lo is not None:
            out.append(f"{sign} synergy per level if greater than {round(lo * 100)}%")
        else:
            out.append(f"{sign} synergy per level")
        out.append("See [Synergy](Synergy)")
    elif kind == "bonus_drops":
        what = effect.get("matched_items_text_for_wiki", effect.get("ingredient", "items"))
        out.append(f"{round(100 * effect['base_chance'])}% chance per level of dropping "
                   f"{round(100 * effect['bonus_multiplier'])}% more {what}")
    elif kind == "block_mining_speed":
        out.append(f"{'+' if effect['speed_modifier'] > 0 else ''}{round(100 * effect['speed_modifier'])}% mining speed per level on `#{effect['block_tag']}`")
    elif kind == "item_magnet":
        what = effect.get("affected_items_text_for_wiki", effect.get("affected_items", "items"))
        out.append(f"Attracts {what} towards the player")
    elif kind == "negate_damage":
        out.append(f"Reduces \"{effect['damage_type_tag']}\" type damage by "
                   f"{round(100 * effect['negated_damage_scale'])}% per level per armor piece")
    elif kind == "cancel_effects":
        out.append("Cancels these effects: " + ", ".join(f"`{e}`" for e in effect.get("cleared_effects", [])))
    elif kind == "enchantment":
        for ench, levels in effect.get("enchantments", {}).items():
            out.append(f"{humanize(ench)}: [{', '.join(str(x) for x in levels)}] (by trait level)")
    elif kind == "fireproof":
        out.append("The item cannot be destroyed by fire or lava")
    elif kind == "block_placer":
        out.append(f"Places: `{effect['block']}`")
        out.append(f"Durability Cost: {effect.get('damage_on_use', 0)}")
        if effect.get("cooldown"):
            out.append(f"Cooldown: {effect['cooldown']}")
    elif kind == "block_filler":
        fill = effect.get("fill_properties", {})
        target = effect.get("target", {})
        out.append(f"Fills with: `{fill.get('block')}`")
        if target.get("block"):
            out.append(f"Replaces: `{target['block']}`")
        if target.get("tag"):
            out.append(f"Replaces: `#{target['tag']}`")
        size = [2 * fill.get(f"range_{a}", 0) + 1 for a in "xyz"]
        out.append(f"Fill area: {size[0]} x {size[1]} x {size[2]}")
    elif kind == "wind_blast":
        out.append("Creates an explosion similar to a wind charge on attack")
    elif kind == "oxidation":
        stages = effect.get("counter_times_per_stage", [])
        if stages:
            out.append(f"{len(stages)} stages")
    return out


# --------------------------------------------------------------- found on

def collect_sources():
    """Map trait ID -> {"materials": {name: [part types]}, "parts": [names]}."""
    found = {}

    def add(trait_id, kind, name, part_type=None):
        entry = found.setdefault(trait_id, {"materials": {}, "parts": []})
        if kind == "materials":
            types = entry["materials"].setdefault(name, [])
            if part_type and part_type not in types:
                types.append(part_type)
        elif name not in entry["parts"]:
            entry["parts"].append(name)

    for _, mat in load_json_files(DATA / "silentgear_materials"):
        name = text(mat.get("display", {}).get("name"), "")
        for part_type, props in mat.get("properties", {}).items():
            for key, traits in props.items():
                if key.split("/")[0] != "traits":
                    continue
                for t in traits:
                    add(t["trait"], "materials", name, part_type_name(part_type))

    for _, part in load_json_files(DATA / "silentgear_parts"):
        name = text(part.get("display", {}).get("name"), "")
        for key, traits in part.get("properties", {}).items():
            if key.split("/")[0] == "traits":
                for t in traits:
                    add(t["trait"], "parts", name)
    return found


# ------------------------------------------------------------------ output

def build_page():
    descriptions = effect_type_descriptions()
    sources = collect_sources()
    traits = []
    for path, trait in load_json_files(DATA / "silentgear_traits"):
        trait_id = "silentgear:" + path.relative_to(DATA / "silentgear_traits").with_suffix("").as_posix()
        traits.append((text(trait.get("name"), trait_id), trait_id, path.name, trait))
    traits.sort(key=lambda t: t[0].lower())

    lines = [
        "> **Applies to:** Silent Gear 4 (MC 1.21.1 and later). For older versions, see the [legacy Trait List](Legacy-Trait-List-(SG2)).",
        "",
        "Every trait built into Silent Gear, with what it does, which materials and parts have it, and its effects. "
        "For how traits work, see [Traits](Traits).",
        "",
        "This page is generated from the mod's data files by `docs/scripts/generate_trait_list.py`; don't edit it by hand. "
        "Some materials listed only exist when another mod is installed (for example, nickel and lead). Mod packs and data packs can add or change traits. To list the traits in your own game, run `/sgear traits dump_md` (see [Commands](Commands)).",
        "",
        "## Trait Effects",
        "",
        "Each trait has any number of effects. These are the effect types:",
        "",
    ]
    for effect_id in sorted(descriptions):
        lines.append(f"- `{effect_id}` - {descriptions[effect_id]}")

    lines += ["", "## List of Traits"]
    for name, trait_id, file_name, trait in traits:
        desc = text(trait.get("description"), "")
        found = sources.get(trait_id, {"materials": {}, "parts": []})
        lines += ["", f"### [{name}]({SOURCE_URL}{file_name})"]
        if desc:
            lines.append(f"- {desc}")
        lines.append("- Found On:")
        if found["materials"]:
            mats = ", ".join(f"**{m}** _({', '.join(types)})_" for m, types in sorted(found["materials"].items()))
            lines.append(f"  - Materials: {mats}")
        else:
            lines.append("  - Materials: Nothing")
        if found["parts"]:
            lines.append("  - Parts: " + ", ".join(f"**{p}**" for p in sorted(found["parts"])))
        cond = conditions_text(trait.get("conditions", []))
        if cond:
            lines.append(f"- Conditions: {cond}")
        lines.append(f"- ID: `{trait_id}`")
        lines.append(f"- Max Level: {trait.get('max_level', 1)}")
        effects = trait.get("effects", [])
        if effects:
            lines.append("- Effects:")
            for effect in effects:
                lines.append(f"  - `{effect['type']}`")
                for line in effect_lines(effect):
                    indent = len(line) - len(line.lstrip(" "))
                    lines.append("    " + " " * indent * 1 + "- " + line.strip())
        extra = trait.get("extra_wiki_lines", [])
        if extra:
            lines.append("- Extra Info:")
            for line in extra:
                lines.append(line if line.lstrip().startswith("-") else f"  - {line}")
    return "\n".join(lines) + "\n"


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--check", action="store_true", help="exit 1 if the page is out of date instead of writing it")
    args = parser.parse_args()
    page = build_page()
    current = OUTPUT.read_text(encoding="utf-8") if OUTPUT.exists() else ""
    if args.check:
        if page != current:
            print(f"{OUTPUT.relative_to(ROOT)} is out of date. Run docs/scripts/generate_trait_list.py.")
            sys.exit(1)
        print(f"{OUTPUT.relative_to(ROOT)} is up to date.")
        return
    OUTPUT.write_text(page, encoding="utf-8")
    print(f"Wrote {OUTPUT.relative_to(ROOT)} ({page.count(chr(10) + '### ')} traits)")


if __name__ == "__main__":
    main()
