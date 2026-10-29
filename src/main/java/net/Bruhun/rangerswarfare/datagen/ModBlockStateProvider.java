// Generates blockstate JSONs plus their block and item models (cube_all for
// simple blocks). Output: assets/<modid>/blockstates/ and assets/<modid>/models/
package net.Bruhun.rangerswarfare.datagen;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.block.ModBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, RangersWarfare.MODID, exFileHelper);
    }
    @Override
    protected void registerStatesAndModels() {
        blockWithItem(ModBlocks.SULPHUR_ORE);
        blockWithItem(ModBlocks.TEST_BLOCK);
        blockWithItem(ModBlocks.BROKEN_TRAP);
    }

    private void blockWithItem(DeferredBlock<?> deferredBlock) {
        simpleBlockWithItem(deferredBlock.get(), cubeAll(deferredBlock.get()));
    }

}
