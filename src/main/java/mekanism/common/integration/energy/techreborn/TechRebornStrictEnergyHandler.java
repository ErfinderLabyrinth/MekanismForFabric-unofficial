package mekanism.common.integration.energy.techreborn;

import mekanism.api.energy.IStrictEnergyHandler;
import mekanism.api.math.FloatingLong;
import mekanism.common.util.UnitDisplayUtils;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import team.reborn.energy.api.EnergyStorage;

public class TechRebornStrictEnergyHandler implements IStrictEnergyHandler {
    final EnergyStorage storage;

    private TechRebornStrictEnergyHandler(EnergyStorage storage) {
        this.storage = storage;
    }

    public static IStrictEnergyHandler createWrapper(EnergyStorage storage) {
        if(storage instanceof TechRebornEnergyIntegration integration) {
            return integration.handler;
        } else {
            return new TechRebornStrictEnergyHandler(storage);
        }
    }

    @Override
    public int getEnergyContainerCount() {
        return 1;
    }

    @Override
    public FloatingLong getEnergy(int container) {
        return container == 0 ? UnitDisplayUtils.EnergyUnit.TECH_REBORN_ENERGY.convertFrom(FloatingLong.create(storage.getAmount())) : FloatingLong.ZERO;
    }

    @Override
    public void setEnergy(int container, FloatingLong energy) {
        //Not implemented or directly needed
    }

    @Override
    public FloatingLong getMaxEnergy(int container) {
        return container == 0 ? UnitDisplayUtils.EnergyUnit.TECH_REBORN_ENERGY.convertFrom(FloatingLong.create(storage.getCapacity())) : FloatingLong.ZERO;
    }

    @Override
    public FloatingLong getNeededEnergy(int container) {
        return container == 0 ? UnitDisplayUtils.EnergyUnit.TECH_REBORN_ENERGY.convertFrom(FloatingLong.create(Math.max(0, storage.getCapacity() - storage.getAmount()))) : FloatingLong.ZERO;
    }

    @Override
    public FloatingLong insertEnergy(int container, FloatingLong amount, TransactionContext t) {
        if (container == 0 && storage.supportsInsertion()) {
            long toInsert = amount.longValue(); //UnitDisplayUtils.EnergyUnit.FORGE_ENERGY.convertToAsInt(amount.longValue());
            if (toInsert > 0) {
                long inserted = storage.insert(toInsert, t);
                if (inserted > 0) {
                    //Only bother converting back if any was inserted
                    return FloatingLong.create(inserted); //amount.subtract(UnitDisplayUtils.EnergyUnit.FORGE_ENERGY.convertFrom(inserted));
                }
            }
        }
        return FloatingLong.ZERO;
    }

    @Override
    public FloatingLong extractEnergy(int container, FloatingLong amount, TransactionContext t) {
        if (container == 0 && storage.supportsExtraction()) {
            int toExtract = UnitDisplayUtils.EnergyUnit.TECH_REBORN_ENERGY.convertToAsInt(amount);
            if (toExtract > 0) {
                long extracted = extracted = storage.extract(toExtract, t);
                return UnitDisplayUtils.EnergyUnit.TECH_REBORN_ENERGY.convertFrom(FloatingLong.create(extracted));
            }
        }
        return FloatingLong.ZERO;
    }
}
