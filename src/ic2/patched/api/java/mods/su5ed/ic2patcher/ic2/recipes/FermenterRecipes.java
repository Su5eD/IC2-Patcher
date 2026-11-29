package mods.su5ed.ic2patcher.ic2.recipes;

import ic2.api.recipe.IFermenterRecipeManager;
import ic2.core.IC2;
import ic2.core.util.Config;
import ic2.core.util.LogCategory;
import mods.su5ed.ic2patcher.ic2.util.IC2ConfigUtil;
import net.minecraftforge.fluids.FluidStack;

import static ic2.core.init.Rezepte.splitWhitespace;


public class FermenterRecipes {
    static boolean loadRecipe(Config.Value value, IFermenterRecipeManager manager, Boolean lastAttempt) {
        FluidStack output = null;
        FluidStack input;
        int heat = -1;

        try {
            input = IC2ConfigUtil.getFluidStack(value.name, true);
        } catch (Exception ex) {
            throw new Config.ParseException("Invalid key", value, ex);
        }

        if (input == null) {
            if (lastAttempt) {
                IC2.log.warn(
                    LogCategory.Recipe,
                    new Config.ParseException("Invalid input specified: " + value.name, value),
                    "Skipping recipe due to unresolvable input %s.",
                    value.name
                );
            } else {
                IC2Recipes.pendingRecipes.add(() -> loadRecipe(value, manager, true));
            }

            return false;
        }

        try {
            for (String part : splitWhitespace(value.value)) {
                if (part.startsWith("@")) {
                    if (part.startsWith("@heat:")) {
                        heat = Integer.parseInt(part.substring(6));
                        continue;
                    }
                    throw new Config.ParseException("Invalid attribute: " + part, value);
                }

                if (output != null) throw new Config.ParseException("Only single output is supported by the Fermenter!", value);
                output = IC2ConfigUtil.getFluidStack(part, true);
                if (output == null) {
                    if (lastAttempt) {
                        IC2.log.warn(
                            LogCategory.Recipe,
                            new Config.ParseException("Invalid output specified", value),
                            "Skipping recipe using %s due to unresolvable output.",
                            value.name
                        );
                    } else {
                        IC2Recipes.pendingRecipes.add(() -> loadRecipe(value, manager, true));
                    }

                    return false;
                }

                // This can't be respected because IRecipeInput is item-only input/output, and we output FluidStack!
//                for (IRecipeInput disable : disabledRecipeOutputs) {
//                    if (disable.matches(output)) {
//                        return true;
//                    }
//                }
            }
        } catch (Exception e) {
            throw new Config.ParseException("Invalid output ", value, e);
        }

        if (heat < 0)
            throw new Config.ParseException("Missing @heat attribute!", value);

        try {
            // Why this recipe manager *throws* on duplicate instead of providing a boolean is beyond my understanding.
            manager.addRecipe(input.getFluid().getName(), input.amount, heat, output.getFluid().getName(), output.amount);
            return true;
        } catch (Exception ex) {
            throw new Config.ParseException("Failed recipe validation!", value, ex);
        }
    }
}
