package mekanism.common.capabilities.energy;

import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.math.FloatingLong;
import mekanism.api.math.FloatingLongSupplier;
import mekanism.common.tier.EnergyCubeTier;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.LongSupplier;

@NothingNullByDefault
public class EnergyCubeEnergyContainer extends BasicEnergyContainer {

    public static EnergyCubeEnergyContainer create(EnergyCubeTier tier, @Nullable IContentsListener listener) {
        Objects.requireNonNull(tier, "Energy cube tier cannot be null");
        return new EnergyCubeEnergyContainer(tier, listener);
    }

    private final boolean isCreative;
    private final FloatingLongSupplier rate;

    private EnergyCubeEnergyContainer(EnergyCubeTier tier, @Nullable IContentsListener listener) {
        super(tier.getMaxEnergy(), alwaysTrue, alwaysTrue, listener);
        isCreative = tier == EnergyCubeTier.CREATIVE;
        rate = tier::getOutput;
    }

    @Override
    protected FloatingLong getRate(@Nullable AutomationType automationType) {
        //Only limit the internal rate to change the speed at which this can be filled from an item
        //TODO
        //return automationType == AutomationType.INTERNAL ? rate.getAsLong() : super.getRate(automationType);
        return rate.get();
    }

    @Override
    public FloatingLong insert(FloatingLong amount, TransactionContext t, AutomationType automationType) {
        try(Transaction t2=Transaction.openNested(t)) {
            FloatingLong inserted = super.insert(amount, t2, automationType);
            if (!isCreative) {
                t2.commit();
            }
            return inserted;
        }
    }

    @Override
    public FloatingLong extract(FloatingLong amount, TransactionContext t, AutomationType automationType) {
        try(Transaction t2=Transaction.openNested(t)) {
            FloatingLong extracted = super.extract(amount, t2, automationType);
            if (!isCreative) {
                t2.commit();
            }
            return extracted;
        }
    }
}