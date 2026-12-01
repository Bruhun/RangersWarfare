package net.Bruhun.rangerswarfare.item.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.UseOnContext;

/** Placement rules shared by all trap items. */
final class TrapPlacement {

    private TrapPlacement() {
    }

    /** The space next to the clicked face, where the trap goes. */
    static BlockPos getPlacePos(UseOnContext context) {
        return context.getClickedPos().relative(context.getClickedFace());
    }

    /**
     * Traps can't be placed inside blocks. Air and blocks Minecraft lets you build over,
     * such as short grass and water, are fine.
     */
    static boolean canPlace(UseOnContext context) {
        return context.getLevel().getBlockState(getPlacePos(context)).canBeReplaced();
    }
}
