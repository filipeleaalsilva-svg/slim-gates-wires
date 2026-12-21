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
}
