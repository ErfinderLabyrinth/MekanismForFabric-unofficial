package mekanism.common.capabilities.holder.energy;

import mekanism.api.energy.IEnergyContainer;
import mekanism.common.capabilities.holder.IHolder;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface IEnergyContainerHolder extends IHolder<IEnergyContainer> {

    @NotNull
    List<IEnergyContainer> getEnergyContainers(@Nullable Direction side);

    @Override
    default List<IEnergyContainer> getAll() {
        return getEnergyContainers(null);
    }
}