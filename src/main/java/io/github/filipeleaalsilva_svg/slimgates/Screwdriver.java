package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

final class Screwdriver extends Item {
    Screwdriver() {
        setRegistryName(SlimGates.ID, "screwdriver");
        setTranslationKey(SlimGates.ID + ".screwdriver");
        setCreativeTab(CreativeTabs.REDSTONE);
        setMaxStackSize(1);
        setMaxDamage(128);
        setNoRepair();
    }

    @Override
    public boolean doesSneakBypassUse(ItemStack stack, IBlockAccess world, BlockPos pos, EntityPlayer player) {
        return true;
    }
}
