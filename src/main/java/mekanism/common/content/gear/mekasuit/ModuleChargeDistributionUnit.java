package mekanism.common.content.gear.mekasuit;

import mekanism.api.annotations.ParametersAreNotNullByDefault;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.energy.IStrictEnergyHandler;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.config.IModuleConfigItem;
import mekanism.api.gear.config.ModuleBooleanData;
import mekanism.api.gear.config.ModuleConfigItemCreator;
import mekanism.api.math.FloatingLong;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.config.MekanismConfig;
import mekanism.common.content.network.distribution.EnergySaveTarget;
import mekanism.common.integration.energy.EnergyCompatUtils;
import mekanism.common.util.EmitUtils;
import mekanism.common.util.StorageUtils;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.PlayerInventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@ParametersAreNotNullByDefault
public class ModuleChargeDistributionUnit implements ICustomModule<ModuleChargeDistributionUnit> {

    private IModuleConfigItem<Boolean> chargeSuit;
    private IModuleConfigItem<Boolean> chargeInventory;

    @Override
    public void init(IModule<ModuleChargeDistributionUnit> module, ModuleConfigItemCreator configItemCreator) {
        chargeSuit = configItemCreator.createConfigItem("charge_suit", MekanismLang.MODULE_CHARGE_SUIT, new ModuleBooleanData());
        chargeInventory = configItemCreator.createConfigItem("charge_inventory", MekanismLang.MODULE_CHARGE_INVENTORY, new ModuleBooleanData(false));
    }

    @Override
    public void tickServer(IModule<ModuleChargeDistributionUnit> module, Player player) {
        // charge inventory first
        if (chargeInventory.get()) {
            chargeInventory(module, player);
        }
        // distribute suit charge next
        if (chargeSuit.get()) {
            chargeSuit(player);
        }
    }

    private void chargeSuit(Player player) {
        FloatingLong total = FloatingLong.ZERO;
        EnergySaveTarget saveTarget = new EnergySaveTarget(4);
        for (ItemStack stack : player.getArmorSlots()) {
            IEnergyContainer energyContainer = StorageUtils.getEnergyContainer(stack, 0);
            if (energyContainer != null) {
                saveTarget.addDelegate(energyContainer);
                total = total.plusEqual(energyContainer.getEnergy());
            }
        }
        EmitUtils.sendToAcceptors(saveTarget, total);
        saveTarget.save();
    }

    private void chargeInventory(IModule<ModuleChargeDistributionUnit> module, Player player) {
        FloatingLong toCharge = MekanismConfig.COMMON.gear.mekaSuitInventoryChargeRate;
        // first try to charge mainhand/offhand item
        toCharge = charge(module, player, ContainerItemContext.ofPlayerHand(player, InteractionHand.MAIN_HAND), toCharge);
        toCharge = charge(module, player, ContainerItemContext.ofPlayerHand(player, InteractionHand.OFF_HAND), toCharge);
        if (!toCharge.isZero()) {
            PlayerInventoryStorage inventoryStorage = PlayerInventoryStorage.of(player);
            for (int i = 0; i < 36; i++) {
                if (i != player.getInventory().selected) {
                    toCharge = charge(module, player, ContainerItemContext.ofPlayerSlot(player, inventoryStorage.getSlot(i)), toCharge);
                    if (toCharge.isZero()) {
                        break;
                    }
                }
            }
            if (!toCharge.isZero() && Mekanism.hooks.CuriosLoaded) {
                //TODO add Support
//                Optional<? extends IItemHandler> curiosInventory = CuriosIntegration.getCuriosInventory(player);
//                if (curiosInventory.isPresent()) {
//                    IItemHandler handler = curiosInventory.get();
//                    for (int slot = 0, slots = handler.getSlots(); slot < slots; slot++) {
//                        toCharge = charge(module, player, handler.getStackInSlot(slot), toCharge);
//                        if (toCharge.isZero()) {
//                            break;
//                        }
//                    }
//                }
            }
        }
    }

    /** return rejects */
    private FloatingLong charge(IModule<ModuleChargeDistributionUnit> module, Player player, ContainerItemContext context, FloatingLong amount) {
        if (!context.getItemVariant().isBlank() && context.getAmount() != 0 && !amount.isZero()) {
            IStrictEnergyHandler handler = EnergyCompatUtils.getStrictEnergyHandler(context.getItemVariant().toStack(Math.toIntExact(context.getAmount())), context);
            if (handler != null) {
                FloatingLong remaining;
                try(Transaction t=Transaction.openOuter()) {
                    remaining = handler.insertEnergy(amount, t);
                }
                if (remaining.smallerThan(amount)) {
                    //If we can actually insert any energy into
                    FloatingLong usedEnergy = module.useEnergy(player, amount.subtract(remaining), false);
                    try(Transaction t=Transaction.openOuter()) {
                        FloatingLong result = handler.insertEnergy(usedEnergy, t).add(remaining);
                        t.commit();
                        return result;
                    }
                }
            }
        }
        return amount;
    }
}