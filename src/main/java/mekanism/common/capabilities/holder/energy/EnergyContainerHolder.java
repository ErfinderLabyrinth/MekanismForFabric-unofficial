package mekanism.common.capabilities.holder.energy;

import mekanism.api.RelativeSide;
import mekanism.api.energy.IEnergyContainer;
import mekanism.common.capabilities.holder.BasicHolder;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public class EnergyContainerHolder extends BasicHolder<IEnergyContainer, Object> implements IEnergyContainerHolder {

    EnergyContainerHolder(Supplier<Direction> facingSupplier) {
        super(facingSupplier);
    }

    void addContainer(@NotNull IEnergyContainer storage, RelativeSide... sides) {
        addSlotInternal(storage, sides);
    }

    @Override
    public @NotNull List<IEnergyContainer> getEnergyContainers(@Nullable Direction direction) {
        List<IEnergyContainer> storages = getSlots(direction);
        return storages;
    }
}