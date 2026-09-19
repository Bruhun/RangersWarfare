package net.Bruhun.rangerswarfare.client.screen;

import net.Bruhun.rangerswarfare.entity.custom.AbstractTrapEntity;
import net.Bruhun.rangerswarfare.entity.custom.TrapSetting;
import net.Bruhun.rangerswarfare.menu.TrapConfigMenu;
import net.Bruhun.rangerswarfare.network.TrapSettingPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

public class TrapConfigScreen extends AbstractContainerScreen<TrapConfigMenu> {

    private boolean slidersBuilt;

    public TrapConfigScreen(TrapConfigMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (!this.slidersBuilt && this.menu.isDataReady()) {
            this.slidersBuilt = true;
            this.rebuildWidgets();
        }
    }

    @Override
    protected void init() {
        super.init();
        List<TrapSetting> settings = this.resolveSettings();
        int y = this.topPos + 24;
        for (int i = 0; i < settings.size(); i++) {
            TrapSetting spec = settings.get(i);
            this.addRenderableWidget(new TrapSettingSlider(
                    this.leftPos + 10, y, this.imageWidth - 20, 20,
                    this.menu.getEntityId(), i, spec, this.menu.getSettingRaw(i)));
            y += 26;
        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
    }

    private List<TrapSetting> resolveSettings() {
        Entity entity = this.minecraft != null && this.minecraft.level != null
                ? this.minecraft.level.getEntity(this.menu.getEntityId())
                : null;
        return entity instanceof AbstractTrapEntity trap ? trap.getSettings() : List.of();
    }

    private static class TrapSettingSlider extends AbstractSliderButton {

        private final int entityId;
        private final int index;
        private final TrapSetting spec;

        private TrapSettingSlider(int x, int y, int width, int height, int entityId, int index, TrapSetting spec,
                int rawValue) {
            super(x, y, width, height, label(spec, rawValue),
                    Math.clamp((rawValue / 10.0 - spec.min()) / (spec.max() - spec.min()), 0.0, 1.0));
            this.entityId = entityId;
            this.index = index;
            this.spec = spec;
        }

        @Override
        protected void updateMessage() {
            this.setMessage(label(this.spec, (int) Math.round(this.actualValue() * 10.0)));
        }

        @Override
        protected void applyValue() {
            int raw = (int) Math.round(this.actualValue() * 10.0);
            PacketDistributor.sendToServer(new TrapSettingPayload(this.entityId, this.index, raw));
        }

        private double actualValue() {
            return this.value * (this.spec.max() - this.spec.min()) + this.spec.min();
        }

        private static Component label(TrapSetting spec, int rawValue) {
            double actual = rawValue / 10.0;
            String valueText = spec.step() >= 1.0
                    ? String.format("%.0f", actual)
                    : String.format("%.1f", actual);
            return Component.literal(
                    Component.translatable("setting.rangerswarfare." + spec.key()).getString() + ": " + valueText);
        }
    }
}
