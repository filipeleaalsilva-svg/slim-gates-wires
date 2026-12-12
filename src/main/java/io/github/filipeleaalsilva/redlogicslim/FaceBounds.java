package io.github.filipeleaalsilva.redlogicslim;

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

    static AxisAlignedBB selection(EnumFacing face, int type) {
        return SELECTION[type == FacePart.INSULATED ? 1 : 0][face.getIndex()];
    }

    static AxisAlignedBB occlusion(EnumFacing face, int type) {
        return OCCLUSION[type == FacePart.INSULATED ? 1 : 0][face.getIndex()];
    }
}
