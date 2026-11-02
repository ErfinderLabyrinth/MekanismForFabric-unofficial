package mekanism.api.chemical;

import mekanism.api.*;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.nbt.CompoundTag;

@NothingNullByDefault
public interface IChemicalTank<CHEMICAL extends Chemical<CHEMICAL>, STACK extends ChemicalStack<CHEMICAL>> extends IEmptyStackProvider<CHEMICAL, STACK>, IContentsListener, NBTSerializable<CompoundTag>, SingleSlotStorage<CHEMICAL> {

    /**
     * Helper for creating a stack of the type this {@link IChemicalTank} is storing.
     *
     * @param stored The stack to copy the type of.
     * @param size   The size of the new stack.
     *
     * @return A new stack
     */
    STACK createStack(STACK stored, long size);

    /**
     * Helper for creating a stack of the type this {@link IChemicalTank} is storing.
     *
     * @param chemical The chemical of the new stack.
     * @param size     The size of the new stack.
     *
     * @return A new stack
     */
    STACK createStack(CHEMICAL chemical, long size);

    /**
     * Returns the {@link ChemicalStack} in this tank.
     *
     * <p>
     * <strong>IMPORTANT:</strong> This {@link ChemicalStack} <em>MUST NOT</em> be modified. This method is not for altering internal contents. Any implementers who are
     * able to detect modification via this method should throw an exception. It is ENTIRELY reasonable and likely that the stack returned here will be a copy.
     * </p>
     *
     * <p>
     * <strong><em>SERIOUSLY: DO NOT MODIFY THE RETURNED CHEMICAL STACK</em></strong>
     * </p>
     *
     * @return {@link ChemicalStack} in this tank. EMPTY instance of the {@link ChemicalStack} if the tank is empty.
     */
    STACK getStack();

    /**
     * Overrides the stack in this {@link IChemicalTank}.
     *
     * @param stack {@link ChemicalStack} to set this tank's contents to (may be empty).
     *
     * @throws RuntimeException if this tank is called in a way that it was not expecting.
     * @implNote If the internal stack does get updated make sure to call {@link #onContentsChanged()}
     */
    void setStack(STACK stack);

    /**
     * Overrides the stack in this {@link IChemicalTank}.
     *
     * @param stack {@link ChemicalStack} to set this tank's contents to (may be empty).
     *
     * @apiNote Unsafe version of {@link #setStack(ChemicalStack)}. This method is exposed for implementation and code deduplication reasons only and should
     * <strong>NOT</strong> be directly called outside your own {@link IChemicalTank} where you already know the given {@link ChemicalStack} is valid, or on the
     * client side for purposes of receiving sync data and rendering.
     * @implNote If the internal stack does get updated make sure to call {@link #onContentsChanged()}
     */
    void setStackUnchecked(STACK stack);

    /**
     * <p>
     * Inserts a {@link ChemicalStack} into this {@link IChemicalTank} and return the remainder. The {@link ChemicalStack} <em>should not</em> be modified in this
     * function!
     * </p>
     * Note: This behaviour is subtly different from
     * {@link net.minecraftforge.fluids.capability.IFluidHandler#fill(net.minecraftforge.fluids.FluidStack,
     * net.minecraftforge.fluids.capability.IFluidHandler.FluidAction)}
     *
     * @param stack          {@link ChemicalStack} to insert. This must not be modified by the tank.
     * @param action         The action to perform, either {@link Action#EXECUTE} or {@link Action#SIMULATE}
     * @param automationType The method that this tank is being interacted from.
     *
     * @return The remaining {@link ChemicalStack} that was not inserted (if the entire stack is accepted, then return an empty {@link ChemicalStack}). May be the same as
     * the input {@link ChemicalStack} if unchanged, otherwise a new {@link ChemicalStack}. The returned {@link ChemicalStack} can be safely modified after
     *
     * @implNote The {@link ChemicalStack} <em>should not</em> be modified in this function! If the internal stack does get updated make sure to call
     * {@link #onContentsChanged()}. It is also recommended to override this if your internal {@link ChemicalStack} is mutable so that a copy does not have to be made
     * every run
     */

    void updateSnapshots(TransactionContext t);

    @Override
    default long insert(CHEMICAL resource, long amount, TransactionContext transaction) {
        return insert(resource, amount, transaction, AutomationType.EXTERNAL);
    }

    default long insert(CHEMICAL resource, long amount, TransactionContext transaction, AutomationType automationType) {
        updateSnapshots(transaction);
        STACK stack = (STACK) resource.getStack(amount);
        if (resource.isEmptyType() || amount == 0 || !isValid(stack)) {
            //"Fail quick" if the given stack is empty, or we can never insert the item or currently are unable to insert it
            return 0;
        }
        long needed = getNeeded();
        if (needed <= 0) {
            //Fail if we are a full tank
            return 0;
        }
        boolean sameType = false;
        if (isEmpty() || (sameType = isTypeEqual(stack))) {
            long toAdd = Math.min(stack.getAmount(), needed);

            //If we want to actually insert the chemical, then update the current chemical
            if (sameType) {
                //We can just grow our stack by the amount we want to increase it
                // Note: this also will mark that the contents changed
                growStack(toAdd);
            } else {
                //If we are not the same type then we have to copy the stack and set it
                // Note: this also will mark that the contents changed
                setStack(createStack(stack, toAdd));
            }
            return toAdd;
        }
        //If we didn't accept this chemical, then just return the given stack
        return 0;
    }

    /**
     * Extracts a {@link ChemicalStack} from this {@link IChemicalTank}.
     * <p>
     * The returned value must be empty if nothing is extracted, otherwise its stack size must be less than or equal to {@code amount}.
     * </p>
     *
     * @param amount         Amount to extract (may be greater than the current stack's max limit)
     * @param action         The action to perform, either {@link Action#EXECUTE} or {@link Action#SIMULATE}
     * @param automationType The method that this tank is being interacted from.
     *
     * @return {@link ChemicalStack} extracted from the tank, must be empty if nothing can be extracted. The returned {@link ChemicalStack} can be safely modified after,
     * so the tank should return a new or copied stack.
     *
     * @implNote The returned {@link ChemicalStack} can be safely modified after, so a new or copied stack should be returned. If the internal stack does get updated make
     * sure to call {@link #onContentsChanged()}. It is also recommended to override this if your internal {@link ChemicalStack} is mutable so that a copy does not have
     * to be made every run
     */

    default long extract(CHEMICAL resource, long amount, TransactionContext transaction) {
        return extract(resource, amount, transaction, AutomationType.EXTERNAL);
    }
    default long extract(CHEMICAL resource, long amount, TransactionContext transaction, AutomationType automationType) {
        updateSnapshots(transaction);
        if (isEmpty() || amount < 1) {
            return 0;
        }
        long extractAmount = Math.min(getStored(), amount);
        if (extractAmount != 0) {
            // Note: this also will mark that the contents changed
            shrinkStack(extractAmount);
        }
        return extractAmount;
    }

    /**
     * Retrieves the maximum stack size allowed to exist in this {@link IChemicalTank}.
     *
     * @return The maximum stack size allowed in this {@link IChemicalTank}.
     */
    long getCapacity();

    /**
     * <p>
     * This function should be used instead of simulated insertions in cases where the contents and state of the tank are irrelevant, mainly for the purpose of automation
     * and logic.
     * </p>
     * <ul>
     * <li>isValid is false when insertion of the chemical is never valid.</li>
     * <li>When isValid is true, no assumptions can be made and insertion must be simulated case-by-case.</li>
     * <li>The actual chemical stacks in the tank, its fullness, or any other state are <strong>not</strong> considered by isValid.</li>
     * </ul>
     *
     * @param stack Stack to test with for validity
     *
     * @return true if this {@link IChemicalTank} can accept the {@link ChemicalStack}, not considering the current state of the tank. false if this {@link IChemicalTank}
     * can never insert the {@link ChemicalStack} in any situation.
     */
    boolean isValid(STACK stack);

    /**
     * Convenience method for modifying the size of the stored stack.
     * <p>
     * If there is a stack stored in this tank, set the size of it to the given amount. Capping at this chemical tank's limit. If the amount is less than or equal to
     * zero, then this instead sets the stack to the empty stack.
     *
     * @param amount The desired size to set the stack to.
     * @param action The action to perform, either {@link Action#EXECUTE} or {@link Action#SIMULATE}
     *
     * @return Actual size the stack was set to.
     *
     * @implNote It is recommended to override this if your internal {@link ChemicalStack} is mutable so that a copy does not have to be made every run. If the internal
     * stack does get updated make sure to call {@link #onContentsChanged()}
     */
    default long setStackSize(long amount) {
        if (isEmpty()) {
            return 0;
        } else if (amount <= 0) {
            setEmpty();
            return 0;
        }
        long maxStackSize = getCapacity();
        if (amount > maxStackSize) {
            amount = maxStackSize;
        }
        if (getStored() == amount) {
            //If our size is not changing, or we are only simulating the change, don't do anything
            return amount;
        }
        setStack(createStack(getStack(), amount));
        return amount;
    }

    /**
     * Convenience method for growing the size of the stored stack.
     * <p>
     * If there is a stack stored in this tank, increase its size by the given amount. Capping at this chemical tank's limit. If the stack shrinks to an amount of less
     * than or equal to zero, then this instead sets the stack to the empty stack.
     *
     * @param amount The desired amount to grow the stack by.
     * @param action The action to perform, either {@link Action#EXECUTE} or {@link Action#SIMULATE}
     *
     * @return Actual amount the stack grew.
     *
     * @apiNote Negative values for amount are valid, and will instead cause the stack to shrink.
     * @implNote If the internal stack does get updated make sure to call {@link #onContentsChanged()}
     */
    default long growStack(long amount) {
        long current = getStored();
        if (amount > 0) {
            //Cap adding amount at how much we need, so that we don't risk long overflow
            amount = Math.min(amount, getNeeded());
        }
        long newSize = setStackSize(current + amount);
        return newSize - current;
    }

    /**
     * Convenience method for shrinking the size of the stored stack.
     * <p>
     * If there is a stack stored in this tank, shrink its size by the given amount. If this causes its size to become less than or equal to zero, then the stack is set
     * to the empty stack. If this method is used to grow the stack the size gets capped at this chemical tank's limit.
     *
     * @param amount The desired amount to shrink the stack by.
     * @param action The action to perform, either {@link Action#EXECUTE} or {@link Action#SIMULATE}
     *
     * @return Actual amount the stack shrunk.
     *
     * @apiNote Negative values for amount are valid, and will instead cause the stack to grow.
     * @implNote If the internal stack does get updated make sure to call {@link #onContentsChanged()}
     */
    default long shrinkStack(long amount) {
        return -growStack(-amount);
    }

    /**
     * Convenience method for checking if this tank is empty.
     *
     * @return True if the tank is empty, false otherwise.
     *
     * @implNote If your implementation of {@link #getStack()} returns a copy, this should be overridden to directly check against the internal stack.
     */
    default boolean isEmpty() {
        return getStack().isEmpty();
    }

    /**
     * Convenience method for emptying this {@link IChemicalTank}.
     */
    default void setEmpty() {
        setStack(getEmptyStack());
    }

    /**
     * Convenience method for checking the amount of chemical in this tank.
     *
     * @return The size of the stored stack, or zero is the stack is empty.
     *
     * @implNote If your implementation of {@link #getStack()} returns a copy, this should be overridden to directly check against the internal stack.
     */
    default long getStored() {
        return getStack().getAmount();
    }

    /**
     * Gets the amount of chemical needed by this {@link IChemicalTank} to reach a filled state.
     *
     * @return Amount of chemical needed
     */
    default long getNeeded() {
        return Math.max(0, getCapacity() - getStored());
    }

    /**
     * Convenience method for getting the type of the {@link Chemical} stored in this tank.
     *
     * @return chemical type contained
     */
    default CHEMICAL getType() {
        return getStack().getType();
    }

    /**
     * Convenience method for checking if this tank's contents are of an equal type to a given chemical stack's.
     *
     * @param other The stack to compare to.
     *
     * @return True if the tank's contents are equal, false otherwise.
     *
     * @implNote If your implementation of {@link #getStack()} returns a copy, this should be overridden to directly check against the internal stack.
     */
    default boolean isTypeEqual(STACK other) {
        return getStack().isTypeEqual(other);
    }

    /**
     * Convenience method for checking if this tank's contents are of an equal type to a given chemical's.
     *
     * @param other The chemical to compare to.
     *
     * @return True if the tank's contents are equal, false otherwise.
     *
     * @implNote If your implementation of {@link #getStack()} returns a copy, this should be overridden to directly check against the internal stack.
     */
    default boolean isTypeEqual(CHEMICAL other) {
        return getStack().isTypeEqual(other);
    }

    /**
     * Gets the attribute validator used by this tank. By default, this tank will not allow any chemicals that require validation.
     *
     * @return the tank's attribute validator
     */
    default ChemicalAttributeValidator getAttributeValidator() {
        return ChemicalAttributeValidator.DEFAULT;
    }

    default CompoundTag serializeNBT() {
        CompoundTag nbt = new CompoundTag();
        if (!isEmpty()) {
            nbt.put(NBTConstants.STORED, getStack().write(new CompoundTag()));
        }
        return nbt;
    }
}