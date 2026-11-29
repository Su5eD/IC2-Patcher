package mods.su5ed.ic2patcher.ic2.recipes;

import ic2.api.recipe.ICannerBottleRecipeManager;
import ic2.api.recipe.IMachineRecipeManager;
import ic2.api.recipe.IRecipeInput;
import ic2.api.recipe.Recipes;
import ic2.core.IC2;
import ic2.core.util.Config;
import ic2.core.util.ConfigUtil;
import ic2.core.util.LogCategory;
import net.minecraft.item.ItemStack;

public class MatterAmplifierRecipes {
    static boolean loadRecipe(Config.Value config, IMachineRecipeManager<IRecipeInput, Integer, ItemStack> manager, boolean lastAttempt) {
        IRecipeInput input;
        int amplification = -1;
        try {
            if (config.name.contains("@exact")) {
                input = Recipes.inputFactory.forExactStack(ConfigUtil.asStackWithAmount(config.name.replace("@exact", "").trim()));
            } else {
                input = ConfigUtil.asRecipeInputWithAmount(config.name);
            }
        } catch (Exception ex) {
            throw new Config.ParseException("Parsing error on recipe input", config, ex);
        }

        if (input == null) {
            if (lastAttempt) {
                IC2.log.warn(
                    LogCategory.Recipe,
                    new Config.ParseException("invalid input specified: " + config.name, config),
                    "Skipping recipe due to unresolvable input%s%s.",
                    config.name
                );
            } else {
                IC2Recipes.pendingRecipes.add(() -> loadRecipe(config, manager, true));
            }

            return false;
        }

        try {
            amplification = Integer.parseInt(config.value);
        } catch (Exception e) {
            throw new Config.ParseException("Parsing error on recipe output", config, e);
        }

        if (manager.addRecipe(input, amplification, null, false)) {
            return true;
        } else {
            throw new Config.ParseException("Conflicting recipe", config);
        }
    }
}
