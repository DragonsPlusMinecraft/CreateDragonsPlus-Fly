/*
 * Copyright (C) 2025  DragonsPlus
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package plus.dragons.createdragonsplus.data.recipe;

import com.zurrtum.create.content.processing.recipe.ProcessingOutput;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import plus.dragons.createdragonsplus.common.recipe.BaseRecipeBuilder;

public abstract class ProcessingRecipeBuilder<R extends Recipe<?>, B extends ProcessingRecipeBuilder<R, B>> extends BaseRecipeBuilder<R, B> {
    protected final List<Ingredient> ingredients = new ArrayList<>();
    protected final List<ProcessingOutput> results = new ArrayList<>();

    protected ProcessingRecipeBuilder(String directory, Identifier id) {
        super(directory);
        this.id = id;
    }

    public B require(TagKey<Item> tag) {
        return require(RecipeIngredients.of(tag));
    }

    public B require(ItemLike item) {
        return require(Ingredient.of(item));
    }

    public B require(Ingredient ingredient) {
        ingredients.add(ingredient);
        return builder();
    }

    public B withItemIngredients(Ingredient... ingredients) {
        return withItemIngredients(List.of(ingredients));
    }

    public B withItemIngredients(List<Ingredient> ingredients) {
        this.ingredients.clear();
        this.ingredients.addAll(ingredients);
        return builder();
    }

    public B output(ItemLike item) {
        return output(item, 1);
    }

    public B output(ItemLike item, int count) {
        return output(1, item, count);
    }

    public B output(float chance, ItemLike item) {
        return output(chance, item, 1);
    }

    public B output(float chance, ItemLike item, int count) {
        return output(new ProcessingOutput(item.asItem(), count, chance));
    }

    public B output(ItemStack stack) {
        return output(new ProcessingOutput(stack));
    }

    public B output(float chance, ItemStack stack) {
        return output(new ProcessingOutput(stack.getItemHolder(), stack.getCount(), stack.getComponentsPatch(), chance));
    }

    public B output(ProcessingOutput output) {
        if (output.count() < 1 || output.count() > 99 || !(output.chance() > 0 && output.chance() <= 1)) {
            throw new IllegalArgumentException("Invalid processing output " + output);
        }
        results.add(output);
        return builder();
    }

    protected void validate(boolean valid, String message) {
        if (!valid) {
            throw new IllegalStateException(id + " " + message);
        }
    }

    protected abstract R createRecipe();

    @Override
    public RecipeHolder<R> build() {
        return new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), createRecipe());
    }

    public static final class Fan<R extends Recipe<?>> extends ProcessingRecipeBuilder<R, Fan<R>> {
        private final BiFunction<List<ProcessingOutput>, List<Ingredient>, R> factory;

        public Fan(String directory, Identifier id, BiFunction<List<ProcessingOutput>, List<Ingredient>, R> factory) {
            super(directory, id);
            this.factory = factory;
        }

        @Override
        protected Fan<R> builder() {
            return this;
        }

        @Override
        protected R createRecipe() {
            validate(ingredients.size() == 1 && !results.isEmpty() && results.size() <= 12, "requires one input and 1 to 12 outputs");
            return factory.apply(List.copyOf(results), List.copyOf(ingredients));
        }
    }
}
