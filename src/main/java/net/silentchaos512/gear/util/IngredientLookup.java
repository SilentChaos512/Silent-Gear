package net.silentchaos512.gear.util;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Finds the first value in a list whose ingredient matches an item stack, without testing every value.
 * <p>
 * Plain ingredients (items and tags) only match the items they list, so those values are indexed by item. Custom
 * ingredients may check data components or match items they do not list, so those values are always tested. Candidates are tested
 * in list order, so the result is the same as testing each value in turn.
 * <p>
 * A lookup is a snapshot: build a new one when the values or any ingredient (or the tags they use) change.
 *
 * @param <T> The type of value, such as a material or a part
 */
public final class IngredientLookup<T> {
    private static final int[] NONE = new int[0];

    private final Object source;
    private final List<T> values;
    private final Function<T, Optional<Ingredient>> ingredientGetter;
    private final Map<Item, int[]> indexed;
    private final int[] alwaysTested;

    private IngredientLookup(Object source, List<T> values, Function<T, Optional<Ingredient>> ingredientGetter, Map<Item, int[]> indexed, int[] alwaysTested) {
        this.source = source;
        this.values = values;
        this.ingredientGetter = ingredientGetter;
        this.indexed = indexed;
        this.alwaysTested = alwaysTested;
    }

    /**
     * @param source           The object the values came from, checked with {@link #isFor(Object)}
     * @param values           The values, in the order they should be tested. Must not change after this.
     * @param ingredientGetter Gets the ingredient of a value. Values with no ingredient never match.
     */
    public static <T> IngredientLookup<T> of(Object source, List<T> values, Function<T, Optional<Ingredient>> ingredientGetter) {
        values = List.copyOf(values);
        Map<Item, IntArrayList> indexed = new IdentityHashMap<>();
        IntArrayList alwaysTested = new IntArrayList();

        for (int i = 0; i < values.size(); ++i) {
            Optional<Ingredient> optional = ingredientGetter.apply(values.get(i));
            if (optional.isEmpty()) {
                continue;
            }
            Ingredient ingredient = optional.get();
            if (!ingredient.isCustom()) {
                for (Holder<Item> holder : ingredient.items().toList()) {
                    IntArrayList list = indexed.computeIfAbsent(holder.value(), item -> new IntArrayList());
                    // An ingredient can list the same item more than once
                    if (list.isEmpty() || list.getInt(list.size() - 1) != i) {
                        list.add(i);
                    }
                }
            } else {
                alwaysTested.add(i);
            }
        }

        Map<Item, int[]> map = new IdentityHashMap<>();
        indexed.forEach((item, list) -> map.put(item, list.toIntArray()));
        return new IngredientLookup<>(source, values, ingredientGetter, map, alwaysTested.toIntArray());
    }

    /**
     * Whether this lookup was built from the given source (the same object, not just an equal one).
     */
    public boolean isFor(Object source) {
        return this.source == source;
    }

    /**
     * Finds the first value whose ingredient matches the stack.
     *
     * @param stack The item stack
     * @return The first matching value, or null if none match
     */
    @Nullable
    public T find(ItemStack stack) {
        List<T> matches = new ArrayList<>(1);
        forEachMatch(stack, matches, true);
        return matches.isEmpty() ? null : matches.getFirst();
    }

    /**
     * Finds every value whose ingredient matches the stack.
     *
     * @param stack The item stack
     * @return The matching values, in list order
     */
    public List<T> findAll(ItemStack stack) {
        List<T> matches = new ArrayList<>();
        forEachMatch(stack, matches, false);
        return matches;
    }

    private void forEachMatch(ItemStack stack, List<T> matches, boolean firstOnly) {
        if (stack.isEmpty()) return;

        int[] forItem = this.indexed.getOrDefault(stack.getItem(), NONE);
        int i = 0;
        int j = 0;
        // Both arrays are in list order, so merge them to test candidates in list order
        while (i < forItem.length || j < this.alwaysTested.length) {
            int next;
            if (j >= this.alwaysTested.length || (i < forItem.length && forItem[i] < this.alwaysTested[j])) {
                next = forItem[i++];
            } else {
                next = this.alwaysTested[j++];
            }

            T value = this.values.get(next);
            Optional<Ingredient> ingredient = this.ingredientGetter.apply(value);
            if (ingredient.isPresent() && ingredient.get().test(stack)) {
                matches.add(value);
                if (firstOnly) return;
            }
        }
    }
}
