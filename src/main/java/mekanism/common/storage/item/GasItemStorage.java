package mekanism.common.storage.item;

import mekanism.api.NBTConstants;
import mekanism.api.chemical.IMekanismChemicalHandler;
import mekanism.api.chemical.gas.Gas;
import mekanism.api.chemical.gas.GasStack;
import mekanism.api.chemical.gas.IGasTank;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public class GasItemStorage extends AbstractItemStorage<Gas, IGasTank> implements IMekanismChemicalHandler<Gas, GasStack, IGasTank> {
    public GasItemStorage(ContainerItemContext context, Supplier<List<IGasTank>> tankCreator) {
        super(context, tankCreator);
    }

    @Override
    protected String getNBTPath() {
        return NBTConstants.GAS_TANKS;
    }

    @Override
    protected StorageView<Gas> createView(int index) {
        return new GasItemStorageView(index);
    }

    @Override
    public List<IGasTank> getChemicalTanks(@Nullable Direction side) {
        return List.of();
    }

    @Override
    public void onContentsChanged() {

    }

    @Override
    public void updateSnapshots(TransactionContext t) {

    }

    @Override
    public @NotNull GasStack getEmptyStack() {
        return null;
    }

    class GasItemStorageView extends AbstractItemStorageView {

        protected GasItemStorageView(int index) {
            super(index);
        }
    }
}
