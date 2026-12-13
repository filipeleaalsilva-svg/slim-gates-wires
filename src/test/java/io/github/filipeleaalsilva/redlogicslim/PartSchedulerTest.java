package io.github.filipeleaalsilva.redlogicslim;

import io.github.filipeleaalsilva.redlogicslim.Connections.Node;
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
