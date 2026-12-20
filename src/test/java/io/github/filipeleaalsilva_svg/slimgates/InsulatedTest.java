package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.util.EnumFacing;
import org.junit.Test;
import net.minecraft.util.math.BlockPos;
import java.util.*;
import static io.github.filipeleaalsilva_svg.slimgates.Connections.*;

import static io.github.filipeleaalsilva_svg.slimgates.FacePart.*;
import static net.minecraft.util.EnumFacing.*;
import static org.junit.Assert.*;

public class InsulatedTest {
    @Test public void woolMetadataSurvivesNbt() {
        for (int i = 0; i < 16; i++) {
            FacePart part = insulated(i);
            assertEquals(part, load(part.save()));
        }
        var malformed = insulated(0).save();
        malformed.setInteger("Color", 16);
        assertNull(load(malformed));
        malformed.removeTag("Color");
        assertNull(load(malformed));
    }

    @Test public void selectionAndOcclusionUseDistinctBounds() {
        assertEquals(3 / 16.0 - .005, FaceBounds.selection(DOWN, INSULATED).maxY, 1e-9);
        assertEquals(2 / 16.0 - .005, FaceBounds.selection(DOWN, RED_ALLOY).maxY, 1e-9);
        assertEquals(.25, FaceBounds.occlusion(DOWN, INSULATED).minX, 0);
        for (EnumFacing a : values()) for (EnumFacing b : values()) {
            assertEquals(a == b, FaceBounds.occlusion(a, INSULATED).intersects(FaceBounds.occlusion(b, INSULATED)));
        }
    }

    @Test public void supportLampAndLeverAreIsolated() {
        int[] levels = {15, 0, 0, 0, 0, 0};
        assertEquals(0, WireSignal.input(insulated(2), 0, 0, levels));
        assertEquals(255, WireSignal.input(create(RED_ALLOY), 0, 0, levels));
        var state = new FaceSnapshot(List.of(new FaceSnapshot.Slot(DOWN, insulated(2), 0xF0, 255)));
        assertEquals(0, state.power(DOWN));
        assertEquals(0, state.power(UP));
        assertEquals(15, state.power(EAST));
        levels[5] = 8;
        assertEquals(136, WireSignal.input(insulated(2), 0, 0x80, levels));
    }

    @Test public void weakPowerRequiresConnectedTangentWithoutInternalLink() {
        var state = new FaceSnapshot(List.of(new FaceSnapshot.Slot(DOWN, insulated(1), 0x881, 255)));
        assertEquals(15, state.power(SOUTH));
        assertEquals(0, state.power(NORTH));
        assertEquals(0, state.power(EAST));
    }

    private final ConnectionsTest.Grid world = new ConnectionsTest.Grid();
    private final Map<Node, Integer> values = new HashMap<>();
    private final Node start = new Node(BlockPos.ORIGIN, DOWN);

    private void feed(int level) {
        WireSignal.Graph<Node> graph = new WireSignal.Graph<>() {
            public int signal(Node node) { return values.getOrDefault(node, 0); }
            public int source(Node node) { return node.equals(start) ? level : 0; }
            public List<Node> neighbors(Node node) {
                return wires(world, node, resolve(world, node.pos(), node.face()));
            }
        };
        values.putAll(new WireSignal<>(graph).settle(Map.of(start, WireSignal.Mode.FORCE)));
    }

    @Test public void sameCellDoesNotUseAggregateSignal() {
        world.put(start.pos(), DOWN, insulated(14));
        world.put(start.pos(), EAST, insulated(11));
        world.put(start.pos().north(), EAST, insulated(11));
        world.put(start.pos().north(), DOWN, insulated(14));
        feed(255);
        assertEquals(Map.of(start, 255, new Node(start.pos().north(), DOWN), 254), values);
    }

    @Test public void mixedRingBridgesColorsAndDrains() {
        BlockPos p = start.pos();
        world.put(p, DOWN, insulated(0));
        world.put(p.east(), DOWN, create(RED_ALLOY));
        world.put(p.south(), DOWN, create(RED_ALLOY));
        world.put(p.east().south(), DOWN, insulated(15));
        feed(255);
        assertEquals(4, values.size());
        assertEquals(253, values.get(new Node(p.east().south(), DOWN)).intValue());
        feed(0);
        assertTrue(values.values().stream().allMatch(signal -> signal == 0));
    }
}
