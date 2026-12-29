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

package plus.dragons.createdragonsplus.common.kinetics.fan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.serialization.JsonOps;
import com.zurrtum.create.content.processing.recipe.ProcessingOutput;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import plus.dragons.createdragonsplus.common.kinetics.fan.coloring.ColoringRecipe;
import plus.dragons.createdragonsplus.common.kinetics.fan.freezing.FreezingRecipe;
import plus.dragons.createdragonsplus.common.recipe.ExactStackIngredient;

class FanRecipeCodecTest {
    private static RegistryOps<com.google.gson.JsonElement> registryOps;

    @BeforeAll
    static void bootstrapRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        for (var item : List.of(Items.PACKED_ICE, Items.ICE, Items.WOOL.lime(), Items.WOOL.white())) {
            if (!item.builtInRegistryHolder().areComponentsBound()) {
                item.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
            }
        }
        RegistryAccess.Frozen registryAccess = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        registryOps = RegistryOps.create(JsonOps.INSTANCE, registryAccess);
    }

    @Test
    void simpleFanRecipeCodecRoundTrips() {
        var expected = new FreezingRecipe(
                List.of(new ProcessingOutput(Items.PACKED_ICE.getDefaultInstance())),
                List.of(Ingredient.of(Items.ICE)));
        var codec = FreezingRecipe.Serializer.INSTANCE.codec().codec();
        var json = codec
                .encodeStart(registryOps, expected)
                .getOrThrow();
        var decoded = codec.parse(registryOps, json).getOrThrow();

        assertEquals(expected.results(), decoded.results());
        assertEquals(expected.ingredient(), decoded.ingredient());
    }

    @Test
    void coloringCodecPreservesJsonContract() {
        var expected = new ColoringRecipe(
                List.of(new ProcessingOutput(Items.WOOL.lime().getDefaultInstance())),
                List.of(Ingredient.of(Items.WOOL.white())),
                Identifier.withDefaultNamespace("lime"),
                ColoringRecipe.DEFAULT_DYE_FLUID_AMOUNT);
        var json = ColoringRecipe.Serializer.CODEC
                .codec()
                .encodeStart(registryOps, expected)
                .getOrThrow();
        var decoded = ColoringRecipe.Serializer.CODEC
                .codec()
                .parse(registryOps, json)
                .getOrThrow();

        assertEquals(expected, decoded);
    }

    @Test
    void explicitDyeAmountOverridesAutomaticCostAndSurvivesSerialization() {
        var builder = ColoringRecipe.builder(Identifier.parse("example:lime_wool"), Identifier.withDefaultNamespace("lime"))
                .require(Items.WOOL.white()).output(Items.WOOL.lime());
        var codec = ColoringRecipe.Serializer.CODEC.codec();
        var json = codec.encodeStart(registryOps, builder.dyeFluidAmount(8100).build().value()).getOrThrow();
        assertEquals(8100, codec.parse(registryOps, json).getOrThrow().dyeFluidAmount());
        assertThrows(IllegalArgumentException.class, () -> builder.dyeFluidAmount(0));
        assertThrows(IllegalArgumentException.class, () -> builder.dyeFluidAmount(ColoringRecipe.MAX_DYE_FLUID_AMOUNT + 1));
    }

    @Test
    void exactInputsIgnoreCountButDistinguishComponentChanges() {
        var stack = new ItemStack(Items.WOOL.white(), 4);
        var plain = new ExactStackIngredient(stack);
        assertTrue(plain.test(stack.copyWithCount(1)));
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("Named wool"));
        assertFalse(plain.test(stack));
        var named = new ExactStackIngredient(stack);
        assertTrue(named.test(stack.copyWithCount(2)));
        assertFalse(named.test(new ItemStack(Items.WOOL.white())));
    }
}
