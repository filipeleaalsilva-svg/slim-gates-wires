package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.util.EnumFacing;
import org.junit.Test;
import static org.junit.Assert.*;
import static io.github.filipeleaalsilva_svg.slimgates.GateLogic.*;

public class ComparatorTest {
    private static State sample(int shape, State old, int inputs, long now) {
        return COMPARATOR.sample(shape, old, inputs, now, () -> 0);
    }

    private static State fire(int shape, State old) {
        return COMPARATOR.fire(shape, old, old.deadline(), 0, () -> 0, () -> false);
    }

    @Test public void bothModesAllAnalogCombinations() {
        for (int mode=0; mode<2; mode++) for (int a=0; a<16; a++)
            for (int l=0; l<16; l++) for (int r=0; r<16; r++) {
                int expected = mode == 0 ? (a>=l && a>=r ? a : 0) : Math.max(0,Math.min(a-l,a-r));
                int packed = l<<4 | a<<8 | r<<12;
                State pending = COMPARATOR.initialize(mode, packed, 120, 0, () -> 0);
                assertEquals(expected == 0 ? -1 : 122, pending.deadline());
                assertEquals(packed,pending.memory());
                assertEquals((l>0?2:0)|(a>0?4:0)|(r>0?8:0)|(expected>0?1:0), pending.bits());
                State result = fire(mode,pending);
                assertEquals(packed|expected,result.memory());
                assertEquals(expected>0?1:0,result.bits()>>4);
                assertEquals(-1,result.deadline());
            }
    }

    @Test public void deadlineUsesLatestInputsAndSurvivesUnsignedShortRoundTrip() {
        State first = sample(0,new State(0,-1),0x8100,10);
        assertEquals(-1,first.deadline());
        var pending = sample(0,first,0x8c00,11);
        var last = sample(0,pending,0xfe0,12);
        var part = FacePart.gate(26,2).withState(last);
        assertEquals(13,part.deadline());
        var saved = part.save();
        assertTrue(saved.hasKey("State2",2));
        assertEquals(part,FacePart.load(saved));
        assertEquals(15,fire(0,last).memory()&15);
        var full = FacePart.gate(26,3).withState(fire(0,sample(0,first,0xfff0,14)));
        assertEquals(65535,full.memory());
        assertEquals(full,FacePart.load(full.save()));
    }

    @Test public void switchingModeAloneKeepsPredictionBitUntilInputsChange() {
        State high = fire(0,sample(0,new State(0,-1),0x550,1));
        var changed = sample(1,high,0x550,4);
        assertEquals(6,changed.deadline());
        assertEquals(1,changed.bits()&1);
        var off = fire(1,changed);
        assertEquals(0,off.memory()&15);
        assertEquals(1,off.bits()&1);
        assertEquals(0,sample(1,off,0x560,8).bits()&1);
    }

    @Test public void modeAndPortsRotateOnEveryFace() {
        for (EnumFacing face : EnumFacing.values()) for (int r=0;r<4;r++) {
            var part = FacePart.gate(26,r);
            assertEquals(1,part.configure(true).shape());
            assertEquals(part,part.configure(true).configure(true));
            for (int i=0;i<4;i++) {
                int d=FaceRules.tangent(face.getIndex(),FaceRules.absolute(i,r));
                assertTrue(part.configure(true).acceptsPort(face.getIndex(),d));
                assertEquals(1<<i,port(face.getIndex(),r,d));
            }
        }
    }

    @Test public void analogPowerIsDirectionalAndScaledForTheWire() {
        for (EnumFacing face : EnumFacing.values()) for (int r=0;r<4;r++) for (int n=0;n<=15;n++) {
            var part = FacePart.gate(26,r).withState(fire(0,sample(0,new State(0,-1),n<<8,0)));
            var snapshot = new FaceSnapshot(java.util.List.of(new FaceSnapshot.Slot(face,part,0,0)));
            int front = FaceRules.tangent(face.getIndex(),FaceRules.absolute(0,r));
            for (EnumFacing d : EnumFacing.values()) {
                int expected = front == d.getIndex() ? n : 0;
                assertEquals(expected*17,snapshot.power(d));
                assertEquals(expected*17,WireSignal.vanilla(part.gateOutput(face.getIndex(),d.getIndex())));
            }
        }
        for (int s=0;s<256;s++) assertEquals((s+16)/17, WireSignal.level(s));
    }
}
