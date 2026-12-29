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

import com.zurrtum.create.content.kinetics.crafter.MechanicalCraftingRecipe;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public final class MechanicalCraftingRecipeBuilder extends VanillaRecipeBuilder<MechanicalCraftingRecipe, MechanicalCraftingRecipeBuilder> {
    private final ShapedRecipeBuilder pattern = new ShapedRecipeBuilder(null);
    private boolean mirrored;

    public MechanicalCraftingRecipeBuilder() {
        super("mechanical_crafting");
    }

    public MechanicalCraftingRecipeBuilder key(char symbol, ItemLike item) {
        return key(symbol, Ingredient.of(item));
    }

    public MechanicalCraftingRecipeBuilder key(char symbol, TagKey<Item> tag) {
        return key(symbol, RecipeIngredients.of(tag));
    }

    public MechanicalCraftingRecipeBuilder key(char symbol, Ingredient ingredient) {
        pattern.define(symbol, ingredient);
        return this;
    }

    public MechanicalCraftingRecipeBuilder patternLine(String line) {
        pattern.pattern(line);
        return this;
    }

    public MechanicalCraftingRecipeBuilder disallowMirrored() {
        mirrored = false;
        return this;
    }

    public MechanicalCraftingRecipeBuilder allowMirrored() {
        mirrored = true;
        return this;
    }

    @Override
    protected MechanicalCraftingRecipeBuilder builder() {
        return this;
    }

    @Override
    protected MechanicalCraftingRecipe createRecipe() {
        return new MechanicalCraftingRecipe(pattern.buildPattern(), result, mirrored);
    }
}
