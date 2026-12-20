package io.github.filipeleaalsilva_svg.slimgates;

import io.github.filipeleaalsilva_svg.slimgates.Connections.Node;
import net.minecraft.util.math.BlockPos;
import org.junit.Test;
import java.util.*;

import static net.minecraft.util.EnumFacing.*;
import static org.junit.Assert.*;

public class PartSchedulerTest {
    private final PartScheduler queue = new PartScheduler();
    private final Node first = new Node(BlockPos.ORIGIN, UP);
    private final Node second = new Node(BlockPos.ORIGIN, DOWN);
    private final Map<Node, FacePart> parts = new HashMap<>();
    private final List<Node> fired = new ArrayList<>();

    private void install(Node node, long due) {
        FacePart part = new FacePart(0, -1, 0, 0, due);
        parts.put(node, part);
        queue.schedule(node.pos(), node.face(), part);
    }

    private void advance(long time) {
        queue.runDue(time, parts::get, (slot, part) -> fired.add(slot));
    }

    private void put(Node node, FacePart part) {
        parts.put(node, part);
        queue.schedule(node.pos(), node.face(), part);
    }

    @Test public void repeaterAndPulseSharePositionAcrossSaveAndOverdueUnload() {
        var repeater = new FacePart(3,-1,0,8,-1,GateLogic.REPEATER,0);
        var pulse = FacePart.gate(9,0);
        put(first, repeater.withState(repeater.gate().change(8,repeater.logicState(),4,100)));
        put(second, pulse.withState(pulse.gate().change(0,new GateLogic.State(0,-1),4,100)));
        var longTag = parts.get(first).save();
        var shortTag = parts.get(second).save();
        queue.schedule(first.pos(), first.face(), null);
        queue.schedule(second.pos(), second.face(), null);
        put(first, FacePart.load(longTag));
        put(second, FacePart.load(shortTag));
        assertEquals(8,parts.get(first).shape());
        advance(101);
        assertTrue(fired.isEmpty());
        advance(102);
        assertEquals(List.of(second),fired);
        queue.schedule(first.pos(),first.face(),null);
        advance(400);
        assertEquals(1,fired.size());
        put(first, FacePart.load(longTag));
        advance(401);
        advance(402);
        assertEquals(List.of(second,first),fired);
    }

    @Test public void replaceRepeaterAndRetainLatchMemory() {
        var a = new FacePart(3,-1,0,8,256,GateLogic.REPEATER,4);
        put(first,a);
        queue.schedule(first.pos(),first.face(),null);
        put(first,FacePart.gate(10,1).withState(new GateLogic.State(0,-1)));
        advance(256);
        assertTrue(fired.isEmpty());
        for (int id : new int[]{12,13}) {
            var part = FacePart.gate(id,1).withState(new GateLogic.State(8,20,id==12?8:1));
            assertEquals(part,FacePart.load(part.save()));
        }
    }

    @Test public void independentFacesAndDeadlines() {
        install(first, 256);
        install(second, 2);
        advance(2);
        assertEquals(List.of(second), fired);
        advance(256);
        assertEquals(List.of(second, first), fired);
    }

    @Test public void removeAndReplaceBeforeDue() {
        install(first, 2);
        queue.schedule(first.pos(), first.face(), null);
        install(first, 4);
        advance(2);
        assertTrue(fired.isEmpty());
        advance(4);
        assertEquals(List.of(first), fired);
    }

    @Test public void equalButStaleInstanceNeverFires() {
        install(first, 2);
        parts.put(first, new FacePart(0, -1, 0, 0, 2));
        advance(2);
        assertTrue(fired.isEmpty());
    }

    @Test public void unloadRestoreOverdueOnce() {
        install(first, 2);
        var saved = parts.get(first).save();
        queue.schedule(first.pos(), first.face(), null);
        assertTrue(queue.isEmpty());
        advance(10);
        var restored = FacePart.load(saved);
        parts.put(first, restored);
        queue.schedule(first.pos(), first.face(), restored);
        assertTrue(fired.isEmpty());
        advance(11);
        advance(12);
        assertEquals(List.of(first), fired);
    }

    @Test public void idleAndFutureNeverReadWorld() {
        for (int i = 0; i < 2; i++) {
            queue.runDue(1, slot -> { throw new AssertionError(); }, (slot, part) -> fail());
            install(first, 2);
        }
    }

    @Test public void stableTiesAndRemoveBeforeCallback() {
        install(first, 2);
        install(second, 2);
        queue.runDue(2, parts::get, (slot, part) -> {
            fired.add(slot);
            if (slot.equals(first)) install(first, 4);
        });
        advance(4);
        assertEquals(List.of(first, second, first), fired);
    }
}
