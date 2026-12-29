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

import com.zurrtum.create.AllRecipeTypes;
import com.zurrtum.create.content.kinetics.mixer.PotionRecipe;
import com.zurrtum.create.content.processing.recipe.HeatCondition;
import java.util.HashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import plus.dragons.createdragonsplus.CreateDragonsPlus;
import plus.dragons.createdragonsplus.common.recipe.UpdateRecipesEvent;
import plus.dragons.createdragonsplus.config.CDPConfig;
import plus.dragons.createdragonsplus.fluid.FluidUnits;
import plus.dragons.createdragonsplus.registry.CDPFluids;
import plus.dragons.createdragonsplus.registry.CDPTags;

public final class CDPRuntimeRecipes {
    private static boolean registered;

    private CDPRuntimeRecipes() {}

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        UpdateRecipesEvent.EVENT.register(CDPRuntimeRecipes::update);
    }

    private static void update(UpdateRecipesEvent event) {
        var features = CDPConfig.features();
        if (features.generateAutomaticBrewingRecipeForDragonBreathFluid.get()) {
            addDragonBreathRecipes(event);
        }
        boolean polished = features.generateSandPaperPolishingRecipeForPolishedBlocks.get();
        boolean deoxidize = features.generateSandPaperPolishingRecipeForOxidizedBlocks.get();
        boolean unwax = features.generateSandPaperPolishingRecipeForWaxedBlocks.get();
        boolean wax = features.generateDeployingRecipeForWaxing.get();
        boolean oxidize = features.generateSplashingRecipeForOxidation.get();
        var polishing = new BlockConversions(AllRecipeTypes.SANDPAPER_POLISHING);
        var waxing = new BlockConversions(AllRecipeTypes.DEPLOYING);
        var washing = new BlockConversions(AllRecipeTypes.SPLASHING);
        if (polished) {
            BuiltInRegistries.BLOCK.entrySet().stream()
                    .filter(entry -> entry.getKey().identifier().getPath().contains("polished_"))
                    .forEach(entry -> {
                        Identifier base = entry.getKey().identifier().withPath(path -> path.replace("polished_", ""));
                        BuiltInRegistries.BLOCK.get(base)
                                .filter(holder -> !holder.is(CDPTags.NOT_APPLICABLE_POLISHING))
                                .ifPresent(holder -> polishing.add(holder.value(), entry.getValue()));
                    });
        }
        if (deoxidize || unwax || wax || oxidize) {
            // The forward maps include Fabric API registrations even when a mod has cached an older inverse.
            var waxed = new HashMap<>(HoneycombItem.WAX_OFF_BY_BLOCK.get());
            waxed.putAll(HoneycombItem.WAXABLES.get().inverse());
            var oxidized = WeatheringCopper.NEXT_BY_BLOCK.get().inverse();
            for (Block block : BuiltInRegistries.BLOCK) {
                Block bare = waxed.get(block);
                if (bare != null) {
                    if (unwax) {
                        polishing.add(block, bare);
                    }
                    continue;
                }
                BlockState state = block.defaultBlockState();
                if (deoxidize) {
                    var previous = WeatheringCopper.getPrevious(state).map(BlockState::getBlock).orElse(oxidized.get(block));
                    polishing.add(block, previous);
                }
                if (wax && !state.is(CDPTags.NOT_APPLICABLE_WAXING)) {
                    HoneycombItem.getWaxed(state).ifPresent(coated -> waxing.add(block, coated.getBlock()));
                }
                if (oxidize) {
                    var next = WeatheringCopper.getNext(block);
                    if (block instanceof WeatheringCopper copper) {
                        next = copper.getNext(state).map(BlockState::getBlock).or(() -> WeatheringCopper.getNext(block));
                    }
                    next.filter(target -> !waxed.containsKey(target)).ifPresent(target -> washing.add(block, target));
                }
            }
        }
        polishing.generate(event, (id, input, output) -> CreateRecipeBuilders.polishing(id)
                .require(input).output(output).build());
        waxing.generate(event, (id, input, output) -> CreateRecipeBuilders.deploying(id)
                .require(input).require(Items.HONEYCOMB_BLOCK).toolNotConsumed().output(output).build());
        washing.generate(event, (id, input, output) -> CreateRecipeBuilders.splashing(id)
                .require(input).output(output).build());
    }

    private static void addDragonBreathRecipes(UpdateRecipesEvent event) {
        for (var holder : event.getRecipes(AllRecipeTypes.POTION)) {
            if (!(holder.value() instanceof PotionRecipe potion)
                    || !potion.ingredient().acceptsItem(Items.DRAGON_BREATH.builtInRegistryHolder())) {
                continue;
            }
            Identifier source = holder.id().identifier();
            Identifier id = CreateDragonsPlus.id("potion_mixing/" + source.getNamespace() + "/"
                    + source.getPath() + "_using_dragon_breath_fluid");
            if (event.getRecipe(id).isPresent()) {
                continue;
            }
            event.addRecipe(CreateRecipeBuilders.mixing(id)
                    .require(potion.fluidIngredient())
                    .require(CDPFluids.DRAGON_BREATH.getSource(), Math.toIntExact(FluidUnits.QUARTER_BUCKET))
                    .requiresHeat(HeatCondition.HEATED)
                    .output(potion.result())
                    .build());
        }
    }
}
