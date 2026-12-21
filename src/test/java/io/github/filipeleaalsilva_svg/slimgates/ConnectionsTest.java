package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import org.junit.Test;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static io.github.filipeleaalsilva_svg.slimgates.Connections.*;
import static net.minecraft.util.EnumFacing.*;
import static org.junit.Assert.*;

public class ConnectionsTest {
    private static final BlockPos P = BlockPos.ORIGIN;
    private static final FacePart WIRE = FacePart.create(FacePart.RED_ALLOY);
    private static final FacePart GATE = FacePart.create(FacePart.PLACEHOLDER);

    static class Grid implements View {
        final Map<BlockPos, EnumMap<EnumFacing, FacePart>> slots = new HashMap<>();
        final Set<BlockPos> blocks = new HashSet<>();
        final Set<BlockPos> power = new HashSet<>();
        BlockPos blockedPos;
        EnumFacing blockedFace, blockedDirection;

        @Override public boolean blocked(BlockPos p, EnumFacing face, EnumFacing direction) {
            return p.equals(blockedPos) && face == blockedFace && direction == blockedDirection;
        }

        void put(BlockPos pos, EnumFacing face, FacePart part) {
            slots.computeIfAbsent(pos, key -> new EnumMap<>(EnumFacing.class)).put(face, part);
        }

        @Override public boolean air(BlockPos p) { return !container(p) && !blocks.contains(p); }
        @Override public boolean container(BlockPos p) { return slots.containsKey(p); }
        @Override public boolean redstone(BlockPos p, EnumFacing d) { return power.contains(p); }
        @Override public FacePart part(BlockPos p, EnumFacing f) {
            return container(p) ? slots.get(p).get(f) : null;
        }
    }

    private final Grid world = new Grid();

    private int links(BlockPos pos, EnumFacing face) {
        return resolve(world, pos, face) & 0xFFF;
    }

    @Test public void blockedContactsDisconnectBothEndsOnEveryFace() {
        for (EnumFacing face : EnumFacing.values()) {
            for (int r = 0; r < 4; r++) {
                EnumFacing dir = EnumFacing.byIndex(FaceRules.tangent(face.getIndex(), r));
                for (int kind : new int[]{INTERNAL, STRAIGHT, CORNER}) {
                    world.slots.clear();
                    world.blockedPos = null;
                    world.put(P, face, WIRE);
                    Node node = new Node(P, face);
                    Node other = target(node, dir, kind);
                    world.put(other.pos(), other.face(), WIRE);
                    assertTrue((resolve(world, P, face) & kind << r) != 0);
                    world.blockedPos = P;
                    world.blockedFace = face;
                    world.blockedDirection = dir;
                    assertEquals(0, resolve(world, P, face) & kind << r);
                    assertTrue((resolve(world, P, face) & BLOCKED << r) != 0);
                    assertEquals(0, resolve(world, other.pos(), other.face()) & 0xFFF);
                    world.blockedPos = null;
                    assertTrue((resolve(world, P, face) & kind << r) != 0);
                }
            }
        }
    }

    @Test public void straightAndRemovalAtBothEnds() {
        world.put(P, DOWN, WIRE);
        world.put(P.east(), DOWN, WIRE);
        assertEquals(STRAIGHT << 3, links(P, DOWN));
        assertEquals(STRAIGHT << 1, links(P.east(), DOWN));
        world.slots.remove(P);
        assertEquals(0, resolve(world, P, DOWN));
        assertEquals(0, links(P.east(), DOWN));
    }

    @Test public void outsideCornerOnEveryFaceHasOneOwnerAndCanBeBlocked() {
        for (EnumFacing s : EnumFacing.values()) {
            for (int r = 0; r < 4; r++) {
                EnumFacing d = EnumFacing.byIndex(FaceRules.tangent(s.getIndex(), r));
                BlockPos mid = P.offset(d), other = mid.offset(s);
                EnumFacing back = d.getOpposite();
                world.put(P, s, WIRE);
                world.put(other, back, WIRE);
                assertEquals(CORNER << r, links(P, s));
                assertEquals(1, Integer.bitCount(links(other, back) & 15));
                int owners = Integer.bitCount(resolve(world, P, s) >>> 20)
                        + Integer.bitCount(resolve(world, other, back) >>> 20);
                assertEquals(1, owners);
                world.blocks.add(mid);
                assertEquals(0, links(P, s));
                assertEquals(0, links(other, back));
                world.blocks.clear();
                world.slots.clear();
            }
        }
    }

    @Test public void middleSlotCanAllowOrReplaceTheBend() {
        BlockPos end = P.down().east();
        world.put(P, DOWN, WIRE);
        world.put(end, WEST, WIRE);
        world.put(P.east(), UP, GATE);
        assertEquals(8, links(P, DOWN));
        world.put(P.east(), DOWN, WIRE);
        assertEquals(STRAIGHT << 3, links(P, DOWN));
        assertEquals(0, links(end, WEST));
        world.slots.remove(P.east());
        assertEquals(8, links(P, DOWN));
        world.slots.remove(end);
        assertEquals(0, links(P, DOWN));
    }

    @Test public void internalIsReciprocalAndOppositeFacesStaySeparate() {
        world.put(P, DOWN, WIRE);
        world.put(P, UP, WIRE);
        assertEquals(0, links(P, DOWN));
        assertEquals(0, links(P, UP));
        world.put(P, EAST, WIRE);
        assertEquals(INTERNAL << 3, links(P, DOWN));
        assertEquals(INTERNAL << 1, links(P, UP));
        assertEquals(INTERNAL * 5, links(P, EAST));
        world.slots.get(P).remove(EAST);
        assertEquals(0, links(P, DOWN));
        assertEquals(0, links(P, UP));
    }

    @Test public void ringBreakInvalidatesBothNeighbors() {
        for (BlockPos pos : new BlockPos[]{P, P.east(), P.south(), P.east().south()}) world.put(pos, DOWN, WIRE);
        assertEquals(0x90, links(P, DOWN));
        assertEquals(0x30, links(P.east(), DOWN));
        assertEquals(0xC0, links(P.south(), DOWN));
        assertEquals(0x60, links(P.south().east(), DOWN));
        world.slots.remove(P);
        assertEquals(0x10, links(P.east(), DOWN));
        assertEquals(0x80, links(P.south(), DOWN));
        assertEquals(0x60, links(P.south().east(), DOWN));
    }

    @Test public void gateAcceptsWireButBlocksExternalPathAcrossIt() {
        world.put(P, DOWN, WIRE);
        world.put(P.east(), DOWN, GATE);
        assertEquals(0x80, links(P, DOWN));
        assertEquals(0x20, links(P.east(), DOWN));
        world.put(P, EAST, GATE);
        assertEquals(0x800, links(P, DOWN));
        assertEquals(0, links(P.east(), DOWN));
        world.put(P, DOWN, GATE);
        assertEquals(0, links(P, DOWN));
    }

    @Test public void onlyWireOffersAndDrawsGateCorner() {
        world.put(P, DOWN, GATE);
        world.put(P.east().down(), WEST, WIRE);
        assertEquals(8, links(P, DOWN));
        assertEquals(0, resolve(world, P, DOWN) >>> 20);
        assertEquals(1, resolve(world, P.east().down(), WEST) >>> 20);
        world.put(P.east().down(), WEST, GATE);
        assertEquals(0, links(P, DOWN));
    }

    @Test public void vanillaTerminalWithoutAContainer() {
        world.put(P, DOWN, WIRE);
        world.blocks.add(P.north());
        world.power.add(P.north());
        assertEquals(0x40, links(P, DOWN));
        world.power.clear();
        assertEquals(0, links(P, DOWN));
    }

    @Test public void insulatedMatrixAndGatePorts() {
        for (int a = 0; a < 16; a++) {
            world.put(P, DOWN, FacePart.insulated(a));
            for (int b = 0; b < 16; b++) {
                world.put(P.east(), DOWN, FacePart.insulated(b));
                assertEquals(a == b ? 0x80 : 0, links(P, DOWN));
                assertEquals(a == b ? 0x20 : 0, links(P.east(), DOWN));
            }
            world.put(P.east(), DOWN, GATE);
            assertEquals(0x80, links(P, DOWN));
            assertEquals(0x20, links(P.east(), DOWN));
        }
    }

    @Test public void alloyBridgeAndRemoval() {
        world.put(P.west(), DOWN, FacePart.insulated(1));
        world.put(P, DOWN, WIRE);
        world.put(P.east(), DOWN, FacePart.insulated(2));
        assertEquals(0xA0, links(P, DOWN));
        assertEquals(0x80, links(P.west(), DOWN));
        assertEquals(0x20, links(P.east(), DOWN));
        world.slots.remove(P);
        assertEquals(0, links(P.west(), DOWN));
        assertEquals(0, links(P.east(), DOWN));
    }

    @Test public void insulatedCornerThinnerWireOwnsBend() {
        world.put(P, DOWN, FacePart.insulated(5));
        BlockPos side = P.east().down();
        world.put(side, WEST, FacePart.insulated(5));
        assertEquals(8, links(P, DOWN));
        assertEquals(8, resolve(world, P, DOWN) >>> 20);
        world.put(side, WEST, FacePart.insulated(6));
        assertEquals(0, links(P, DOWN));
        assertEquals(0, links(side, WEST));
        world.put(side, WEST, WIRE);
        assertEquals(0, resolve(world, P, DOWN) >>> 20);
        assertEquals(1, resolve(world, side, WEST) >>> 20);
    }

    @Test public void internalColorIsolationWithStraightOnSameEdge() {
        FacePart red = FacePart.insulated(14);
        world.put(P, DOWN, red);
        world.put(P, EAST, FacePart.insulated(11));
        world.put(P.east(), DOWN, red);
        assertEquals(0xF, red.conductionMask());
        assertEquals(0x1F, WIRE.conductionMask());
        assertEquals(0x80, links(P, DOWN));
        assertEquals(0, links(P, EAST));
        world.put(P, EAST, red);
        assertEquals(0x880, links(P, DOWN));
        assertEquals(0x400, links(P, EAST));
    }
}
