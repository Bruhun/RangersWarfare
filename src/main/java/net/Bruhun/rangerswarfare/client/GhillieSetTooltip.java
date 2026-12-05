package net.Bruhun.rangerswarfare.client;

import net.Bruhun.rangerswarfare.Config;
import net.Bruhun.rangerswarfare.item.custom.GhillieSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import java.util.List;

/**
 * Ghillie set-bonus tooltip block, drawn in a smaller font than the item name. Each line
 * starts grey ({@link #INACTIVE_COLOR}) and turns blue ({@link #ACTIVE_COLOR}) once the
 * local player wears enough ghillie pieces for that tier. Piece counts come from
 * {@link Config}, so the numbers shown always match the actual thresholds.
 *
 * <p>Added to ghillie item tooltips in {@code ModClientEvents#onGatherTooltipComponents}.</p>
 */
public record GhillieSetTooltip(List<Component> lines) implements TooltipComponent {
    public static final int INACTIVE_COLOR = 0x565656;
    public static final int ACTIVE_COLOR = 0x5555FF;

    /** Tooltip text scale: 7px instead of the 9px item-name font (2 points smaller). */
    private static final float SCALE = 7.0F / 9.0F;
    private static final int LINE_HEIGHT = 8;

    /** Builds the tooltip for the local player's current worn piece count. */
    public static GhillieSetTooltip forLocalPlayer() {
        Player player = Minecraft.getInstance().player;
        int worn = player != null ? GhillieSet.countWornPieces(player) : 0;
        int stealthPieces = Config.GHILLIE_STEALTH_PIECES.get();
        int fullSetPieces = Config.GHILLIE_FULL_SET_PIECES.get();
        boolean fullSet = worn >= fullSetPieces;
        boolean stealth = fullSet || worn >= stealthPieces;

        return new GhillieSetTooltip(List.of(
                line("<" + stealthPieces + "> You won't alert traps", stealth),
                line("<" + fullSetPieces + "> Your actions are silent"
                        + (Config.GHILLIE_TRAP_IMMUNITY.get() ? " and you won't take damage from traps" : ""), fullSet),
                line(Component.translatable("tooltip.rangerswarfare.ghillie_speed",
                        fullSetPieces, Config.GHILLIE_SPEED_BOOST.get()), fullSet)));
    }

    private static Component line(String text, boolean active) {
        return line(Component.literal(text), active);
    }

    private static Component line(MutableComponent text, boolean active) {
        return text.withColor(active ? ACTIVE_COLOR : INACTIVE_COLOR);
    }

    /** Client-side renderer: draws each line scaled down. */
    public static final class Client implements ClientTooltipComponent {
        private final List<Component> lines;

        public Client(GhillieSetTooltip tooltip) {
            this.lines = tooltip.lines();
        }

        @Override
        public int getHeight() {
            return lines.size() * LINE_HEIGHT + 2;
        }

        @Override
        public int getWidth(Font font) {
            int widest = 0;
            for (Component line : lines) {
                widest = Math.max(widest, font.width(line));
            }
            return (int) Math.ceil(widest * SCALE);
        }

        @Override
        public void renderImage(Font font, int x, int y, GuiGraphics guiGraphics) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(x, y, 0.0F);
            guiGraphics.pose().scale(SCALE, SCALE, 1.0F);
            float lineStep = LINE_HEIGHT / SCALE;
            for (int i = 0; i < lines.size(); i++) {
                guiGraphics.drawString(font, lines.get(i), 0, Math.round(i * lineStep), 0xFFFFFFFF, true);
            }
            guiGraphics.pose().popPose();
        }
    }
}
