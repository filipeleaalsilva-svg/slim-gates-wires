package io.github.filipeleaalsilva_svg.slimgates;

import org.junit.Test;
import static org.junit.Assert.*;
import static io.github.filipeleaalsilva_svg.slimgates.GateLogic.*;

public class GateLogicTest {
    @Test public void allTablesAcrossShapesFacesAndRotations() {
        int[] shapes = {0, 1, 2, 4, 5, 6, 3};
        int[] masks = {14, 12, 10, 6, 4, 2, 8};
        int[] inv = {11, 9, 10, 3, 1, 2, 8};
        for (int i = 0; i < 7; i++) {
            int shape = shapes[i];
            assertEquals(shapes[(i + 1) % 7], nextShape(shape));
            for (GateLogic gate : java.util.EnumSet.range(OR, NAND)) {
                assertEquals(gate == NOT ? 4 : masks[i], gate.inputs(shape));
                assertEquals(gate == NOT ? inv[i] : 1, gate.outputs(shape));
                for (int face = 0; face < 6; face++) for (int rot = 0; rot < 4; rot++) {
                    assertEquals(0, port(face, rot, face));
                    assertEquals(0, port(face, rot, face ^ 1));
                    for (int sample = 0; sample < 16; sample++) {
                        int local = 0;
                        for (int bit = 0; bit < 4; bit++) {
                            int d = FaceRules.tangent(face, (rot + bit + 2) % 4);
                            assertEquals(1 << bit, port(face, rot, d));
                            if ((sample & 1 << bit) != 0) local |= port(face, rot, d);
                        }
                        int ones = Integer.bitCount(sample & masks[i]);
                        boolean all = ones == Integer.bitCount(masks[i]);
                        int[] expected = {ones > 0 ? 1 : 0, ones == 0 ? 1 : 0,
                                (sample & 4) == 0 ? inv[i] : 0, all ? 1 : 0, all ? 0 : 1};
                        assertEquals(expected[gate.ordinal()], gate.expire(shape, local).bits() >>> 4);
                    }
                }
            }
        }
    }

    @Test public void initialDueTickUsesEmptyLowNibble() {
        State setup = OR.setup(0, 4);
        assertEquals(new State(16, 0), setup);
        State expired = OR.expire(0, setup.bits());
        assertEquals(new State(0, -1), expired);
        assertEquals(new State(4, 12), OR.change(0, expired, 4, 10));
    }

    @Test public void twoTicksUseLatestSampleWithoutPostponing() {
        State pending = OR.change(0, new State(0, -1), 4, 20);
        assertEquals(new State(4, 22), pending);
        State removed = OR.change(0, pending, 0, 21);
        assertEquals(new State(0, 22), removed);
        assertEquals(new State(0, -1), OR.expire(0, removed.bits()));
        State high = OR.expire(0, pending.bits());
        assertEquals(new State(20, -1), high);
        assertEquals(new State(16, 24), OR.change(0, high, 0, 22));
    }

    @Test public void feedbackIsVisibleButNeverAnOperand() {
        for (GateLogic gate : new GateLogic[]{NOR, NOT}) {
            int mask = gate.outputs(0);
            State current = gate.change(0, new State(mask << 4, -1), mask, 20);
            assertEquals(new State(mask * 17, -1), current);
            assertEquals(current, gate.expire(0, current.bits()));
        }
    }

    @Test public void notComparesWithEntirePreviousOutputAfterReconfiguration() {
        assertEquals(new State(0xB9, 7), NOT.change(1, new State(0xBB, -1), 11, 5));
        assertEquals(new State(0x99, -1), NOT.expire(1, 0xB9));
    }
}
