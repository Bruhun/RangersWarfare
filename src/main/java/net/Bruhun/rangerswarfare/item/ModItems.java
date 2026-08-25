package net.Bruhun.rangerswarfare.item;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RangersWarfare.MODID);

    public static final DeferredItem<Item> TESTAMENT = ITEMS.register("testament",
            () -> new Item(new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
