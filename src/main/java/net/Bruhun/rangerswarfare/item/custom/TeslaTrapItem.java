package net.Bruhun.rangerswarfare.item.custom;

import net.Bruhun.rangerswarfare.entity.ModEntities;
import net.Bruhun.rangerswarfare.entity.custom.TeslaTrapEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public class TeslaTrapItem extends Item {

    public TeslaTrapItem(Properties props) {super(props);}

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!TrapPlacement.canPlace(context)) {
            return InteractionResult.FAIL;
        }
        if (!context.getLevel().isClientSide()) {
            TeslaTrapEntity teslaTrap = new TeslaTrapEntity(ModEntities.TESLA_TRAP.get(), context.getLevel());

            BlockPos placePos = TrapPlacement.getPlacePos(context);

            teslaTrap.setPos(placePos.getX() + 0.5D, placePos.getY(), placePos.getZ() + 0.5D);

            Player player = context.getPlayer();
            if (player != null) {
                teslaTrap.setOwner(player.getUUID());
            }

            context.getLevel().addFreshEntity(teslaTrap);

            if (player == null || !player.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }

            context.getLevel().playSound(teslaTrap, context.getClickedPos(),
                    SoundEvents.METAL_PLACE, SoundSource.PLAYERS, 0.5F, 1.0F);

        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }
}
