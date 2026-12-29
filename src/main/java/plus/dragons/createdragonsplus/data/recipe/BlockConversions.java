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

import com.zurrtum.create.AllRecipeTypes;
import com.zurrtum.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.zurrtum.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.zurrtum.create.content.kinetics.fan.processing.SplashingRecipe;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;
import plus.dragons.createdragonsplus.CreateDragonsPlus;
import plus.dragons.createdragonsplus.common.recipe.ExactStackIngredient;
import plus.dragons.createdragonsplus.common.recipe.UpdateRecipesEvent;

final class BlockConversions {
    private final RecipeType<?> type;
    private final Map<Item, Conversion> conversions = new LinkedHashMap<>();

    BlockConversions(RecipeType<?> type) {
        this.type = type;
    }

    void add(Block source, @Nullable Block target) {
        if (target == null) {
            return;
        }
        Item input = source.asItem();
        Item result = target.asItem();
        if (input == Items.AIR || result == Items.AIR || input == result) {
            return;
        }
        var id = BuiltInRegistries.BLOCK.getKey(source);
        conversions.merge(input, new Conversion(id, result), (first, other) -> {
            if (first.result == other.result) {
                return first;
            }
            CreateDragonsPlus.LOGGER.warn("Skipping ambiguous {} conversion for {} from {} and {}", type, input, first.id, other.id);
            return new Conversion(first.id, Items.AIR);
        });
    }

    void generate(UpdateRecipesEvent event, Factory factory) {
        if (conversions.isEmpty()) {
            return;
        }
        List<Ingredient> covered = existingInputs(event);
        String prefix = BuiltInRegistries.RECIPE_TYPE.getKey(type).getPath() + "/";
        conversions.forEach((input, conversion) -> {
            var source = conversion.id;
            var base = CreateDragonsPlus.id(source.getNamespace() + "/" + source.getPath());
            var id = base.withPrefix(prefix);
            if (conversion.result == Items.AIR || event.getRecipe(id).isPresent()
                    || type == AllRecipeTypes.SANDPAPER_POLISHING && event.getRecipe(base).isPresent()) {
                return;
            }
            var stack = new ItemStack(input);
            if (covered.stream().anyMatch(ingredient -> ingredient.test(stack))) {
                return;
            }
            event.addRecipe(factory.create(id, ExactStackIngredient.of(stack), conversion.result));
        });
    }

    private List<Ingredient> existingInputs(UpdateRecipesEvent event) {
        var recipes = new ArrayList<>(event.getRecipes(type));
        if (type == AllRecipeTypes.DEPLOYING) {
            recipes.addAll(event.getRecipes(AllRecipeTypes.ITEM_APPLICATION));
        }
        var honeycomb = new ItemStack(Items.HONEYCOMB_BLOCK);
        var inputs = new ArrayList<Ingredient>();
        for (var holder : recipes) {
            switch (holder.value()) {
                case SandPaperPolishingRecipe recipe -> inputs.add(recipe.ingredient());
                case SplashingRecipe recipe -> inputs.add(recipe.ingredient());
                case ItemApplicationRecipe recipe when recipe.ingredient().test(honeycomb) -> inputs.add(recipe.target());
                default -> {}
            }
        }
        return inputs;
    }

    @FunctionalInterface
    interface Factory {
        RecipeHolder<?> create(Identifier id, Ingredient input, Item result);
    }

    private record Conversion(Identifier id, Item result) {}
}
