package io.github.filipeleaalsilva.redlogicslim;

import java.util.*;
import net.minecraft.util.math.BlockPos;
import org.junit.Test;
import static net.minecraft.util.EnumFacing.*;
import static org.junit.Assert.*;
import static io.github.filipeleaalsilva.redlogicslim.GateLogic.*;
import static io.github.filipeleaalsilva.redlogicslim.ClockLogicTest.*;

public class ClockScheduleTest {
    @Test public void pausedTimerRebasesRemainingAndOverdueRunsOnce() {
        FacePart timer=FacePart.gate(17,2).withState(initial(TIMER));
        var tag=timer.save(15);
        assertEquals(15,tag.getLong("Elapsed"));
        var resumed=FacePart.load(tag).resume(1000,0,tag.getLong("Elapsed"));
        assertEquals(1023,resumed.deadline());
        assertEquals(15,elapsed(resumed.logicState(),1000));
        var overdue=timer.resume(2000,10,42);
        assertEquals(2000,overdue.deadline());
        assertEquals(2002,fire(TIMER,overdue.logicState()).deadline());
        var pulse=timer.withState(fire(TIMER,timer.logicState()));
        assertEquals(-1,pulse.save(39).getLong("Elapsed"));
        assertEquals(40,pulse.resume(1500,0,-1).deadline());
    }

    @Test public void timerEditPreservesElapsedAndDoesNotStretchPulse() {
        var timer=initial(TIMER);
        assertEquals(58,TIMER.edit(0,timer,"max",60,12,0).deadline());
        assertEquals(8,TIMER.edit(0,timer,"max",10,12,0).deadline());
        assertEquals(40,TIMER.edit(0,fire(TIMER,timer),"max",60,39,0).deadline());
        assertEquals(-1,TIMER.edit(0,sample(TIMER,timer,4,5),"max",60,12,0).deadline());
    }

    @Test public void sequenceUsesDayBoundariesMirrorAndTimeJump() {
        for (int shape=0;shape<2;shape++) for(int i=0;i<4;i++) {
            State s=sequence(shape,40,700,i*40+7);
            assertEquals(733,s.deadline());
            assertEquals(shape==0 ? 1<<i : new int[]{1,8,4,2}[i],s.bits()>>4);
        }
        State s=sequence(0,40,500,10);
        assertEquals(530,s.deadline());
        assertSame(s,SEQUENCER.sample(0,s,0,501,()->0));
        assertEquals(1,s.bits()>>4);
        State jumped=SEQUENCER.fire(0,s,530,107,()->0,()->false);
        assertEquals(4,jumped.bits()>>4);
        assertEquals(543,jumped.deadline());
        assertEquals(553,SEQUENCER.edit(0,jumped,"max",50,510,107).deadline());
        assertEquals(8,sequence(0,Integer.MAX_VALUE,0,3L*Integer.MAX_VALUE).bits()>>4);
    }

    @Test public void sharedPositionReschedulesWithoutStaleCallbacks() {
        var queue=new PartScheduler();
        var a=new Connections.Node(BlockPos.ORIGIN,DOWN);
        var b=new Connections.Node(BlockPos.ORIGIN,UP);
        var timer=FacePart.gate(17,0).withState(initial(TIMER));
        var seq=FacePart.gate(18,0).withState(initial(SEQUENCER));
        queue.schedule(a.pos(),a.face(),timer);
        queue.schedule(b.pos(),b.face(),seq);
        var changed=timer.withState(TIMER.edit(0,timer.logicState(),"max",60,12,0));
        queue.schedule(a.pos(),a.face(),changed);
        var parts=Map.of(a,changed,b,seq);
        List<Connections.Node> fired=new ArrayList<>();
        queue.runDue(40,parts::get,(slot,part)->fired.add(slot));
        assertEquals(List.of(b),fired);
        queue.runDue(58,parts::get,(slot,part)->fired.add(slot));
        assertEquals(List.of(b,a),fired);
    }

    @Test public void everyNewSlotRoundTripsAllFields() {
        for(var gate : List.of(RANDOMIZER,TIMER,SEQUENCER,COUNTER)) {
            State s=initial(gate);
            if(gate==COUNTER) s=new State(8,102,new Settings(300,123,211,15));
            if(gate==RANDOMIZER) s=new State(180,50);
            if(gate==TIMER||gate==SEQUENCER)s=gate.edit(0,s,"max",123,5,8);
            var part=FacePart.gate(gate.id,3).withState(s).configure(true);
            assertEquals(part,FacePart.load(part.save(19)));
        }
    }
}
