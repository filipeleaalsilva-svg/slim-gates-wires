package io.github.filipeleaalsilva_svg.slimgates;

import org.junit.Test;
import static io.github.filipeleaalsilva_svg.slimgates.GateLogic.*;
import static org.junit.Assert.*;

public class TimedGateTest {
    private static State tick(GateLogic gate, int shape, State s) {
        return gate.expire(shape, s, s.deadline(), () -> { throw new AssertionError("unexpected draw"); });
    }

    @Test public void sparseIdsAndPortsAcross24Orientations() {
        for (int id : new int[]{5,6,7,8,14,15,16,20,-1}) assertFalse(valid(id));
        for (var gate : new GateLogic[]{PULSE,REPEATER,RS_LATCH,TOGGLE_LATCH}) {
            assertSame(gate, byId(gate.id));
            for (int shape = 0; shape < gate.shapes(); shape++) {
                assertEquals((shape+1)%gate.shapes(), gate.cycle(shape));
                for (int face = 0; face < 6; face++) for (int r = 0; r < 4; r++) {
                    boolean latch = gate == RS_LATCH || gate == TOGGLE_LATCH;
                    for (int i = 0; i < 4; i++) {
                        int bit = port(face,r,FaceRules.tangent(face,(i+r+2)%4));
                        assertEquals(latch ? i%2 == 1 : i == 2, (gate.inputs(shape)&bit)!=0);
                        assertEquals(latch ? i%2 == 0 || gate == RS_LATCH && shape<2 : i == 0,
                                (gate.outputs(shape)&bit)!=0);
                    }
                }
            }
        }
    }

    @Test public void pulseShortEdgeAndRetriggerNeverExtend() {
        State pulse = PULSE.change(0,new State(0,-1),4,10);
        assertEquals(new State(20,12),pulse);
        State low = PULSE.change(0,pulse,0,11);
        assertEquals(new State(16,12),low);
        assertEquals(pulse,PULSE.change(0,low,4,11));
        assertEquals(new State(0,-1),tick(PULSE,0,low));
        assertEquals(new State(4,-1),PULSE.change(0,tick(PULSE,0,pulse),4,12));
    }

    @Test public void repeaterFreezesSampleAndReadsAgainAtAllNineDelays() {
        int i = 0;
        for (int d : new int[]{2,4,6,8,16,32,64,128,256}) {
            State pending = REPEATER.change(i,new State(0,-1),4,20);
            assertEquals(new State(4,20+d),pending);
            assertEquals(pending,REPEATER.change(i,pending,0,21));
            State up = tick(REPEATER,i,pending);
            assertEquals(20,up.bits());
            State fall = REPEATER.change(i,up,0,20+d);
            assertEquals(new State(16,20+2*d),fall);
            assertEquals(0,tick(REPEATER,i,fall).bits());
            i++;
        }
    }

    @Test public void rsSetupConflictReleaseAndFixedDraws() {
        State setup = RS_LATCH.setup(0,0);
        assertEquals(new State(48,0,2),setup);
        assertEquals(96,tick(RS_LATCH,0,setup).bits());
        for (int h=0;h<4;h++) {
            State start = tick(RS_LATCH,h,setup);
            State conflict = RS_LATCH.change(h,start,10,5);
            assertEquals(new State(10,7,10),conflict);
            assertEquals(new State(10,9,10),tick(RS_LATCH,h,conflict));
            for (int choice : new int[]{2,8}) {
                int out = (choice==2 ? new int[]{6,3,4,1} : new int[]{9,12,1,4})[h];
                State released = tick(RS_LATCH,h,RS_LATCH.change(h,conflict,choice,6));
                assertEquals(new State(out*16+choice,-1,choice),released);
                State bothLow = RS_LATCH.change(h,conflict,0,6);
                boolean draw = (choice==2) == (h%2==0);
                assertEquals(new State(out*16,-1,choice),RS_LATCH.expire(h,bothLow,7,()->draw));
                assertEquals(new State(out*16,-1,choice),RS_LATCH.change(h,released,0,8));
            }
        }
    }

    @Test public void rsCycleDropsHighNibbleAndKeepsFirstDeadline() {
        assertEquals(new State(8,12,8),new State(0x62,-1,2).mirrorLatch(10));
        assertEquals(new State(2,12,2),new State(0x98,12,8).mirrorLatch(11));
        State fall = RS_LATCH.change(0,new State(0x62,-1,2),8,5);
        assertEquals(new State(8,7,8),fall);
        assertEquals(new State(0x98,-1,8),tick(RS_LATCH,0,fall));
    }

    @Test public void toggleSingleDoubleAndManualWhilePending() {
        State start = tick(TOGGLE_LATCH,0,TOGGLE_LATCH.setup(0,0));
        assertEquals(new State(16,-1),start);
        for (int old : new int[]{0,2,8,10}) for(int input : new int[]{0,2,8,10}) {
            boolean one = Integer.bitCount(input & ~old)==1;
            State s = TOGGLE_LATCH.change(0,new State(16|old,-1),input,0);
            assertEquals(new State(16|input,one?2:-1,one?1:0),s);
            if (one) assertEquals(64|input,tick(TOGGLE_LATCH,0,s).bits());
        }
        assertEquals(new State(16,2),start.toggle(0).toggle(1));
        assertEquals(new State(64,-1,1),tick(TOGGLE_LATCH,0,start.toggle(0)));
    }
}
