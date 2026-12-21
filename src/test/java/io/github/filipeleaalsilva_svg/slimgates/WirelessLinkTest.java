package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import org.junit.Test;
import static org.junit.Assert.*;

public class WirelessLinkTest {
    @Test public void reservesFirstFreeChannelAndChecksOwnership() {
        WirelessLink links = new WirelessLink();
        BlockPos a = new BlockPos(1, 2, 3);
        BlockPos b = new BlockPos(4, 5, 6);
        for (int i = 0; i < 256; i++) assertEquals(i, links.reserve(a.add(i, 0, 0), EnumFacing.DOWN));
        assertTrue(links.full());
        assertEquals(-1, links.reserve(b, EnumFacing.UP));
        links.release(null, 7, b, EnumFacing.UP);
        assertTrue(links.full());
        links.release(null, 7, a.add(7, 0, 0), EnumFacing.DOWN);
        assertEquals(7, links.reserve(b, EnumFacing.UP));
        assertFalse(links.owns(7, a.add(7, 0, 0), EnumFacing.DOWN));
        assertTrue(links.owns(7, b, EnumFacing.UP));
    }

    @Test public void analogLevelsAndReservationsSurviveSave() {
        WirelessLink links = new WirelessLink();
        BlockPos pos = new BlockPos(100, 64, -200);
        int channel = links.reserve(pos, EnumFacing.NORTH);
        for (int level = 0; level <= 15; level++) {
            links.update(null, channel, pos, EnumFacing.NORTH, level);
            assertEquals(level, links.level(channel));
        }
        links.update(null, channel, pos, EnumFacing.SOUTH, 2);
        assertEquals(15, links.level(channel));
        WirelessLink restored = new WirelessLink();
        restored.readFromNBT(links.writeToNBT(new NBTTagCompound()));
        assertTrue(restored.owns(channel, pos, EnumFacing.NORTH));
        assertEquals(15, restored.level(channel));
        restored.release(null, channel, pos, EnumFacing.NORTH);
        assertEquals(0, restored.level(channel));
    }

    @Test public void receiverKeepsChannelAndAnalogOutputAcrossPartSave() {
        for (int channel : new int[]{0, 127, 255}) for (int level = 0; level <= 15; level++) {
            FacePart receiver = FacePart.gate(GateLogic.RECEIVER.id, 0).wireless(channel, level);
            FacePart restored = FacePart.load(receiver.save());
            assertEquals(channel, restored.frequency());
            assertEquals(level, restored.gateOutput(EnumFacing.DOWN.getIndex(),
                    FaceRules.tangent(EnumFacing.DOWN.getIndex(), FaceRules.absolute(0, 0))));
            assertEquals(0, restored.gateOutput(EnumFacing.DOWN.getIndex(), EnumFacing.DOWN.getIndex()));
        }
        assertEquals(-1, FacePart.gate(GateLogic.RECEIVER.id, 0).frequency());
        assertEquals(-1, WirelessLink.validFrequency(256));
        assertEquals(-1, WirelessLink.validFrequency(-1));
    }

    @Test public void firstLinkSurvivesUnloadingButNotChannelReuse() {
        WirelessLink links = new WirelessLink();
        BlockPos pos = new BlockPos(7, 64, 12);
        for (int i = 0; i < 256; i++) links.reserve(pos.add(i,0,0), EnumFacing.DOWN);
        assertFalse(links.visible(0));
        assertFalse(links.visible(255));
        links.linked(0); // Held receiver, no loaded subscriber.
        links.subscribe(null, 255, pos, EnumFacing.UP);
        links.unsubscribe(255, pos, EnumFacing.UP);
        WirelessLink restored = new WirelessLink();
        restored.readFromNBT(links.writeToNBT(new NBTTagCompound()));
        assertTrue(restored.visible(0));
        assertTrue(restored.visible(255));
        assertFalse(restored.visible(1));
        restored.release(null, 0, pos, EnumFacing.DOWN);
        assertEquals(0, restored.reserve(pos, EnumFacing.SOUTH));
        assertFalse(restored.visible(0));
    }

    @Test public void modeAndFrequencyAreIndependent() {
        net.minecraft.init.Bootstrap.register();
        net.minecraft.item.ItemStack tool = new net.minecraft.item.ItemStack(net.minecraft.init.Items.STICK);
        WirelessLink.writeFrequency(tool, 0);
        Screwdriver.toggle(tool);
        assertTrue(Screwdriver.dismantling(tool));
        assertEquals(0, WirelessLink.readFrequency(tool));
        Screwdriver.toggle(tool);
        assertFalse(Screwdriver.dismantling(tool));
        WirelessLink.clearFrequency(tool);
        assertEquals(-1, WirelessLink.readFrequency(tool));
    }

    @Test public void rotatingWirelessGatesMovesOnlyThePortAndKeepsTheLink() {
        for (GateLogic gate : new GateLogic[]{GateLogic.TRANSMITTER, GateLogic.RECEIVER}) {
            int port = gate == GateLogic.TRANSMITTER ? 2 : 0;
            FacePart original = FacePart.gate(gate.id, 0).wireless(255, 9);
            FacePart part = original;
            for (int turn = 1; turn <= 4; turn++) {
                part = part.configure(false);
                assertEquals(turn % 4, part.rotation());
                assertEquals(255, part.frequency());
                assertEquals(9, part.memory());
                for (int face = 0; face < 6; face++) for (int side = 0; side < 4; side++) {
                    int direction = FaceRules.tangent(face, side);
                    boolean connected = side == FaceRules.absolute(port, turn);
                    assertEquals(connected, part.acceptsPort(face, direction));
                    assertEquals(connected && gate == GateLogic.RECEIVER ? 9 : 0, part.gateOutput(face, direction));
                }
            }
            assertEquals(original, part);
        }
    }
}
