package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Bootstrap;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnlinkReceiverRecipeTest {
    @BeforeClass public static void init() { Bootstrap.register(); }
    private final UnlinkReceiverRecipe recipe = new UnlinkReceiverRecipe();

    private InventoryCrafting grid(int size) {
        return new InventoryCrafting(new Container() {
            @Override public boolean canInteractWith(EntityPlayer player) { return true; }
        }, size, size);
    }

    @Test public void anySlotUnlinksOneWithoutModifyingInput() {
        for (int size = 1; size <= 3; size++) {
            InventoryCrafting grid = grid(size);
            assertTrue(recipe.canFit(size, size));
            for (int slot = 0; slot < size * size; slot++) {
                ItemStack input = new ItemStack(SlimGates.GATE, 2, GateLogic.RECEIVER.id);
                WirelessLink.writeFrequency(input, 0);
                grid.setInventorySlotContents(slot, input);
                assertTrue(recipe.matches(grid, null));
                ItemStack result = recipe.getCraftingResult(grid);
                assertSame(SlimGates.GATE, result.getItem());
                assertEquals(GateLogic.RECEIVER.id, result.getMetadata());
                assertEquals(1, result.getCount());
                assertFalse(result.hasTagCompound());
                assertEquals(2, input.getCount());
                assertEquals(0, WirelessLink.readFrequency(input));
                grid.clear();
            }
        }
    }

    @Test public void requiresOnlyALinkedReceiverAndKeepsItsName() {
        InventoryCrafting grid = grid(2);
        assertFalse(recipe.matches(grid, null));
        ItemStack input = new ItemStack(SlimGates.GATE, 1, GateLogic.RECEIVER.id);
        grid.setInventorySlotContents(0, input);
        assertFalse(recipe.matches(grid, null));
        WirelessLink.writeFrequency(input, 255);
        input.setStackDisplayName("Base");
        ItemStack result = recipe.getCraftingResult(grid);
        assertEquals("Base", result.getDisplayName());
        assertEquals(-1, WirelessLink.readFrequency(result));
        grid.setInventorySlotContents(1, input.copy());
        assertFalse(recipe.matches(grid, null));
        grid.clear();
        ItemStack tx = new ItemStack(SlimGates.GATE, 1, GateLogic.TRANSMITTER.id);
        WirelessLink.writeFrequency(tx, 255);
        grid.setInventorySlotContents(0, tx);
        assertFalse(recipe.matches(grid, null));
    }
}
