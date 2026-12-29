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

package plus.dragons.createdragonsplus.common.kinetics.fan.coloring;

import com.zurrtum.create.content.kinetics.mixer.MixingRecipe;
import com.zurrtum.create.content.processing.basin.BasinInput;
import com.zurrtum.create.content.processing.basin.BasinRecipe;
import com.zurrtum.create.content.processing.recipe.HeatCondition;
import com.zurrtum.create.content.processing.recipe.ProcessingOutput;
import com.zurrtum.create.content.processing.recipe.SizedIngredient;
import com.zurrtum.create.foundation.fluid.FluidIngredient;
import com.zurrtum.create.foundation.fluid.FluidStackIngredient;
import com.zurrtum.create.foundation.fluid.FluidTagIngredient;
import com.zurrtum.create.infrastructure.items.ItemInventory;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import plus.dragons.createdragonsplus.CreateDragonsPlus;
import plus.dragons.createdragonsplus.common.recipe.ExactStackIngredient;
import plus.dragons.createdragonsplus.config.CDPConfig;
import plus.dragons.createdragonsplus.fluid.FluidUnits;
import plus.dragons.createdragonsplus.fluid.dye.DyeVariant;
import plus.dragons.createdragonsplus.registry.CDPFanProcessingTypes;
import plus.dragons.createdragonsplus.registry.CDPFluids;

public final class DyeFluidMixingRecipes {
    // Create Fly puts the nine output slots immediately after the nine inputs.
    public static final int INPUT_SLOTS = 9;
    private static final int BATCH_SIZE = 4;
    private static final int BATCH_AMOUNT = (int) FluidUnits.QUARTER_BUCKET * BATCH_SIZE / 8;
    private static final int MAX_OUTPUTS = 4;

    private DyeFluidMixingRecipes() {}

    public static boolean isEnabled() {
        return CDPConfig.features().dyeFluids.get() && CDPConfig.recipes().enableAutomatedColoring.get();
    }

    public static int automaticAmount(boolean bulk) {
        return bulk ? ColoringRecipe.DEFAULT_DYE_FLUID_AMOUNT : (int) FluidUnits.QUARTER_BUCKET;
    }

    public static Optional<MixingRecipe> create(DyeVariant variant, ItemStack input, Level level) {
        var type = CDPFanProcessingTypes.COLORING.get(variant.id());
        if (type == null || !CDPFluids.DYES_BY_VARIANT.containsKey(variant.id())) {
            return Optional.empty();
        }
        return type.processForDyeFluidMixing(input, level)
                .filter(result -> result.outputs().size() <= MAX_OUTPUTS)
                .map(result -> build(variant.id(), ExactStackIngredient.of(input),
                        result.outputs(), result.dyeFluidAmount(), result.automaticBulk()));
    }

    static MixingRecipe build(Identifier color, Ingredient input, List<ProcessingOutput> outputs, int amount, boolean bulk) {
        MixingRecipe batch = null;
        ItemStack output = bulk ? outputs.getFirst().create() : ItemStack.EMPTY;
        if (bulk && output.getMaxStackSize() >= BATCH_SIZE) {
            ItemStack batchOutput = output.copyWithCount(BATCH_SIZE);
            batch = new MixingRecipe(100, List.of(new ProcessingOutput(batchOutput)), List.of(), HeatCondition.NONE,
                    List.of(fluid(color, BATCH_AMOUNT)), List.of(new DyeIngredient(input, BATCH_SIZE, color, null)));
        }
        return new MixingRecipe(100, outputs, List.of(), HeatCondition.NONE,
                List.of(fluid(color, amount)), List.of(new DyeIngredient(input, 1, color, batch)));
    }

    public static FluidIngredient fluid(Identifier color, int amount) {
        String name = color.getNamespace().equals("minecraft") ? color.getPath() : color.getNamespace() + "_" + color.getPath();
        var tag = TagKey.create(Registries.FLUID, Identifier.fromNamespaceAndPath("c", "dyes/" + name));
        if (BuiltInRegistries.FLUID.get(tag).isPresent()) {
            return new FluidTagIngredient(tag, amount);
        }
        return new FluidStackIngredient(CDPFluids.DYES_BY_VARIANT.get(color).getSource(), DataComponentPatch.EMPTY, amount);
    }

    public static Optional<MixingRecipe> getBatch(Recipe<?> recipe) {
        if (recipe instanceof MixingRecipe mixing && !mixing.ingredients().isEmpty()
                && mixing.ingredients().getFirst() instanceof DyeIngredient single) {
            return Optional.ofNullable(single.batch);
        }
        return Optional.empty();
    }

    public static boolean isDyeRecipe(MixingRecipe recipe) {
        return !recipe.ingredients().isEmpty() && recipe.ingredients().getFirst() instanceof DyeIngredient;
    }

    /** Restrict both matching and consumption to the basin inputs. Outputs still go to the original basin. */
    public static BasinInput inputsFor(MixingRecipe recipe, BasinInput input) {
        if (!isDyeRecipe(recipe)) {
            return input;
        }
        return new BasinInput(input.filter(), input.heat(), input.blockEntity().inputTank.getCapability(),
                new InputSlots(input.items()), input.random(), input.blockEntity());
    }

    private record InputSlots(Container items) implements ItemInventory {
        @Override
        public int getContainerSize() {
            return Math.min(INPUT_SLOTS, items.getContainerSize());
        }

        @Override
        public ItemStack getItem(int slot) {
            return slot >= getContainerSize() ? ItemStack.EMPTY : items.getItem(slot);
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            if (slot < getContainerSize()) {
                items.setItem(slot, stack);
            }
        }

        @Override
        public void setChanged() {
            items.setChanged();
        }
    }

    public static Optional<Identifier> getJeiRecipeColor(BasinRecipe recipe) {
        if (recipe instanceof MixingRecipe mixing && !mixing.ingredients().isEmpty()
                && mixing.ingredients().getFirst() instanceof DyeIngredient ingredient) {
            return Optional.of(ingredient.color);
        }
        return Optional.empty();
    }

    public static Optional<RecipeHolder<MixingRecipe>> createJeiRecipe(RecipeHolder<ColoringRecipe> holder) {
        return createJeiRecipes(holder, false).findFirst();
    }

    public static Stream<RecipeHolder<MixingRecipe>> createJeiRecipes(RecipeHolder<ColoringRecipe> holder, boolean automaticBulk) {
        var recipe = holder.value();
        if (!CDPFluids.DYES_BY_VARIANT.containsKey(recipe.color()) || recipe.results().isEmpty() || recipe.results().size() > MAX_OUTPUTS) {
            return Stream.empty();
        }
        var source = holder.id().identifier();
        var id = CreateDragonsPlus.id("jei/mixing/" + source.getNamespace() + "/" + source.getPath());
        MixingRecipe single = build(recipe.color(), recipe.ingredient(), recipe.results(), recipe.dyeFluidAmount(), automaticBulk);
        return Stream.concat(getBatch(single).stream().map(batch -> new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id.withPrefix("batch/")), batch)),
                Stream.of(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), single)));
    }

    // Create Fly's MixingRecipe is a record. Keep runtime metadata on its input.
    private static final class DyeIngredient extends SizedIngredient {
        private final Identifier color;
        private final @Nullable MixingRecipe batch;

        private DyeIngredient(Ingredient ingredient, int count, Identifier color, @Nullable MixingRecipe batch) {
            super(ingredient, count);
            this.color = color;
            this.batch = batch;
        }
    }
}
