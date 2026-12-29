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

package plus.dragons.createdragonsplus.common.fluids.pipe;

import com.zurrtum.create.api.effect.OpenPipeEffectHandler;
import com.zurrtum.create.content.fluids.OpenEndedPipe;
import com.zurrtum.create.infrastructure.fluids.FluidStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.ApiStatus.Internal;

/** An open-pipe effect which keeps the unconsumed fluid for the next insertion. */
public interface ConsumingOpenPipeEffectHandler extends OpenPipeEffectHandler {
    /** Returns the amount consumed, in Fabric fluid units. The supplied stack is a copy. */
    int consume(Level level, AABB area, FluidStack fluid);

    @Internal
    static FluidStack getRemainder(ConsumingOpenPipeEffectHandler handler, OpenEndedPipe pipe, FluidStack fluid) {
        if (fluid.isEmpty()) {
            return FluidStack.EMPTY;
        }
        int contained = fluid.getAmount();
        int consumed = handler.consume(pipe.getWorld(), pipe.getAOE(), fluid.copy());
        if (consumed < 0 || consumed > contained) {
            throw new IllegalStateException("Open pipe effect %s at %s consumed %d of %d fluid units"
                    .formatted(handler.getClass().getName(), pipe.getPos(), consumed, contained));
        }
        return consumed == contained ? FluidStack.EMPTY : fluid.copyWithAmount(contained - consumed);
    }
}
