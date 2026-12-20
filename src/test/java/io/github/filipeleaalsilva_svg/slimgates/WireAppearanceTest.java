package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.util.EnumFacing;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class WireAppearanceTest {
    @Test public void allShapeKeysAreDistinctAndInternalWins() {
        for (int shape = 0; shape < 256; shape++) {
            int map = 0xF000;
            for (int r = 0; r < 4; r++) {
                int kind = shape >> (2 * r) & 3;
                map |= switch (kind) {
                    case 1 -> (Connections.CORNER | Connections.DRAW_CORNER) << r;
                    case 2 -> Connections.STRAIGHT << r;
                    case 3 -> (Connections.INTERNAL | Connections.STRAIGHT) << r;
                    default -> 0;
                };
            }
            assertEquals(shape, WireAppearance.shape(map));
        }
        assertEquals(WireAppearance.STRAIGHT, WireAppearance.shape(Connections.CORNER));
    }

    @Test public void redChannelFollowsUnsignedSignal() {
        assertEquals(0x3C0000, WireAppearance.color(0));
        assertEquals(0x3C0000, WireAppearance.color(1));
        assertEquals(0x3D0000, WireAppearance.color(2));
        assertEquals(0xBB0000, WireAppearance.color(255));
    }

    @Test public void snapshotDoesNotExposeMutableSlots() {
        var slots = new ArrayList<FaceSnapshot.Slot>();
        slots.add(new FaceSnapshot.Slot(EnumFacing.UP, FacePart.create(FacePart.RED_ALLOY), 0, 255));
        FaceSnapshot snapshot = new FaceSnapshot(slots);
        slots.clear();
        assertEquals(255, snapshot.signal(1));
        assertEquals(0, snapshot.signal(0));
        assertThrows(UnsupportedOperationException.class, snapshot.slots()::clear);
    }
}
