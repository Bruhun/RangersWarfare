// Generates crafting recipes and their unlock advancements (gunpowder recipe
// and the special tipped testament recipe). Output: data/<modid|minecraft>/recipe/
package net.Bruhun.rangerswarfare.datagen;

import net.Bruhun.rangerswarfare.item.ModItems;
import net.Bruhun.rangerswarfare.item.custom.recipe.TippedTestamentRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder {

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(@NotNull RecipeOutput recipeOutput) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.GUNPOWDER, 3)
                .requires(ModItems.SULPHUR.get())
                .requires(ModItems.SULPHUR.get())
                .requires(Items.CHARCOAL)
                .unlockedBy("has_sulphur", has(ModItems.SULPHUR.get()))
                .save(recipeOutput);

        SpecialRecipeBuilder.special(TippedTestamentRecipe::new).save(recipeOutput, "tipped_testament");
    }
}
