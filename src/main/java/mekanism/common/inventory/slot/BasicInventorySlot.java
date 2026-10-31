package mekanism.common.inventory.slot;

import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.NBTConstants;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.functions.ConstantPredicates;
import mekanism.api.inventory.IInventorySlot;
import mekanism.common.inventory.SimpleSingleStackStorage;
import mekanism.common.inventory.container.slot.ContainerSlotType;
import mekanism.common.inventory.container.slot.InventoryContainerSlot;
import mekanism.common.inventory.container.slot.SlotOverlay;
import mekanism.common.inventory.warning.ISupportsWarning;
import mekanism.common.storage.util.TransactionBiPredicate;
import mekanism.common.storage.util.TransactionPredicate;
import mekanism.common.util.InventoryUtils;
import mekanism.common.util.NBTUtils;
import mekanism.common.util.RegistryUtils;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;

@NothingNullByDefault
public class BasicInventorySlot extends SnapshotParticipant<ItemStack> implements IInventorySlot, SingleSlotStorage<ItemVariant> {

    //TODO: Should we make some sort of "ITickableSlot" or something that lets us tick a bunch of slots at once instead of having to manually call the relevant methods
    public static final TransactionPredicate<@NotNull ItemStack> alwaysTrue = TransactionPredicate.of(ConstantPredicates.alwaysTrue());
    public static final TransactionPredicate<@NotNull ItemStack> alwaysFalse = TransactionPredicate.of(ConstantPredicates.alwaysFalse());
    public static final BiPredicate<@NotNull ItemStack, @NotNull AutomationType> alwaysTrueBi = ConstantPredicates.alwaysTrueBi();
    public static final BiPredicate<@NotNull ItemStack, @NotNull AutomationType> manualOnly = (stack, automationType) -> automationType == AutomationType.MANUAL;
    public static final BiPredicate<@NotNull ItemStack, @NotNull AutomationType> internalOnly = ConstantPredicates.internalOnly();
    public static final BiPredicate<@NotNull ItemStack, @NotNull AutomationType> notExternal = ConstantPredicates.notExternal();
    public static final int DEFAULT_LIMIT = 64;

    public static BasicInventorySlot at(@Nullable IContentsListener listener, int x, int y) {
        return at(alwaysTrue, listener, x, y);
    }

    public static BasicInventorySlot at(Predicate<@NotNull ItemStack> validator, @Nullable IContentsListener listener, int x, int y) {
        Objects.requireNonNull(validator, "Item validity check cannot be null");
        return new BasicInventorySlot(alwaysTrueBi, alwaysTrueBi, validator, listener, x, y);
    }

    public static BasicInventorySlot at(Predicate<@NotNull ItemStack> canExtract, Predicate<@NotNull ItemStack> canInsert, @Nullable IContentsListener listener, int x, int y) {
        Objects.requireNonNull(canExtract, "Extraction validity check cannot be null");
        Objects.requireNonNull(canInsert, "Insertion validity check cannot be null");
        return new BasicInventorySlot(canExtract, canInsert, alwaysTrue, listener, x, y);
    }

    public static BasicInventorySlot at(BiPredicate<@NotNull ItemStack, @NotNull AutomationType> canExtract,
          BiPredicate<@NotNull ItemStack, @NotNull AutomationType> canInsert, @Nullable IContentsListener listener, int x, int y) {
        Objects.requireNonNull(canExtract, "Extraction validity check cannot be null");
        Objects.requireNonNull(canInsert, "Insertion validity check cannot be null");
        return new BasicInventorySlot(canExtract, canInsert, alwaysTrue, listener, x, y);
    }

    /**
     * @apiNote This is only protected for direct querying access. To modify this stack the external methods or {@link #setStackUnchecked(ItemStack)} should be used
     * instead.
     */
    protected SimpleSingleStackStorage current = new SimpleSingleStackStorage();
    private final TransactionBiPredicate<@NotNull ItemStack, @NotNull AutomationType> canExtract;
    private final TransactionBiPredicate<@NotNull ItemStack, @NotNull AutomationType> canInsert;
    private final TransactionPredicate<@NotNull ItemStack> validator;
    private final int limit;
    @Nullable
    private final IContentsListener listener;
    private final int x;
    private final int y;
    protected boolean obeyStackLimit = true;
    private ContainerSlotType slotType = ContainerSlotType.NORMAL;
    @Nullable
    private SlotOverlay slotOverlay;
    @Nullable
    private Consumer<ISupportsWarning<?>> warningAdder;

    protected BasicInventorySlot(TransactionPredicate<@NotNull ItemStack> canExtract, TransactionPredicate<@NotNull ItemStack> canInsert, TransactionPredicate<@NotNull ItemStack> validator,
          @Nullable IContentsListener listener, int x, int y) {
        this(TransactionBiPredicate.withTransaction((stack, automationType, transaction) -> automationType == AutomationType.MANUAL || canExtract.test(stack, transaction)), TransactionBiPredicate.withTransaction((stack, automationType, transaction) -> canInsert.test(stack, transaction)),
              validator, listener, x, y);
    }

    protected BasicInventorySlot(Predicate<@NotNull ItemStack> canExtract, Predicate<@NotNull ItemStack> canInsert, Predicate<@NotNull ItemStack> validator,
                                 @Nullable IContentsListener listener, int x, int y) {
        this((stack, automationType) -> automationType == AutomationType.MANUAL || canExtract.test(stack), (stack, automationType) -> canInsert.test(stack),
                validator, listener, x, y);
    }

    protected BasicInventorySlot(TransactionBiPredicate<@NotNull ItemStack, @NotNull AutomationType> canExtract, TransactionBiPredicate<@NotNull ItemStack, @NotNull AutomationType> canInsert,
                                 TransactionPredicate<@NotNull ItemStack> validator, @Nullable IContentsListener listener, int x, int y) {
        this(DEFAULT_LIMIT, canExtract, canInsert, validator, listener, x, y);
    }

    protected BasicInventorySlot(BiPredicate<@NotNull ItemStack, @NotNull AutomationType> canExtract, BiPredicate<@NotNull ItemStack, @NotNull AutomationType> canInsert,
                                 Predicate<@NotNull ItemStack> validator, @Nullable IContentsListener listener, int x, int y) {
        this(DEFAULT_LIMIT, canExtract, canInsert, validator, listener, x, y);
    }

    protected BasicInventorySlot(int limit, TransactionBiPredicate<@NotNull ItemStack, @NotNull AutomationType> canExtract,
                                 TransactionBiPredicate<@NotNull ItemStack, @NotNull AutomationType> canInsert, TransactionPredicate<@NotNull ItemStack> validator, @Nullable IContentsListener listener, int x, int y) {
        this.limit = limit;
        this.canExtract = canExtract;
        this.canInsert = canInsert;
        this.validator = validator;
        this.listener = listener;
        this.x = x;
        this.y = y;
    }

    protected BasicInventorySlot(int limit, BiPredicate<@NotNull ItemStack, @NotNull AutomationType> canExtract,
          BiPredicate<@NotNull ItemStack, @NotNull AutomationType> canInsert, Predicate<@NotNull ItemStack> validator, @Nullable IContentsListener listener, int x, int y) {
        this(limit, TransactionBiPredicate.of(canExtract), TransactionBiPredicate.of(canInsert), TransactionPredicate.of(validator), listener, x, y);
    }

    @Override
    public ItemStack getStack() {
        return current.getStack().copy();
    }

    @Override
    public void setStack(ItemStack stack) {
        setStack(stack, true);
    }

    protected void setStackUnchecked(ItemStack stack) {
        setStack(stack, false);
    }

    private void setStack(ItemStack stack, boolean validateStack) {
        if (stack.isEmpty()) {
            if (current.getStack().isEmpty()) {
                //If we are already empty just exit, to not fire onContentsChanged
                return;
            }
            current.setStack(ItemStack.EMPTY);
        } else if (!validateStack || isItemValid(stack)) {
            current.setStack(stack.copy());
        } else {
            //Throws a RuntimeException as IItemHandlerModifiable specifies is allowed when something unexpected happens
            // As setStack is more meant to be used as an internal method
            throw new RuntimeException("Invalid stack for slot: " + RegistryUtils.getName(stack.getItem()) + " " + stack.getCount() + " " + stack.getTag());
        }
        onContentsChanged();
    }

    @Override
    public int getLimit(ItemStack stack) {
        return obeyStackLimit && !stack.isEmpty() ? Math.min(limit, stack.getMaxStackSize()) : limit;
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        return validator.test(stack);
    }

    @Override
    public boolean isItemValid(ItemStack stack, TransactionContext transaction) {
        return validator.test(stack);
    }

    /**
     * Ignores current contents
     */
    public boolean isItemValidForInsertion(ItemStack stack, AutomationType automationType) {
        return validator.test(stack) && canInsert.test(stack, automationType);
    }

    @Override
    public void onContentsChanged() {
        if (listener != null) {
            listener.onContentsChanged();
        }
    }

    @Nullable
    @Override
    public InventoryContainerSlot createContainerSlot() {
        return new InventoryContainerSlot(this, x, y, slotType, slotOverlay, warningAdder, this::setStackUnchecked);
    }

    public void setSlotType(ContainerSlotType slotType) {
        //TODO - 1.18: Re-evaluate this method as for the most part we now seem to be handling this in GuiMekanism
        // and figuring it out based on the data type; which at the very least means we can probably remove some
        // calls to this. Though there are also some cases where we want to override it where it doesn't now as
        // the fallback sets it to normal basically regardless (see evaporation multiblock and input slots)
        this.slotType = slotType;
    }

    public void tracksWarnings(@Nullable Consumer<ISupportsWarning<?>> warningAdder) {
        this.warningAdder = warningAdder;
    }

    public void setSlotOverlay(@Nullable SlotOverlay slotOverlay) {
        this.slotOverlay = slotOverlay;
    }

    @Nullable
    protected final SlotOverlay getSlotOverlay() {
        return slotOverlay;
    }

    protected final ContainerSlotType getSlotType() {
        return slotType;
    }

    /**
     * {@inheritDoc}
     *
     * @implNote Overwritten so that if we decide to change to returning a cached/copy of our stack in {@link #getStack()}, we can optimize out the copying, and can also
     * directly modify our stack instead of having to make a copy.
     */
    @Override
    public int setStackSize(int amount) {
        if (isEmpty()) {
            return 0;
        } else if (amount <= 0) {
            setEmpty();
            return 0;
        }
        int maxStackSize = getLimit(current.getStack());
        if (amount > maxStackSize) {
            amount = maxStackSize;
        }
        if (getCount() == amount) {
            //If our size is not changing, or we are only simulating the change, don't do anything
            return amount;
        }
        current.getStack().setCount(amount);
        onContentsChanged();
        return amount;
    }

    /**
     * {@inheritDoc}
     *
     * @implNote Overwritten so that if we decide to change to returning a cached/copy of our stack in {@link #getStack()}, we can optimize out the copying.
     */
    @Override
    public int growStack(int amount) {
        int current = getCount();
        if (amount > 0) {
            //Cap adding amount at how much we need, so that we don't risk integer overflow
            amount = Math.min(amount, getLimit(this.current.getStack()));
        }
        int newSize = setStackSize(current + amount);
        return newSize - current;
    }

    /**
     * {@inheritDoc}
     *
     * @implNote Overwritten so that if we decide to change to returning a cached/copy of our stack in {@link #getStack()}, we can optimize out the copying.
     */
    @Override
    public boolean isEmpty() {
        return current.getStack().isEmpty();
    }

    /**
     * {@inheritDoc}
     *
     * @implNote Overwritten so that if we decide to change to returning a cached/copy of our stack in {@link #getStack()}, we can optimize out the copying.
     */
    @Override
    public int getCount() {
        return current.getStack().getCount();
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag nbt = new CompoundTag();
        if (!isEmpty()) {
            nbt.put(NBTConstants.ITEM, current.getStack().save(new CompoundTag()));
            if (getCount() > current.getStack().getMaxStackSize()) {
                nbt.putInt(NBTConstants.SIZE_OVERRIDE, getCount());
            }
        }
        return nbt;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        ItemStack stack = ItemStack.EMPTY;
        if (nbt.contains(NBTConstants.ITEM, Tag.TAG_COMPOUND)) {
            stack = ItemStack.of(nbt.getCompound(NBTConstants.ITEM));
            NBTUtils.setIntIfPresent(nbt, NBTConstants.SIZE_OVERRIDE, stack::setCount);
        }
        //Set the stack in an unchecked way so that if it is no longer valid, we don't end up
        // crashing due to the stack not being valid
        setStackUnchecked(stack);
    }

    public long insert(ItemVariant resource, long amount, TransactionContext transaction, AutomationType automationType) {
        updateSnapshots(transaction);
        ItemStack stack = resource.toStack((int) Math.min(amount, Integer.MAX_VALUE));
        if (resource.isBlank() || amount == 0 || !isItemValid(stack, transaction) || !canInsert.test(stack, automationType, transaction)) {
            //"Fail quick" if the given stack is empty, or we can never insert the item or currently are unable to insert it
            return 0;
        }
        int needed = getLimit(stack) - getCount();
        if (needed <= 0) {
            //Fail if we are a full slot
            return 0;
        }
        boolean sameType = false;
        if (isEmpty() || (sameType = InventoryUtils.areItemsStackable(current.getStack(), stack))) {
            int toAdd = Math.min(stack.getCount(), needed);
            //If we want to actually insert the item, then update the current item
            if (sameType) {
                //We can just grow our stack by the amount we want to increase it
                current.getStack().grow((int)toAdd);
                onContentsChanged();
            } else {
                //If we are not the same type then we have to copy the stack and set it
                // Just set it unchecked as we have already validated it
                // Note: this also will mark that the contents changed
                setStackUnchecked(stack.copyWithCount(toAdd));
            }
            return toAdd;
        }
        //If we didn't accept this item, then just return the given stack
        return 0;
    }

    @Override
    public long extract(ItemVariant resource, long amount, TransactionContext transaction) {
        return extract(resource, amount, transaction, AutomationType.EXTERNAL);
    }

    public long extract(ItemVariant resource, long amount, TransactionContext transaction, AutomationType type) {
        updateSnapshots(transaction);
        if (isEmpty() || amount < 1 || !canExtract.test(current.getStack(), type, transaction)) {
            //"Fail quick" if we don't can never extract from this slot, have an item stored, or the amount being requested is less than one
            return 0;
        }
        //Ensure that if this slot allows going past the max stack size of an item, that when extracting we don't act as if we have more than
        // the max stack size, as the JavaDoc for IItemHandler requires that the returned stack is not larger than its stack size
        int currentAmount = Math.min(getCount(), current.getStack().getMaxStackSize());
        if (currentAmount < amount) {
            //If we are trying to extract more than we have, just change it so that we are extracting it all
            amount = currentAmount;
        }
        //Note: While we technically could just return the stack itself if we are removing all that we have, it would require a lot more checks
        // especially for supporting the fact of limiting by the max stack size.
        //If shrink gets the size to zero it will update the empty state so that isEmpty() returns true.
        current.getStack().shrink((int)amount);
        onContentsChanged();
        return amount;
    }

    @Override
    public boolean isResourceBlank() {
        return getResource().isBlank();
    }

    @Override
    public ItemVariant getResource() {
        return current.getResource();
    }

    @Override
    public long getAmount() {
        return current.getAmount();
    }

    @Override
    public long getCapacity() {
        return current.getCapacity();
    }

    @Override
    protected ItemStack createSnapshot() {
        return current.getStack().copy();
    }

    @Override
    protected void readSnapshot(ItemStack snapshot) {
        current.setStack(snapshot);
    }
}