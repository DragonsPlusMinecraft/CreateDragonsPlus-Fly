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

package plus.dragons.createdragonsplus.common.kinetics.fan.sanding;

import com.zurrtum.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.zurrtum.create.content.processing.recipe.ProcessingOutput;
import com.zurrtum.create.foundation.recipe.CreateSingleStackRollableRecipe;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import plus.dragons.createdragonsplus.common.kinetics.fan.SimpleFanRecipeSerializer;
import plus.dragons.createdragonsplus.data.recipe.ProcessingRecipeBuilder;
import plus.dragons.createdragonsplus.registry.CDPRecipes;

public record SandingRecipe(List<ProcessingOutput> results, List<Ingredient> ingredients)
        implements CreateSingleStackRollableRecipe {
    public SandingRecipe {
        results = List.copyOf(results);
        ingredients = List.copyOf(ingredients);
        if (ingredients.size() != 1) {
            throw new IllegalArgumentException("Sanding recipes require exactly one ingredient");
        }
    }

    @Override
    public Ingredient ingredient() {
        return ingredients.getFirst();
    }

    @Override
    public RecipeSerializer<SandingRecipe> getSerializer() {
        return CDPRecipes.SANDING.getSerializer();
    }

    @Override
    public RecipeType<SandingRecipe> getType() {
        return CDPRecipes.SANDING.getType();
    }

    public static RecipeHolder<SandingRecipe> convertSandPaperPolishing(RecipeHolder<SandPaperPolishingRecipe> original) {
        return builder(original.id().identifier().withSuffix("_as_sanding"))
                .require(original.value().ingredient())
                .output(new ProcessingOutput(original.value().result()))
                .build();
    }

    public static ProcessingRecipeBuilder.Fan<SandingRecipe> builder(Identifier id) {
        return new ProcessingRecipeBuilder.Fan<>("sanding", id, SandingRecipe::new);
    }

    public static final class Serializer {
        public static final RecipeSerializer<SandingRecipe> INSTANCE = SimpleFanRecipeSerializer.create(SandingRecipe::new);

        private Serializer() {}
    }
}
