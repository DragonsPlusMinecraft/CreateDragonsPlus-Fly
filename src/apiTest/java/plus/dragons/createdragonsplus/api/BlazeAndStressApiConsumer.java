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

package plus.dragons.createdragonsplus.api;

import com.zurrtum.create.client.flywheel.api.visualization.VisualizationContext;
import com.zurrtum.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import plus.dragons.createdragonsplus.api.registry.CDPRegistryEntry;
import plus.dragons.createdragonsplus.client.processing.blaze.BlazeRenderModelProvider;
import plus.dragons.createdragonsplus.client.processing.blaze.BlazeRenderModels;
import plus.dragons.createdragonsplus.common.processing.blaze.BlazeBlock;
import plus.dragons.createdragonsplus.common.processing.blaze.BlazeBlockEntity;
import plus.dragons.createdragonsplus.common.processing.blaze.BlazeBlockRenderer;
import plus.dragons.createdragonsplus.common.processing.blaze.BlazeBlockVisual;
import plus.dragons.createdragonsplus.common.processing.blaze.BlazeMovementBehaviour;
import plus.dragons.createdragonsplus.common.processing.blaze.BlazeMovementRenderBehaviour;
import plus.dragons.createdragonsplus.config.StressConfig;

/** Compile-only downstream consumer that protects the public addon API. */
final class BlazeAndStressApiConsumer {
    private BlazeAndStressApiConsumer() {}

    static void registerClientModels(Block block, BlazeMovementBehaviour movement) {
        BlazeRenderModels.register(block, BlazeRenderModelProvider.hat(context -> null));
        BlazeMovementRenderBehaviour.attachTo(movement);
    }

    static void registerStress(
            ConsumerStressConfig config,
            Identifier blockId,
            Block block,
            CDPRegistryEntry<Block> entry) {
        config.setImpact(blockId, 4);
        config.setCapacity(block, 16);
        config.setNoImpact(entry);
    }

    abstract static class ConsumerBlazeBlock extends BlazeBlock<ConsumerBlazeBlockEntity> {
        protected ConsumerBlazeBlock(Properties properties) {
            super(properties);
        }
    }

    abstract static class ConsumerBlazeBlockEntity extends BlazeBlockEntity {
        protected ConsumerBlazeBlockEntity(
                BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        @Override
        public boolean isActive() {
            return true;
        }

        @Override
        public boolean isCreative() {
            return false;
        }

        @Override
        public HeatLevel getHeatLevel() {
            return HeatLevel.KINDLED;
        }
    }

    static class ConsumerBlazeRenderer extends BlazeBlockRenderer<ConsumerBlazeBlockEntity> {
        ConsumerBlazeRenderer(BlockEntityRendererProvider.Context context) {
            super(context, true);
        }
    }

    static class ConsumerBlazeVisual extends BlazeBlockVisual<ConsumerBlazeBlockEntity> {
        ConsumerBlazeVisual(
                VisualizationContext context,
                ConsumerBlazeBlockEntity blockEntity,
                float partialTick) {
            super(context, blockEntity, partialTick);
        }
    }

    static class ConsumerStressConfig extends StressConfig {
        ConsumerStressConfig() {
            super("api_consumer");
        }

        @Override
        protected int getVersion() {
            return 2;
        }
    }
}
