package mods.su5ed.ic2patcher.ic2.recipes;

import ic2.api.recipe.IBasicMachineRecipeManager;
import ic2.api.recipe.Recipes;
import ic2.core.IC2;
import ic2.core.item.type.CraftingItemType;
import ic2.core.ref.ItemName;
import ic2.core.util.Config;
import ic2.core.util.ConfigUtil;
import ic2.core.util.LogCategory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class ScrapboxRecipes {
    static boolean loadRecipe(Config.Value config, IBasicMachineRecipeManager manager, boolean lastAttempt) {
        ItemStack input;
        float chance = -1;
        try {
            input = ConfigUtil.asStackWithAmount(config.name.replace("@exact", "").trim());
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
            chance = Float.parseFloat(config.value);
        } catch (Exception e) {
            throw new Config.ParseException("Parsing error on recipe output", config, e);
        }

        if (chance < 0)
            throw new Config.ParseException("Chance has to be above 0!", config);

        NBTTagCompound meta = new NBTTagCompound();
        meta.setFloat("weight", chance);
        if (manager.addRecipe(Recipes.inputFactory.forExactStack(ItemName.crafting.getItemStack(CraftingItemType.scrap_box)), meta, false, input)) {
            return true;
        } else {
            throw new Config.ParseException("Conflicting recipe", config);
        }
    }
}
