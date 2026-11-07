package net.Bruhun.rangerswarfare.item;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.item.custom.BearTrapItem;
import net.Bruhun.rangerswarfare.item.custom.CatapultItem;
import net.Bruhun.rangerswarfare.item.custom.ConeHatItem;
import net.Bruhun.rangerswarfare.item.custom.FlameTrapItem;
import net.Bruhun.rangerswarfare.item.custom.GaleForceItem;
import net.Bruhun.rangerswarfare.item.custom.HandCrossbowItem;
import net.Bruhun.rangerswarfare.item.custom.TestamentItem;
import net.Bruhun.rangerswarfare.item.custom.TrapToolsItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.Bruhun.rangerswarfare.block.ModBlocks;
import net.minecraft.world.item.BlockItem;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RangersWarfare.MODID);

    public static final DeferredItem<Item> TESTAMENT = ITEMS.register("testament",
            () -> new TestamentItem(new Item.Properties()));

    public static final DeferredItem<Item> SULPHUR = ITEMS.register("sulphur",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> FLAME_TRAP = ITEMS.register("flame_trap",
            () -> new FlameTrapItem(new Item.Properties()));

    public static final DeferredItem<Item> BEAR_TRAP = ITEMS.register("bear_trap",
            () -> new BearTrapItem(new Item.Properties()));

    public static final DeferredItem<Item> CATAPULT = ITEMS.register("catapult",
            () -> new CatapultItem(new Item.Properties()));

    public static final DeferredItem<Item> TRAP_TOOLS = ITEMS.register("trap_tools",
            () -> new TrapToolsItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> CONE_HAT = ITEMS.register("cone_hat",
            () -> new ConeHatItem(new Item.Properties()
                    .durability(165) // iron helmet durability
                    .attributes(ItemAttributeModifiers.builder()
                            .add(Attributes.ARMOR,
                                    new AttributeModifier(
                                            ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "cone_hat_armor"),
                                            2.0, // iron helmet defense
                                            AttributeModifier.Operation.ADD_VALUE),
                                    EquipmentSlotGroup.HEAD)
                            .build())));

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

    public static final DeferredItem<HandCrossbowItem> HAND_CROSSBOW =
            ITEMS.register("hand_crossbow",
                    () -> new HandCrossbowItem(new Item.Properties()
                            .stacksTo(1)
                            .durability(300)
                            .component(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY)));

    public static final DeferredItem<GaleForceItem> GALE_FORCE =
            ITEMS.register("gale_force",
                    () -> new GaleForceItem(new Item.Properties()
                            .stacksTo(1)
                            .durability(460)
                            .component(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY)));


    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
