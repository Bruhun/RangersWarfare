// Generates crafting recipes (gunpowder, testament, crossbows, ghillie set, the four
// traps and the special tipped testament recipe) and unlock advancements for the normal recipes. Output: data/<modid|minecraft>/recipe/
package net.Bruhun.rangerswarfare.datagen;

import net.Bruhun.rangerswarfare.item.ModItems;
import net.Bruhun.rangerswarfare.item.custom.recipe.TippedTestamentRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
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

        // Basic trap recipes: one themed vanilla part + 1 iron ingot.
        trapRecipe(recipeOutput, ModItems.FLAME_TRAP.get(), Items.FLINT_AND_STEEL);
        trapRecipe(recipeOutput, ModItems.TESLA_TRAP.get(), Items.LIGHTNING_ROD);
        trapRecipe(recipeOutput, ModItems.CATAPULT.get(), Items.HEAVY_WEIGHTED_PRESSURE_PLATE);
        trapRecipe(recipeOutput, ModItems.BEAR_TRAP.get(), Items.IRON_BARS);

        // The shears keep this from clashing with the bear trap recipe (iron bars + iron ingot).
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, ModItems.TRAP_TOOLS.get())
                .requires(Items.SHEARS)
                .requires(Items.IRON_BARS)
                .requires(Items.IRON_INGOT)
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ModItems.TESTAMENT.get(), 4)
                .requires(Items.ARROW)
                .requires(Items.GUNPOWDER)
                .unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ModItems.HAND_CROSSBOW.get())
                .requires(Items.CROSSBOW)
                .requires(Items.TRIPWIRE_HOOK)
                .unlockedBy("has_crossbow", has(Items.CROSSBOW))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ModItems.GALE_FORCE.get())
                .requires(ModItems.HAND_CROSSBOW.get())
                .requires(Items.FEATHER)
                .requires(Items.DIAMOND)
                .unlockedBy("has_hand_crossbow", has(ModItems.HAND_CROSSBOW.get()))
                .save(recipeOutput);

        // Normal armor shapes, made from any leaves (including modded ones in the leaves tag).
        ghillieRecipe(recipeOutput, ModItems.GHILLIE_HOOD.get(), "LLL", "L L");
        ghillieRecipe(recipeOutput, ModItems.GHILLIE_SUIT.get(), "L L", "LLL", "LLL");
        ghillieRecipe(recipeOutput, ModItems.GHILLIE_LEGGINGS.get(), "LLL", "L L", "L L");
        ghillieRecipe(recipeOutput, ModItems.GHILLIE_BOOTS.get(), "L L", "L L");
    }

    private static void ghillieRecipe(RecipeOutput recipeOutput, ItemLike piece, String... pattern) {
        ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, piece)
                .define('L', ItemTags.LEAVES);
        for (String row : pattern) {
            builder.pattern(row);
        }
        builder.unlockedBy("has_leaves", has(ItemTags.LEAVES)).save(recipeOutput);
    }

    private static void trapRecipe(RecipeOutput recipeOutput, ItemLike trap, ItemLike part) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, trap)
                .requires(part)
                .requires(Items.IRON_INGOT)
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                .save(recipeOutput);
    }
}
