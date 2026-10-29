package net.Bruhun.rangerswarfare.item;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.awt.*;
import java.util.function.Supplier;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RangersWarfare.MODID);

    public static final Supplier<CreativeModeTab> TRAPS_TAB =
            CREATIVE_MODE_TAB.register("traps_tab",
                    () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModItems.TESTAMENT.get()))
                    .title(Component.translatable("creativetab.rangerswarfare.traps"))
                                .displayItems((itemDisplayParameters, output) -> {
                                output.accept(ModItems.TESTAMENT);
                                output.accept(ModItems.SULPHUR);
                                output.accept(ModItems.TEST_BLOCK_ITEM);
                                output.accept(ModItems.SULPHUR_ORE_ITEM);
                                output.accept(ModItems.HAND_CROSSBOW);
                                output.accept(ModItems.FLAME_TRAP);
                                output.accept(ModItems.CATAPULT);
                                output.accept(ModItems.TRAP_TOOLS);
                                output.accept(ModItems.CONE_HAT);
                                }).build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }


}
