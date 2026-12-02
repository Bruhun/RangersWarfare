package net.Bruhun.rangerswarfare.entity.custom;

import net.Bruhun.rangerswarfare.item.ModItems;
import net.Bruhun.rangerswarfare.menu.TrapConfigMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.UUID;

public abstract class AbstractTrapEntity extends Entity {

    private static final String TAG_OWNER = "OwnerUUID";
    private static final String TAG_USES = "UsesRemaining";
    private static final String TAG_SETTINGS = "Settings";

    private UUID ownerUUID;
    private int usesRemaining;
    private final double[] settings;

    protected AbstractTrapEntity(EntityType<? extends AbstractTrapEntity> entityType, Level level) {
        super(entityType, level);
        List<TrapSetting> specs = getSettings();
        this.settings = new double[specs.size()];
        for (int i = 0; i < specs.size(); i++) {
            this.settings[i] = specs.get(i).snap(getDefaultSetting(i));
        }
        this.usesRemaining = getDefaultMaxUses();
    }

    public abstract List<TrapSetting> getSettings();

    protected abstract double getDefaultSetting(int index);

    protected abstract int getDefaultMaxUses();

    protected abstract int getMaxUsesIndex();

    public abstract ItemStack getTrapItem();

    public void setOwner(UUID ownerUUID) {
        this.ownerUUID = ownerUUID;
    }

    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    public boolean isOwner(Player player) {
        return this.ownerUUID == null || this.ownerUUID.equals(player.getUUID());
    }

    public double getSettingValue(int index) {
        return this.settings[index];
    }

    protected int getUsesRemaining() {
        return this.usesRemaining;
    }

    public void setSettingValue(int index, double value) {
        if (index < 0 || index >= this.settings.length) {
            return;
        }
        this.settings[index] = getSettings().get(index).snap(value);
        if (index == getMaxUsesIndex()) {
            int maxUses = (int) this.settings[index];
            this.usesRemaining = maxUses <= 0 ? -1 : maxUses;
        }
    }

    public int getRawSetting(int index) {
        if (index < 0 || index >= this.settings.length) {
            return 0;
        }
        return (int) Math.round(this.settings[index] * 10.0);
    }

    public boolean consumeUse() {
        if (this.usesRemaining > 0) {
            this.usesRemaining--;
            if (this.usesRemaining <= 0) {
                this.exhaust();
                return false;
            }
        }
        return true;
    }

    protected void exhaust() {
        Level level = this.level();
        BlockPos pos = this.blockPosition();
        // Worn-out traps fall apart: 50% chance to salvage one iron ingot. No block is
        // placed, so nothing standing in the trap's space can ever be overwritten.
        if (!level.isClientSide() && this.random.nextBoolean()) {
            this.spawnAtLocation(new ItemStack(Items.IRON_INGOT));
        }
        level.playSound(null, pos, SoundEvents.METAL_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        this.discard();
    }

    protected List<LivingEntity> findTargets(AABB area) {
        return this.level().getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity.isAlive()
                        && (entity instanceof Mob || entity instanceof Player));

    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(ModItems.TRAP_TOOLS.get())) {
            if (this.level().isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            if (!this.isOwner(player)) {
                return InteractionResult.SUCCESS;
            }
            if (player.isShiftKeyDown()) {
                this.onToolShiftInteract(player);
            } else {
                player.openMenu(new SimpleMenuProvider(
                        (containerId, inventory, p) -> new TrapConfigMenu(containerId, this),
                        Component.translatable("gui.rangerswarfare.trap_config")));
            }
            return InteractionResult.SUCCESS;
        }
        if (player.isShiftKeyDown()) {
            if (this.level().isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            if (this.isOwner(player)) {
                this.pickup(player);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    protected void pickup(Player player) {
        ItemStack trapStack = this.getTrapItem();
        if (!player.getInventory().add(trapStack)) {
            this.spawnAtLocation(trapStack);
        }
        this.level().playSound(null, this.blockPosition(), SoundEvents.ITEM_FRAME_REMOVE_ITEM,
                SoundSource.BLOCKS, 1.0F, 1.0F);
        this.discard();
    }

    protected void onToolShiftInteract(Player player) {
        this.pickup(player);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        if (compound.hasUUID(TAG_OWNER)) {
            this.ownerUUID = compound.getUUID(TAG_OWNER);
        }
        if (compound.contains(TAG_USES)) {
            this.usesRemaining = compound.getInt(TAG_USES);
        }
        if (compound.contains(TAG_SETTINGS, ListTag.TAG_LIST)) {
            ListTag list = compound.getList(TAG_SETTINGS, ListTag.TAG_DOUBLE);
            List<TrapSetting> specs = getSettings();
            for (int i = 0; i < Math.min(list.size(), this.settings.length); i++) {
                // Traps saved by older builds may hold values off the step or over the max.
                this.settings[i] = specs.get(i).snap(list.getDouble(i));
            }
            // Keep the saved uses within the (possibly lowered) limit without refilling them.
            int maxUses = (int) this.settings[getMaxUsesIndex()];
            if (maxUses <= 0) {
                this.usesRemaining = -1;
            } else if (this.usesRemaining < 0 || this.usesRemaining > maxUses) {
                this.usesRemaining = maxUses;
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        if (this.ownerUUID != null) {
            compound.putUUID(TAG_OWNER, this.ownerUUID);
        }
        compound.putInt(TAG_USES, this.usesRemaining);
        ListTag list = new ListTag();
        for (double setting : this.settings) {
            list.add(DoubleTag.valueOf(setting));
        }
        compound.put(TAG_SETTINGS, list);
    }

    /** Called by TrapConfigMenu's remove button (server side only). Same as sneak + right-click. */
    public void pickUpFromMenu(Player player) {
        this.pickup(player);
    }
}
