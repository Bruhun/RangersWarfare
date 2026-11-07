package net.Bruhun.rangerswarfare.block;

import net.Bruhun.rangerswarfare.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

public class BrokenTrapBlock extends Block {

    public static final EnumProperty<TrapType> TRAP_TYPE = EnumProperty.create("trap_type", TrapType.class);

    public enum TrapType implements StringRepresentable {
        FLAME("flame"),
        CATAPULT("catapult"),
        BEAR("bear");

        private final String name;

        TrapType(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public BrokenTrapBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(TRAP_TYPE, TrapType.FLAME));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TRAP_TYPE);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hitResult) {
        ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (!held.is(ModItems.TRAP_TOOLS.get())) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            TrapType type = state.getValue(TRAP_TYPE);
            ItemStack trapStack = switch (type) {
                case FLAME -> new ItemStack(ModItems.FLAME_TRAP.get());
                case CATAPULT -> new ItemStack(ModItems.CATAPULT.get());
                case BEAR -> new ItemStack(ModItems.BEAR_TRAP.get());
            };
            Block.popResource(level, pos, trapStack);
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.METAL_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
