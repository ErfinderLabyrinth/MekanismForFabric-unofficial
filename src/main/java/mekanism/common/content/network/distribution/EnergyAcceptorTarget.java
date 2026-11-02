package mekanism.common.content.network.distribution;

import mekanism.api.energy.IStrictEnergyHandler;
import mekanism.api.math.FloatingLong;
import mekanism.common.lib.distribution.SplitInfo;
import mekanism.common.lib.distribution.Target;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

import java.util.Collection;

public class EnergyAcceptorTarget extends Target<IStrictEnergyHandler, FloatingLong, FloatingLong> {

    public EnergyAcceptorTarget() {
    }

    public EnergyAcceptorTarget(Collection<IStrictEnergyHandler> allHandlers) {
        super(allHandlers);
    }

    public EnergyAcceptorTarget(int expectedSize) {
        super(expectedSize);
    }

    @Override
    protected void acceptAmount(IStrictEnergyHandler handler, SplitInfo<FloatingLong> splitInfo, FloatingLong amount) {
        try(Transaction t=Transaction.openOuter()) {
            splitInfo.send(handler.insertEnergy(amount, t));
            t.commit();
        }
    }

    @Override
    protected FloatingLong simulate(IStrictEnergyHandler handler, FloatingLong energyToSend) {
        try(Transaction t=Transaction.openOuter()) {
            return handler.insertEnergy(energyToSend, t);
        }
    }
}