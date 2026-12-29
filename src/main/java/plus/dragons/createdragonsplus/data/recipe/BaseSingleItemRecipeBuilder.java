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

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

public abstract class BaseSingleItemRecipeBuilder<R extends Recipe<?>, B extends BaseSingleItemRecipeBuilder<R, B>> extends VanillaRecipeBuilder<R, B> {
    protected Ingredient ingredient;

    protected BaseSingleItemRecipeBuilder(@Nullable String directory) {
        super(directory);
    }

    public B require(TagKey<Item> tag) {
        return require(RecipeIngredients.of(tag));
    }

    public B require(ItemLike item) {
        return require(Ingredient.of(item));
    }

    public B require(Ingredient ingredient) {
        this.ingredient = ingredient;
        return builder();
    }
}
