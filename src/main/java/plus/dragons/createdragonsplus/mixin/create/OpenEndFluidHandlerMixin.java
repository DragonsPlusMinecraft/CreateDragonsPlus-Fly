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

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.api.effect.OpenPipeEffectHandler;
import com.zurrtum.create.content.fluids.OpenEndedPipe;
import com.zurrtum.create.infrastructure.fluids.BucketFluidInventory;
import com.zurrtum.create.infrastructure.fluids.FluidStack;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import plus.dragons.createdragonsplus.common.fluids.pipe.ConsumingOpenPipeEffectHandler;

@Mixin(targets = "com.zurrtum.create.content.fluids.OpenEndedPipe$OpenEndFluidHandler")
public abstract class OpenEndFluidHandlerMixin {
    @Shadow
    @Final
    private OpenEndedPipe this$0;
    @Shadow
    private FluidStack stack;

    @Inject(method = "getMaxAmount", at = @At("HEAD"), cancellable = true)
    private void createDragonsPlus$allowAccumulation(FluidStack fluid, CallbackInfoReturnable<Integer> callback) {
        if (OpenPipeEffectHandler.REGISTRY.get(fluid.getFluid()) instanceof ConsumingOpenPipeEffectHandler) {
            callback.setReturnValue(BucketFluidInventory.CAPACITY);
        }
    }

    @Inject(method = "canInsert", at = @At("HEAD"), cancellable = true)
    private void createDragonsPlus$preserveRemainder(int slot, FluidStack resource, Direction side, CallbackInfoReturnable<Boolean> callback) {
        if (!stack.isEmpty() && OpenPipeEffectHandler.REGISTRY.get(stack.getFluid()) instanceof ConsumingOpenPipeEffectHandler
                && !FluidStack.areFluidsAndComponentsEqualIgnoreCapacity(stack, resource)) {
            callback.setReturnValue(false);
        }
    }

    @WrapOperation(method = "markDirty", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/api/effect/OpenPipeEffectHandler;apply(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/AABB;Lcom/zurrtum/create/infrastructure/fluids/FluidStack;)V"))
    private void createDragonsPlus$consume(OpenPipeEffectHandler handler, Level level, AABB area, FluidStack fluid, Operation<Void> original) {
        original.call(handler, level, area, fluid);
        if (handler instanceof ConsumingOpenPipeEffectHandler consuming) {
            stack = ConsumingOpenPipeEffectHandler.getRemainder(consuming, this$0, fluid);
        }
    }

    @WrapOperation(method = "markDirty", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/content/fluids/OpenEndedPipe;provideFluidToSpace(Lcom/zurrtum/create/infrastructure/fluids/FluidStack;Z)Z"))
    private boolean createDragonsPlus$skipPlacement(OpenEndedPipe pipe, FluidStack fluid, boolean simulate, Operation<Boolean> original,
            @Local OpenPipeEffectHandler handler) {
        return !(handler instanceof ConsumingOpenPipeEffectHandler) && original.call(pipe, fluid, simulate);
    }
}
