> **Applies to:** Silent Gear 4 (MC 1.21.1 and later). Older `/give` syntax is under [Older versions](#older-versions).

Grades are a way to improve materials. A graded material gives a percentage bonus to some of its [properties](Properties), such as durability, harvest speed, attack damage and armor. The Properties page lists which properties grades affect. Grades can be applied to any material item.

A material's grade is shown after its name, for example "Diamond (A)".

| Grade | Bonus |
| --- | --- |
| E | 1% |
| D | 2% |
| C | 3% |
| B | 4% |
| A | 5% |
| S | 10% |
| SS | 15% |
| SSS | 25% |
| MAX | 30% |

## Material Grader

The material grader applies grades. It needs a **catalyst**, and uses one catalyst for each grading attempt. No fuel or energy is needed. It takes 5 seconds per attempt, and hoppers can insert and extract items.

Grades are not completely random. They follow a bell curve: an average grade is most likely, and both lower and higher grades are rarer. Better catalysts raise the average.

### Catalysts

There are five catalyst tiers. Each tier raises the average grade by one step. With the default config, tier 1 averages grade C, tier 2 grade B, and so on.

| Tier | Default item | Item tag |
| --- | --- | --- |
| 1 | Glowing dust | `silentgear:grader_catalysts/tier1` |
| 2 | Blazing dust | `silentgear:grader_catalysts/tier2` |
| 3 | Glittery dust | `silentgear:grader_catalysts/tier3` |
| 4 | None | `silentgear:grader_catalysts/tier4` |
| 5 | None | `silentgear:grader_catalysts/tier5` |

Pack makers can add items to any tier with the tags.

### Re-grading

Put a graded material back in the grader to try for a better grade. The grader keeps using catalyst until it rolls a grade **higher** than the current one, so a material's grade never goes down. MAX grade materials can't be graded further.

Compound materials (alloys) can be graded. By default, the materials inside a crafted part can't; pack makers can allow it with the `can_grade_parts` option.

### Config options

These are in the `material_grader` section of `silentgear-common.toml`:

| Option | Default | What it does |
| --- | --- | --- |
| `median_grade` | C | The average grade with a tier 1 catalyst |
| `standard_deviation` | 1.5 | How spread out grades are. Larger values make both very low and very high grades more common |
| `can_grade_parts` | false | Allow grading the materials inside crafted parts |

## Grades with commands

Operators can set the grade of the held material with `/sgear grade set <grade>` (see [Commands](Commands)), or give graded items with `/give`. The grade is stored in the `silentgear:grade` data component:

```
/give @p minecraft:diamond[silentgear:grade="MAX"] 64
```

## Older versions

Before MC 1.20.5, item data was stored in NBT instead of data components, so `/give` used a different syntax:

- **1.14 to 1.20.4:** `/give @p minecraft:diamond{SGear_Grade: "MAX"} 64`
- **1.12.2:** `/give @p minecraft:diamond 64 0 {silentgear_grade: "MAX"}`

The MAX grade was added in Silent Gear 2.6.22. Re-grading was added in MC 1.15.2. Some older versions also let `/sgear_parts` set grades on the parts of existing gear.
