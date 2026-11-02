package mekanism.common.storage.item;

import mekanism.api.AutomationType;
import mekanism.api.DataHandlerUtils;
import mekanism.api.NBTConstants;
import mekanism.api.NBTSerializable;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.energy.IStrictEnergyHandler;
import mekanism.api.math.FloatingLong;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

import java.util.List;
import java.util.function.Supplier;

public class EnergyItemStorage implements IStrictEnergyHandler {
    private Supplier<List<IEnergyContainer>> tankCreator;
    private ContainerItemContext context;

    public EnergyItemStorage(ContainerItemContext context, Supplier<List<IEnergyContainer>> tankCreator) {
        this.context = context;
        this.tankCreator = tankCreator;
    }

    private boolean save(TransactionContext t, List<IEnergyContainer> container) {
        CompoundTag oldNBT = context.getItemVariant().copyOrCreateNbt();
        CompoundTag mekData = oldNBT.getCompound(NBTConstants.MEK_DATA).copy();
        mekData.put(NBTConstants.ENERGY_CONTAINERS, DataHandlerUtils.writeContainers(container, NBTSerializable::serializeNBT));
        oldNBT.put(NBTConstants.MEK_DATA, mekData);
        return context.exchange(ItemVariant.of(context.getItemVariant().getItem(), oldNBT), 1, t) == 1;
    }

    @Override
    public int getEnergyContainerCount() {
       return tankCreator.get().size();
    }

    @Override
    public FloatingLong getEnergy(int containerId) {
        List<IEnergyContainer> containers = tankCreator.get();
        CompoundTag nbt = context.getItemVariant().copyOrCreateNbt();
        DataHandlerUtils.readContainers(containers, nbt.getCompound(NBTConstants.MEK_DATA).getList(NBTConstants.ENERGY_CONTAINERS, Tag.TAG_COMPOUND));

        if (containerId < 0 || containerId >= containers.size()) {
            return FloatingLong.ZERO;
        }

        return containers.get(containerId).getEnergy();
    }

    @Override
    public void setEnergy(int containerId, FloatingLong energy) {
        List<IEnergyContainer> containers = tankCreator.get();
        CompoundTag nbt = context.getItemVariant().copyOrCreateNbt();
        DataHandlerUtils.readContainers(containers, nbt.getCompound(NBTConstants.MEK_DATA).getList(NBTConstants.ENERGY_CONTAINERS, Tag.TAG_COMPOUND));

        if (containerId < 0 || containerId >= containers.size()) {
            return;
        }

        containers.get(containerId).setEnergy(energy);
    }

    @Override
    public FloatingLong getMaxEnergy(int containerId) {
        List<IEnergyContainer> containers = tankCreator.get();
        CompoundTag nbt = context.getItemVariant().copyOrCreateNbt();
        DataHandlerUtils.readContainers(containers, nbt.getCompound(NBTConstants.MEK_DATA).getList(NBTConstants.ENERGY_CONTAINERS, Tag.TAG_COMPOUND));

        if (containerId < 0 || containerId >= containers.size()) {
            return FloatingLong.ZERO;
        }

        return containers.get(containerId).getMaxEnergy();
    }

    @Override
    public FloatingLong getNeededEnergy(int containerId) {
        List<IEnergyContainer> containers = tankCreator.get();
        CompoundTag nbt = context.getItemVariant().copyOrCreateNbt();
        DataHandlerUtils.readContainers(containers, nbt.getCompound(NBTConstants.MEK_DATA).getList(NBTConstants.ENERGY_CONTAINERS, Tag.TAG_COMPOUND));

        if (containerId < 0 || containerId >= containers.size()) {
            return FloatingLong.ZERO;
        }

        return containers.get(containerId).getNeeded();
    }

    @Override
    public FloatingLong insertEnergy(int containerId, FloatingLong maxAmount, TransactionContext t) {
        List<IEnergyContainer> containers = tankCreator.get();
        CompoundTag nbt = context.getItemVariant().copyOrCreateNbt();
        DataHandlerUtils.readContainers(containers, nbt.getCompound(NBTConstants.MEK_DATA).getList(NBTConstants.ENERGY_CONTAINERS, Tag.TAG_COMPOUND));

        if (containerId < 0 || containerId >= containers.size()) {
            return FloatingLong.ZERO;
        }

        FloatingLong amountInserted = containers.get(containerId).insert(maxAmount, t, AutomationType.EXTERNAL);

        if (amountInserted.isZero()) {
            return FloatingLong.ZERO;
        }

        if (save(t, containers)) {
            return amountInserted;
        }
        return FloatingLong.ZERO;
    }

    @Override
    public FloatingLong extractEnergy(int containerId, FloatingLong maxAmount, TransactionContext t) {
        List<IEnergyContainer> containers = tankCreator.get();
        CompoundTag nbt = context.getItemVariant().copyOrCreateNbt();
        DataHandlerUtils.readContainers(containers, nbt.getCompound(NBTConstants.MEK_DATA).getList(NBTConstants.ENERGY_CONTAINERS, Tag.TAG_COMPOUND));

        if (containerId < 0 || containerId >= containers.size()) {
            return FloatingLong.ZERO;
        }

        FloatingLong amountExtracted = containers.get(containerId).extract(maxAmount, t, AutomationType.EXTERNAL);

        if (amountExtracted.isZero()) {
            return FloatingLong.ZERO;
        }

        if (save(t, containers)) {
            return amountExtracted;
        }
        return FloatingLong.ZERO;
    }
}
