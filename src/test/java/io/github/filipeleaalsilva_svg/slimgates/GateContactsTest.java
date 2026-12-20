package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import org.junit.Test;

import java.util.List;
import static io.github.filipeleaalsilva_svg.slimgates.Connections.*;
import static io.github.filipeleaalsilva_svg.slimgates.FacePart.*;
import static net.minecraft.util.EnumFacing.*;
import static org.junit.Assert.*;

public class GateContactsTest {
    private final BlockPos p = BlockPos.ORIGIN;

    @Test public void wireReadsExactGatePortInAllThreeLayouts() {
        for (var wire : List.of(create(RED_ALLOY), insulated(11))) {
            for (int kind : new int[]{STRAIGHT, INTERNAL, CORNER}) {
                var world = new ConnectionsTest.Grid();
                Node gate = new Node(p, DOWN);
                Node end = target(gate, SOUTH, kind);
                world.put(p, DOWN, FacePart.gate(0, 2).withState(new GateLogic.State(16, -1)));
                world.put(end.pos(), end.face(), wire);
                assertEquals(kind, resolve(world, p, DOWN) & 0xFFF);
                int map = resolve(world, end.pos(), end.face());
                assertEquals(1, Integer.bitCount(map & 0xFFF));
                assertEquals(kind == CORNER ? 1 : 0, Integer.bitCount(map >>> 20));
                int[] level = {0};
                wires(world, end, map, (other, dir) -> {
                    assertEquals(gate, other);
                    level[0] = world.part(p, DOWN).gateOutput(0, dir.getIndex());
                });
                assertEquals(15, level[0]);
            }
        }
    }

    @Test public void disabledSideDisconnectsBothEndsAndGatesDoNotOfferCorners() {
        var world = new ConnectionsTest.Grid();
        FacePart gate = FacePart.gate(0, 2);
        world.put(p, DOWN, gate.configure(true));
        world.put(p.west(), DOWN, insulated(2));
        assertEquals(0, resolve(world, p, DOWN) & 0xFFF);
        assertEquals(0, resolve(world, p.west(), DOWN) & 0xFFF);
        world.put(p.west(), DOWN, gate);
        world.put(p.down().south(), NORTH, gate);
        assertEquals(0, resolve(world, p, DOWN) & 0xFFF);
        assertEquals(0, resolve(world, p.down().south(), NORTH) & 0xFFF);
    }

    @Test public void outputOnlyOnEnabledTangentsAndStateSurvivesReload() {
        FacePart part = FacePart.gate(2, 2).configure(true).withState(new GateLogic.State(0xBF, 256));
        assertEquals(part, load(part.save()));
        var snapshot = new FaceSnapshot(List.of(new FaceSnapshot.Slot(DOWN, part, 0, 0)));
        for (EnumFacing d : values()) {
            assertEquals(d == SOUTH || d == EAST ? 255 : 0, snapshot.power(d));
        }
    }

    @Test public void plateCrossOnlyAllowsOppositeGateFaces() {
        for (EnumFacing face : values()) for (EnumFacing other : values()) {
            assertEquals(face.getOpposite() != other, FaceBounds.overlap(face, GATE, other, GATE));
            assertEquals(face == other, FaceBounds.overlap(face, GATE, other, INSULATED));
        }
        assertEquals(.125, FaceBounds.selection(DOWN, GATE).maxY, 0);
        assertTrue(FaceRules.supports("minecraft:glass", false, true));
    }
}
