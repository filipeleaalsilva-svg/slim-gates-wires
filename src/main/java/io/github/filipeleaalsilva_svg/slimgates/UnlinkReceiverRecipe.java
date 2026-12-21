package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistryEntry;

final class UnlinkReceiverRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
    private ItemStack receiver(InventoryCrafting grid) {
        ItemStack found = ItemStack.EMPTY;
        for (int i = 0; i < grid.getSizeInventory(); i++) {
            ItemStack stack = grid.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            if (!found.isEmpty() || stack.getItem() != SlimGates.GATE
                    || stack.getMetadata() != GateLogic.RECEIVER.id
                    || WirelessLink.readFrequency(stack) < 0) return ItemStack.EMPTY;
            found = stack;
        }
        return found;
    }

    @Override public boolean matches(InventoryCrafting grid, World world) {
        return !receiver(grid).isEmpty();
    }

    @Override public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack input = receiver(grid);
        if (input.isEmpty()) return ItemStack.EMPTY;
        ItemStack result = input.copy();
        result.setCount(1);
        WirelessLink.clearFrequency(result);
        if (result.getTagCompound().isEmpty()) result.setTagCompound(null);
        return result;
    }

    @Override public boolean canFit(int width, int height) { return width >= 1 && height >= 1; }
    @Override public boolean isDynamic() { return true; }
    @Override public ItemStack getRecipeOutput() { return ItemStack.EMPTY; }
}
