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

package plus.dragons.createdragonsplus.client.fluid;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.content.logistics.itemHatch.HatchFilterSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import plus.dragons.createdragonsplus.fluid.hatch.FluidHatchBlock;

public final class FluidHatchFilterSlot extends HatchFilterSlot {
    @Override
    public Vec3 getLocalOffset(BlockState state) {
        var offset = super.getLocalOffset(state.setValue(FluidHatchBlock.FACING, Direction.SOUTH));
        return rotateHorizontally(state, VecHelper.rotateCentered(offset, FluidHatchBlock.modelRotationX(state), Direction.Axis.X));
    }

    @Override
    public boolean testHit(LevelAccessor level, BlockPos pos, BlockState state, Vec3 localHit) {
        var center = getLocalOffset(state).relative(FluidHatchBlock.topDirection(state), -0.125);
        return localHit.distanceTo(center) < scale / 2;
    }

    @Override
    public void rotate(BlockState state, PoseStack ms) {
        super.rotate(state, ms);
        ms.mulPose(Axis.XP.rotationDegrees(FluidHatchBlock.modelRotationX(state)));
    }
}
