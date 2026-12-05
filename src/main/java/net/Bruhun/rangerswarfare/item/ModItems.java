package net.Bruhun.rangerswarfare.item;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.item.custom.BearTrapItem;
import net.Bruhun.rangerswarfare.item.custom.CatapultItem;
//import net.Bruhun.rangerswarfare.item.custom.ConeHatItem;
import net.Bruhun.rangerswarfare.item.custom.FlameTrapItem;
import net.Bruhun.rangerswarfare.item.custom.GaleForceItem;
import net.Bruhun.rangerswarfare.item.custom.GhillieArmorItem;
import net.Bruhun.rangerswarfare.item.custom.HandCrossbowItem;
import net.Bruhun.rangerswarfare.item.custom.TeslaTrapItem;
import net.Bruhun.rangerswarfare.item.custom.TestamentItem;
import net.Bruhun.rangerswarfare.item.custom.TrapToolsItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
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

    public static final DeferredItem<Item> TESLA_TRAP = ITEMS.register("tesla_trap",
            () -> new TeslaTrapItem(new Item.Properties()));

    public static final DeferredItem<Item> TRAP_TOOLS = ITEMS.register("trap_tools",
            () -> new TrapToolsItem(new Item.Properties().stacksTo(1)));

    // Cone hat is not being released yet. To bring it back, uncomment it here, in ConeHatItem,
    // ModCreativeModeTabs and RangersWarfare, and remove its two excludes in build.gradle.
//    public static final DeferredItem<Item> CONE_HAT = ITEMS.register("cone_hat",
//            () -> new ConeHatItem(new Item.Properties()
//                    .durability(165) // iron helmet durability
//                    .attributes(ItemAttributeModifiers.builder()
//                            .add(Attributes.ARMOR,
//                                    new AttributeModifier(
//                                            ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "cone_hat_armor"),
//                                            2.0, // iron helmet defense
//                                            AttributeModifier.Operation.ADD_VALUE),
//                                    EquipmentSlotGroup.HEAD)
//                            .build())));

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

    // Ghillie set: all four pieces use custom 3D oak-leaf armor models.
    // Durability multiplier 1 gives the lowest armor durability the game allows (11/16/15/13).
    // Armor points 0.5/1/1/0.5 (3 for the full set) come from createAttributes, not the chain material.
    public static final DeferredItem<ArmorItem> GHILLIE_HOOD =
            ITEMS.register("ghillie_hood",
                    () -> new GhillieArmorItem(ArmorMaterials.CHAIN, ArmorItem.Type.HELMET,
                            new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(1))
                                    .attributes(GhillieArmorItem.createAttributes(ArmorItem.Type.HELMET, 0.5))));

    public static final DeferredItem<ArmorItem> GHILLIE_SUIT =
            ITEMS.register("ghillie_suit",
                    () -> new GhillieArmorItem(ArmorMaterials.CHAIN, ArmorItem.Type.CHESTPLATE,
                            new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(1))
                                    .attributes(GhillieArmorItem.createAttributes(ArmorItem.Type.CHESTPLATE, 1.0))));

    public static final DeferredItem<ArmorItem> GHILLIE_LEGGINGS =
            ITEMS.register("ghillie_leggings",
                    () -> new GhillieArmorItem(ArmorMaterials.CHAIN, ArmorItem.Type.LEGGINGS,
                            new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(1))
                                    .attributes(GhillieArmorItem.createAttributes(ArmorItem.Type.LEGGINGS, 1.0))));

    public static final DeferredItem<ArmorItem> GHILLIE_BOOTS =
            ITEMS.register("ghillie_boots",
                    () -> new GhillieArmorItem(ArmorMaterials.CHAIN, ArmorItem.Type.BOOTS,
                            new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(1))
                                    .attributes(GhillieArmorItem.createAttributes(ArmorItem.Type.BOOTS, 0.5))));


    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
