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

import com.zurrtum.create.client.AllFluidConfigs;
import com.zurrtum.create.client.infrastructure.fluid.FluidConfig;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import plus.dragons.createdragonsplus.CreateDragonsPlus;
import plus.dragons.createdragonsplus.api.registry.CDPFluidEntry;
import plus.dragons.createdragonsplus.config.CDPClientConfig;
import plus.dragons.createdragonsplus.fluid.dye.DyeVariant;
import plus.dragons.createdragonsplus.fluid.dye.DyeVariantRegistry;
import plus.dragons.createdragonsplus.registry.CDPFluids;

public final class CDPFluidRenderers {
    private static final Identifier DYE_STILL = CreateDragonsPlus.id("fluid/dye_still");
    private static final Identifier DYE_FLOW = CreateDragonsPlus.id("fluid/dye_flow");
    private static final Identifier DRAGON_STILL = CreateDragonsPlus.id("fluid/dragon_breath_still");
    private static final Identifier DRAGON_FLOW = CreateDragonsPlus.id("fluid/dragon_breath_flow");

    private CDPFluidRenderers() {}

    public static void register() {
        for (DyeVariant variant : DyeVariantRegistry.all()) {
            register(
                    CDPFluids.DYES_BY_VARIANT.get(variant.id()),
                    new SimpleFluidRenderHandler(DYE_STILL, DYE_FLOW, 0xFF000000 | variant.color()),
                    variant.color(),
                    () -> 96.0F * CDPClientConfig.get().dyeVisionMultiplier.getF() / 256.0F);
        }
        register(
                CDPFluids.DRAGON_BREATH,
                new SimpleFluidRenderHandler(DRAGON_STILL, DRAGON_FLOW),
                0xDE9DC5,
                () -> 96.0F * CDPClientConfig.get().dragonBreathVisionMultiplier.getF() / 256.0F);
    }

    private static void register(
            CDPFluidEntry<? extends Fluid> entry,
            SimpleFluidRenderHandler handler,
            int fogColor,
            java.util.function.Supplier<Float> fogDistance) {
        Fluid source = entry.getSource();
        Fluid flowing = entry.getFlowing();
        FluidRenderHandlerRegistry.INSTANCE.register(source, flowing, handler);
        BlockRenderLayerMap.putFluids(ChunkSectionLayer.TRANSLUCENT, source, flowing);
        FluidConfig config = new FluidConfig(
                () -> handler.getFluidSprites(null, null, source.defaultFluidState())[0],
                () -> handler.getFluidSprites(null, null, source.defaultFluidState())[1],
                components -> 0xFF000000 | fogColor,
                fogDistance,
                fogColor);
        AllFluidConfigs.ALL.put(source, config);
        AllFluidConfigs.ALL.put(flowing, config);
    }
}
