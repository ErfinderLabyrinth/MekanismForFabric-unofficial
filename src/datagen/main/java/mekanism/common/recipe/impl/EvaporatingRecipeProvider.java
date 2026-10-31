package mekanism.common.recipe.impl;

import java.util.function.Consumer;
import mekanism.api.datagen.recipe.builder.FluidToFluidRecipeBuilder;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import mekanism.common.Mekanism;
import mekanism.common.recipe.ISubRecipeProvider;
import mekanism.common.registries.MekanismFluids;
import mekanism.common.tags.MekanismTags;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.tags.FluidTags;

class EvaporatingRecipeProvider implements ISubRecipeProvider {

    @Override
    public void addRecipes(Consumer<FinishedRecipe> consumer) {
        String basePath = "evaporating/";
        //Brine
        FluidToFluidRecipeBuilder.evaporating(
              IngredientCreatorAccess.fluid().from(FluidTags.WATER, 10 * 81),
              MekanismFluids.BRINE.getFluidStack(81)
        ).build(consumer, Mekanism.rl(basePath + "brine"));
        //Lithium
        FluidToFluidRecipeBuilder.evaporating(
              IngredientCreatorAccess.fluid().from(MekanismTags.Fluids.BRINE, 10 * 81),
              MekanismFluids.LITHIUM.getFluidStack(81)
        ).build(consumer, Mekanism.rl(basePath + "lithium"));
    }
}