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

import com.zurrtum.create.AllDataComponents;
import com.zurrtum.create.content.processing.recipe.ProcessingOutput;
import com.zurrtum.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.zurrtum.create.infrastructure.component.SequencedAssemblyJunk;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import plus.dragons.createdragonsplus.common.recipe.BaseRecipeBuilder;
import plus.dragons.createdragonsplus.common.recipe.ExactStackIngredient;

public final class SequencedAssemblyRecipeBuilder extends BaseRecipeBuilder<SequencedAssemblyRecipe, SequencedAssemblyRecipeBuilder> {
    private final List<BiFunction<Ingredient, ProcessingOutput, Recipe<?>>> steps = new ArrayList<>();
    private final List<ProcessingOutput> results = new ArrayList<>();
    private Ingredient input;
    private ItemStackTemplate transitional;
    private int loops = 1;

    public SequencedAssemblyRecipeBuilder(Identifier id) {
        super("sequenced_assembly");
        this.id = id;
    }

    @Override
    protected SequencedAssemblyRecipeBuilder builder() {
        return this;
    }

    public SequencedAssemblyRecipeBuilder require(ItemLike item) {
        return require(Ingredient.of(item));
    }

    public SequencedAssemblyRecipeBuilder require(TagKey<Item> tag) {
        return require(RecipeIngredients.of(tag));
    }

    public SequencedAssemblyRecipeBuilder require(Ingredient ingredient) {
        input = ingredient;
        return this;
    }

    public SequencedAssemblyRecipeBuilder transitionTo(ItemLike item) {
        transitional = new ItemStackTemplate(item.asItem());
        return this;
    }

    public SequencedAssemblyRecipeBuilder addOutput(ItemLike item, float weight) {
        if (!(weight > 0) || !Float.isFinite(weight)) {
            throw new IllegalArgumentException("Output weight must be positive and finite");
        }
        results.add(new ProcessingOutput(item.asItem(), 1, weight));
        return this;
    }

    public SequencedAssemblyRecipeBuilder loops(int loops) {
        if (loops < 1) {
            throw new IllegalArgumentException("An assembly requires at least one loop");
        }
        this.loops = loops;
        return this;
    }

    public SequencedAssemblyRecipeBuilder addStep(BiFunction<Ingredient, ProcessingOutput, Recipe<?>> step) {
        steps.add(step);
        return this;
    }

    public <R extends Recipe<?>> SequencedAssemblyRecipeBuilder addStep(Function<Identifier, CreateRecipeBuilders.Builder<R>> factory,
            UnaryOperator<CreateRecipeBuilders.Builder<R>> configure) {
        return addStep((ingredient, output) -> configure.apply(factory.apply(id).require(ingredient)).output(output).build().value());
    }

    @Override
    public RecipeHolder<SequencedAssemblyRecipe> build() {
        int total = Math.multiplyExact(steps.size(), loops);
        if (input == null || transitional == null || results.isEmpty() || total < 2) {
            throw new IllegalStateException("An assembly requires an input, a transitional item, an output and at least two steps");
        }
        var first = results.getFirst();
        float totalWeight = (float) results.stream().mapToDouble(ProcessingOutput::chance).sum();
        var result = new ProcessingOutput(first.item().value(), 1, first.chance() / totalWeight);
        var junk = List.copyOf(results.subList(1, results.size()));
        var sequence = new ArrayList<Recipe<?>>(total);
        Ingredient current = input;
        for (int index = 1; index <= total; index++) {
            ProcessingOutput output;
            if (index == total) {
                output = new ProcessingOutput(first.item().value(), 1);
            } else {
                var components = DataComponentPatch.builder()
                        .set(AllDataComponents.SEQUENCED_ASSEMBLY_PROGRESS, (float) index / total)
                        .set(DataComponents.LORE, new ItemLore(List.of(
                                Component.translatable("create.recipe.sequenced_assembly"),
                                Component.translatable("create.recipe.assembly.progress", index, total))));
                if (index == total - 1) {
                    components.set(AllDataComponents.SEQUENCED_ASSEMBLY_JUNK, new SequencedAssemblyJunk(result.chance(), junk));
                }
                output = new ProcessingOutput(transitional.item(), 1, components.build(), 1);
            }
            sequence.add(steps.get((index - 1) % steps.size()).apply(current, output));
            if (index < total) {
                current = new ExactStackIngredient(output.item(), output.components()).toVanilla();
            }
        }
        var recipe = new SequencedAssemblyRecipe(input, transitional, result, junk, loops, List.copyOf(sequence));
        return new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), recipe);
    }

    @Override
    public void build(RecipeOutput output) {
        var recipe = build().value();
        var base = outputId(id);
        export(output, base, recipe, null);
        // Fly serializes an assembled sequence in raw form. Its loader expands only template JSON.
        for (int i = 0; i < recipe.sequence().size(); i++) {
            export(output, base.withSuffix("/step_" + (i + 1)), recipe.sequence().get(i), null);
        }
    }
}
