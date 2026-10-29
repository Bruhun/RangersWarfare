// Generates item tags (e.g. the transformable tag used by Trap Tools).
// Output: data/<modid>/tags/item/
package net.Bruhun.rangerswarfare.datagen;

import net.Bruhun.rangerswarfare.item.ModItems;
import net.Bruhun.rangerswarfare.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends ItemTagsProvider {


    public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, String modId, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, modId, existingFileHelper);
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        tag(ModTags.Items.TRANSFORMABLE)
                .add(ModItems.SULPHUR.get())
                .add(ModItems.TESTAMENT.get())
                .add(ModItems.TRAP_TOOLS.get())
                .add(ModItems.CATAPULT.get())
                .add(ModItems.FLAME_TRAP.get())
                .add(ModItems.HAND_CROSSBOW.get());
    }
}
