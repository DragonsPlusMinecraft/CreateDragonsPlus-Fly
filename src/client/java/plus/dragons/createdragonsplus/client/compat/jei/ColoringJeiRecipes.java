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

package plus.dragons.createdragonsplus.client.compat.jei;

import com.zurrtum.create.content.kinetics.mixer.MixingRecipe;
import com.zurrtum.create.content.processing.recipe.ProcessingOutput;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import mezz.jei.common.Internal;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import plus.dragons.createdragonsplus.CreateDragonsPlus;
import plus.dragons.createdragonsplus.common.kinetics.fan.coloring.ColoringFanProcessingType;
import plus.dragons.createdragonsplus.common.kinetics.fan.coloring.ColoringRecipe;
import plus.dragons.createdragonsplus.common.kinetics.fan.coloring.DyeFluidMixingRecipes;
import plus.dragons.createdragonsplus.fluid.dye.DyeVariant;
import plus.dragons.createdragonsplus.fluid.dye.DyeVariantRegistry;
import plus.dragons.createdragonsplus.registry.CDPFluids;
import plus.dragons.createdragonsplus.registry.CDPRecipes;
import plus.dragons.createdragonsplus.registry.CDPTags;

public final class ColoringJeiRecipes {
    private static final String BULK_PATH = "jei/coloring/bulk/";

    private ColoringJeiRecipes() {}

    public static List<RecipeHolder<ColoringRecipe>> getAllRecipes() {
        var prepared = Internal.getClientSyncedRecipes();
        var recipes = new ArrayList<>(prepared.byType(CDPRecipes.COLORING.getType()));
        var level = Minecraft.getInstance().level;
        if (level == null) {
            return recipes;
        }
        Map<Identifier, List<Ingredient>> covered = new HashMap<>();
        for (var holder : recipes) {
            covered.computeIfAbsent(holder.value().color(), ignored -> new ArrayList<>()).add(holder.value().ingredient());
        }
        // Use the same precedence as the mixer: explicit, then 1:1, then 1:8.
        var crafting = prepared.byType(RecipeType.CRAFTING).stream()
                .filter(holder -> !holder.value().isSpecial())
                .filter(holder -> {
                    int size = holder.value().placementInfo().ingredients().size();
                    return size == 2 || size == 9;
                })
                .sorted(Comparator.comparingInt(holder -> holder.value().placementInfo().ingredients().size()))
                .toList();
        for (var holder : crafting) {
            for (DyeVariant variant : DyeVariantRegistry.all()) {
                List<Ingredient> previous = covered.computeIfAbsent(variant.id(), ignored -> new ArrayList<>());
                convert(holder, variant, previous, level).ifPresent(recipe -> {
                    previous.add(recipe.value().ingredient());
                    recipes.add(recipe);
                });
            }
        }
        recipes.removeIf(holder -> !CDPFluids.DYES_BY_VARIANT.containsKey(holder.value().color()));
        recipes.sort(Comparator
                .<RecipeHolder<ColoringRecipe>>comparingInt(
                        holder -> DyeVariantRegistry.creativeModeTabIndex(holder.value().color()))
                .thenComparing(holder -> holder.id().identifier().toString()));
        return recipes;
    }

    public static List<RecipeHolder<MixingRecipe>> getMixingRecipes(List<RecipeHolder<ColoringRecipe>> coloringRecipes) {
        var explicit = Internal.getClientSyncedRecipes().byType(CDPRecipes.COLORING.getType()).stream()
                .map(RecipeHolder::id).collect(java.util.stream.Collectors.toSet());
        return coloringRecipes.stream().flatMap(holder -> {
            var id = holder.id().identifier();
            boolean bulk = id.getNamespace().equals(CreateDragonsPlus.ID) && id.getPath().startsWith(BULK_PATH) && !explicit.contains(holder.id());
            return DyeFluidMixingRecipes.createJeiRecipes(holder, bulk);
        }).toList();
    }

    private static Optional<RecipeHolder<ColoringRecipe>> convert(
            RecipeHolder<CraftingRecipe> holder, DyeVariant variant, List<Ingredient> previous, Level level) {
        ItemStack dye = variant.dyeItemStack();
        if (dye.isEmpty()) {
            return Optional.empty();
        }
        var recipe = holder.value();
        var ingredients = recipe.placementInfo().ingredients();
        var candidates = ingredients.stream().filter(ingredient -> !ingredient.test(dye)).toList();
        if (candidates.size() != ingredients.size() - 1) {
            return Optional.empty();
        }
        boolean bulk = candidates.size() == 8;
        var allowed = new ArrayList<Item>();
        ItemStack output = ItemStack.EMPTY;
        for (var item : candidates.getFirst().items().toList()) {
            ItemStack source = new ItemStack(item);
            if (source.is(CDPTags.NOT_APPLICABLE_COLORING) || previous.stream().anyMatch(ingredient -> ingredient.test(source))
                    || !candidates.stream().allMatch(ingredient -> ingredient.test(source))) {
                continue;
            }
            var inputs = bulk ? new ArrayList<>(java.util.Collections.nCopies(9, source)) : List.of(source, dye);
            if (bulk) {
                inputs.set(4, dye);
            }
            var input = CraftingInput.of(bulk ? 3 : 2, bulk ? 3 : 1, inputs);
            var result = ColoringFanProcessingType.checkCraftingResult(recipe, input, source, dye, level, bulk ? 8 : 1);
            if (result.isEmpty()) {
                continue;
            }
            if (output.isEmpty()) {
                output = result.get().copyWithCount(1);
            }
            if (ItemStack.isSameItemSameComponents(output, result.get())) {
                allowed.add(item.value());
            }
        }
        if (allowed.isEmpty()) {
            return Optional.empty();
        }
        var coloring = new ColoringRecipe(List.of(new ProcessingOutput(output)), List.of(Ingredient.of(allowed.stream())),
                variant.id(), DyeFluidMixingRecipes.automaticAmount(bulk));
        var source = holder.id().identifier();
        var id = CreateDragonsPlus.id((bulk ? BULK_PATH : "jei/coloring/single/") + variant.serializedName()
                + "/" + source.getNamespace() + "/" + source.getPath());
        return Optional.of(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), coloring));
    }
}
