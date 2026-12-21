package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import static io.github.filipeleaalsilva_svg.slimgates.FacePart.*;
/** Reads only occupancy and block properties, never another slot's cached connections. */
public final class Connections {
    public interface View {
        FacePart part(BlockPos pos, EnumFacing face);
        boolean air(BlockPos pos);
        boolean container(BlockPos pos);
        boolean redstone(BlockPos pos, EnumFacing direction);
        default boolean blocked(BlockPos pos, EnumFacing face, EnumFacing direction) { return false; }
    }

    // Each constant marks the first direction in a group of four bits.
    public static final int CORNER = 1, STRAIGHT = 16, INTERNAL = 256, OPEN = 4096, DRAW_CORNER = 1 << 20;
    public static final int BLOCKED = 1 << 24;

    static final class Node {
        private final BlockPos pos;
        private final EnumFacing face;

        Node(BlockPos pos, EnumFacing face) {
            this.pos = pos;
            this.face = face;
        }

        public BlockPos pos() { return pos; }

        public EnumFacing face() { return face; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Node)) return false;
            Node that = (Node) other;
            return java.util.Objects.equals(pos, that.pos) && java.util.Objects.equals(face, that.face);
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + java.util.Objects.hashCode(pos);
            result = 31 * result + java.util.Objects.hashCode(face);
            return result;
        }

        @Override public String toString() {
            return "Node[pos=" + pos + ", " + "face=" + face + "]";
        }
}

    static Node target(Node node, EnumFacing d, int kind) {
        switch (kind) {
            case INTERNAL: return new Node(node.pos, d);
            case STRAIGHT: return new Node(node.pos.offset(d), node.face);
            case CORNER: return new Node(node.pos.offset(d).offset(node.face), d.getOpposite());
            default: throw new IllegalArgumentException();
        }
    }

    static EnumFacing back(EnumFacing face, EnumFacing d, int kind) {
        switch (kind) {
            case INTERNAL: return face;
            case STRAIGHT: return d.getOpposite();
            case CORNER: return face.getOpposite();
            default: throw new IllegalArgumentException();
        }
    }

    static List<Node> wires(View world, Node node, int map) {
        return wires(world, node, map, (target, back) -> {});
    }

    // Wire contacts can include an internal and a straight arm on the same edge.
    static List<Node> wires(View world, Node node, int map, BiConsumer<Node, EnumFacing> gate) {
        ArrayList<Connections.Node> result = new ArrayList<Node>(4);
        for (int r = 0; r < 4; r++) {
            EnumFacing d = EnumFacing.byIndex(FaceRules.tangent(node.face.getIndex(), r));
            int contacts = (map >>> r) & (INTERNAL | STRAIGHT | CORNER);
            while (contacts != 0) {
                int kind = Integer.lowestOneBit(contacts);
                contacts ^= kind;
                Node other = target(node, d, kind);
                FacePart part = world.part(other.pos, other.face);
                if (part == null) continue;
                if (part.wire()) result.add(other);
                else if (part.gate() != null) gate.accept(other, back(node.face, d, kind));
            }
        }
        return result;
    }

    private Connections() {}

    private static boolean accepts(FacePart self, FacePart other, EnumFacing face, EnumFacing d) {
        if (self.gate() != null) {
            return other.wire() && self.acceptsPort(face.getIndex(), d.getIndex());
        }
        if (self.type() == PLACEHOLDER) return other.wire();
        return self.type() != INSULATED || other.type() != INSULATED || self.color() == other.color();
    }

    private static boolean compatible(FacePart a, FacePart b, EnumFacing face, EnumFacing d, int kind) {
        if (b == null || !accepts(a, b, face, d)) return false;
        EnumFacing remote = kind == INTERNAL ? d : kind == STRAIGHT ? face : d.getOpposite();
        return accepts(b, a, remote, back(face, d, kind));
    }

    private static boolean open(View world, BlockPos pos, FacePart part, EnumFacing direction) {
        FacePart across = world.part(pos, direction);
        return !part.wire() || across == null || (across.conductionMask() & 0xF) == 0xF;
    }

    private static boolean linked(View world, Node node, EnumFacing direction, int kind) {
        Node other = target(node, direction, kind);
        return !world.blocked(other.pos, other.face, back(node.face, direction, kind));
    }

    public static int resolve(View world, BlockPos pos, EnumFacing face) {
        FacePart self = world.part(pos, face);
        if (self == null) return 0;
        int map = 0;
        Node node = new Node(pos, face);
        for (int r = 0; r < 4; r++) {
            EnumFacing d = EnumFacing.byIndex(FaceRules.tangent(face.getIndex(), r));
            if (world.blocked(pos, face, d)) {
                map |= BLOCKED << r;
                continue;
            }
            if (compatible(self, world.part(pos, d), face, d, INTERNAL) && linked(world, node, d, INTERNAL)) map |= INTERNAL << r;
            if (!open(world, pos, self, d)) continue;
            map |= OPEN << r;

            BlockPos middle = pos.offset(d);
            EnumFacing back = d.getOpposite();
            FacePart straight = world.part(middle, face);
            if (compatible(self, straight, face, d, STRAIGHT) && open(world, middle, straight, back) && linked(world, node, d, STRAIGHT)
                    || self.wire() && !world.container(middle) && world.redstone(middle, d)) {
                map |= STRAIGHT << r;
                continue;
            }

            // The same two slots bound the edge from either end of the bend.
            if (!world.air(middle) && !(world.container(middle) && straight == null
                    && world.part(middle, back) == null)) continue;
            BlockPos diagonal = middle.offset(face);
            FacePart corner = world.part(diagonal, back);
            if (!compatible(self, corner, face, d, CORNER) || !open(world, diagonal, corner, face.getOpposite())
                    || !linked(world, node, d, CORNER)) continue;
            map |= CORNER << r;
            if (self.wire() && (!corner.wire() || self.type() < corner.type()
                    || self.type() == corner.type() && face.getIndex() < back.getIndex())) {
                map |= DRAW_CORNER << r;
            }
        }
        return map;
    }
}
