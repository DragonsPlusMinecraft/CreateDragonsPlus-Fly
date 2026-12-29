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

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.catnip.animation.LerpedFloat;
import com.zurrtum.create.catnip.animation.LerpedFloat.Chaser;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.BehaviourType;
import com.zurrtum.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.zurrtum.create.infrastructure.fluids.FluidStack;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import plus.dragons.createdragonsplus.util.CodeReference;

@CodeReference(value = SmartFluidTankBehaviour.class, source = "Create", license = "MIT")
public class FluidTankBehaviour extends BlockEntityBehaviour<SmartBlockEntity> {
    public static final BehaviourType<FluidTankBehaviour> TYPE = new BehaviourType<>();
    private static final int SYNC_RATE = 8;
    private int syncCooldown;
    private boolean queuedSync;
    private final ConfigurableFluidTank[] handlers;
    private final TankSegment[] tanks;
    private final Storage<FluidVariant> capability;
    private Runnable fluidUpdateCallback = () -> {};

    public FluidTankBehaviour(SmartBlockEntity blockEntity, TankFactory factory) {
        this(blockEntity, List.of(factory), false);
    }

    public FluidTankBehaviour(SmartBlockEntity blockEntity, List<TankFactory> factories, boolean enforceVariety) {
        super(blockEntity);
        if (factories.isEmpty()) {
            throw new IllegalArgumentException("At least one tank is required");
        }
        tanks = new TankSegment[factories.size()];
        handlers = new ConfigurableFluidTank[tanks.length];
        for (int i = 0; i < tanks.length; i++) {
            tanks[i] = new TankSegment(factories.get(i));
            handlers[i] = tanks[i].tank;
        }
        capability = new CombinedStorage<FluidVariant, ConfigurableFluidTank>(Arrays.asList(handlers)) {
            @Override
            public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
                if (!enforceVariety) {
                    return super.insert(resource, maxAmount, transaction);
                }
                StoragePreconditions.notBlankNotNegative(resource, maxAmount);
                for (var tank : handlers) {
                    if (tank.getResource().equals(resource)) {
                        return tank.insert(resource, maxAmount, transaction);
                    }
                }
                for (var tank : handlers) {
                    if (tank.isEmpty()) {
                        long inserted = tank.insert(resource, maxAmount, transaction);
                        if (inserted != 0) {
                            return inserted;
                        }
                    }
                }
                return 0;
            }
        };
    }

    public FluidTankBehaviour whenFluidUpdates(Runnable fluidUpdateCallback) {
        this.fluidUpdateCallback = fluidUpdateCallback;
        return this;
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    }

    @Override
    public void initialize() {
        super.initialize();
        if (getLevel().isClientSide())
            return;
        forEach(segment -> {
            segment.fluidLevel.forceNextSync();
            segment.onFluidStackChanged();
        });
    }

    @Override
    public void tick() {
        super.tick();

        if (syncCooldown > 0) {
            syncCooldown--;
            if (syncCooldown == 0 && queuedSync)
                sendDataLazily();
        }

        forEach(segment -> segment.getFluidLevel().tickChaser());
    }

    public void sendDataImmediately() {
        syncCooldown = 0;
        queuedSync = false;
        updateFluids();
    }

    public void sendDataLazily() {
        if (syncCooldown > 0) {
            queuedSync = true;
            return;
        }
        updateFluids();
        queuedSync = false;
        syncCooldown = SYNC_RATE;
    }

    protected void updateFluids() {
        fluidUpdateCallback.run();
        blockEntity.sendData();
        blockEntity.setChanged();
    }

    public ConfigurableFluidTank getPrimaryHandler() {
        return handlers[0];
    }

    public TankSegment getPrimaryTank() {
        return tanks[0];
    }

    public ConfigurableFluidTank[] getHandlers() {
        return handlers.clone();
    }

    public TankSegment[] getTanks() {
        return tanks.clone();
    }

    public void setTank(int index, TankFactory factory) {
        tanks[index] = new TankSegment(factory);
        handlers[index] = tanks[index].tank;
        updateFluids();
    }

    public boolean isEmpty() {
        for (var tank : handlers) {
            if (!tank.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public void forEach(Consumer<TankSegment> action) {
        for (var tank : tanks) {
            action.accept(tank);
        }
    }

    public Storage<FluidVariant> getCapability() {
        return capability;
    }

    @Override
    public void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        var list = view.childrenList(getType().getName() + "Tanks");
        forEach(segment -> segment.write(list.addChild()));
    }

    @Override
    public void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        int index = 0;
        for (var data : view.childrenListOrEmpty(getType().getName() + "Tanks")) {
            if (index == tanks.length) {
                break;
            }
            tanks[index++].read(data, clientPacket);
        }
    }

    @FunctionalInterface
    public interface TankFactory {
        ConfigurableFluidTank create(Consumer<FluidStack> fluidUpdateCallback);
    }

    public class TankSegment {
        public final ConfigurableFluidTank tank;
        protected LerpedFloat fluidLevel;
        protected FluidStack renderedFluid;

        public TankSegment(TankFactory factory) {
            this.tank = factory.create(fluid -> onFluidStackChanged());
            fluidLevel = LerpedFloat.linear()
                    .startWithValue(0)
                    .chase(0, .25, Chaser.EXP);
            renderedFluid = FluidStack.EMPTY;
        }

        public void onFluidStackChanged() {
            if (!blockEntity.hasLevel())
                return;
            fluidLevel.chase(tank.getFluidAmount() / (float) tank.getCapacity(), .25, Chaser.EXP);
            if (!getLevel().isClientSide())
                sendDataLazily();
            if (blockEntity.isVirtual() && !tank.getFluid().isEmpty())
                renderedFluid = tank.getFluid();
        }

        public FluidStack getRenderedFluid() {
            return renderedFluid;
        }

        public LerpedFloat getFluidLevel() {
            return fluidLevel;
        }

        public float getTotalUnits(float partialTicks) {
            return fluidLevel.getValue(partialTicks) * tank.getCapacity();
        }

        public void write(ValueOutput view) {
            view.store("TankContent", FluidStack.OPTIONAL_CODEC, tank.getFluid());
            fluidLevel.write(view);
        }

        public void read(ValueInput view, boolean clientPacket) {
            tank.setContent(view.read("TankContent", FluidStack.OPTIONAL_CODEC).orElse(FluidStack.EMPTY));
            fluidLevel.read(view, clientPacket);
            if (!tank.isEmpty()) {
                renderedFluid = tank.getFluid();
            }
        }

        public boolean isEmpty(float partialTicks) {
            return renderedFluid.isEmpty() || getTotalUnits(partialTicks) < 1;
        }
    }
}
