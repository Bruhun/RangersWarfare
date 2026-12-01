package net.Bruhun.rangerswarfare.item;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RangersWarfare.MODID);

    static {
        CREATIVE_MODE_TAB.register("traps_tab",
                () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModItems.TESTAMENT.get()))
                .title(Component.translatable("creativetab.rangerswarfare.traps"))
                            .displayItems((itemDisplayParameters, output) -> {
                            output.accept(ModItems.TESTAMENT);
                            output.accept(ModItems.SULPHUR);
                            output.accept(ModItems.SULPHUR_ORE_ITEM);
                            output.accept(ModItems.HAND_CROSSBOW);
                            output.accept(ModItems.GALE_FORCE);
                            output.accept(ModItems.FLAME_TRAP);
                            output.accept(ModItems.CATAPULT);
                            output.accept(ModItems.BEAR_TRAP);
                            output.accept(ModItems.TESLA_TRAP);
                            output.accept(ModItems.TRAP_TOOLS);
//                            output.accept(ModItems.CONE_HAT);
                            output.accept(ModItems.GHILLIE_HOOD);
                            output.accept(ModItems.GHILLIE_SUIT);
                            output.accept(ModItems.GHILLIE_LEGGINGS);
                            output.accept(ModItems.GHILLIE_BOOTS);
                            }).build());
    }

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }


}
