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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.RecipeUnlockedTrigger;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.PlaceholderLookupProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;
import plus.dragons.createdragonsplus.common.recipe.BaseRecipeBuilder;

public abstract class VanillaRecipeBuilder<R extends Recipe<?>, B extends VanillaRecipeBuilder<R, B>> extends BaseRecipeBuilder<R, B> {
    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();
    protected ItemStackTemplate result;
    protected String group = "";

    protected VanillaRecipeBuilder(@Nullable String directory) {
        super(directory);
    }

    public B output(ItemLike item) {
        return output(item, 1);
    }

    public B output(ItemLike item, int count) {
        result = new ItemStackTemplate(item.asItem(), count);
        return builder();
    }

    public B output(ItemStack stack) {
        result = ItemStackTemplate.fromNonEmptyStack(stack);
        return builder();
    }

    public B unlockedBy(String name, Criterion<?> criterion) {
        criteria.put(name, criterion);
        return builder();
    }

    public B group(String group) {
        this.group = group;
        return builder();
    }

    private Identifier recipeId() {
        Objects.requireNonNull(result, "Recipe is missing an output");
        if (id == null) {
            id = result.item().unwrapKey().orElseThrow().identifier();
        }
        return id;
    }

    protected abstract R createRecipe();

    @Override
    public RecipeHolder<R> build() {
        return new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, recipeId()), createRecipe());
    }

    @Override
    public AdvancementHolder buildAdvancement() {
        var lookups = new PlaceholderLookupProvider(RegistryAccess.EMPTY);
        return buildAdvancement(Advancement.Builder.recipeAdvancement(), lookups.lookupOrThrow(Registries.RECIPE));
    }

    @Override
    protected AdvancementHolder buildAdvancement(RecipeOutput output) {
        return buildAdvancement(output.advancement(), output.lookup(Registries.RECIPE));
    }

    private AdvancementHolder buildAdvancement(Advancement.Builder advancement, HolderGetter<Recipe<?>> recipes) {
        var key = ResourceKey.create(Registries.RECIPE, outputId(recipeId()));
        advancement.addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(recipes.getOrThrow(key)))
                .rewards(AdvancementRewards.Builder.recipe(key))
                .requirements(AdvancementRequirements.Strategy.OR);
        criteria.forEach(advancement::addCriterion);
        return advancement.build(key.identifier().withPrefix("recipes/"));
    }
}
