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

package plus.dragons.createdragonsplus.mixin.create;

import com.zurrtum.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.zurrtum.create.content.kinetics.mixer.MixingRecipe;
import com.zurrtum.create.content.processing.basin.BasinBlockEntity;
import com.zurrtum.create.content.processing.basin.BasinOperatingBlockEntity;
import com.zurrtum.create.foundation.fluid.FluidIngredient;
import java.util.HashSet;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import plus.dragons.createdragonsplus.common.kinetics.fan.coloring.DyeFluidMixingRecipes;
import plus.dragons.createdragonsplus.fluid.dye.DyeVariant;
import plus.dragons.createdragonsplus.fluid.dye.DyeVariantRegistry;
import plus.dragons.createdragonsplus.registry.CDPFluids;
import plus.dragons.createdragonsplus.util.ItemStackKey;

@Mixin(BasinOperatingBlockEntity.class)
public abstract class BasinOperatingBlockEntityMixin {
    // Create Fly stores the nine output slots immediately after the nine inputs.
    @Unique
    private static final int CDP_INPUT_SLOTS = 9;

    @Shadow
    protected Recipe<?> currentRecipe;

    @Shadow
    protected abstract Optional<BasinBlockEntity> getBasin();

    @Shadow
    protected abstract boolean matchBasinRecipe(Recipe<?> recipe);

    @Inject(method = "getMatchingRecipes", at = @At("RETURN"), cancellable = true)
    private void createDragonsPlus$findDyeFluidMixingRecipe(CallbackInfoReturnable<Recipe<?>> callback) {
        if (callback.getReturnValue() != null
                || !((Object) this instanceof MechanicalMixerBlockEntity)
                || !DyeFluidMixingRecipes.isEnabled()) {
            return;
        }
        Optional<BasinBlockEntity> optionalBasin = getBasin();
        if (optionalBasin.isEmpty()) {
            return;
        }
        BasinBlockEntity basin = optionalBasin.get();
        Level level = basin.getLevel();
        if (level == null) {
            return;
        }
        for (DyeVariant variant : DyeVariantRegistry.all()) {
            if (!CDPFluids.DYES_BY_VARIANT.containsKey(variant.id())
                    || !createDragonsPlus$hasDye(basin, DyeFluidMixingRecipes.fluid(variant.id(), 1))) {
                continue;
            }
            var seen = new HashSet<ItemStackKey>();
            for (int slot = 0; slot < CDP_INPUT_SLOTS; slot++) {
                ItemStack input = basin.itemCapability.getItem(slot);
                if (input.isEmpty() || !seen.add(ItemStackKey.of(input))) {
                    continue;
                }
                var recipe = DyeFluidMixingRecipes.create(variant, input, level);
                if (recipe.isEmpty()) {
                    continue;
                }
                var batch = DyeFluidMixingRecipes.getBatch(recipe.get());
                if (batch.isPresent() && matchBasinRecipe(batch.get())) {
                    callback.setReturnValue(batch.get());
                    return;
                }
                if (matchBasinRecipe(recipe.get())) {
                    callback.setReturnValue(recipe.get());
                    return;
                }
            }
        }
    }

    @Unique
    private static boolean createDragonsPlus$hasDye(BasinBlockEntity basin, FluidIngredient dye) {
        int remaining = dye.amount();
        for (var tank : basin.inputTank.getTanks()) {
            var fluid = tank.getFluid();
            if (!fluid.isEmpty() && dye.test(fluid)) {
                remaining -= fluid.getAmount();
                if (remaining <= 0) {
                    return true;
                }
            }
        }
        return false;
    }

    @Inject(method = "matchBasinRecipe", at = @At("HEAD"), cancellable = true)
    private void createDragonsPlus$checkDyeInputs(Recipe<?> recipe, CallbackInfoReturnable<Boolean> callback) {
        if (!(recipe instanceof MixingRecipe mixing) || !DyeFluidMixingRecipes.isDyeRecipe(mixing)) {
            return;
        }
        var basin = getBasin().orElse(null);
        if (basin == null || !createDragonsPlus$hasDye(basin, mixing.fluidIngredients().getFirst())) {
            callback.setReturnValue(false);
            return;
        }
        var ingredient = mixing.ingredients().getFirst();
        int remaining = ingredient.getCount();
        for (int slot = 0; slot < CDP_INPUT_SLOTS; slot++) {
            var stack = basin.itemCapability.getItem(slot);
            if (ingredient.test(stack)) {
                remaining -= stack.getCount();
                if (remaining <= 0) {
                    return;
                }
            }
        }
        callback.setReturnValue(false);
    }

    @Inject(method = "applyBasinRecipe", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/content/processing/basin/BasinOperatingBlockEntity;continueWithPreviousRecipe()Z"))
    private void createDragonsPlus$preferFullBatch(CallbackInfo ci) {
        DyeFluidMixingRecipes.getBatch(currentRecipe).filter(this::matchBasinRecipe).ifPresent(batch -> currentRecipe = batch);
    }
}
