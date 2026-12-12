> **Applies to:** Silent Gear 4.2 and later.

# Paint Mixer

**NEW!** This feature was added in version 4.2.0!

The paint mixer is a block that makes **paint**. Paint can be crafted from dyes, materials, or other paints. The resulting paint will be a mix of the colors of the input items. Additionally, slime balls can be added to make extra paint without altering the color.

![Example usage](https://imgur.com/beFIcAU.png)

## Inputs

For each input item, you get one paint in the output. For example, mixing four different items will result in a stack of four paint.

- Dyes - gives the color of the dye
- Paint - gives the color of the paint
- Materials - gives the color of the material
- Slime balls (or anything in the `silentgear:paint_filler` item tag) - does not change the color, but adds to the output stack size

# Paint

Paint is an item that can be used to paint parts of gear items. It is crafted in the paint mixer (see above).

The color of the paint is stored in the `silentgear:paint_color` data component as an integer.

## Painting Gear

Gear can be painted in three ways:

- Crafting a gear item with **paint or dyes** will paint the main part only
- Crafting a gear item with a **mod kit** plus **paint or dyes** will paint the part specified by the mod kit
- Crafting a _part item_ with **paint or dyes** will paint the part

