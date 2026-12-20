package io.github.filipeleaalsilva_svg.slimgates;

import org.junit.Test;
import static io.github.filipeleaalsilva_svg.slimgates.GateLogic.*;
import static org.junit.Assert.*;

public class ClockLogicTest {
    static State initial(GateLogic gate) { return gate.initialize(0,0,0,0,()->0); }
    static State sample(GateLogic gate, State s, int bits, long now) {
        return gate.sample(0,s,bits,now,()->0);
    }
    static State fire(GateLogic gate, State s) {
        return gate.fire(0,s,s.deadline(),s.deadline(),()->0,()->false);
    }

    @Test public void randomizerMasksEveryDrawAndHoldsWithoutInput() {
        int[] rotated = {0,8,1,9,2,10,3,11};
        for (int h=0;h<7;h++) for(int n=0;n<8;n++) {
            final int draw=n;
            State ready = RANDOMIZER.sample(h,initial(RANDOMIZER),4,20,()->7);
            assertEquals(22,ready.deadline());
            State out = RANDOMIZER.fire(h,ready,22,22,()->draw,()->false);
            assertEquals(rotated[n] & RANDOMIZER.outputs(h),out.bits()>>4);
            State hold = RANDOMIZER.sample(h,out,11,22,()->{throw new AssertionError();});
            assertEquals(-1,hold.deadline());
            assertEquals(out.bits()>>4,hold.bits()>>4);
            assertEquals(24,RANDOMIZER.sample(h,out,4,22,()->0).deadline());
        }
    }

    @Test public void setupAndSchedulingConsumeSeparateDraws() {
        int[] n={0};
        State start=RANDOMIZER.initialize(0,4,0,0,()->++n[0]);
        assertEquals(128,start.bits());
        State pending=RANDOMIZER.sample(0,start,4,0,()->++n[0]);
        assertEquals(132,pending.bits());
        State out=RANDOMIZER.fire(0,pending,2,2,()->++n[0],()->false);
        assertEquals(148,out.bits());
        assertEquals(3,n[0]);
    }

    @Test public void timerInhibitionRestartsAndPulseRetainsInputs() {
        State s=initial(TIMER);
        assertEquals(38,s.deadline());
        for(int input : new int[]{2,4,8,14}) {
            State stopped=sample(TIMER,s,input,30);
            assertEquals(-1,stopped.deadline());
            State active=sample(TIMER,stopped,0,50);
            assertEquals(88,active.deadline());
            State pulse=fire(TIMER,active);
            assertEquals(176,pulse.bits());
            assertEquals(90,pulse.deadline());
            State inhibited=sample(TIMER,pulse,input,89);
            assertEquals(90,inhibited.deadline());
            assertEquals(-1,sample(TIMER,fire(TIMER,inhibited),input,90).deadline());
            assertEquals(128,sample(TIMER,fire(TIMER,pulse),0,90).deadline());
        }
    }

    @Test public void timerIgnoresReductionByTwoAndClampsDisplayedPeriod() {
        State s=initial(TIMER);
        assertEquals(s,TIMER.edit(0,s,"max",38,1,1));
        assertEquals(2,TIMER.edit(0,s,"max",1,1,1).settings().max());
        assertEquals(40,initial(SEQUENCER).settings().max());
        assertEquals(4,SEQUENCER.edit(0,initial(SEQUENCER),"max",1,0,0).settings().max());
    }

    @Test public void counterSaturatesInOrderAndMirrorsBeforeEdges() {
        State zero=initial(COUNTER);
        assertEquals(new Settings(10,0,1,1),zero.settings());
        assertEquals(64,zero.bits());
        State top=COUNTER.edit(0,zero,"valor",10,0,0);
        State both=sample(COUNTER,top,10,3);
        assertEquals(9,both.settings().value());
        assertEquals(5,both.deadline());
        assertEquals(10,fire(COUNTER,both).bits());
        State held=sample(COUNTER,both,10,4);
        assertEquals(both,held);
        assertEquals(0,sample(COUNTER,zero,8,0).settings().value());
        assertEquals(1,COUNTER.sample(1,zero,8,0,()->0).settings().value());
        assertEquals(18,fire(COUNTER,sample(COUNTER,top,2,0)).bits());
        assertEquals(7,sample(COUNTER,fire(COUNTER,both),0,5).deadline());
    }

    @Test public void counterRawLimitRetainsStepsAndOnlySchedulesOnClamp() {
        State s=COUNTER.edit(0,initial(COUNTER),"incr",100,0,0);
        s=COUNTER.edit(0,s,"decr",0,0,0);
        s=COUNTER.edit(0,s,"valor",5,0,0);
        s=COUNTER.edit(0,s,"max",5,0,0);
        assertEquals(new Settings(5,5,10,1),s.settings());
        assertEquals(-1,s.deadline());
        State raw=COUNTER.edit(0,s,"max",0,7,7);
        assertEquals(new Settings(1,0,10,1),raw.settings());
        assertEquals(9,raw.deadline());
        assertEquals(32767,COUNTER.edit(0,s,"max",50000,0,0).settings().max());
    }

    @Test public void counterComparesAgainstEntireStateByte() {
        assertEquals(4,fire(COUNTER,new State(4,2,COUNTER.defaults())).bits());
        assertEquals(64,fire(COUNTER,new State(64,2,COUNTER.defaults())).bits());
    }
}
