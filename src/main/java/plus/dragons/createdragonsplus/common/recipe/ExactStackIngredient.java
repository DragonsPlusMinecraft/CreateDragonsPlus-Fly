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

package plus.dragons.createdragonsplus.common.recipe;

import com.mojang.serialization.MapCodec;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import plus.dragons.createdragonsplus.CreateDragonsPlus;

/** Requires the same item and components, ignoring only the count. */
public record ExactStackIngredient(Holder<Item> item, DataComponentPatch components) implements CustomIngredient {
    public static final CustomIngredientSerializer<ExactStackIngredient> SERIALIZER = new CustomIngredientSerializer<>() {
        @Override
        public Identifier getIdentifier() {
            return CreateDragonsPlus.id("exact_stack");
        }

        @Override
        public MapCodec<ExactStackIngredient> getCodec() {
            return ItemStack.CODEC.fieldOf("stack").xmap(ExactStackIngredient::new, ExactStackIngredient::stack);
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ExactStackIngredient> getPacketCodec() {
            return ItemStack.STREAM_CODEC.map(ExactStackIngredient::new, ExactStackIngredient::stack);
        }
    };

    public ExactStackIngredient(ItemStack stack) {
        this(stack.getItemHolder(), stack.getComponentsPatch());
    }

    public static Ingredient of(ItemStack stack) {
        return new ExactStackIngredient(stack).toVanilla();
    }

    private ItemStack stack() {
        return new ItemStack(item, 1, components);
    }

    @Override
    public boolean test(ItemStack stack) {
        return stack.is(item.value()) && stack.getComponentsPatch().equals(components);
    }

    @Override
    public Stream<Holder<Item>> getMatchingItems() {
        return Stream.of(item);
    }

    @Override
    public boolean requiresTesting() {
        return true;
    }

    @Override
    public CustomIngredientSerializer<?> getSerializer() {
        return SERIALIZER;
    }
}
