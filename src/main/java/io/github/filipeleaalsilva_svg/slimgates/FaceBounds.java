package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;

final class FaceBounds {
    private static final AxisAlignedBB[][] SELECTION = new AxisAlignedBB[2][6];
    private static final AxisAlignedBB[][] OCCLUSION = new AxisAlignedBB[2][6];

    static {
        for (int i = 0; i < 2; i++) {
            for (EnumFacing face : EnumFacing.values()) {
                double height = (2 + i) / 16.0;
                SELECTION[i][face.getIndex()] = box(face, height, 0).shrink(0.005);
                OCCLUSION[i][face.getIndex()] = box(face, height, 0.25);
            }
        }
    }

    private static AxisAlignedBB box(EnumFacing face, double height, double edge) {
        int x = face.getXOffset(), y = face.getYOffset(), z = face.getZOffset();
        return new AxisAlignedBB(
                x == 0 ? edge : x > 0 ? 1 - height : 0,
                y == 0 ? edge : y > 0 ? 1 - height : 0,
                z == 0 ? edge : z > 0 ? 1 - height : 0,
                x == 0 ? 1 - edge : x < 0 ? height : 1,
                y == 0 ? 1 - edge : y < 0 ? height : 1,
                z == 0 ? 1 - edge : z < 0 ? height : 1);
    }

    private static AxisAlignedBB gateBox(EnumFacing face, int arm) {
        AxisAlignedBB slab = box(face, 0.125, 0);
        EnumFacing d = EnumFacing.byIndex(FaceRules.tangent(face.getIndex(), arm));
        return slab.grow(-Math.abs(d.getXOffset()) * .125, -Math.abs(d.getYOffset()) * .125,
                -Math.abs(d.getZOffset()) * .125);
    }

    static boolean overlap(EnumFacing a, int typeA, EnumFacing b, int typeB) {
        if (typeA != FacePart.GATE && typeB != FacePart.GATE) {
            return occlusion(a, typeA).intersects(occlusion(b, typeB));
        }
        for (int i = 0; i < (typeA == FacePart.GATE ? 2 : 1); i++) {
            AxisAlignedBB left = typeA == FacePart.GATE ? gateBox(a, i) : occlusion(a, typeA);
            for (int j = 0; j < (typeB == FacePart.GATE ? 2 : 1); j++) {
                AxisAlignedBB right = typeB == FacePart.GATE ? gateBox(b, j) : occlusion(b, typeB);
                if (left.intersects(right)) return true;
            }
        }
        return false;
    }

    static AxisAlignedBB selection(EnumFacing face, int type) {
        if (type == FacePart.GATE) return box(face, 0.125, 0);
        return SELECTION[type == FacePart.INSULATED ? 1 : 0][face.getIndex()];
    }

    static AxisAlignedBB occlusion(EnumFacing face, int type) {
        return OCCLUSION[type == FacePart.INSULATED ? 1 : 0][face.getIndex()];
    }
}
