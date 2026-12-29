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

import com.zurrtum.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.zurrtum.create.content.fluids.transfer.EmptyingRecipe;
import com.zurrtum.create.content.fluids.transfer.FillingRecipe;
import com.zurrtum.create.content.kinetics.crusher.CrushingRecipe;
import com.zurrtum.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.zurrtum.create.content.kinetics.deployer.ManualApplicationRecipe;
import com.zurrtum.create.content.kinetics.fan.processing.HauntingRecipe;
import com.zurrtum.create.content.kinetics.fan.processing.SplashingRecipe;
import com.zurrtum.create.content.kinetics.millstone.MillingRecipe;
import com.zurrtum.create.content.kinetics.mixer.CompactingRecipe;
import com.zurrtum.create.content.kinetics.mixer.MixingRecipe;
import com.zurrtum.create.content.kinetics.press.PressingRecipe;
import com.zurrtum.create.content.kinetics.saw.CuttingRecipe;
import com.zurrtum.create.content.processing.recipe.HeatCondition;
import com.zurrtum.create.content.processing.recipe.ProcessingOutput;
import com.zurrtum.create.content.processing.recipe.SizedIngredient;
import com.zurrtum.create.foundation.fluid.FluidIngredient;
import com.zurrtum.create.foundation.fluid.FluidStackIngredient;
import com.zurrtum.create.foundation.fluid.FluidTagIngredient;
import com.zurrtum.create.infrastructure.fluids.FluidStack;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;

/** Factories for Create Fly recipes. Fluid amounts always use Fabric units. */
public final class CreateRecipeBuilders {
    private CreateRecipeBuilders() {}

    public static Builder<CrushingRecipe> crushing(Identifier id) {
        return new Builder<>("crushing", id, b -> new CrushingRecipe(b.time, b.outputs(7), b.input()));
    }

    public static Builder<CuttingRecipe> cutting(Identifier id) {
        return new Builder<>("cutting", id, b -> new CuttingRecipe(b.time, b.outputs(4), b.input()));
    }

    public static Builder<MillingRecipe> milling(Identifier id) {
        return new Builder<>("milling", id, b -> new MillingRecipe(b.time, b.outputs(4), b.input()));
    }

    public static Builder<MixingRecipe> mixing(Identifier id) {
        return new Builder<>("mixing", id, b -> new MixingRecipe(b.time, b.outputs(4), List.copyOf(b.fluidResults),
                b.heat, List.copyOf(b.fluidIngredients), b.basinInputs()));
    }

    public static Builder<CompactingRecipe> compacting(Identifier id) {
        return new Builder<>("compacting", id, b -> new CompactingRecipe(b.outputs(4), b.heat,
                List.copyOf(b.fluidIngredients), b.basinInputs()));
    }

    public static Builder<PressingRecipe> pressing(Identifier id) {
        return new Builder<>("pressing", id, b -> new PressingRecipe(b.outputs(2), b.input()));
    }

    public static Builder<SandPaperPolishingRecipe> polishing(Identifier id) {
        return new Builder<>("sandpaper_polishing", id, b -> new SandPaperPolishingRecipe(b.result(), b.input()));
    }

    public static Builder<SplashingRecipe> splashing(Identifier id) {
        return new Builder<>("splashing", id, b -> new SplashingRecipe(b.outputs(12), b.input()));
    }

    public static Builder<HauntingRecipe> haunting(Identifier id) {
        return new Builder<>("haunting", id, b -> new HauntingRecipe(b.outputs(12), b.input()));
    }

    public static Builder<DeployerApplicationRecipe> deploying(Identifier id) {
        return new Builder<>("deploying", id, b -> new DeployerApplicationRecipe(
                b.outputs(4), b.keepHeldItem, b.target(), b.ingredients.get(1)));
    }

    public static Builder<ManualApplicationRecipe> manualApplication(Identifier id) {
        return new Builder<>("item_application", id, b -> new ManualApplicationRecipe(
                b.outputs(4), b.keepHeldItem, b.target(), b.ingredients.get(1)));
    }

    public static Builder<FillingRecipe> filling(Identifier id) {
        return new Builder<>("filling", id, b -> new FillingRecipe(b.result(), b.input(), b.fluidIngredients.getFirst()));
    }

    public static Builder<EmptyingRecipe> emptying(Identifier id) {
        return new Builder<>("emptying", id, b -> new EmptyingRecipe(b.result(), b.fluidResults.getFirst(), b.input()));
    }

    public static MechanicalCraftingRecipeBuilder mechanicalCrafting(ItemLike item) {
        return mechanicalCrafting(item, 1);
    }

    public static MechanicalCraftingRecipeBuilder mechanicalCrafting(ItemLike item, int count) {
        return new MechanicalCraftingRecipeBuilder().output(item, count);
    }

    public static SequencedAssemblyRecipeBuilder sequencedAssembly(Identifier id) {
        return new SequencedAssemblyRecipeBuilder(id);
    }

    public static final class Builder<R extends Recipe<?>> extends ProcessingRecipeBuilder<R, Builder<R>> {
        private final Function<Builder<R>, R> factory;
        private final List<FluidIngredient> fluidIngredients = new ArrayList<>();
        private final List<FluidStack> fluidResults = new ArrayList<>();
        private HeatCondition heat = HeatCondition.NONE;
        private int time = 100;
        private boolean keepHeldItem;

        private Builder(String directory, Identifier id, Function<Builder<R>, R> factory) {
            super(directory, id);
            this.factory = factory;
        }

        @Override
        protected Builder<R> builder() {
            return this;
        }

        public Builder<R> duration(int ticks) {
            validate(ticks > 0 && switch (directory) {
                case "milling", "cutting", "mixing", "crushing" -> true;
                default -> false;
            }, "requires a timed recipe and a positive duration");
            time = ticks;
            return this;
        }

        public Builder<R> requiresHeat(HeatCondition condition) {
            validate(isBasin(), "does not support a heat requirement");
            heat = condition;
            return this;
        }

        public Builder<R> toolNotConsumed() {
            validate("deploying".equals(directory) || "item_application".equals(directory), "does not support keeping a tool");
            keepHeldItem = true;
            return this;
        }

        public Builder<R> require(Fluid fluid, int amount) {
            return require(new FluidStackIngredient(fluid, DataComponentPatch.EMPTY, amount));
        }

        public Builder<R> require(TagKey<Fluid> tag, int amount) {
            return require(new FluidTagIngredient(tag, amount));
        }

        public Builder<R> require(FluidIngredient ingredient) {
            validate(ingredient.amount() > 0 && (isBasin() || "filling".equals(directory)), "has an invalid fluid input");
            fluidIngredients.add(ingredient);
            return this;
        }

        public Builder<R> output(Fluid fluid, int amount) {
            return output(new FluidStack(fluid, amount));
        }

        public Builder<R> output(FluidStack fluid) {
            validate(!fluid.isEmpty() && ("mixing".equals(directory) || "emptying".equals(directory)), "has an invalid fluid output");
            fluidResults.add(fluid.copy());
            return this;
        }

        private boolean isBasin() {
            return "mixing".equals(directory) || "compacting".equals(directory);
        }

        private List<SizedIngredient> basinInputs() {
            var inputs = SizedIngredient.of(ingredients);
            validate(inputs.size() <= 9 && (!inputs.isEmpty() || !fluidIngredients.isEmpty()), "has invalid basin inputs");
            return List.copyOf(inputs);
        }

        private Ingredient input() {
            validate(ingredients.size() == 1, "requires one item input");
            return ingredients.getFirst();
        }

        private Ingredient target() {
            validate(ingredients.size() == 2, "requires a target and a held item");
            return ingredients.getFirst();
        }

        private List<ProcessingOutput> outputs(int limit) {
            validate(results.size() <= limit && (!results.isEmpty() || !fluidResults.isEmpty()), "has invalid outputs");
            return List.copyOf(results);
        }

        private ItemStackTemplate result() {
            validate(results.size() == 1 && results.getFirst().chance() == 1, "requires one guaranteed result");
            var output = results.getFirst();
            return new ItemStackTemplate(output.item(), output.count(), output.components());
        }

        @Override
        protected R createRecipe() {
            validate("filling".equals(directory) ? fluidIngredients.size() == 1 : fluidIngredients.size() <= 2, "has invalid fluid inputs");
            validate("emptying".equals(directory) ? fluidResults.size() == 1 : fluidResults.size() <= 2, "has invalid fluid outputs");
            return factory.apply(this);
        }
    }
}
