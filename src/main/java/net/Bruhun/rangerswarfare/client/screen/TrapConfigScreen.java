package net.Bruhun.rangerswarfare.client.screen;

import net.Bruhun.rangerswarfare.entity.custom.AbstractTrapEntity;
import net.Bruhun.rangerswarfare.entity.custom.CatapultEntity;
import net.Bruhun.rangerswarfare.entity.custom.TrapSetting;
import net.Bruhun.rangerswarfare.entity.custom.TrapTargetMode;
import net.Bruhun.rangerswarfare.menu.TrapConfigMenu;
import net.Bruhun.rangerswarfare.network.TrapSettingPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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
            y += 24;
        }
        // Shift+RightClicking on a catapult changes its direction, so it gets a remove button here. The server
        // checks ownership, distance and that the catapult still exists (TrapConfigMenu).
        if (this.getTrap() instanceof CatapultEntity) {
            this.addRenderableWidget(Button.builder(
                            Component.translatable("gui.rangerswarfare.trap_config.remove"),
                            button -> this.minecraft.gameMode.handleInventoryButtonClick(
                                    this.menu.containerId, TrapConfigMenu.BUTTON_REMOVE))
                    .bounds(this.leftPos + 10, y + 4, this.imageWidth - 20, 20)
                    .build());
        }
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        // Fix: AbstractContainerScreen.mouseDragged never forwards to the focused widget,
        // so sliders inside container screens can't be dragged (only clicked).
        GuiEventListener focused = this.getFocused();
        if (button == 0 && focused != null && this.isDragging()) {
            focused.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Replaces the default "Trap Configuration" + "Inventory" labels with a
        // single centered white header.
        AbstractTrapEntity trap = this.getTrap();
        Component header = trap == null
                ? this.title
                : Component.translatable("gui.rangerswarfare.trap_config.named", trap.getTrapItem().getHoverName());
        guiGraphics.drawString(this.font, header,
                (this.imageWidth - this.font.width(header)) / 2, 8, 0xFFFFFF, false);
    }

    private AbstractTrapEntity getTrap() {
        Entity entity = this.minecraft != null && this.minecraft.level != null
                ? this.minecraft.level.getEntity(this.menu.getEntityId())
                : null;
        return entity instanceof AbstractTrapEntity trap ? trap : null;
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
            double actual = this.value * (this.spec.max() - this.spec.min()) + this.spec.min();
            // Same rounding as the server, so the label always shows the value that is saved.
            return this.spec.snap(actual);
        }

        private static Component label(TrapSetting spec, int rawValue) {
            double actual = rawValue / 10.0;
            MutableComponent settingName = Component.translatable("setting.rangerswarfare." + spec.key());
            if (spec.key().equals(TrapTargetMode.SETTING_KEY)) {
                return settingName.append(": ").append(TrapTargetMode.fromValue(actual).getDisplayName());
            }
            String valueText = spec.step() >= 1.0
                    ? String.format("%.0f", actual)
                    : String.format("%.1f", actual);
            return settingName.append(": " + valueText);
        }
    }
}
