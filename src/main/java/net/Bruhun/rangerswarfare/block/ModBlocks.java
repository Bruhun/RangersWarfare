package net.Bruhun.rangerswarfare.block;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(RangersWarfare.MODID);

    public static final DeferredBlock<Block> TEST_BLOCK =
            registerBlock("test_block",
                    () -> new Block(BlockBehaviour.Properties.of()
                            .strength(4.0F)
                            .sound(SoundType.CHAIN)));

    public static final DeferredBlock<Block> SULPHUR_ORE =
            registerBlock("sulphur_ore",
                    () -> new Block(BlockBehaviour.Properties.of()
                            .requiresCorrectToolForDrops()
                            .strength(5.0F)
                            .sound(SoundType.STONE)));

    public static final DeferredBlock<BrokenTrapBlock> BROKEN_TRAP =
            registerBlock("broken_trap",
                    () -> new BrokenTrapBlock(BlockBehaviour.Properties.of()
                            .strength(2.0F)
                            .sound(SoundType.METAL)));

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = BLOCKS.register(name,block);
        return toReturn;
    }


    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
