package io.github.filipeleaalsilva.redlogicslim;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

import static io.github.filipeleaalsilva.redlogicslim.FacePart.*;

/** Reads only occupancy and block properties, never another slot's cached connections. */
public final class Connections {
    public interface View {
        FacePart part(BlockPos pos, EnumFacing face);
        boolean air(BlockPos pos);
        boolean container(BlockPos pos);
        boolean redstone(BlockPos pos, EnumFacing direction);
    }

    // Each constant marks the first direction in a group of four bits.
    public static final int CORNER = 1, STRAIGHT = 16, INTERNAL = 256, OPEN = 4096, DRAW_CORNER = 1 << 20;

    record Node(BlockPos pos, EnumFacing face) {}

    // Decode the resolved map, including simultaneous internal and external contacts.
    static List<Node> wires(View world, Node node, int map) {
        var result = new ArrayList<Node>(4);
        for (int r = 0; r < 4; r++) {
            EnumFacing dir = EnumFacing.byIndex(FaceRules.tangent(node.face.getIndex(), r));
            if ((map & INTERNAL << r) != 0) addWire(world, result, node.pos, dir);
            if ((map & STRAIGHT << r) != 0) addWire(world, result, node.pos.offset(dir), node.face);
            else if ((map & CORNER << r) != 0) {
                addWire(world, result, node.pos.offset(dir).offset(node.face), dir.getOpposite());
            }
        }
        return result;
    }

    private static void addWire(View world, List<Node> result, BlockPos pos, EnumFacing face) {
        FacePart part = world.part(pos, face);
        if (part != null && part.wire()) result.add(new Node(pos, face));
    }

    private Connections() {}

    private static boolean accepts(FacePart self, FacePart other) {
        if (self.type() == PLACEHOLDER) return other.wire();
        return self.type() != INSULATED || other.type() != INSULATED || self.color() == other.color();
    }

    private static boolean compatible(FacePart a, FacePart b) {
        return b != null && accepts(a, b) && accepts(b, a);
    }

    private static boolean open(View world, BlockPos pos, FacePart part, EnumFacing direction) {
        FacePart across = world.part(pos, direction);
        return part.type() == PLACEHOLDER || across == null || (across.conductionMask() & 0xF) == 0xF;
    }

    public static int resolve(View world, BlockPos pos, EnumFacing face) {
        FacePart self = world.part(pos, face);
        if (self == null) return 0;
        int map = 0;
        for (int r = 0; r < 4; r++) {
            EnumFacing d = EnumFacing.byIndex(FaceRules.tangent(face.getIndex(), r));
            if (compatible(self, world.part(pos, d))) map |= INTERNAL << r;
            if (!open(world, pos, self, d)) continue;
            map |= OPEN << r;

            BlockPos middle = pos.offset(d);
            EnumFacing back = d.getOpposite();
            FacePart straight = world.part(middle, face);
            if (compatible(self, straight) && open(world, middle, straight, back)
                    || self.wire() && !world.container(middle) && world.redstone(middle, d)) {
                map |= STRAIGHT << r;
                continue;
            }

            // The same two slots bound the edge from either end of the bend.
            if (!world.air(middle) && !(world.container(middle) && straight == null
                    && world.part(middle, back) == null)) continue;
            BlockPos diagonal = middle.offset(face);
            FacePart corner = world.part(diagonal, back);
            if (!compatible(self, corner) || !open(world, diagonal, corner, face.getOpposite())) continue;
            map |= CORNER << r;
            if (self.wire() && (corner.type() == PLACEHOLDER || self.type() < corner.type()
                    || self.type() == corner.type() && face.getIndex() < back.getIndex())) {
                map |= DRAW_CORNER << r;
            }
        }
        return map;
    }
}
