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

import com.mojang.serialization.Lifecycle;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import plus.dragons.createdragonsplus.CreateDragonsPlus;

/** Fired on the logical server after static registry tags have been rebound for a data-pack reload. */
public final class UpdateRecipesEvent {
    public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class, listeners -> event -> {
        for (Listener listener : listeners) {
            listener.updateRecipes(event);
        }
    });

    private final RecipeManager recipeManager;
    private final LinkedHashMap<ResourceKey<Recipe<?>>, RecipeHolder<?>> recipes;
    private int added;
    private int replaced;
    private int removed;

    private UpdateRecipesEvent(RecipeManager recipeManager) {
        this.recipeManager = recipeManager;
        this.recipes = new LinkedHashMap<>();
        recipeManager.getRecipes().forEach(recipe -> recipes.put(recipe.id(), recipe));
    }

    public RecipeManager getRecipeManager() {
        return recipeManager;
    }

    public Optional<RecipeHolder<?>> getRecipe(ResourceKey<Recipe<?>> id) {
        return Optional.ofNullable(recipes.get(id));
    }

    public Optional<RecipeHolder<?>> getRecipe(Identifier id) {
        return getRecipe(ResourceKey.create(Registries.RECIPE, id));
    }

    /** Includes changes made by earlier listeners during this reload. */
    public Collection<RecipeHolder<?>> getRecipes(RecipeType<?> type) {
        return recipes.values().stream().filter(holder -> holder.value().getType() == type).toList();
    }

    public void addRecipe(RecipeHolder<?> recipe) {
        var previous = recipes.put(recipe.id(), recipe);
        if (previous == null) {
            added++;
        } else if (previous.value() != recipe.value()) {
            replaced++;
        }
    }

    public void removeRecipe(ResourceKey<Recipe<?>> id) {
        if (recipes.remove(id) != null) {
            removed++;
        }
    }

    public void removeRecipe(RecipeHolder<?> recipe) {
        removeRecipe(recipe.id());
    }

    public Map<ResourceKey<Recipe<?>>, RecipeHolder<?>> recipes() {
        return Map.copyOf(recipes);
    }

    public static RecipeManager fire(RecipeManager recipeManager) {
        UpdateRecipesEvent event = new UpdateRecipesEvent(recipeManager);
        EVENT.invoker().updateRecipes(event);
        if (event.added == 0 && event.replaced == 0 && event.removed == 0) {
            return recipeManager;
        }
        // RecipeManager uses registry iteration order to break ties between matching recipes.
        var registry = new MappedRegistry<>(Registries.RECIPE, Lifecycle.stable());
        event.recipes.forEach((id, holder) -> registry.register(id, holder.value(), RegistrationInfo.BUILT_IN));
        CreateDragonsPlus.LOGGER.debug("Updated recipe manager with {} additions, {} replacements and {} removals",
                event.added, event.replaced, event.removed);
        return new RecipeManager(new RegistryAccess.ImmutableRegistryAccess(List.of(registry.freeze())));
    }

    @FunctionalInterface
    public interface Listener {
        void updateRecipes(UpdateRecipesEvent event);
    }
}
