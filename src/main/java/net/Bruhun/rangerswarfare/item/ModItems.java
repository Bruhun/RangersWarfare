package net.Bruhun.rangerswarfare.item;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.Bruhun.rangerswarfare.block.ModBlocks;
import net.minecraft.world.item.BlockItem;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RangersWarfare.MODID);

    public static final DeferredItem<Item> TESTAMENT = ITEMS.register("testament",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> SULPHUR = ITEMS.register("sulphur",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<BlockItem> TEST_BLOCK_ITEM =
            ITEMS.register("test_block",
                    () -> new BlockItem(
                            ModBlocks.TEST_BLOCK.get(),
                            new Item.Properties()
                    ));

    public static final DeferredItem<BlockItem> SULPHUR_ORE_ITEM =
            ITEMS.register("sulphur_ore",
                    () -> new BlockItem(
                            ModBlocks.SULPHUR_ORE.get(),
                            new Item.Properties()
                    ));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
