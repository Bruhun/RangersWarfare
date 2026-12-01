// Cone hat is not being released yet. See ModItems for how to bring it back.
//package net.Bruhun.rangerswarfare.item.custom;
//
//import net.minecraft.core.Holder;
//import net.minecraft.sounds.SoundEvent;
//import net.minecraft.sounds.SoundEvents;
//import net.minecraft.world.InteractionHand;
//import net.minecraft.world.InteractionResultHolder;
//import net.minecraft.world.entity.EquipmentSlot;
//import net.minecraft.world.entity.player.Player;
//import net.minecraft.world.item.Equipable;
//import net.minecraft.world.item.Item;
//import net.minecraft.world.item.ItemStack;
//import net.minecraft.world.item.Items;
//import net.minecraft.world.level.Level;
//
///**
// * Wearable cone hat with iron helmet stats. Implements Equipable instead of extending
// * ArmorItem so vanilla CustomHeadLayer renders its custom item model on the head
// * (ArmorItems in the head slot are skipped there and use the flat armor-layer texture).
// */
//public class ConeHatItem extends Item implements Equipable {
//    public ConeHatItem(Properties properties) {
//        super(properties);
//    }
//
//    @Override
//    public EquipmentSlot getEquipmentSlot() {
//        return EquipmentSlot.HEAD;
//    }
//
//    @Override
//    public Holder<SoundEvent> getEquipSound() {
//        return SoundEvents.ARMOR_EQUIP_IRON;
//    }
//
//    @Override
//    public int getEnchantmentValue() {
//        return 9; // same as iron helmet
//    }
//
//    @Override
//    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
//        return repairCandidate.is(Items.IRON_INGOT);
//    }
//
//    @Override
//    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
//        return this.swapWithEquipmentSlot(this, level, player, hand);
//    }
//}
