package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

public final class Screwdriver extends Item {
    private static final String MODE = "Dismantle";

    public static boolean dismantling(ItemStack stack) {
        return stack.hasTagCompound() && stack.getTagCompound().getBoolean(MODE);
    }

    static void toggle(ItemStack stack) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
        stack.getTagCompound().setBoolean(MODE, !dismantling(stack));
    }

    @Override public int getDamage(ItemStack stack) { return 0; }
    @Override public int getMetadata(ItemStack stack) { return 0; }
    @Override public boolean isDamaged(ItemStack stack) { return false; }

    Screwdriver() {
        setRegistryName(SlimGates.ID, "screwdriver");
        setTranslationKey(SlimGates.ID + ".screwdriver");
        setCreativeTab(CreativeTabs.REDSTONE);
        setMaxStackSize(1);
        setNoRepair();
    }

    @Override
    public net.minecraft.util.ActionResult<ItemStack> onItemRightClick(net.minecraft.world.World world,
            EntityPlayer player, net.minecraft.util.EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!dismantling(stack) && player.isSneaking() && WirelessLink.readFrequency(stack) >= 0
                && FaceBlock.aimedBlock(world, player) == null) {
            if (!world.isRemote) WirelessLink.clearFrequency(stack);
            return new net.minecraft.util.ActionResult<>(net.minecraft.util.EnumActionResult.SUCCESS, stack);
        }
        return super.onItemRightClick(world, player, hand);
    }

    @Override
    public boolean doesSneakBypassUse(ItemStack stack, IBlockAccess world, BlockPos pos, EntityPlayer player) {
        return true;
    }
}
