package net.Bruhun.rangerswarfare.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.item.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Optional JEI support. JEI finds this class by its annotation and only loads it when JEI is
 * installed, so nothing else in the mod may reference it.
 *
 * <p>The tipped testament recipe is a special recipe (the result depends on the potion), which
 * JEI can't show on its own. This adds one example recipe per potion for display only;
 * crafting still uses TippedTestamentRecipe.</p>
 */
@JeiPlugin
public class RangersJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(RecipeTypes.CRAFTING, tippedTestamentExamples());
    }

    static List<RecipeHolder<CraftingRecipe>> tippedTestamentExamples() {
        Ingredient testament = Ingredient.of(ModItems.TESTAMENT.get());
        List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();
        BuiltInRegistries.POTION.holders().forEach(potion -> {
            // The real recipe refuses water bottles.
            if (potion.is(Potions.WATER)) {
                return;
            }
            // The recipe takes normal, splash and lingering potions; JEI cycles through them.
            Ingredient potionItems = Ingredient.of(
                    PotionContents.createItemStack(Items.POTION, potion),
                    PotionContents.createItemStack(Items.SPLASH_POTION, potion),
                    PotionContents.createItemStack(Items.LINGERING_POTION, potion));
            NonNullList<Ingredient> grid = NonNullList.of(Ingredient.EMPTY,
                    testament, testament, testament,
                    testament, potionItems, testament,
                    testament, testament, testament);

            ItemStack result = new ItemStack(ModItems.TESTAMENT.get(), 8);
            result.set(DataComponents.POTION_CONTENTS, new PotionContents(potion));

            ShapedRecipe recipe = new ShapedRecipe("jei.tipped_testament", CraftingBookCategory.MISC,
                    new ShapedRecipePattern(3, 3, grid, Optional.empty()), result);
            recipes.add(new RecipeHolder<>(idFor(potion), recipe));
        });
        return recipes;
    }

    private static ResourceLocation idFor(Holder<Potion> potion) {
        String name = potion.unwrapKey()
                .map(key -> key.location().getNamespace() + "/" + key.location().getPath())
                .orElse("unknown");
        return ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "jei/tipped_testament/" + name);
    }
}
