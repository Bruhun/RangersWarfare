package net.Bruhun.rangerswarfare.menu;

import net.Bruhun.rangerswarfare.entity.custom.AbstractTrapEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;

public class TrapConfigMenu extends AbstractContainerMenu {

    public static final int MAX_SETTINGS = 6;
    public static final int DATA_ENTITY_ID = 0;
    public static final int BUTTON_REMOVE = 0;

    private final AbstractTrapEntity trap;
    private final int[] clientValues = new int[1 + MAX_SETTINGS];

    public TrapConfigMenu(int containerId, AbstractTrapEntity trap) {
        super(ModMenuTypes.TRAP_CONFIG.get(), containerId);
        this.trap = trap;
        this.addDataSlots();
    }

    public TrapConfigMenu(int containerId, Inventory playerInventory) {
        super(ModMenuTypes.TRAP_CONFIG.get(), containerId);
        this.trap = null;
        this.addDataSlots();
    }

    private void addDataSlots() {
        this.addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return TrapConfigMenu.this.trap != null
                        ? TrapConfigMenu.this.trap.getId() + 1
                        : TrapConfigMenu.this.clientValues[DATA_ENTITY_ID];
            }

            @Override
            public void set(int value) {
                TrapConfigMenu.this.clientValues[DATA_ENTITY_ID] = value;
            }
        });
        for (int i = 0; i < MAX_SETTINGS; i++) {
            final int index = i;
            this.addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return TrapConfigMenu.this.trap != null
                            ? TrapConfigMenu.this.trap.getRawSetting(index)
                            : TrapConfigMenu.this.clientValues[1 + index];
                }

                @Override
                public void set(int value) {
                    TrapConfigMenu.this.clientValues[1 + index] = value;
                }
            });
        }
    }

    public int getEntityId() {
        return this.trap != null ? this.trap.getId() : this.clientValues[DATA_ENTITY_ID] - 1;
    }

    public boolean isDataReady() {
        return this.trap != null || this.clientValues[DATA_ENTITY_ID] != 0;
    }

    public int getSettingRaw(int index) {
        if (index < 0 || index >= MAX_SETTINGS) {
            return 0;
        }
        return this.clientValues[1 + index];
    }

    public void updateSetting(int index, int rawValue) {
        if (this.trap == null || index < 0 || index >= this.trap.getSettings().size()) {
            return;
        }
        this.trap.setSettingValue(index, rawValue / 10.0);
    }

    @Override
    public boolean stillValid(Player player) {
        if (this.trap == null) {
            return true;
        }
        return this.trap.isAlive() && this.trap.distanceToSqr(player) <= 64.0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id != BUTTON_REMOVE || this.trap == null || !this.trap.isOwner(player)) {
            return false;
        }
        this.trap.pickUpFromMenu(player);
        player.closeContainer();
        return true;
    }
}
