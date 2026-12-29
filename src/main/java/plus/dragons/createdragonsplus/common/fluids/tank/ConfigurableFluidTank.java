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

package plus.dragons.createdragonsplus.common.fluids.tank;

import com.zurrtum.create.infrastructure.fluids.FluidStack;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

/** A single Fabric tank with independent insertion and extraction policies. Amounts use Fabric fluid units. */
public class ConfigurableFluidTank extends SingleFluidStorage {
    private final int capacity;
    private final Consumer<FluidStack> updateCallback;
    private Predicate<FluidStack> insertion = stack -> true;
    private Predicate<FluidStack> extraction = stack -> true;

    public ConfigurableFluidTank(int capacity, Consumer<FluidStack> updateCallback) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Tank capacity must be positive");
        }
        this.capacity = capacity;
        this.updateCallback = Objects.requireNonNull(updateCallback);
    }

    public ConfigurableFluidTank allowInsertion() {
        return allowInsertion(stack -> true);
    }

    public ConfigurableFluidTank allowInsertion(Predicate<FluidStack> predicate) {
        insertion = Objects.requireNonNull(predicate);
        return this;
    }

    public ConfigurableFluidTank forbidInsertion() {
        return allowInsertion(stack -> false);
    }

    public ConfigurableFluidTank allowExtraction() {
        return allowExtraction(stack -> true);
    }

    public ConfigurableFluidTank allowExtraction(Predicate<FluidStack> predicate) {
        extraction = Objects.requireNonNull(predicate);
        return this;
    }

    /** Spelling retained for consumers of the original API. */
    public ConfigurableFluidTank allowExtration(Predicate<FluidStack> predicate) {
        return allowExtraction(predicate);
    }

    public ConfigurableFluidTank forbidExtraction() {
        return allowExtraction(stack -> false);
    }

    @Override
    protected long getCapacity(FluidVariant resource) {
        return capacity;
    }

    public int getSpace() {
        return capacity - getFluidAmount();
    }

    public int getFluidAmount() {
        return (int) getAmount();
    }

    public boolean isEmpty() {
        return isResourceBlank();
    }

    /** Returns a snapshot. Changes must be made through the storage or setFluid. */
    public FluidStack getFluid() {
        return stack(variant, amount);
    }

    private static FluidStack stack(FluidVariant variant, long amount) {
        return amount == 0 ? FluidStack.EMPTY
                : new FluidStack(variant.getFluid(), Math.min(Integer.MAX_VALUE, amount), variant.getComponentsPatch());
    }

    private static FluidVariant variantOf(FluidStack stack) {
        return FluidVariant.of(stack.getFluid(), stack.getComponentChanges());
    }

    public void setFluid(FluidStack stack) {
        setContent(stack);
        updateCallback.accept(getFluid());
    }

    void setContent(FluidStack stack) {
        variant = stack.isEmpty() ? FluidVariant.blank() : variantOf(stack);
        amount = stack.isEmpty() ? 0 : Math.min(capacity, stack.getAmount());
    }

    @Override
    protected void onFinalCommit() {
        updateCallback.accept(getFluid());
    }

    @Override
    public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        return maxAmount > 0 && insertion.test(stack(resource, maxAmount)) ? super.insert(resource, maxAmount, transaction) : 0;
    }

    @Override
    public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        return maxAmount > 0 && resource.equals(variant) && extraction.test(getFluid()) ? super.extract(resource, maxAmount, transaction) : 0;
    }

    public int fill(FluidStack resource, boolean simulate) {
        return fill(resource, simulate, false);
    }

    public int fill(FluidStack resource, boolean simulate, boolean forced) {
        if (resource.isEmpty() || !forced && !insertion.test(resource)) {
            return 0;
        }
        try (Transaction transaction = Transaction.openOuter()) {
            long inserted = super.insert(variantOf(resource), resource.getAmount(), transaction);
            if (!simulate) {
                transaction.commit();
            }
            return (int) inserted;
        }
    }

    public FluidStack drain(FluidStack resource, boolean simulate) {
        return drain(resource, simulate, false);
    }

    public FluidStack drain(FluidStack resource, boolean simulate, boolean forced) {
        return !resource.isEmpty() && variantOf(resource).equals(variant)
                ? drain(resource.getAmount(), simulate, forced)
                : FluidStack.EMPTY;
    }

    public FluidStack drain(int maxDrain, boolean simulate) {
        return drain(maxDrain, simulate, false);
    }

    public FluidStack drain(int maxDrain, boolean simulate, boolean forced) {
        if (maxDrain <= 0 || isEmpty() || !forced && !extraction.test(getFluid())) {
            return FluidStack.EMPTY;
        }
        try (Transaction transaction = Transaction.openOuter()) {
            FluidVariant resource = variant;
            long drained = super.extract(resource, maxDrain, transaction);
            if (!simulate) {
                transaction.commit();
            }
            return stack(resource, drained);
        }
    }
}
