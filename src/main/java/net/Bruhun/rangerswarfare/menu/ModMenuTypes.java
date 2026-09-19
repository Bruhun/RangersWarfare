package net.Bruhun.rangerswarfare.menu;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenuTypes {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, RangersWarfare.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<TrapConfigMenu>> TRAP_CONFIG =
            MENUS.register("trap_config", () -> new MenuType<>(TrapConfigMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
