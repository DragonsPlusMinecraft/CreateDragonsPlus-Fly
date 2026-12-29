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

package plus.dragons.createdragonsplus.common.kinetics.fan.coloring;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.zurrtum.create.content.kinetics.fan.processing.FanProcessingType;
import com.zurrtum.create.content.kinetics.mixer.MixingRecipe;
import com.zurrtum.create.content.processing.recipe.ProcessingOutput;
import com.zurrtum.create.foundation.item.ItemHelper;
import com.zurrtum.create.foundation.recipe.RecipeApplier;
import com.zurrtum.create.foundation.utility.BlockHelper;
import com.zurrtum.create.infrastructure.config.AllConfigs;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import plus.dragons.createdragonsplus.CreateDragonsPlus;
import plus.dragons.createdragonsplus.common.recipe.CDPRecipeAccess;
import plus.dragons.createdragonsplus.config.CDPConfig;
import plus.dragons.createdragonsplus.data.map.CDPColoringCatalysts;
import plus.dragons.createdragonsplus.fluid.dye.DyeVariant;
import plus.dragons.createdragonsplus.registry.CDPAttachments;
import plus.dragons.createdragonsplus.registry.CDPRecipes;
import plus.dragons.createdragonsplus.registry.CDPTags;
import plus.dragons.createdragonsplus.util.ItemStackKey;

public final class ColoringFanProcessingType implements FanProcessingType {
    private static final int CONTACT_COLORING_COOLDOWN = 10;
    private final DyeVariant variant;
    private final Cache<ItemStackKey, Optional<AutomaticColoringResult>> craftingResultCache = CacheBuilder.newBuilder().maximumSize(2048).build();

    public ColoringFanProcessingType(DyeVariant variant) {
        this.variant = variant;
    }

    public void recreateCache() {
        craftingResultCache.invalidateAll();
    }

    public DyeVariant variant() {
        return variant;
    }

    @Override
    public boolean isValidAt(Level level, BlockPos pos) {
        if (!CDPConfig.recipes().enableBulkColoring.get()) {
            return false;
        }
        Fluid fluid = level.getFluidState(pos).getType();
        return variant.id().equals(CDPColoringCatalysts.fluidColor(fluid))
                || variant.id().equals(CDPColoringCatalysts.blockColor(level.getBlockState(pos).getBlock()));
    }

    @Override
    public int getPriority() {
        return 500;
    }

    @Override
    public boolean canProcess(ItemStack stack, Level level) {
        if (!CDPConfig.recipes().enableBulkColoring.get()) {
            return false;
        }
        ColoringRecipeInput input = new ColoringRecipeInput(variant.id(), stack);
        return CDPRecipeAccess.getFirst(level, CDPRecipes.COLORING.getType(), input).isPresent()
                || findAutomaticColoringResult(stack, level).isPresent();
    }

    @Override
    public @Nullable List<ItemStack> process(ItemStack stack, Level level) {
        ColoringRecipeInput input = new ColoringRecipeInput(variant.id(), stack);
        var recipe = CDPRecipeAccess.getFirst(level, CDPRecipes.COLORING.getType(), input);
        if (recipe.isPresent()) {
            return RecipeApplier.applyRecipeOn(
                    level.getRandom(), stack.getCount(), input, recipe.get().value());
        }
        return findAutomaticColoringResult(stack, level)
                .map(result -> ItemHelper.multipliedOutput(result, stack.getCount()))
                .orElse(null);
    }

    public Optional<BlockState> processBlockState(BlockState state, Level level) {
        Block block = state.getBlock();
        if (block.asItem().getDefaultInstance().isEmpty()) {
            return Optional.empty();
        }
        List<ItemStack> output = process(new ItemStack(block), level);
        if (output == null || output.size() != 1) {
            return Optional.empty();
        }
        Block result = Block.byItem(output.getFirst().getItem());
        if (result == Blocks.AIR || result == block) {
            return Optional.empty();
        }
        return Optional.of(BlockHelper.copyProperties(state, result.defaultBlockState()));
    }

    public boolean canProcessBlock(Level level, BlockPos pos, BlockState state) {
        var entity = level.getBlockEntity(pos);
        return processBlockState(state, level).filter(result -> entity == null || entity.getType().isValid(result)).isPresent();
    }

    public boolean processBlock(Level level, BlockPos pos, BlockState originalState) {
        if (!level.getBlockState(pos).equals(originalState)) {
            return false;
        }
        var result = processBlockState(originalState, level);
        if (result.isEmpty()) {
            return false;
        }
        var original = level.getBlockEntity(pos);
        if (original == null) {
            return level.setBlockAndUpdate(pos, result.get());
        }
        if (!original.getType().isValid(result.get())) {
            return false;
        }
        return replaceBlockEntity(level, pos, original, originalState, result.get());
    }

    private static boolean replaceBlockEntity(Level level, BlockPos pos, BlockEntity original, BlockState before, BlockState after) {
        // Decode the replacement before touching the live inventory. Incompatible data must leave it intact.
        BlockEntity replacement;
        try {
            replacement = original.getType().create(pos, after);
            if (replacement == null || replacement.getType() != original.getType()) {
                return false;
            }
            var problems = new ProblemReporter.Collector();
            var data = original.saveWithoutMetadata(level.registryAccess());
            replacement.loadWithComponents(TagValueInput.create(problems, level.registryAccess(), data));
            if (!problems.isEmpty()) {
                CreateDragonsPlus.LOGGER.error("Failed to transfer block data at {} while coloring: {}", pos, problems.getReport());
                return false;
            }
        } catch (RuntimeException exception) {
            CreateDragonsPlus.LOGGER.error("Failed to prepare colored block at {}", pos, exception);
            return false;
        }

        int flags = Block.UPDATE_ALL | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS;
        level.removeBlockEntity(pos);
        try {
            if (!level.setBlock(pos, after, flags)) {
                throw new IllegalStateException("Could not set the colored block state");
            }
            level.setBlockEntity(replacement);
            replacement.setChanged();
            level.sendBlockUpdated(pos, after, after, Block.UPDATE_CLIENTS);
            return true;
        } catch (RuntimeException exception) {
            level.removeBlockEntity(pos);
            if (!level.getBlockState(pos).equals(before)) {
                level.setBlock(pos, before, flags);
            }
            original.clearRemoved();
            level.setBlockEntity(original);
            original.setChanged();
            level.sendBlockUpdated(pos, before, before, Block.UPDATE_CLIENTS);
            CreateDragonsPlus.LOGGER.error("Failed to color block at {}", pos, exception);
            return false;
        }
    }

    public Optional<MixingRecipe> createMixingRecipe(ItemStack input, Level level) {
        return DyeFluidMixingRecipes.create(variant, input, level);
    }

    public Optional<DyeFluidMixingResult> processForDyeFluidMixing(ItemStack stack, Level level) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        ItemStack input = stack.copyWithCount(1);
        var explicit = CDPRecipeAccess.getFirst(level, CDPRecipes.COLORING.getType(), new ColoringRecipeInput(variant.id(), input));
        if (explicit.isPresent()) {
            ColoringRecipe recipe = explicit.get().value();
            if (recipe.results().isEmpty() || recipe.results().stream()
                    .anyMatch(output -> ItemStack.isSameItemSameComponents(input, output.create()))) {
                return Optional.empty();
            }
            return Optional.of(new DyeFluidMixingResult(recipe.results(), recipe.dyeFluidAmount(), false));
        }
        return findAutomaticColoring(input, level).map(result -> new DyeFluidMixingResult(
                List.of(new ProcessingOutput(result.output())), DyeFluidMixingRecipes.automaticAmount(result.bulk()), result.bulk()));
    }

    public record DyeFluidMixingResult(List<ProcessingOutput> outputs, int dyeFluidAmount, boolean automaticBulk) {
        public DyeFluidMixingResult(List<ProcessingOutput> outputs, int dyeFluidAmount) {
            this(outputs, dyeFluidAmount, false);
        }

        public DyeFluidMixingResult {
            outputs = List.copyOf(outputs);
        }
    }

    @Override
    public void spawnProcessingParticles(Level level, Vec3 pos) {
        if (level.getRandom().nextInt(8) == 0) {
            level.addParticle(
                    new DustParticleOptions(variant.color(), 2),
                    pos.x + (level.getRandom().nextFloat() - .5f) * .5f,
                    pos.y + .5f,
                    pos.z + (level.getRandom().nextFloat() - .5f) * .5f,
                    0,
                    1 / 8f,
                    0);
        }
    }

    @Override
    public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
        particleAccess.setColor(variant.color());
        particleAccess.setAlpha(1f);
    }

    @Override
    public void affectEntity(Entity entity, Level level) {
        if (level.isClientSide()) {
            return;
        }
        if (entity instanceof LivingEntity living) {
            applyColoring(living, level);
        }
        if (entity instanceof Enderman || entity.getType() == EntityTypes.SNOW_GOLEM || entity.getType() == EntityTypes.BLAZE) {
            entity.hurtServer((ServerLevel) level, entity.damageSources().drown(), 2);
        }
        if (entity.isOnFire()) {
            entity.clearFire();
            level.playSound(
                    null,
                    entity.blockPosition(),
                    SoundEvents.GENERIC_EXTINGUISH_FIRE,
                    SoundSource.NEUTRAL,
                    0.7f,
                    1.6f + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.4f);
        }
    }

    public void applyColoring(LivingEntity entity, Level level) {
        if (!level.isClientSide() && advanceColoringProgress(entity)) {
            applyColoringImmediately(entity, level);
        }
    }

    public boolean applyContactColoring(ItemEntity entity, Level level) {
        if (level.isClientSide() || entity.isRemoved()) {
            return false;
        }
        List<ItemStack> processed = process(entity.getItem(), level);
        if (processed == null) {
            return false;
        }
        ArrayList<ItemStack> stacks = new ArrayList<>(processed);
        if (stacks.isEmpty()) {
            entity.discard();
            return true;
        }
        entity.setItem(stacks.removeFirst());
        for (ItemStack additional : stacks) {
            if (!additional.isEmpty()) {
                ItemEntity created = new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), additional.copy());
                created.setDeltaMovement(entity.getDeltaMovement());
                level.addFreshEntity(created);
            }
        }
        return true;
    }

    public boolean applyContactColoring(LivingEntity entity, Level level) {
        if (level.isClientSide() || entity.isRemoved()) {
            return false;
        }
        var previous = entity.getAttached(CDPAttachments.CONTACT_COLORING);
        if (previous != null
                && previous.color().equals(variant.id())
                && entity.tickCount - previous.lastProcessTick() < CONTACT_COLORING_COOLDOWN) {
            return false;
        }
        entity.setAttached(
                CDPAttachments.CONTACT_COLORING, new CDPAttachments.ContactColoring(variant.id(), entity.tickCount));
        return applyColoringImmediately(entity, level);
    }

    private boolean advanceColoringProgress(LivingEntity entity) {
        int duration = AllConfigs.server().kinetics.fanProcessingTime.get();
        var previous = entity.getAttached(CDPAttachments.COLORING_PROGRESS);
        if (previous == null || !previous.color().equals(variant.id())) {
            entity.setAttached(
                    CDPAttachments.COLORING_PROGRESS,
                    new CDPAttachments.ColoringProgress(variant.id(), entity.tickCount, duration));
            return duration == 0;
        }
        int elapsed = entity.tickCount - previous.lastProcessTick();
        int remaining = elapsed < 0 || elapsed > 1 ? duration : Math.max(0, previous.remainingTicks() - 1);
        if (remaining == 0) {
            entity.removeAttached(CDPAttachments.COLORING_PROGRESS);
            return true;
        }
        entity.setAttached(
                CDPAttachments.COLORING_PROGRESS,
                new CDPAttachments.ColoringProgress(variant.id(), entity.tickCount, remaining));
        return false;
    }

    private boolean applyColoringImmediately(LivingEntity entity, Level level) {
        boolean changed = false;
        var color = variant.vanillaColor();
        if (color != null) {
            if (entity instanceof Sheep sheep && sheep.getColor() != color) {
                sheep.setColor(color);
                changed = true;
            } else if (entity instanceof Shulker shulker && shulker.getVariant().orElse(null) != color) {
                shulker.setVariant(Optional.of(color));
                changed = true;
            } else if (entity instanceof Cat cat && cat.getCollarColor() != color) {
                cat.setCollarColor(color);
                changed = true;
            } else if (entity instanceof Wolf wolf && wolf.getCollarColor() != color) {
                wolf.setCollarColor(color);
                changed = true;
            }
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack equipped = entity.getItemBySlot(slot);
            if (equipped.isEmpty()) {
                continue;
            }
            Optional<ItemStack> colored = applyColoring(equipped, level);
            if (colored.isPresent()) {
                ItemStack result = colored.get();
                result.setCount(equipped.getCount());
                entity.setItemSlot(slot, result);
                changed = true;
            }
        }
        return changed;
    }

    private Optional<ItemStack> applyColoring(ItemStack stack, Level level) {
        ColoringRecipeInput input = new ColoringRecipeInput(variant.id(), stack);
        var recipe = CDPRecipeAccess.getFirst(level, CDPRecipes.COLORING.getType(), input);
        if (recipe.isPresent()) {
            List<ItemStack> outputs = recipe.get().value().assemble(input, level.getRandom());
            return outputs.stream().findFirst();
        }
        return findAutomaticColoringResult(stack, level);
    }

    private Optional<ItemStack> findAutomaticColoringResult(ItemStack stack, Level level) {
        return findAutomaticColoring(stack, level).map(AutomaticColoringResult::output);
    }

    private Optional<AutomaticColoringResult> findAutomaticColoring(ItemStack stack, Level level) {
        if (stack.isEmpty() || stack.is(CDPTags.NOT_APPLICABLE_COLORING)) {
            return Optional.empty();
        }
        if (level.isClientSide()) {
            return probeCrafting(stack, level);
        }
        return craftingResultCache.asMap().computeIfAbsent(ItemStackKey.of(stack), key -> probeCrafting(stack, level))
                .map(result -> new AutomaticColoringResult(result.output().copy(), result.bulk()));
    }

    private Optional<AutomaticColoringResult> probeCrafting(ItemStack stack, Level level) {
        ItemStack dye = variant.dyeItemStack();
        if (dye.isEmpty()) {
            return Optional.empty();
        }
        ItemStack source = stack.copyWithCount(1);
        CraftingInput oneInput = CraftingInput.of(2, 1, List.of(source, dye));
        var recipes = CDPRecipeAccess.getAll(level, net.minecraft.world.item.crafting.RecipeType.CRAFTING);
        for (var holder : recipes) {
            var result = checkCraftingResult(holder.value(), oneInput, source, dye, level, 1);
            if (result.isPresent()) {
                return Optional.of(new AutomaticColoringResult(result.get(), false));
            }
        }
        NonNullList<ItemStack> items = NonNullList.withSize(9, source);
        items.set(4, dye);
        CraftingInput eightInput = CraftingInput.of(3, 3, items);
        for (var holder : recipes) {
            var result = checkCraftingResult(holder.value(), eightInput, source, dye, level, 8);
            if (result.isPresent()) {
                return Optional.of(new AutomaticColoringResult(result.get().copyWithCount(1), true));
            }
        }
        return Optional.empty();
    }

    private record AutomaticColoringResult(ItemStack output, boolean bulk) {}

    public static Optional<ItemStack> checkCraftingResult(
            CraftingRecipe recipe, CraftingInput input, ItemStack source, ItemStack dye, Level level, int expectedCount) {
        try {
            if (recipe.matches(input, level)) {
                ItemStack result = recipe.assemble(input);
                if (!result.isEmpty() && result.getCount() == expectedCount && !result.is(dye.getItem())
                        && !ItemStack.isSameItemSameComponents(source, result)) {
                    return Optional.of(result);
                }
            }
        } catch (RuntimeException exception) {
            CreateDragonsPlus.LOGGER.debug("Skipping crafting recipe {} during automatic coloring", recipe.getClass().getName(), exception);
        }
        return Optional.empty();
    }
}
