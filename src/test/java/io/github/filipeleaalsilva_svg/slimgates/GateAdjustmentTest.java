package io.github.filipeleaalsilva_svg.slimgates;

import io.netty.buffer.Unpooled;
import net.minecraft.util.math.BlockPos;
import org.junit.Test;
import static org.junit.Assert.*;

public class GateAdjustmentTest {
    private static GateAdjustment press(int face,int id,int row,int delta) {
        return new GateAdjustment(2,BlockPos.ORIGIN,face,id,91,row,delta);
    }

    @Test public void rejectsMissingWrongOrReplacedGateAndInvalidReach() {
        var edit = press(5,17,0,1);
        assertTrue(edit.reachable(2,36));
        assertFalse(edit.reachable(1,1));
        assertFalse(edit.reachable(2,36.01));
        for (int face : new int[]{-1,6,127}) assertFalse(press(face,17,0,1).reachable(2,0));
        assertNull(edit.field(null,91));
        assertNull(edit.field(FacePart.gate(18,0),91));
        assertNull(edit.field(FacePart.gate(17,0),92));
        assertNull(press(0,11,0,1).field(FacePart.gate(11,0),91));
    }

    @Test public void onlyExposedButtonsCanEditAndStepsClamp() {
        var counter = FacePart.gate(19,0);
        assertNull(press(0,19,3,1).field(counter,91));
        assertNull(press(0,19,0,20).field(counter,91));
        assertNull(press(0,17,1,1).field(FacePart.gate(17,0),91));
        for (int row=0;row<3;row++) for (int d : new int[]{-10,-5,-1,1,5,10}) {
            var p = press(0,19,row,d);
            var s = GateLogic.COUNTER.edit(0,counter.logicState(),p.field(counter,91),p.requested(counter),0,0).settings();
            assertEquals(row == 0 ? Math.max(1,10+d) : Math.clamp(1+d,1,10),
                    row == 0 ? s.max() : row == 1 ? s.incr() : s.decr());
        }
    }

    @Test public void periodsSaturateWithoutOverflow() {
        for (int id : new int[]{17,18}) {
            var part = FacePart.gate(id,0);
            var gate = part.gate();
            var large = part.withState(gate.edit(0,part.logicState(),"max",Integer.MAX_VALUE,0,0));
            assertEquals(Integer.MAX_VALUE,press(0,id,0,200).requested(large));
            var p = press(0,id,0,-200);
            assertEquals(id == 17 ? 2 : 4,gate.edit(0,part.logicState(),p.field(part,91),p.requested(part),0,0).settings().max());
            for (int d : new int[]{0,10,-5,201,Short.MIN_VALUE}) assertNull(press(0,id,0,d).field(part,91));
        }
    }

    @Test public void packetRoundTripRejectsExtraOrMissingBytes() {
        var buf = Unpooled.buffer();
        var out = new GateNetwork.Press();
        out.press = press(1,18,0,-200);
        out.toBytes(buf);
        for (int n : new int[]{24,25,26}) {
            var decoded = new GateNetwork.Press();
            decoded.fromBytes(buf.slice(0,n));
            assertEquals(n == 25 ? out.press : null,decoded.press);
        }
    }
}
