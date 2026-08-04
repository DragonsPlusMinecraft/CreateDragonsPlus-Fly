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

package plus.dragons.createdragonsplus.client.ponder.scenes;

import com.zurrtum.create.AllItems;
import com.zurrtum.create.catnip.math.Pointing;
import com.zurrtum.create.client.foundation.ponder.CreateSceneBuilder;
import com.zurrtum.create.client.ponder.api.PonderPalette;
import com.zurrtum.create.client.ponder.api.scene.SceneBuilder;
import com.zurrtum.create.client.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import plus.dragons.createdragonsplus.registry.CDPFluids;
import plus.dragons.createdragonsplus.registry.CDPTags;

public final class CDPPonderScenesImpl {
    private CDPPonderScenesImpl() {}

    public static void bulkColoring(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("bulk_coloring", "Bulk Coloring");
        scene.configureBasePlate(1, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(4, 1, 2, 6, 2, 2), Direction.WEST);
        scene.idle(10);

        BlockState dye = CDPFluids.DYES_BY_VARIANT.get(Identifier.withDefaultNamespace("lime"))
                .getSource()
                .defaultFluidState()
                .createLegacyBlock();
        scene.world().setBlock(util.grid().at(4, 2, 2), dye, false);
        var airCurrent = util.select().fromTo(4, 2, 2, 1, 2, 2);
        scene.overlay().showOutline(PonderPalette.GREEN, airCurrent, airCurrent, 20);
        scene.idle(30);

        var belt = util.select().fromTo(0, 1, 1, 2, 2, 4);
        scene.world().showSection(belt, Direction.DOWN);
        var transported = scene.world()
                .createItemOnBelt(util.grid().at(2, 1, 3), Direction.SOUTH, Items.RED_WOOL.getDefaultInstance());
        scene.overlay()
                .showText(70)
                .pointAt(util.vector().topOf(2, 1, 2))
                .attachKeyFrame()
                .text("Air Flows passing through Liquid Dye create a Coloring Setup");
        scene.idle(75);
        scene.world().changeBeltItemTo(transported, Items.LIME_WOOL.getDefaultInstance());
        scene.idle(35);

        scene.overlay()
                .showText(80)
                .pointAt(util.vector().topOf(2, 1, 2))
                .attachKeyFrame()
                .text("Like Bulk Blasting and Bulk Smoking, Bulk Coloring is automatically compatible with certain crafting recipes using dyes");
        scene.world().changeBeltItemTo(transported, AllItems.DOUGH.getDefaultInstance());
        scene.idle(45);
        scene.world().changeBeltItemTo(transported, Items.SLIME_BALL.getDefaultInstance());
        scene.idle(45);

        scene.overlay()
                .showText(70)
                .pointAt(util.vector().topOf(1, 1, 2))
                .attachKeyFrame()
                .text("Coloring Air Flow can also affect entities, changing their color.");
        scene.overlay()
                .showControls(util.vector().topOf(1, 1, 2), Pointing.DOWN, 40)
                .withItem(Items.LIME_DYE.getDefaultInstance());
        scene.idle(75);
        scene.overlay()
                .showText(70)
                .pointAt(util.vector().topOf(1, 1, 2))
                .attachKeyFrame()
                .text("Equipped armor will also be colored.");
        scene.overlay()
                .showControls(util.vector().topOf(1, 1, 2), Pointing.DOWN, 40)
                .withItem(Items.LEATHER_CHESTPLATE.getDefaultInstance());
        scene.idle(80);
    }

    public static void bulkFreezing(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("bulk_freezing", "Bulk Freezing");
        scene.configureBasePlate(0, 1, 5);
        scene.world().showSection(util.select().layer(0), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(2, 1, 4, 2, 2, 7), Direction.NORTH);
        scene.idle(10);
        scene.overlay()
                .showControls(util.vector().centerOf(2, 3, 4), Pointing.DOWN, 20)
                .withItem(Items.POWDER_SNOW_BUCKET.getDefaultInstance())
                .rightClick();
        var snow = scene.world().showIndependentSection(util.select().position(2, 3, 4), Direction.DOWN);
        scene.world().moveSection(snow, new Vec3(0, -1, 0), 0);
        scene.world().setKineticSpeed(util.select().fromTo(2, 2, 5, 2, 2, 6), -8);
        scene.idle(30);
        var airCurrent = util.select().fromTo(2, 2, 1, 2, 2, 4);
        scene.overlay().showOutline(PonderPalette.WHITE, airCurrent, airCurrent, 20);
        scene.overlay()
                .showText(80)
                .pointAt(util.vector().topOf(2, 1, 2))
                .attachKeyFrame()
                .text("Air Flows passing through Powder Snow create a Freezing Setup");
        var belt = util.select().fromTo(0, 1, 2, 5, 1, 2);
        scene.world().showSection(belt, Direction.DOWN);
        var transported = scene.world()
                .createItemOnBelt(util.grid().at(1, 1, 2), Direction.DOWN, Items.BLAZE_ROD.getDefaultInstance());
        scene.idle(90);
        scene.world().changeBeltItemTo(transported, Items.BREEZE_ROD.getDefaultInstance());
        scene.idle(40);
    }

    public static void bulkSanding(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        BlockState catalyst = Blocks.SAND.defaultBlockState();
        for (var holder : BuiltInRegistries.BLOCK.getTagOrEmpty(CDPTags.FAN_SANDING_CATALYSTS)) {
            catalyst = holder.value().defaultBlockState();
            break;
        }
        scene.world().setBlock(util.grid().at(3, 2, 3), catalyst, false);
        scene.title("bulk_sanding", "Bulk Sanding");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(3, 1, 3, 5, 2, 3), Direction.WEST);
        scene.world().setKineticSpeed(util.select().fromTo(4, 2, 3, 5, 2, 3), -8);
        scene.idle(20);
        var airCurrent = util.select().fromTo(3, 2, 3, 0, 2, 3);
        scene.overlay().showOutline(PonderPalette.OUTPUT, airCurrent, airCurrent, 20);
        scene.overlay()
                .showText(80)
                .pointAt(util.vector().topOf(1, 1, 3))
                .attachKeyFrame()
                .text("Air Flows passing through Bulk Sanding Catalysts (Example: Quicksand) create a Sanding Setup");
        scene.world().showSection(util.select().position(1, 1, 3), Direction.DOWN);
        scene.world().createItemOnBeltLike(
                util.grid().at(1, 1, 3), Direction.UP, Blocks.DIORITE.asItem().getDefaultInstance());
        scene.idle(85);
        scene.world().createItemOnBeltLike(
                util.grid().at(1, 1, 3), Direction.UP, Blocks.POLISHED_DIORITE.asItem().getDefaultInstance());
        scene.overlay()
                .showText(80)
                .pointAt(util.vector().topOf(1, 1, 3))
                .attachKeyFrame()
                .text("Like Bulk Blasting and Bulk Smoking, Bulk Sanding is automatically compatible with Sand Paper polishing recipes");
        scene.idle(90);
    }

    public static void bulkEnding(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("bulk_ending", "Bulk Ending");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(1, 1, 3, 3, 2, 5), Direction.NORTH);
        scene.world().setKineticSpeed(util.select().everywhere(), -8);
        scene.idle(20);
        var airCurrent = util.select().fromTo(1, 2, 0, 1, 2, 3)
                .add(util.select().fromTo(3, 2, 0, 3, 2, 3));
        scene.overlay().showOutline(PonderPalette.BLACK, airCurrent, airCurrent, 20);
        scene.overlay()
                .showText(80)
                .pointAt(util.vector().topOf(1, 1, 1))
                .attachKeyFrame()
                .text("Air Flows passing through Dragon Head or Dragon Breath create an Ending Setup");
        scene.world().showSection(
                util.select().position(1, 1, 1).add(util.select().position(3, 1, 1)), Direction.DOWN);
        scene.world().createItemOnBeltLike(
                util.grid().at(1, 1, 1), Direction.UP, Items.COBBLESTONE.getDefaultInstance());
        scene.world().createItemOnBeltLike(
                util.grid().at(3, 1, 1), Direction.UP, Items.LEATHER.getDefaultInstance());
        scene.idle(90);
        scene.world().createItemOnBeltLike(
                util.grid().at(1, 1, 1), Direction.UP, Items.END_STONE.getDefaultInstance());
        scene.world().createItemOnBeltLike(
                util.grid().at(3, 1, 1), Direction.UP, Items.PHANTOM_MEMBRANE.getDefaultInstance());
        scene.idle(40);
    }

    public static void dyeFluids(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("dye_fluids", "Liquid Dye");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(0.85f);
        scene.showBasePlate();
        scene.idle(5);
        var basin = util.grid().at(1, 2, 2);
        var mixer = util.grid().at(1, 4, 2);
        var section = scene.world().showIndependentSection(
                util.select().position(basin).add(util.select().position(mixer)), Direction.DOWN);
        scene.world().moveSection(section, new Vec3(0, -1, 0), 0);
        scene.overlay()
                .showText(70)
                .attachKeyFrame()
                .pointAt(util.vector().topOf(basin.below()))
                .placeNearTarget()
                .text("Mixing dye with water creates Liquid Dye");
        scene.overlay()
                .showControls(util.vector().topOf(basin.below()).add(-0.55, 0, 0), Pointing.DOWN, 40)
                .withItem(Items.LIME_DYE.getDefaultInstance());
        scene.overlay()
                .showControls(util.vector().topOf(basin.below()).add(0.55, 0, 0), Pointing.DOWN, 40)
                .withItem(Items.WATER_BUCKET.getDefaultInstance());
        scene.world().setKineticSpeed(util.select().position(mixer), 32);
        scene.idle(80);

        scene.overlay()
                .showText(70)
                .attachKeyFrame()
                .pointAt(util.vector().topOf(basin.below()))
                .placeNearTarget()
                .text("Heated mixing can recover the dye item from the fluid");
        scene.overlay()
                .showControls(util.vector().topOf(basin.below()), Pointing.DOWN, 40)
                .withItem(Items.LIME_DYE.getDefaultInstance());
        scene.idle(80);

        var pool = util.grid().at(3, 1, 2);
        BlockState dye = CDPFluids.DYES_BY_VARIANT.get(Identifier.withDefaultNamespace("lime"))
                .getSource()
                .defaultFluidState()
                .createLegacyBlock();
        scene.world().setBlock(pool, dye, false);
        scene.world().showSection(util.select().position(pool), Direction.DOWN);
        scene.overlay()
                .showText(70)
                .attachKeyFrame()
                .pointAt(util.vector().topOf(pool))
                .placeNearTarget()
                .text("Items and living entities touching Liquid Dye are colored");
        scene.idle(80);

        var lava = util.grid().at(4, 1, 2);
        scene.world().setBlock(lava, Blocks.LAVA.defaultBlockState(), false);
        scene.world().showSection(util.select().position(lava), Direction.DOWN);
        scene.overlay()
                .showText(70)
                .attachKeyFrame()
                .pointAt(util.vector().centerOf(lava))
                .placeNearTarget()
                .text("When Liquid Dye meets lava, it forms matching concrete");
        scene.idle(20);
        scene.world().setBlock(pool, Blocks.LIME_CONCRETE.defaultBlockState(), true);
        scene.idle(55);
    }

    public static void dragonBreathFluid(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("dragon_breath_fluid", "Dragon's Breath Fluid");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(0.85f);
        scene.showBasePlate();
        scene.idle(5);
        var cauldron = util.grid().at(2, 1, 2);
        scene.world().showSection(util.select().position(cauldron), Direction.DOWN);
        scene.world().showSection(
                util.select().fromTo(2, 2, 2, 2, 3, 2).add(util.select().fromTo(1, 4, 1, 3, 4, 3)),
                Direction.DOWN);
        scene.overlay()
                .showText(75)
                .attachKeyFrame()
                .pointAt(util.vector().topOf(cauldron))
                .placeNearTarget()
                .text("Dragon's Breath supports Cauldron behaviour");
        scene.idle(85);
        var left = util.grid().at(3, 1, 0);
        var lava = util.grid().at(3, 2, 0);
        scene.world().showSection(util.select().position(left), Direction.DOWN);
        scene.world().setBlock(lava, Blocks.LAVA.defaultBlockState(), false);
        scene.world().showSection(util.select().position(lava), Direction.DOWN);
        scene.overlay()
                .showText(70)
                .attachKeyFrame()
                .pointAt(util.vector().centerOf(lava))
                .placeNearTarget()
                .text("When flowing Dragon's Breath meets lava, it forms End Stone");
        scene.idle(20);
        scene.world().setBlock(left, Blocks.END_STONE.defaultBlockState(), true);
        scene.idle(60);
    }
}
