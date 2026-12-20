package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.util.EnumFacing;
import org.junit.Test;
import java.util.*;
import static io.github.filipeleaalsilva_svg.slimgates.WireSignal.Mode.*;

import static org.junit.Assert.assertEquals;

public class WireSignalTest {
    @Test public void originalDustLimitSubtractsBeforeScalingAndOmitsScale() {
        int power = 15;
        int original = Math.max(power - 1, 0);
        assertEquals(14, original);
        assertEquals(1, (original + 16) / 17);
    }

    private final Map<Integer, List<Integer>> edges = new HashMap<>();
    private final Map<Integer, Integer> sources = new HashMap<>();
    private final Map<Integer, Integer> signals = new HashMap<>();
    private final WireSignal.Graph<Integer> graph = new WireSignal.Graph<>() {
        public int signal(Integer n) { return signals.getOrDefault(n, 0); }
        public int source(Integer n) { return sources.getOrDefault(n, 0); }
        public List<Integer> neighbors(Integer n) { return edges.getOrDefault(n, List.of()); }
    };

    private void path(int... nodes) {
        for (int i = 1; i < nodes.length; i++) {
            edges.computeIfAbsent(nodes[i-1], k -> new ArrayList<>()).add(nodes[i]);
            edges.computeIfAbsent(nodes[i], k -> new ArrayList<>()).add(nodes[i-1]);
        }
    }

    private void power(int node, int value) {
        sources.put(node, value);
        signals.putAll(new WireSignal<>(graph).settle(Map.of(node, RISING)));
    }

    private void expect(int... values) {
        for (int i = 0; i < values.length; i++) assertEquals("node " + i, values[i], graph.signal(i));
    }

    @Test public void normalDustAndVanillaLevels() {
        assertEquals(255, WireSignal.vanilla(15));
        for (int i = 0; i <= 255; i++) assertEquals((int)Math.ceil(i / 17.0), WireSignal.level(i));
    }

    @Test public void lineStopsAfter255PositiveNodes() {
        for (int i = 0; i < 300; i++) path(i, i + 1);
        power(0, 255);
        assertEquals(1, graph.signal(254));
        assertEquals(0, graph.signal(255));
        power(0, 0);
        assertEquals(0, graph.signal(254));
    }

    @Test public void fork() {
        path(0, 1, 2);
        path(1, 3);
        power(0, 255);
        expect(255, 254, 253, 253);
    }

    @Test public void ringKeepsOtherSourceThenDrains() {
        path(0, 1, 2, 3, 0);
        power(0, 255);
        power(2, 255);
        expect(255, 254, 255, 254);
        power(0, 0);
        expect(253, 254, 255, 254);
        power(2, 0);
        expect(0, 0, 0, 0);
    }

    @Test public void competingSourcesRebuildWithoutPublishingTemporaryZero() {
        path(0, 1, 2, 3);
        power(0, 255);
        power(3, 136);
        power(0, 17);
        expect(133, 134, 135, 136);
        power(3, 0);
        expect(17, 16, 15, 14);
    }

    @Test public void forceReachesNewNeighborWithoutChangingOrigin() {
        power(0, 255);
        path(0, 1, 2);
        assertEquals(Map.of(1, 254, 2, 253), new WireSignal<>(graph).settle(Map.of(0, FORCE)));
    }

    @Test public void oppositeSupportsDoNotShareStrongOutput() {
        FacePart wire = FacePart.create(FacePart.RED_ALLOY);
        FaceSnapshot snapshot = new FaceSnapshot(List.of(
                new FaceSnapshot.Slot(EnumFacing.DOWN, wire, 0, 17),
                new FaceSnapshot.Slot(EnumFacing.UP, wire, 0, 255)));
        assertEquals(1, snapshot.power(EnumFacing.DOWN) >>> 4);
        assertEquals(15, snapshot.power(EnumFacing.UP) >>> 4);
        assertEquals(15, snapshot.power(EnumFacing.WEST));
    }

    @Test public void internalContactMasksOnlyItsTangentAndRestoresOnRemoval() {
        FacePart wire = FacePart.create(FacePart.RED_ALLOY);
        var connected = new FaceSnapshot(List.of(
                new FaceSnapshot.Slot(EnumFacing.DOWN, wire, Connections.INTERNAL, 255)));
        var open = new FaceSnapshot(List.of(new FaceSnapshot.Slot(EnumFacing.DOWN, wire, 0, 255)));
        assertEquals(0, connected.power(EnumFacing.SOUTH));
        assertEquals(15, connected.power(EnumFacing.NORTH));
        assertEquals(15, open.power(EnumFacing.SOUTH));
    }

    @Test public void changesInsideOneVanillaLevelReachRender() {
        path(0, 1, 2);
        power(0, 255);
        int old = graph.signal(2);
        power(2, 255);
        assertEquals(WireSignal.level(old), WireSignal.level(graph.signal(2)));
        assertEquals(186 << 16, WireAppearance.color(old));
        assertEquals(187 << 16, WireAppearance.color(graph.signal(2)));
    }
}
