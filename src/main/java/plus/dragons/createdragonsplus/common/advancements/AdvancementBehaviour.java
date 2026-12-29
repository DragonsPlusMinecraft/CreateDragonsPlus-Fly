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

package plus.dragons.createdragonsplus.common.advancements;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.api.entity.FakePlayerHandler;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.BehaviourType;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import plus.dragons.createdragonsplus.CreateDragonsPlus;
import plus.dragons.createdragonsplus.common.advancements.criterion.BuiltinTrigger;
import plus.dragons.createdragonsplus.util.CDPCodecs;

/** Awards the placing player triggers and saves pending statistics while the owner is away. */
public class AdvancementBehaviour extends BlockEntityBehaviour<SmartBlockEntity> {
    public static final BehaviourType<AdvancementBehaviour> TYPE = new BehaviourType<>(CreateDragonsPlus.id("advancement").toString());
    protected static final String OWNER_KEY = "Owner";
    protected static final String STATS_COUNTER_KEY = "StatsCounter";
    protected static final Codec<Object2IntMap<Stat<?>>> STATS_COUNTER_CODEC = RecordCodecBuilder
            .<Pair<Stat<?>, Integer>>create(instance -> instance.group(
                    CDPCodecs.STAT.forGetter(Pair::getFirst),
                    Codec.INT.fieldOf("count").forGetter(Pair::getSecond)).apply(instance, Pair::of))
            .listOf().xmap(
                    list -> {
                        Object2IntMap<Stat<?>> map = new Object2IntOpenHashMap<>();
                        list.forEach(entry -> map.put(entry.getFirst(), entry.getSecond().intValue()));
                        return map;
                    },
                    map -> {
                        ImmutableList.Builder<Pair<Stat<?>, Integer>> builder = ImmutableList.builder();
                        map.forEach((stat, count) -> builder.add(Pair.of(stat, count)));
                        return builder.build();
                    });
    protected @Nullable UUID owner;
    protected Object2IntMap<Stat<?>> statsCounter = new Object2IntOpenHashMap<>();

    public AdvancementBehaviour(SmartBlockEntity be) {
        super(be);
    }

    public static void setPlacedBy(Level level, BlockPos pos, LivingEntity entity) {
        AdvancementBehaviour behaviour = get(level, pos, TYPE);
        if (behaviour != null && entity instanceof ServerPlayer player)
            behaviour.setOwner(player);
    }

    public void setOwner(@Nullable UUID owner) {
        if (!Objects.equals(owner, this.owner)) {
            this.statsCounter.clear();
            this.owner = owner;
            blockEntity.setChanged();
        }
    }

    public void setOwner(ServerPlayer player) {
        if (FakePlayerHandler.has(player))
            return;
        this.setOwner(player.getUUID());
    }

    public @Nullable ServerPlayer getOwner() {
        if (this.owner == null) return null;
        if (this.getLevel().getPlayerByUUID(this.owner) instanceof ServerPlayer player)
            return FakePlayerHandler.has(player) ? null : player;
        return null;
    }

    public void trigger(BuiltinTrigger trigger) {
        ServerPlayer owner = this.getOwner();
        if (owner != null) trigger.trigger(owner);
    }

    public void awardStat(Stat<?> stat, int count) {
        ServerPlayer owner = this.getOwner();
        if (owner == null) {
            if (this.owner != null) {
                this.statsCounter.mergeInt(stat, count, Integer::sum);
                blockEntity.setChanged();
            }
            return;
        }
        int pending = this.statsCounter.removeInt(stat);
        if (pending != 0) blockEntity.setChanged();
        owner.awardStat(stat, count + pending);
    }

    public void awardStat(Identifier stat, int count) {
        awardStat(Stats.CUSTOM.get(stat), count);
    }

    public void resetStat(Stat<?> stat) {
        if (this.statsCounter.removeInt(stat) != 0) blockEntity.setChanged();
        ServerPlayer owner = this.getOwner();
        if (owner != null) owner.resetStat(stat);
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    }

    @Override
    public void read(ValueInput input, boolean clientPacket) {
        if (clientPacket) return;
        owner = input.read(OWNER_KEY, UUIDUtil.CODEC).orElse(null);
        statsCounter = owner == null ? new Object2IntOpenHashMap<>()
                : input.read(STATS_COUNTER_KEY, STATS_COUNTER_CODEC).orElseGet(Object2IntOpenHashMap::new);
    }

    @Override
    public void write(ValueOutput output, boolean clientPacket) {
        if (clientPacket || owner == null) return;
        output.store(OWNER_KEY, UUIDUtil.CODEC, owner);
        if (!statsCounter.isEmpty()) {
            output.store(STATS_COUNTER_KEY, STATS_COUNTER_CODEC, statsCounter);
        }
    }
}
